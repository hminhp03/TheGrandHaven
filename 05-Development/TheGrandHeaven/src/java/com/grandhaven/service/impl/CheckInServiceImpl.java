package com.grandhaven.service.impl;

import com.grandhaven.constant.ArrivalReadiness;
import com.grandhaven.constant.FrontDeskStatus;
import com.grandhaven.constant.HousekeepingStatus;
import com.grandhaven.constant.IdDocumentType;
import com.grandhaven.constant.PaymentMethod;
import com.grandhaven.constant.PaymentOption;
import com.grandhaven.constant.PaymentStatus;
import com.grandhaven.constant.PaymentType;
import com.grandhaven.constant.ResidenceType;
import com.grandhaven.dao.AccountDao;
import com.grandhaven.dao.ArrivalWaitlistDao;
import com.grandhaven.dao.BookingPaymentDao;
import com.grandhaven.dao.AuditLogDao;
import com.grandhaven.dao.BookingDao;
import com.grandhaven.dao.FolioDao;
import com.grandhaven.dao.PaymentDao;
import com.grandhaven.dao.ResidenceDeclarationDao;
import com.grandhaven.dao.RoomBookingDao;
import com.grandhaven.dao.VillaDao;
import com.grandhaven.dao.impl.AccountDaoImpl;
import com.grandhaven.dao.impl.ArrivalWaitlistDaoImpl;
import com.grandhaven.dao.impl.BookingPaymentDaoImpl;
import com.grandhaven.dao.impl.AuditLogDaoImpl;
import com.grandhaven.dao.impl.BookingDaoImpl;
import com.grandhaven.dao.impl.FolioDaoImpl;
import com.grandhaven.dao.impl.PaymentDaoImpl;
import com.grandhaven.dao.impl.ResidenceDeclarationDaoImpl;
import com.grandhaven.dao.impl.RoomBookingDaoImpl;
import com.grandhaven.dao.impl.VillaDaoImpl;
import com.grandhaven.dto.request.ArrivalFilter;
import com.grandhaven.dto.request.BookingRoomRequest;
import com.grandhaven.dto.request.CheckInRequest;
import com.grandhaven.dto.request.CreateBookingRequest;
import com.grandhaven.dto.request.DeskPaymentRequest;
import com.grandhaven.dto.request.ResidenceDeclarationRequest;
import com.grandhaven.dto.request.WalkInRequest;
import com.grandhaven.dto.response.ArrivalBoardResponse;
import com.grandhaven.dto.response.ArrivalDetailResponse;
import com.grandhaven.dto.response.ArrivalRowResponse;
import com.grandhaven.dto.response.BookingConfirmationResponse;
import com.grandhaven.dto.response.CheckInResultResponse;
import com.grandhaven.dto.response.DeclarationDto;
import com.grandhaven.dto.response.DeclarationRowResponse;
import com.grandhaven.dto.response.EligibleVillaResponse;
import com.grandhaven.dto.response.GuestSlotDto;
import com.grandhaven.dto.response.PaymentLineDto;
import com.grandhaven.exception.BusinessException;
import com.grandhaven.util.MoneyUtil;
import com.grandhaven.util.NoShowPolicy;
import com.grandhaven.model.Account;
import com.grandhaven.model.AuditLog;
import com.grandhaven.model.BookingPayment;
import com.grandhaven.model.Folio;
import com.grandhaven.model.Payment;
import com.grandhaven.model.ResidenceDeclaration;
import com.grandhaven.model.Villa;
import com.grandhaven.service.BookingService;
import com.grandhaven.service.CheckInService;
import com.grandhaven.service.VillaLifecycleService;
import com.grandhaven.util.CountryCatalog;
import com.grandhaven.util.DbContext;
import com.grandhaven.util.DeclarationRules;
import com.grandhaven.util.EncryptionUtil;
import com.grandhaven.util.IdDocumentValidator;
import com.grandhaven.util.VillaStatusPolicy;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Triển khai CheckInService (UC08).
 *
 * <p>Layer: Service
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú
 * <p>UC: UC08 (AF08-1, AF08-2, EF08-1, EF08-2, no-show)
 * <p>BR: BR-03, BR-06 (mã hoá giấy tờ), BR-07 (mở folio khi check-in), BR-11 (villa sẵn sàng), Data BR #14 (thanh toán)
 *
 * @author Phan Hải Minh
 */
public class CheckInServiceImpl implements CheckInService {

    private static final Logger LOGGER = Logger.getLogger(CheckInServiceImpl.class.getName());

    private final BookingDao bookingDao = new BookingDaoImpl();
    private final VillaLifecycleService lifecycleService = new VillaLifecycleServiceImpl();
    private final RoomBookingDao roomBookingDao = new RoomBookingDaoImpl();
    private final VillaDao villaDao = new VillaDaoImpl();
    private final ResidenceDeclarationDao declarationDao = new ResidenceDeclarationDaoImpl();
    private final AuditLogDao auditLogDao = new AuditLogDaoImpl();
    private final AccountDao accountDao = new AccountDaoImpl();
    private final BookingService bookingService = new BookingServiceImpl();
    private final ArrivalWaitlistDao waitlistDao = new ArrivalWaitlistDaoImpl();
    private final BookingPaymentDao paymentDao = new BookingPaymentDaoImpl();
    private final FolioDao folioDao = new FolioDaoImpl();
    private final PaymentDao folioPaymentDao = new PaymentDaoImpl();

    /** Giờ nhận villa tiêu chuẩn; khách đến sớm hơn mốc này được xem là đến sớm theo AF08-2. */
    private static final LocalTime STANDARD_CHECK_IN = LocalTime.of(15, 0);

    /** Lấy danh sách khách dự kiến đến trong ngày và bổ sung trạng thái thanh toán/tình trạng villa. */
    @Override
    public List<ArrivalRowResponse> getArrivals(LocalDate date) throws SQLException {
        List<ArrivalRowResponse> rows = bookingDao.findArrivals(date, BookingServiceImpl.PAYMENT_HOLD_MINUTES);
        enrich(rows);
        return rows;
    }

    /** Lấy các booking đến từ ngày trước nhưng chưa được xử lý xong để lễ tân quyết định no-show. */
    @Override
    public List<ArrivalRowResponse> getOverdueArrivals() throws SQLException {
        List<ArrivalRowResponse> rows = bookingDao.findOverdueArrivals(LocalDate.now());
        enrich(rows);
        return rows;
    }

    /** Lấy các kỳ lưu trú đang giao với khoảng ngày yêu cầu để phục vụ bảng theo dõi lễ tân. */
    @Override
    public List<ArrivalRowResponse> getStays(LocalDate from, LocalDate to) throws SQLException {
        List<ArrivalRowResponse> rows = bookingDao.findStays(from, to, BookingServiceImpl.PAYMENT_HOLD_MINUTES);
        enrich(rows);
        return rows;
    }

