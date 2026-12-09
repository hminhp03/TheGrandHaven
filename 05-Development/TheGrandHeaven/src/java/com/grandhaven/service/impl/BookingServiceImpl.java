package com.grandhaven.service.impl;

import com.grandhaven.constant.BookingStatus;
import com.grandhaven.dao.BookingDao;
import com.grandhaven.dao.BookingPaymentDao;
import com.grandhaven.dao.impl.BookingPaymentDaoImpl;
import com.grandhaven.model.BookingPayment;
import com.grandhaven.dao.GuestProfileDao;
import com.grandhaven.dao.RoomBookingDao;
import com.grandhaven.dao.VillaDao;
import com.grandhaven.dao.impl.BookingDaoImpl;
import com.grandhaven.dao.impl.GuestProfileDaoImpl;
import com.grandhaven.dao.impl.RoomBookingDaoImpl;
import com.grandhaven.dao.impl.VillaDaoImpl;
import com.grandhaven.dto.request.BookingRoomRequest;
import com.grandhaven.dto.request.CreateBookingRequest;
import com.grandhaven.dto.response.BookingConfirmationResponse;
import com.grandhaven.dto.response.PriceQuote;
import com.grandhaven.exception.BusinessException;
import com.grandhaven.model.Booking;
import com.grandhaven.model.RetreatPackage;
import com.grandhaven.model.VillaCategory;
import com.grandhaven.service.BookingService;
import com.grandhaven.service.RetreatPackageService;
import com.grandhaven.service.VillaService;
import com.grandhaven.util.BookingPriceCalculator;
import com.grandhaven.util.PackageStayPolicy;
import com.grandhaven.model.PackageVillaRate;
import com.grandhaven.util.DbContext;
import com.grandhaven.util.StayDatePolicy;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Triển khai BookingService — tạo booking (một villa = một booking) trong một transaction duy nhất.
 *
 * <p>Layer: Service
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú
 * <p>UC: UC07
 * <p>BR: Data BR #8, #14 · ADR-M2-002 (chống bán trùng villa), ADR-M2-004 (giá tính ở server)
 *
 * @author Phan Hải Minh
 */
public class BookingServiceImpl implements BookingService {

    /** Số villa tối đa trong một lần đặt. */
    public static final int MAX_ROOMS = 5;

    /** Số phút booking Pending được giữ suất trước khi bị hủy và trả tồn kho. */
    public static final int PAYMENT_HOLD_MINUTES = 30;

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final Pattern PHONE = Pattern.compile("^[0-9 ()-]{6,20}$");

    private final RetreatPackageService packageService = new RetreatPackageServiceImpl();
    private final VillaService villaService = new VillaServiceImpl();
    private final com.grandhaven.dao.VillaCategoryDao saleCategoryDao = new com.grandhaven.dao.impl.VillaCategoryDaoImpl();
    private final com.grandhaven.dao.RetreatPackageDao salePackageDao = new com.grandhaven.dao.impl.RetreatPackageDaoImpl();
    private final BookingDao bookingDao = new BookingDaoImpl();
    private final RoomBookingDao roomBookingDao = new RoomBookingDaoImpl();
    private final VillaDao villaDao = new VillaDaoImpl();
    private final GuestProfileDao guestProfileDao = new GuestProfileDaoImpl();
    private final BookingPaymentDao bookingPaymentDao = new BookingPaymentDaoImpl();

    @Override
    public List<BookingConfirmationResponse> createBookings(int accountId, CreateBookingRequest request)
            throws SQLException {
        // UC07: booking của khách bắt đầu ở Pending và chỉ chuyển Confirmed khi thanh toán thành công.
        return create(accountId, request, BookingStatus.PENDING);
    }

    @Override
    public List<BookingConfirmationResponse> createConfirmedBookings(int accountId, CreateBookingRequest request)
            throws SQLException {
        // UC08: booking walk-in được xác nhận ngay vì khách thanh toán đầy đủ tại quầy.
        return create(accountId, request, BookingStatus.CONFIRMED);
    }