    /** Lấy các booking có ngày trả phòng được yêu cầu và bổ sung thông tin vận hành cho từng dòng. */
    @Override
    public List<ArrivalRowResponse> getDepartures(LocalDate date) throws SQLException {
        List<ArrivalRowResponse> rows = bookingDao.findDepartures(date);
        enrich(rows);
        return rows;
    }

    /**
     * Tạo bảng khách đến: cập nhật vòng đời villa nếu đến giờ, đếm trạng thái sẵn sàng,
     * tính số khách chờ và lọc kết quả theo từ khóa/nhóm/tình trạng.
     */
    @Override
    public ArrivalBoardResponse getArrivalBoard(LocalDate date, ArrivalFilter filter) throws SQLException {
        lifecycleService.runIfDue(); // Data BR #15: villas of today's arrivals are flagged Expected Arrival
        List<ArrivalRowResponse> all = getArrivals(date);
        ArrivalBoardResponse board = new ArrivalBoardResponse();
        board.setDate(date);
        board.setTotal(all.size());
        for (ArrivalRowResponse row : all) {
            switch (row.getReadiness()) {
                case READY -> board.setReady(board.getReady() + 1);
                case IN_REVIEW -> board.setInReview(board.getInReview() + 1);
                case DEPOSIT_DUE -> board.setDepositDue(board.getDepositDue() + 1);
                case BALANCE_DUE -> board.setBalanceDue(board.getBalanceDue() + 1);
                case VILLA_HOLD -> board.setVillaHold(board.getVillaHold() + 1);
                case CHECKED_IN -> board.setCheckedIn(board.getCheckedIn() + 1);
            }
            if (row.isWaitlisted()) {
                board.setWaitlisted(board.getWaitlisted() + 1);
            }
        }
        // Tìm cả người đi cùng đã khai báo lưu trú, không chỉ người đặt hoặc tên nhập ở bước booking.
        String text = filter == null || filter.getQuery() == null ? "" : filter.getQuery().trim();
        java.util.Set<Integer> declaredMatches = text.isEmpty() || all.isEmpty()
                ? java.util.Set.of() : declarationDao.findRoomBookingIdsByGuestName(text);
        for (ArrivalRowResponse row : all) {
            if (matches(row, filter, declaredMatches)) {
                board.getRows().add(row);
            }
        }
        return board;
    }

    /** Chuẩn hóa mã booking người dùng nhập và xác nhận mã đó thuộc danh sách booking lễ tân có thể tra cứu. */
    @Override
    public Integer findBookingId(String code) throws SQLException {
        String digits = code == null ? "" : code.replaceAll("\\D", "");
        if (digits.isEmpty() || digits.length() > 9) {
            return null;
        }
        int id = Integer.parseInt(digits);
        return bookingDao.findArrival(id) == null ? null : id;
    }

    /**
     * Dựng chi tiết một lượt khách đến, che số giấy tờ, gắn các khai báo/thanh toán,
     * danh sách villa đủ điều kiện và liệt kê các điều kiện còn chặn check-in.
     */
    @Override
    public ArrivalDetailResponse getArrivalDetail(int bookingId) throws SQLException {
        ArrivalRowResponse row = bookingDao.findArrival(bookingId);
        if (row == null) {
            throw new BusinessException("M2-010", "Booking not found.", 404);
        }
        enrich(java.util.List.of(row));
        ArrivalDetailResponse detail = new ArrivalDetailResponse();
        detail.setRow(row);

        // BR-06: số giấy tờ chỉ hiện 4 ký tự cuối
        List<ResidenceDeclaration> taken = declarationDao.findByRoomBooking(row.getRoomBookingId());
        for (ResidenceDeclaration d : taken) {
            DeclarationDto dto = new DeclarationDto();
            dto.setDeclarationId(d.getDeclarationId());
            dto.setGuestName(d.getGuestName());
            dto.setIdType(d.getIdType());
            dto.setNationality(d.getNationality());
            dto.setNationalityCode(d.getNationalityCode());
            dto.setDateOfBirth(d.getDateOfBirth());
            dto.setGender(d.getGender());
            CountryCatalog.Country issuer = CountryCatalog.find(d.getIssuingCountryCode());
            dto.setIssuingCountry(issuer == null ? null : issuer.name());
            dto.setDocumentExpiryDate(d.getDocumentExpiryDate());
            dto.setVisaStatus(d.getVisaStatus());
            dto.setVisaNumberMasked(d.getVisaNumberEncrypted() == null ? null : maskedNumber(d.getVisaNumberEncrypted()));
            dto.setVisaExpiryDate(d.getVisaExpiryDate());
            dto.setOccupation(d.getOccupation());
            dto.setWorkplace(d.getWorkplace());
            dto.setPhone(d.getPhone());
            dto.setEthnicity(d.getEthnicity());
            dto.setResidenceType(d.getResidenceType());
            dto.setHomeAddress(homeAddressOf(d));
            dto.setStayReason(d.getStayReason());
            dto.setTemporaryResidenceUntil(d.getTemporaryResidenceUntil());
            dto.setChild(d.getDateOfBirth() != null && DeclarationRules.isChild(d.getDateOfBirth(), row.getCheckIn()));
            dto.setIdNumberMasked(maskedNumber(d.getIdNumberEncrypted()));
            detail.getDeclarations().add(dto);
        }
        attachOtherStays(detail.getDeclarations(), row);
        buildGuestSlots(detail, row);
        for (BookingPayment p : paymentDao.findCompletedByBookingId(row.getBookingId())) {
            PaymentLineDto line = new PaymentLineDto();
            line.setOption(p.getPaymentOption());
            line.setMethod(p.getPaymentMethod());
            line.setAmount(p.getAmount());
            line.setReference(p.getTransactionRef());
            line.setPaidAt(p.getPaidAt());
            detail.getPayments().add(line);
        }

        boolean confirmed = "Confirmed".equals(row.getStatus());
        if (confirmed) {
            // Villa vật lý chưa được gán lúc đặt; lễ tân chọn một villa còn trống và đủ sạch tại bước check-in.
            detail.setVillaChoices(villaDao.findCategoryVillas(row.getVillaCategoryId()));
            for (EligibleVillaResponse choice : detail.getVillaChoices()) {
                if (choice.isEligible()) {
                    detail.getEligibleVillas().add(choice);
                }
            }
        }

        List<String> blockers = detail.getBlockers();
        if ("Pending".equals(row.getStatus()) || (confirmed && !row.isDepositReceived())) {
            // EF08-2: chưa nhận đủ tiền cọc thì không được thực hiện check-in.
            blockers.add("Deposit payment pending: " + money(depositOf(row)) + " must be received.");
        } else if (!confirmed) {
            blockers.add("Booking is " + row.getStatus() + ".");
        }
        if (confirmed) {
            if (!row.getCheckIn().equals(LocalDate.now())) {
                blockers.add("Check-in date is " + row.getCheckIn() + ", not today.");
            }
            int missing = row.getGuestCount() - detail.getDeclarations().size();
            if (missing > 0) {
                blockers.add(missing + " guest(s) still need a residence declaration.");
            } else if (lacksAdult(taken, row.getCheckIn())) {
                blockers.add("A guest under " + DeclarationRules.ADULT_FROM_AGE
                        + " needs an adult guest in the same villa.");
            }
            if (row.isDepositReceived() && row.getBalanceDue().signum() > 0) {
                blockers.add("Balance of " + money(row.getBalanceDue()) + " is to be collected at check-in.");
            }
            if (detail.getEligibleVillas().isEmpty()) {
                blockers.add("No clean, vacant " + row.getCategoryName()
                        + " is ready to be assigned. Clean one first.");
            }
        }
        return detail;
    }