    /**
     * Kiểm tra ngày, số lượng villa và thông tin liên hệ; tính giá trước, sau đó tạo toàn bộ booking
     * và room_booking trong cùng transaction để tránh lưu dở một phần yêu cầu nhiều villa.
     */
    private List<BookingConfirmationResponse> create(int accountId, CreateBookingRequest request,
                                                     BookingStatus initialStatus) throws SQLException {
        // Xác thực khoảng ngày trước để nights được dùng nhất quán cho toàn bộ villa trong cùng yêu cầu.
        int nights = StayDatePolicy.validateStay(request.getCheckIn(), request.getCheckOut(), LocalDate.now());
        // Một room request tương ứng một booking và một room_booking; giới hạn số phần tử chặn yêu cầu quá lớn.
        List<BookingRoomRequest> rooms = request.getRooms();
        if (rooms == null || rooms.isEmpty()) {
            throw new BusinessException("M2-001", "Please select at least one villa.", 400);
        }
        if (rooms.size() > MAX_ROOMS) {
            throw new BusinessException("M2-001", "You can book up to " + MAX_ROOMS + " villas at once.", 400);
        }
        validateContact(request);
        // Dọn các booking Pending hết thời hạn trước khi đếm tồn kho để trả lại suất chưa thanh toán.
        bookingDao.cancelExpiredPending(PAYMENT_HOLD_MINUTES);

        // Kiểm tra toàn bộ lựa chọn và giá trước khi mở transaction ghi dữ liệu.
        List<PriceQuote> quotes = new ArrayList<>();
        for (BookingRoomRequest room : rooms) {
            // Quote được tính trước khi ghi để lỗi package/giá không tạo một phần booking trong DB.
            quotes.add(validateAndPrice(room, request.getCheckIn(), request.getCheckOut(), nights));
        }

        String contact = contactLine(request);
        List<Integer> bookingIds = new ArrayList<>();
        // Các bản ghi guest_profile, booking, room_booking phải cùng commit để không tồn tại booking thiếu suất villa.
        try (Connection conn = DbContext.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int guestProfileId = guestProfileDao.findIdByAccountId(conn, accountId);
                if (guestProfileId < 0) {
                    // Tạo guest_profile khi account chưa có hồ sơ; các booking sau đó tham chiếu cùng guest_profile_id.
                    guestProfileId = guestProfileDao.insert(conn, accountId);
                }
                for (int i = 0; i < rooms.size(); i++) {
                    BookingRoomRequest room = rooms.get(i);
                    // Giữ một suất theo loại villa, không gán villa vật lý khi đặt; lễ tân chọn villa cụ thể lúc check-in.
                    villaDao.lockCategory(conn, room.getVillaCategoryId());
                    // Kiểm tra lại loại villa và gói bán dưới khóa để tránh dùng dữ liệu vừa bị ngừng bán.
                    if (!saleCategoryDao.isActiveForSale(conn, room.getVillaCategoryId())) {
                        throw new BusinessException("M2-004", "Villa category is no longer available.", 409);
                    }
                    if (!salePackageDao.isActiveForSale(conn, room.getPackageId())) {
                        throw new BusinessException("M2-002", "Package is no longer available.", 409);
                    }

                    if (villaDao.countFreeSlots(conn, room.getVillaCategoryId(), request.getCheckIn(),
                            request.getCheckOut()) < 1) {
                        throw new BusinessException("M2-005",
                                "Not enough villas are available for the selected dates.", 409);
                    }
                    Booking booking = new Booking();
                    // Gán dữ liệu nghiệp vụ lên entity; booking_id do SQL Server sinh, không nhận từ trình duyệt.
                    booking.setGuestProfileId(guestProfileId);
                    booking.setPackageId(room.getPackageId());
                    booking.setCheckInDate(request.getCheckIn());
                    booking.setCheckOutDate(request.getCheckOut());
                    booking.setBookingStatus(initialStatus.toDbValue());
                    booking.setTotalCost(quotes.get(i).getTotal());
                    booking.setTaxAmount(quotes.get(i).getTaxAmount());
                    booking.setServiceChargeAmount(quotes.get(i).getServiceChargeAmount());
                    booking.setGuestCount(room.getGuestCount());
                    booking.setSpecialRequest(blankToNull(request.getSpecialRequest()));
                    booking.setGuestDetails(guestDetails(contact, room));
                    int bookingId = bookingDao.insert(conn, booking);
                    // booking.package_id tham chiếu retreat_package; room_booking nối booking với villa_category đã chọn.
                    roomBookingDao.insert(conn, bookingId, room.getVillaCategoryId());
                    bookingIds.add(bookingId);
                }
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
        return getConfirmations(accountId, bookingIds);
    }

    @Override
    public List<BookingConfirmationResponse> getConfirmations(int accountId, List<Integer> bookingIds)
            throws SQLException {
        // DAO áp dụng điều kiện account_id khi đọc từng ID; ID không thuộc khách không được đưa vào kết quả.
        List<BookingConfirmationResponse> result = new ArrayList<>();
        for (int id : bookingIds) {
            BookingConfirmationResponse confirmation = bookingDao.findConfirmation(accountId, id);
            if (confirmation != null) {
                applyPayments(confirmation);
                result.add(confirmation);
            }
        }
        return result;
    }

    /** Cộng các giao dịch đã hoàn tất vào DTO xác nhận để hiển thị số tiền đã trả và số dư còn lại. */
    private void applyPayments(BookingConfirmationResponse confirmation) throws SQLException {
        // Tổng chỉ gồm booking_payment Completed; Pending/Failed không làm giảm số dư được tính ở màn hình.
        BigDecimal paid = BigDecimal.ZERO;
        for (BookingPayment payment : bookingPaymentDao.findCompletedByBookingId(confirmation.getBookingId())) {
            paid = paid.add(payment.getAmount());
            confirmation.setPaymentOption(payment.getPaymentOption());
            confirmation.setPaymentMethod(payment.getPaymentMethod());
            confirmation.setPaymentReference(payment.getTransactionRef());
            confirmation.setPaidAt(payment.getPaidAt());
        }
        confirmation.setPaidAmount(paid);
    }

    /**
     * Kiểm tra sức chứa, gói được bán cho loại villa, độ dài/hiệu lực kỳ nghỉ rồi tính giá từ dữ liệu phía máy chủ.
     */
    private PriceQuote validateAndPrice(BookingRoomRequest room, LocalDate checkIn, LocalDate checkOut, int nights)
            throws SQLException {
        // Bắt đầu bằng số khách để kiểm tra được sức chứa villa_category trước khi truy cập mức giá gói.
        if (room.getGuestCount() < 1) {
            throw new BusinessException("M2-001", "Guest count must be at least 1.", 400);
        }
        VillaCategory category = villaService.getCategoryById(room.getVillaCategoryId());
        if (category == null) {
            throw new BusinessException("M2-004", "Villa category not found or no longer available.", 404);
        }
        // BR #8: số khách không vượt quá sức chứa của loại villa
        if (room.getGuestCount() > category.getMaxOccupancy()) {
            throw new BusinessException("M2-006",
                    "This villa category cannot accommodate the selected number of guests.", 409);
        }
        // Mỗi lần đặt phải gắn với một gói đang bán, kể cả gói cơ bản Bed and Breakfast.
        RetreatPackage retreatPackage = room.getPackageId() > 0
                ? packageService.getPackageById(room.getPackageId()) : null;
        if (retreatPackage == null) {
            throw new BusinessException("M2-002", "Package not found or no longer available.", 404);
        }
        PackageVillaRate villaRate = packageService.getRate(retreatPackage.getPackageId(),
                category.getVillaCategoryId());
        // Rate được tra theo đúng cặp package_id/villa_category_id; null có nghĩa không bán cặp lựa chọn này.
        BigDecimal netRate = PackageStayPolicy.netRate(retreatPackage, villaRate, category);
        if (netRate == null) {
            throw new BusinessException("M2-008", "This package is not sold in the selected villa.", 409);
        }
        // BR #8: gói lưu trú có số đêm tối thiểu, retreat có số đêm cố định
        if (!PackageStayPolicy.fitsLength(retreatPackage, nights)) {
            throw new BusinessException("M2-007", (retreatPackage.isPerStay()
                    ? "This package is sold for exactly " : "This package requires a minimum stay of ")
                    + retreatPackage.getDurationDays() + " nights.", 409);
        }
        if (!PackageStayPolicy.withinValidity(retreatPackage, checkIn, checkOut)) {
            throw new BusinessException("M2-009", "This package is not available for the selected dates.", 409);
        }
        // Không tin giá gửi từ trình duyệt; tính lại tổng tiền/thuế/phí từ dữ liệu gốc của hệ thống.
        return BookingPriceCalculator.quote(netRate, retreatPackage.isPerStay(), nights,
                villaService.getPricingPolicy());
    }

    private void validateContact(CreateBookingRequest r) {
        // Xác thực liên hệ và tên từng khách trước khi serialize vào guest_details/special_request của booking.
        if (isBlank(r.getTitle()) || isBlank(r.getFirstName()) || isBlank(r.getSurname())) {
            throw new BusinessException("M2-012", "Please enter the title, first name and surname.", 400);
        }
        if (isBlank(r.getPhoneCode()) || isBlank(r.getPhone()) || !PHONE.matcher(r.getPhone().trim()).matches()) {
            throw new BusinessException("M2-012", "Please enter a valid telephone number.", 400);
        }
        if (isBlank(r.getEmail()) || !EMAIL.matcher(r.getEmail().trim()).matches()) {
            throw new BusinessException("M2-012", "Please enter a valid e-mail address.", 400);
        }
        if (isBlank(r.getCountry())) {
            throw new BusinessException("M2-012", "Please select your country or region of residence.", 400);
        }
        for (BookingRoomRequest room : r.getRooms()) {
            if (room.getGuestNames().size() != room.getGuestCount()) {
                throw new BusinessException("M2-012", "Please enter the name of every guest.", 400);
            }
            for (String name : room.getGuestNames()) {
                if (isBlank(name)) {
                    throw new BusinessException("M2-012", "Please enter the name of every guest.", 400);
                }
            }
        }
        if (r.getSpecialRequest() != null && r.getSpecialRequest().length() > 1000) {
            throw new BusinessException("M2-012", "Special request is too long (max 1000 characters).", 400);
        }
    }

    private static String contactLine(CreateBookingRequest r) {
        return "Booker: " + r.getTitle().trim() + " " + r.getFirstName().trim() + " " + r.getSurname().trim()
                + " | " + r.getPhoneCode().trim() + " " + r.getPhone().trim()
                + " | " + r.getEmail().trim() + " | " + r.getCountry().trim();
    }

    private static String guestDetails(String contact, BookingRoomRequest room) {
        // Tạo nội dung lưu trên booking từ contact và danh sách tên; đây không phải dữ liệu residence_declaration.
        StringBuilder sb = new StringBuilder(contact);
        int n = 1;
        for (String name : room.getGuestNames()) {
            sb.append('\n').append("Guest ").append(n++).append(": ").append(name.trim());
        }
        return sb.toString();
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    private static String blankToNull(String s) {
        return isBlank(s) ? null : s.trim();
    }
}