    /**
     * Kiểm tra dữ liệu khai báo của từng khách, mã hóa số giấy tờ trước khi lưu,
     * giới hạn số khai báo theo số khách và ghi audit cùng giao dịch dữ liệu.
     */
    @Override
    public void addDeclaration(int actorAccountId, ResidenceDeclarationRequest request) throws SQLException {
        ArrivalRowResponse row = requireConfirmed(request.getBookingId());
        requireArrivalDay(row);
        String name = request.getGuestName() == null ? "" : request.getGuestName().trim();
        if (name.isEmpty() || name.length() > 150) {
            throw new BusinessException("M2-001", "Guest name must be 1-150 characters.", 400);
        }
        // Chuẩn hóa chuỗi trước khi áp dụng các quy tắc kiểm tra dữ liệu khai báo.
        request.setIdNumber(request.getIdNumber() == null ? "" : request.getIdNumber().trim().toUpperCase());
        normaliseDeclaration(request);
        DeclarationRules.validate(request, row.getCheckIn(), row.getCheckOut());
        CountryCatalog.Country nationality = CountryCatalog.find(request.getNationalityCode());
        boolean vietnamese = CountryCatalog.isVietnam(nationality.code());
        IdDocumentType type = request.getIdType();
        String number = request.getIdNumber();

        String encrypted;
        String fingerprint;
        try {
            // Mã hóa số giấy tờ và tạo fingerprint để so trùng mà không lưu số gốc dạng rõ.
            encrypted = EncryptionUtil.encrypt(number);
            fingerprint = EncryptionUtil.fingerprint(number);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "UC08: could not protect ID document", e); // never log the number
            throw new BusinessException("M2-020", "Could not store the document securely.", 500);
        }

        try (Connection conn = DbContext.getConnection()) {
            conn.setAutoCommit(false);
            try {
                backfillFingerprints(conn);
                // ADR-M2-007: tối đa guest_count tờ khai
                if (declarationDao.countByRoomBooking(conn, row.getRoomBookingId()) >= row.getGuestCount()) {
                    throw new BusinessException("M2-018",
                            "All " + row.getGuestCount() + " guests are already declared.", 409);
                }
                // Một giấy tờ không thể khai cho hai người trong cùng villa. Người đặt vẫn có thể được khai báo
                // tại nhiều villa; trường hợp đó chỉ được hiển thị cảnh báo để lễ tân đối chiếu.
                if (declarationDao.existsInRoomBooking(conn, row.getRoomBookingId(), fingerprint)) {
                    throw new BusinessException("M2-017",
                            "This ID document is already declared for another guest of this villa.", 409);
                }
                ResidenceDeclaration d = new ResidenceDeclaration();
                d.setRoomBookingId(row.getRoomBookingId());
                d.setGuestName(name);
                d.setIdType(type.toDbValue());
                d.setIdNumberEncrypted(encrypted);
                d.setIdNumberHash(fingerprint);
                d.setNationality(nationality.name());
                d.setNationalityCode(nationality.code());
                d.setDateOfBirth(request.getDateOfBirth());
                d.setGender(request.getGender().toDbValue());
                d.setIssuingCountryCode(request.getIssuingCountryCode().trim().toUpperCase());
                // Giấy khai sinh không có ngày hết hạn nên lưu giá trị null cho trường này.
                d.setDocumentExpiryDate(type == IdDocumentType.BIRTH_CERTIFICATE ? null : request.getDocumentExpiryDate());
                if (vietnamese) {
                    // Khách Việt Nam cần thêm địa chỉ thường trú và lý do lưu trú theo biểu mẫu khai báo trong nước.
                    d.setOccupation(request.getOccupation());
                    d.setWorkplace(request.getWorkplace());
                    d.setPhone(request.getPhone());
                    d.setEthnicity(request.getEthnicity());
                    d.setResidenceType(request.getResidenceType().toDbValue());
                    d.setAddressCountryCode(request.getAddressCountryCode());
                    d.setAddressProvince(request.getAddressProvince());
                    d.setAddressWard(request.getAddressWard());
                    d.setAddressDetail(request.getAddressDetail());
                    d.setStayReason(request.getStayReason());
                } else {
                    // Khách nước ngoài khai thêm thời hạn tạm trú theo biểu mẫu NA17.
                    d.setTemporaryResidenceUntil(request.getTemporaryResidenceUntil());
                }
                try {
                    declarationDao.insert(conn, d);
                } catch (SQLException e) {
                    if (e.getErrorCode() == 2601 || e.getErrorCode() == 2627) {
                        // Nếu hai quầy cùng lưu một giấy tờ, ràng buộc duy nhất của DB chỉ cho phép một giao dịch thành công.
                        throw new BusinessException("M2-017",
                                "This ID document is already declared for another guest of this villa.", 409);
                    }
                    throw e;
                }
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
        audit(actorAccountId, "CREATE", "residence_declaration#room_booking:" + row.getRoomBookingId(),
                "Declaration added for booking " + row.getBookingCode()); // không log số giấy tờ
    }

    @Override
    public String revealDeclarationNumber(int actorAccountId, int bookingId, int declarationId) throws SQLException {
        ArrivalRowResponse row = bookingDao.findArrival(bookingId);
        if (row == null) {
            throw new BusinessException("M2-010", "Booking not found.", 404);
        }
        String plain;
        try (Connection conn = DbContext.getConnection()) {
            conn.setAutoCommit(false);
            try {
                DeclarationRowResponse declaration = declarationDao.findRowById(conn, declarationId);
                // Chỉ tiết lộ giấy tờ gắn với booking đang mở, tránh truy xuất dữ liệu cá nhân chéo booking.
                if (declaration == null || declaration.getRoomBookingId() != row.getRoomBookingId()) {
                    throw new BusinessException("M2-010", "Declaration not found.", 404);
                }
                try {
                    plain = EncryptionUtil.decrypt(declaration.getIdNumberEncrypted());
                } catch (Exception e) {
                    LOGGER.log(Level.WARNING, "UC08: a declaration could not be decrypted"); // no number, no key
                    throw new BusinessException("M2-020", "The document number cannot be read.", 500);
                }
                if (plain == null || plain.isBlank()) {
                    throw new BusinessException("M2-020", "The document number cannot be read.", 500);
                }
                // Ghi audit trong cùng transaction trước khi trả số giấy tờ đã giải mã cho controller.
                auditIn(conn, actorAccountId, "residence_declaration#" + declarationId,
                        "Full document number shown for booking " + row.getBookingCode());
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
        return plain;
    }

    @Override
    public List<DeclarationRowResponse> findPriorDeclarations(int actorAccountId, int bookingId, String idType,
                                                              String idNumber) throws SQLException {
        ArrivalRowResponse row = bookingDao.findArrival(bookingId);
        if (row == null) {
            throw new BusinessException("M2-010", "Booking not found.", 404);
        }
        if ("Confirmed".equals(row.getStatus())) {
            requireArrivalDay(row); // the lookup is part of taking a declaration at the desk
        }
        String number = idNumber == null ? "" : idNumber.replaceAll("\\s+", "").toUpperCase(Locale.ROOT);
        if (number.isEmpty() || number.length() > 20) {
            throw new BusinessException("M2-001", "Enter the ID document number to look up.", 400);
        }
        String type = null;
        if (idType != null && !idType.isBlank()) {
            try {
                type = IdDocumentType.fromDbValue(idType.trim()).toDbValue();
            } catch (IllegalArgumentException e) {
                throw new BusinessException("M2-001", "Please choose the ID document type.", 400);
            }
        }
        String fingerprint;
        try {
            fingerprint = EncryptionUtil.fingerprint(number);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "UC08: could not fingerprint ID document", e); // never log the number
            throw new BusinessException("M2-020", "The document lookup is unavailable.", 500);
        }
        try (Connection conn = DbContext.getConnection()) {
            conn.setAutoCommit(false);
            try {
                List<DeclarationRowResponse> rows = declarationDao.findRowsByHash(conn, fingerprint, type, 10);
                rows.removeIf(r -> r.getRoomBookingId() == row.getRoomBookingId()); // this stay is shown in the panel
                rows.forEach(CheckInServiceImpl::maskRow);
                // Tra cứu bằng giấy tờ là truy cập dữ liệu cá nhân; cần audit nhưng không ghi số giấy tờ vào chi tiết.
                auditIn(conn, actorAccountId, "residence_declaration#lookup",
                        "Document lookup from booking " + row.getBookingCode() + ", " + rows.size() + " match(es)");
                conn.commit();
                return rows;
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    @Override
    public void removeDeclaration(int actorAccountId, int bookingId, int declarationId) throws SQLException {
        ArrivalRowResponse row = requireConfirmed(bookingId);
        requireArrivalDay(row);
        int removed;
        try (Connection conn = DbContext.getConnection()) {
            removed = declarationDao.deleteBeforeCheckIn(conn, declarationId, row.getRoomBookingId());
        }
        if (removed == 0) {
            throw new BusinessException("M2-017", "Declaration cannot be removed.", 409);
        }
        audit(actorAccountId, "DELETE", "residence_declaration#" + declarationId,
                "Declaration removed for booking " + row.getBookingCode());
    }

    @Override
    public CheckInResultResponse checkIn(int actorAccountId, CheckInRequest request) throws SQLException {
        ArrivalRowResponse row = bookingDao.findArrival(request.getBookingId());
        if (row == null) {
            throw new BusinessException("M2-010", "Booking not found.", 404);
        }
        // EF08-2: booking Pending hoặc chưa thanh toán đủ tiền cọc thì không được check-in.
        if ("Pending".equals(row.getStatus()) || ("Confirmed".equals(row.getStatus()) && !row.isDepositReceived())) {
            throw new BusinessException("M2-013", "Deposit payment pending.", 409);
        }
        if (!"Confirmed".equals(row.getStatus())) {
            throw new BusinessException("M2-017", "Booking is " + row.getStatus() + ".", 409);
        }
        // M2-016: chỉ check-in đúng ngày đến
        if (!row.getCheckIn().equals(LocalDate.now())) {
            throw new BusinessException("M2-016",
                    "This booking arrives on " + row.getCheckIn() + ", not today.", 409);
        }
        // M2-015: đủ tờ khai cho mọi khách (BR-06)
        if (row.getDeclaredCount() < row.getGuestCount()) {
            throw new BusinessException("M2-015", (row.getGuestCount() - row.getDeclaredCount())
                    + " guest(s) still need a residence declaration.", 409);
        }
        // Không cho phép toàn bộ người lưu trú đều chưa đủ tuổi trưởng thành.
        if (lacksAdult(declarationDao.findByRoomBooking(row.getRoomBookingId()), row.getCheckIn())) {
            throw new BusinessException("M2-015", "A guest under " + DeclarationRules.ADULT_FROM_AGE
                    + " needs an adult guest in the same villa.", 409);
        }
        // Số dư còn lại phải được thu tại quầy trước khi bắt đầu lưu trú.
        if (row.getBalanceDue().signum() > 0) {
            throw new BusinessException("M2-013", "Balance payment pending: " + money(row.getBalanceDue())
                    + " is to be collected at check-in.", 409);
        }
        // Không tự phân villa: lễ tân phải chọn villa vật lý cho booking tại thời điểm check-in.
        int villaId = request.getVillaId();
        if (villaId <= 0) {
            throw new BusinessException("M2-014", "Please choose the villa to assign to this guest.", 400);
        }
        Villa villa = villaDao.findById(villaId);
        if (villa == null || !villa.isActive() || villa.getVillaCategoryId() != row.getVillaCategoryId()) {
            throw new BusinessException("M2-014", "Villa is not valid for this booking.", 409);
        }
        // BR-11: chỉ villa Vacant và Clean, không bị bảo trì/chặn, mới được giao cho khách.
        if (!VillaStatusPolicy.canCheckIn(FrontDeskStatus.fromDbValue(villa.getFrontDeskStatus()),
                HousekeepingStatus.fromDbValue(villa.getHousekeepingStatus()))) {
            throw new BusinessException("M2-014", "Villa " + villa.getVillaNumber()
                    + " is not ready (" + villa.getFrontDeskStatus() + ", " + villa.getHousekeepingStatus()
                    + "). Please assign another villa.", 409);
        }

        LocalDateTime now = LocalDateTime.now();
        // Một transaction cập nhật booking, villa, room_booking và folio để trạng thái lưu trú/thu chi không lệch nhau.
        try (Connection conn = DbContext.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // Kiểm tra lại giao nhau ngày lưu trú vì villa có thể đã được gán cho booking khác.
                if (villaDao.hasOverlap(conn, villaId, now, row.getCheckIn(), row.getCheckOut(),
                        row.getRoomBookingId())) {
                    throw new BusinessException("M2-014", "That villa was just taken.", 409);
                }
                // So sánh-cập nhật trạng thái để hai lễ tân thao tác đồng thời không thể check-in trùng booking.
                if (bookingDao.compareAndSetStatus(conn, row.getBookingId(), "Confirmed", "Checked-In") == 0) {
                    throw new BusinessException("M2-017", "Booking was already checked in.", 409);
                }
                if (villaDao.occupy(conn, villaId) == 0) {
                    throw new BusinessException("M2-014", "Villa is no longer available.", 409);
                }
                // Lưu FK villa_id vào room_booking; villa_id của suất ở chỉ có sau khi lễ tân chốt phòng thực tế.
                if (roomBookingDao.markCheckedIn(conn, row.getRoomBookingId(), villaId,
                        villa.getVillaNumber(), now) == 0) {
                    throw new BusinessException("M2-017", "Booking was already checked in.", 409);
                }
                waitlistDao.resolve(conn, row.getRoomBookingId(), "Assigned");
                // BR-07: mở folio khi bắt đầu lưu trú; các module dịch vụ ghi chi phí phát sinh vào folio này.
                BigDecimal packageBalance = row.getTotalCost().subtract(row.getPaidAmount()).max(BigDecimal.ZERO);
                int folioCreated = folioDao.openIfAbsent(conn, row.getRoomBookingId(), row.getTotalCost(),
                        row.getPaidAmount(), packageBalance);
                if (folioCreated == 1) {
                    Folio folio = folioDao.findByRoomBookingId(conn, row.getRoomBookingId());
                    if (folio == null) {
                        throw new SQLException("The folio was opened but could not be loaded.");
                    }
                    for (BookingPayment bookingPayment
                            : paymentDao.findCompletedByBookingId(conn, row.getBookingId())) {
                        Payment payment = new Payment();
                        payment.setFolioId(folio.getFolioId());
                        payment.setPaymentType(PaymentType.DEPOSIT);
                        payment.setAmount(bookingPayment.getAmount());
                        payment.setPaymentMethod(PaymentMethod.fromDbValue(bookingPayment.getPaymentMethod()));
                        payment.setGatewayRef(bookingPayment.getTransactionRef());
                        payment.setPaymentStatus(PaymentStatus.fromDbValue(bookingPayment.getPaymentStatus()));
                        payment.setPaidAt(bookingPayment.getPaidAt());
                        folioPaymentDao.insert(conn, payment);
                    }
                    AuditLog folioAudit = new AuditLog();
                    folioAudit.setAccountId(actorAccountId);
                    folioAudit.setAction("UPDATE");
                    folioAudit.setEntityAffected("folio#" + folio.getFolioId());
                    folioAudit.setTimestamp(LocalDateTime.now());
                    folioAudit.setDetails("Opened folio and copied completed booking payments to its ledger.");
                    auditLogDao.insert(conn, folioAudit);
                }
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
        audit(actorAccountId, "UPDATE", "booking#" + row.getBookingId(),
                "Checked in to villa " + villa.getVillaNumber());
        CheckInResultResponse result = new CheckInResultResponse();
        result.setBookingId(row.getBookingId());
        result.setVillaNumber(villa.getVillaNumber());
        result.setCheckedInAt(now);
        return result;
    }

    @Override
    public List<BookingConfirmationResponse> createWalkIn(int actorAccountId, WalkInRequest request)
            throws SQLException {
        // AF08-1: chỉ tạo walk-in sau khi chọn thanh toán đủ tiền tại quầy.
        PaymentOption option = request.getPaymentOption();
        if (option != PaymentOption.FULL) {
            throw new BusinessException("M2-020", "Walk-in bookings require full payment.", 400);
        }
        requireWalkInPaymentMethod(request.getPaymentMethod());
        String email = request.getGuestEmail() == null ? "" : request.getGuestEmail().trim();
        Account account = email.isEmpty() ? null : accountDao.findByEmail(email);
        if (account == null || !"Guest".equalsIgnoreCase(accountDao.getRoleName(account.getAccountId()))) {
            throw new BusinessException("M2-021",
                    "No guest account was found for that e-mail address.", 404);
        }
        LocalDate today = LocalDate.now();
        BookingRoomRequest room = new BookingRoomRequest();
        room.setVillaCategoryId(request.getVillaCategoryId());
        room.setPackageId(request.getPackageId());
        room.setGuestCount(request.getGuestNames().size());
        for (String name : request.getGuestNames()) {
            room.getGuestNames().add(name == null ? "" : name.trim());
        }

        String fullName = account.getFullName() == null ? "Guest" : account.getFullName().trim();
        int cut = fullName.lastIndexOf(' ');
        CreateBookingRequest booking = new CreateBookingRequest();
        booking.setCheckIn(today);
        booking.setCheckOut(today.plusDays(Math.max(request.getNights(), 1)));
        booking.setTitle("-");
        booking.setFirstName(cut < 0 ? fullName : fullName.substring(0, cut));
        booking.setSurname(cut < 0 ? "-" : fullName.substring(cut + 1));
        booking.setPhoneCode("+84");
        booking.setPhone(account.getPhone() != null && !account.getPhone().isBlank()
                ? account.getPhone() : "000000");
        booking.setEmail(account.getEmail());
        booking.setCountry("Walk-in");
        String specialRequest = request.getSpecialRequest() == null ? "" : request.getSpecialRequest().trim();
        if (specialRequest.length() > 1000) {
            throw new BusinessException("M2-012", "Special request is too long (max 1000 characters).", 400);
        }
        booking.setSpecialRequest(specialRequest.isEmpty()
                ? "Walk-in booking created at the front desk." : specialRequest);
        booking.getRooms().add(room);

        List<BookingConfirmationResponse> created =
                bookingService.createConfirmedBookings(account.getAccountId(), booking);
        for (BookingConfirmationResponse c : created) {
            try (Connection conn = DbContext.getConnection()) {
                collect(conn, c.getBookingId(), option, request.getPaymentMethod(), option.amountOf(c.getTotal()));
            }
            audit(actorAccountId, "CREATE", "booking#" + c.getBookingId(), "Walk-in booking, "
                    + option.toDbValue() + " taken at the desk");
        }
        return created;
    }

    @Override
    public void recordDeskPayment(int actorAccountId, DeskPaymentRequest request) throws SQLException {
        // Xác định số tiền cần thu theo lựa chọn cọc/toàn bộ/số dư và chỉ xác nhận booking sau khi ghi nhận hợp lệ.
        PaymentOption option = request.getOption();
        requireDeskMethod(request.getMethod());
        ArrivalRowResponse row = bookingDao.findArrival(request.getBookingId());
        if (row == null) {
            throw new BusinessException("M2-010", "Booking not found.", 404);
        }
        BigDecimal amount;
        if (option == PaymentOption.BALANCE) {
            if (!"Confirmed".equals(row.getStatus()) && !"Checked-In".equals(row.getStatus())) {
                throw new BusinessException("M2-017", "Booking is " + row.getStatus() + ".", 409);
            }
            if (!row.isDepositReceived()) {
                throw new BusinessException("M2-013", "Deposit payment pending.", 409);
            }
            amount = row.getBalanceDue();
            if (amount.signum() <= 0) {
                throw new BusinessException("M2-017", "Nothing is left to pay for this booking.", 409);
            }
        } else if (option == PaymentOption.DEPOSIT || option == PaymentOption.FULL) {
            if (!"Pending".equals(row.getStatus())) {
                throw new BusinessException("M2-017", "The deposit of this booking has already been received.", 409);
            }
            amount = option.amountOf(row.getTotalCost());
        } else {
            throw new BusinessException("M2-020", "Choose what the guest pays.", 400);
        }
        try (Connection conn = DbContext.getConnection()) {
            conn.setAutoCommit(false);
            try {
                if (option != PaymentOption.BALANCE
                        && bookingDao.compareAndSetStatus(conn, row.getBookingId(), "Pending", "Confirmed") == 0) {
                    throw new BusinessException("M2-022", "This booking can no longer be paid.", 409);
                }
                collect(conn, row.getBookingId(), option, request.getMethod(), amount);
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
        audit(actorAccountId, "CREATE", "booking_payment#booking:" + row.getBookingId(),
                option.toDbValue() + " of " + money(amount) + " taken at the desk by "
                        + request.getMethod().toDbValue()); // no card data is ever handled
    }

    @Override
    public void addToWaitlist(int actorAccountId, int bookingId) throws SQLException {
        ArrivalRowResponse row = requireConfirmed(bookingId);
        if (!row.getCheckIn().equals(LocalDate.now())) {
            throw new BusinessException("M2-016", "This booking arrives on " + row.getCheckIn() + ", not today.", 409);
        }
        // AF08-2: chỉ thêm danh sách chờ khi hiện không có villa sạch, trống để giao cho khách.
        if (!villaDao.findEligibleForCheckIn(row.getVillaCategoryId()).isEmpty()) {
            throw new BusinessException("M2-017",
                    "A clean villa is available now: assign it to the guest instead of waiting.", 409);
        }
        boolean queued;
        try (Connection conn = DbContext.getConnection()) {
            queued = waitlistDao.enqueue(conn, row.getRoomBookingId(), actorAccountId);
        }
        if (!queued) {
            throw new BusinessException("M2-017", "The guest is already on the waiting list.", 409);
        }
        audit(actorAccountId, "CREATE", "arrival_waitlist#booking:" + bookingId, "Guest put on the villa waiting list");
    }

    @Override
    public void removeFromWaitlist(int actorAccountId, int bookingId) throws SQLException {
        ArrivalRowResponse row = bookingDao.findArrival(bookingId);
        if (row == null) {
            throw new BusinessException("M2-010", "Booking not found.", 404);
        }
        int removed;
        try (Connection conn = DbContext.getConnection()) {
            removed = waitlistDao.resolve(conn, row.getRoomBookingId(), "Removed");
        }
        if (removed == 0) {
            throw new BusinessException("M2-017", "The guest is not on the waiting list.", 409);
        }
        audit(actorAccountId, "DELETE", "arrival_waitlist#booking:" + bookingId, "Guest taken off the waiting list");
    }

    @Override
    public void markNoShow(int actorAccountId, int bookingId) throws SQLException {
        ArrivalRowResponse row = requireConfirmed(bookingId);
        // No-show do lễ tân xác nhận, chỉ trong khung giờ hợp lệ khi khách đã hết khả năng đến nhận phòng.
        if (!NoShowPolicy.canConfirm(row.getCheckIn(), LocalDateTime.now())) {
            throw new BusinessException("M2-026", "A no-show can be confirmed on the arrival day only from "
                    + NoShowPolicy.CONFIRMABLE_FROM + ", before the shift is closed.", 409);
        }
        try (Connection conn = DbContext.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // Cập nhật có điều kiện để không ghi đè booking đã check-in/hủy bởi thao tác đồng thời.
                if (bookingDao.compareAndSetStatus(conn, bookingId, "Confirmed", "No-Show") == 0) {
                    throw new BusinessException("M2-017", "Booking is no longer confirmed.", 409);
                }
                // Khi chuyển sang No-Show thì giải phóng suất villa và đồng thời đóng trạng thái chờ (nếu có).
                waitlistDao.resolve(conn, row.getRoomBookingId(), "Removed");
                AuditLog log = new AuditLog();
                log.setAccountId(actorAccountId);
                log.setAction("UPDATE");
                log.setEntityAffected("booking#" + bookingId);
                log.setTimestamp(LocalDateTime.now());
                log.setDetails("No-show confirmed by the receptionist (arrival " + row.getCheckIn()
                        + "); deposit " + MoneyUtil.format(row.getPaidAmount()) + " kept, not refundable");
                auditLogDao.insert(conn, log);
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // ===== helpers =====

    /**
     * Các khai báo cũ chưa có fingerprint được giải mã một lần rồi tạo fingerprint để hỗ trợ so trùng.
     * Dữ liệu seed không giải mã được thì giữ nguyên trạng thái chưa có fingerprint.
     */
    private void backfillFingerprints(Connection conn) throws SQLException {
        for (ResidenceDeclaration legacy : declarationDao.findWithoutFingerprint(conn)) {
            try {
                String plain = EncryptionUtil.decrypt(legacy.getIdNumberEncrypted());
                if (plain != null && !plain.isBlank()) {
                    declarationDao.setFingerprint(conn, legacy.getDeclarationId(),
                            EncryptionUtil.fingerprint(plain.trim().toUpperCase()));
                }
            } catch (SQLException e) {
                throw e;
            } catch (Exception e) {
                LOGGER.log(Level.FINE, "UC08: declaration " + legacy.getDeclarationId() + " cannot be fingerprinted");
            }
        }
    }

    /**
     * Ghép danh sách người lưu trú từ booking với tờ khai đã nhận, giúp lễ tân kiểm tra lần lượt từng khách.
     */
    private static void buildGuestSlots(ArrivalDetailResponse detail, ArrivalRowResponse row) {
        List<String> names = new java.util.ArrayList<>();
        List<Boolean> children = new java.util.ArrayList<>();
        String text = row.getGuestDetails() == null ? "" : row.getGuestDetails();
        for (String line : text.split("\\R")) {
            String trimmed = line.trim();
            if (trimmed.startsWith("Booker:")) {
                String[] parts = trimmed.substring(7).split("\\|");
                if (parts.length >= 2) {
                    detail.setBookerPhone(parts[1].trim());
                }
                if (parts.length >= 4) {
                    detail.setBookerCountry(parts[3].trim());
                }
            } else if (trimmed.matches("(?i)Guest \\d+:.*")) {
                String value = trimmed.substring(trimmed.indexOf(':') + 1).trim();
                boolean child = value.toLowerCase(Locale.ROOT).endsWith("(child)");
                value = value.replaceAll("(?i)\\s*\\((adult|child)\\)\\s*$", "")
                        .replaceFirst("^(?i)(Mr|Ms|Mrs|Miss|Mx|Dr|Prof)\\.?\\s+", "").trim();
                names.add(value.isEmpty() || "-".equals(value) ? null : value);
                children.add(child);
            }
        }
        for (int i = 0; i < row.getGuestCount(); i++) {
            GuestSlotDto slot = new GuestSlotDto();
            slot.setNumber(i + 1);
            slot.setExpectedName(i < names.size() ? names.get(i) : null);
            slot.setChild(i < children.size() && children.get(i));
            slot.setDeclaration(i < detail.getDeclarations().size() ? detail.getDeclarations().get(i) : null);
            detail.getGuestSlots().add(slot);
        }
    }

    /** Bổ sung trạng thái sẵn sàng dựa trên thanh toán, tình trạng villa và danh sách chờ cho từng dòng. */
    private void enrich(List<ArrivalRowResponse> rows) throws SQLException {
        if (rows.isEmpty()) {
            return;
        }
        Map<Integer, Integer> eligible = villaDao.countEligibleByCategory();
        Map<Integer, Integer> waiting = waitlistDao.findWaitingPositions();
        LocalDate today = LocalDate.now();
        boolean beforeStandardTime = LocalTime.now().isBefore(STANDARD_CHECK_IN);
        for (ArrivalRowResponse row : rows) {
            row.setVillaAvailable(eligible.getOrDefault(row.getVillaCategoryId(), 0) > 0);
            row.setWaitlistPosition(waiting.getOrDefault(row.getRoomBookingId(), 0));
            row.setEarlyArrival("Confirmed".equals(row.getStatus()) && row.getCheckIn().equals(today)
                    && beforeStandardTime);
            row.setReadiness(readinessOf(row));
        }
    }

    private static ArrivalReadiness readinessOf(ArrivalRowResponse row) {
        if ("No-Show".equals(row.getStatus())) {
            return ArrivalReadiness.NO_SHOW;
        }
        if ("Checked-In".equals(row.getStatus())) {
            return ArrivalReadiness.CHECKED_IN;
        }
        if (!"Confirmed".equals(row.getStatus()) || !row.isDepositReceived()) {
            return ArrivalReadiness.DEPOSIT_DUE; // EF08-2
        }
        if (row.getDeclaredCount() < row.getGuestCount()) {
            return ArrivalReadiness.IN_REVIEW;
        }
        if (!row.isVillaAvailable()) {
            return ArrivalReadiness.VILLA_HOLD; // EF08-1
        }
        return row.getBalanceDue().signum() > 0 ? ArrivalReadiness.BALANCE_DUE : ArrivalReadiness.READY;
    }

    private static boolean matches(ArrivalRowResponse row, ArrivalFilter filter, java.util.Set<Integer> declaredMatches) {
        if (filter == null) {
            return true;
        }
        if (filter.getReadiness() != null && row.getReadiness() != filter.getReadiness()) {
            return false;
        }
        if (filter.getCategoryId() != null && row.getVillaCategoryId() != filter.getCategoryId()) {
            return false;
        }
        String group = filter.getGroup();
        if ("waiting".equals(group) && (row.getReadiness() == ArrivalReadiness.CHECKED_IN
                || row.getReadiness() == ArrivalReadiness.DEPOSIT_DUE)) {
            return false;
        }
        if ("checked".equals(group) && row.getReadiness() != ArrivalReadiness.CHECKED_IN) {
            return false;
        }
        if ("payment".equals(group) && row.getReadiness() != ArrivalReadiness.DEPOSIT_DUE) {
            return false;
        }
        String q = filter.getQuery() == null ? "" : filter.getQuery().trim().toLowerCase(Locale.ROOT);
        if (q.isEmpty()) {
            return true;
        }
        return contains(row.getBookerName(), q) || contains(row.getBookerEmail(), q)
                || contains(row.getBookingCode(), q) || contains(row.getVillaNumber(), q)
                || contains(row.getCategoryName(), q) || contains(row.getGuestDetails(), q)
                || declaredMatches.contains(row.getRoomBookingId());
    }

    private static boolean contains(String value, String lowerQuery) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(lowerQuery);
    }

    private static BigDecimal depositOf(ArrivalRowResponse row) {
        return PaymentOption.DEPOSIT.amountOf(row.getTotalCost());
    }

    private static String money(BigDecimal amount) {
        return MoneyUtil.format(amount);
    }

    private static void requireDeskMethod(PaymentMethod method) {
        if (method != PaymentMethod.CASH && method != PaymentMethod.CREDIT_CARD) {
            throw new BusinessException("M2-020", "Choose cash or card for the payment at the desk.", 400);
        }
    }

    private static void requireWalkInPaymentMethod(PaymentMethod method) {
        if (method != PaymentMethod.CASH && method != PaymentMethod.CREDIT_CARD
                && method != PaymentMethod.BANK_TRANSFER) {
            throw new BusinessException("M2-020", "Choose cash, card, or bank transfer for the walk-in payment.", 400);
        }
    }

    /** Ghi nhận khoản thu tại quầy ở trạng thái hoàn tất; thông tin thẻ do thiết bị POS xử lý, không đi qua hệ thống. */
    private void collect(Connection conn, int bookingId, PaymentOption option, PaymentMethod method,
                         BigDecimal amount) throws SQLException {
        LocalDateTime now = LocalDateTime.now();
        BookingPayment payment = new BookingPayment();
        payment.setBookingId(bookingId);
        payment.setPaymentOption(option.toDbValue());
        payment.setPaymentMethod(method.toDbValue());
        payment.setAmount(amount);
        payment.setPaymentStatus(PaymentStatus.COMPLETED.toDbValue());
        String referenceType = switch (method) {
            case CASH -> "CASH-";
            case CREDIT_CARD -> "POS-";
            case BANK_TRANSFER -> "BANK-";
            case VNPAY -> "VNPAY-";
        };
        payment.setTransactionRef("DESK-" + referenceType
                + java.time.format.DateTimeFormatter.ofPattern("yyMMddHHmmss").format(now) + "-" + bookingId);
        payment.setPaidAt(now);
        paymentDao.insert(conn, payment);
    }

    /** Chuẩn hóa các trường tự do, đổi chuỗi trắng thành null và đặt giá trị mặc định cho trường form bỏ trống. */
    private static void normaliseDeclaration(ResidenceDeclarationRequest r) {
        r.setVisaNumber(null); // the visa is not asked any more (form NA17 needs only the end of the stay permit)
        r.setOccupation(blankToNull(r.getOccupation()));
        r.setWorkplace(blankToNull(r.getWorkplace()));
        r.setPhone(blankToNull(r.getPhone()));
        r.setEthnicity(blankToNull(r.getEthnicity()));
        r.setAddressProvince(blankToNull(r.getAddressProvince()));
        r.setAddressWard(blankToNull(r.getAddressWard()));
        r.setAddressDetail(blankToNull(r.getAddressDetail()));
        r.setStayReason(blankToNull(r.getStayReason()));
        String home = blankToNull(r.getAddressCountryCode());
        r.setAddressCountryCode(home == null ? CountryCatalog.VIETNAM : home.toUpperCase(Locale.ROOT));
        if (r.getResidenceType() == null) {
            r.setResidenceType(ResidenceType.PERMANENT);
        }
        // Nếu khách không khai quốc gia cấp giấy tờ, suy ra theo loại giấy tờ và quốc tịch.
        if (blankToNull(r.getIssuingCountryCode()) == null && r.getIdType() != null) {
            r.setIssuingCountryCode(r.getIdType() == IdDocumentType.PASSPORT
                    ? r.getNationalityCode() : CountryCatalog.VIETNAM);
        }
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    /** Ghép địa chỉ nhà theo thứ tự chi tiết/phường/tỉnh/quốc gia; trả null khi không có dữ liệu địa chỉ. */
    private static String homeAddressOf(ResidenceDeclaration d) {
        if (d.getAddressProvince() == null && d.getAddressWard() == null) {
            return null;
        }
        List<String> parts = new ArrayList<>();
        for (String part : new String[] {d.getAddressDetail(), d.getAddressWard(), d.getAddressProvince()}) {
            if (part != null && !part.isBlank()) {
                parts.add(part);
            }
        }
        CountryCatalog.Country country = CountryCatalog.find(d.getAddressCountryCode());
        if (country != null && !CountryCatalog.isVietnam(country.code())) {
            parts.add(country.name());
        }
        return String.join(", ", parts);
    }

    /**
     * Khai báo được đối chiếu tại quầy với giấy tờ gốc của từng khách theo UC08 bước 4,
     * vì vậy chỉ được tạo/sửa trong ngày đến, cùng ngày được phép check-in (M2-016).
     */
    private static void requireArrivalDay(ArrivalRowResponse row) {
        if (!row.getCheckIn().equals(LocalDate.now())) {
            throw new BusinessException("M2-016", "Residence declarations are taken on the arrival day, with the guest's "
                    + "original ID at the desk. This booking arrives on " + row.getCheckIn() + ".", 409);
        }
    }

    private ArrivalRowResponse requireConfirmed(int bookingId) throws SQLException {
        ArrivalRowResponse row = bookingDao.findArrival(bookingId);
        if (row == null) {
            throw new BusinessException("M2-010", "Booking not found.", 404);
        }
        if (!"Confirmed".equals(row.getStatus())) {
            throw new BusinessException("M2-017", "Booking is " + row.getStatus() + ".", 409);
        }
        return row;
    }

    /** Tìm các kỳ lưu trú khác dùng cùng giấy tờ và chỉ trả số giấy tờ đã che để lễ tân đối chiếu. */
    private void attachOtherStays(List<DeclarationDto> declarations, ArrivalRowResponse row) throws SQLException {
        if (declarations.isEmpty()) {
            return;
        }
        try (Connection conn = DbContext.getConnection()) {
            for (DeclarationDto dto : declarations) {
                List<DeclarationRowResponse> others = declarationDao.findRowsSharingDocument(conn, dto.getDeclarationId(), 5);
                for (DeclarationRowResponse other : others) {
                    maskRow(other);
                    // Đánh dấu các kỳ lưu trú chồng thời gian với booking hiện tại để nhận biết một khách giữ nhiều villa.
                    other.setOverlapsCurrentStay(other.getCheckIn().isBefore(row.getCheckOut())
                            && other.getCheckOut().isAfter(row.getCheckIn()));
                }
                dto.setOtherStays(others);
            }
        }
    }

    /**
     * Trả về true khi tất cả khách đã khai đều dưới 18 tuổi, tức villa không có người trưởng thành.
     * Tờ khai cũ không có ngày sinh được xem là người lớn để không chặn booking lịch sử.
     */
    private static boolean lacksAdult(List<ResidenceDeclaration> declarations, LocalDate arrival) {
        if (declarations.isEmpty()) {
            return false;
        }
        for (ResidenceDeclaration d : declarations) {
            if (d.getDateOfBirth() == null || DeclarationRules.isAdult(d.getDateOfBirth(), arrival)) {
                return false;
            }
        }
        return true;
    }

    /** Che số giấy tờ của dòng tra cứu và xóa ciphertext để JSP không nhận được dữ liệu mã hóa gốc. */
    private static void maskRow(DeclarationRowResponse row) {
        row.setIdNumberMasked(maskedNumber(row.getIdNumberEncrypted()));
        row.setIdNumberEncrypted(null);
    }

    private static String maskedNumber(String encrypted) {
        try {
            String plain = EncryptionUtil.decrypt(encrypted);
            if (plain == null || plain.length() <= 4) {
                return "••••";
            }
            return "•".repeat(plain.length() - 4) + plain.substring(plain.length() - 4);
        } catch (Exception e) {
            return "••••";
        }
    }

    /** Ghi audit trong transaction của thao tác gọi (ADR-001 quy tắc 9) cho truy cập cần đảm bảo không thể bỏ log. */
    private void auditIn(Connection conn, int actorAccountId, String entity, String details) throws SQLException {
        AuditLog log = new AuditLog();
        log.setAccountId(actorAccountId);
        log.setAction("READ"); // CK_audit_action
        log.setEntityAffected(entity);
        log.setTimestamp(LocalDateTime.now());
        log.setDetails(details);
        auditLogDao.insert(conn, log);
    }

    private void audit(int actorAccountId, String action, String entity, String details) {
        try {
            AuditLog log = new AuditLog();
            log.setAccountId(actorAccountId);
            log.setAction(action);
            log.setEntityAffected(entity);
            log.setTimestamp(LocalDateTime.now());
            log.setDetails(details);
            auditLogDao.insert(log);
        } catch (SQLException e) {
            // Lỗi ghi audit ngoài transaction không làm hủy thao tác nghiệp vụ đã hoàn tất tại quầy.
            LOGGER.log(Level.WARNING, "UC08: could not write audit log", e);
        }
    }
}
