package com.grandhaven.service.impl;

import com.grandhaven.dao.BookingDao;
import com.grandhaven.dao.impl.BookingDaoImpl;
import com.grandhaven.dto.request.BookingSearchRequest;
import com.grandhaven.dto.response.ArrivalRowResponse;
import com.grandhaven.dto.response.BookingDetailResponse;
import com.grandhaven.dto.response.BookingListResponse;
import com.grandhaven.model.VillaCategory;
import com.grandhaven.service.CheckInService;
import com.grandhaven.service.ReceptionBookingService;
import com.grandhaven.service.VillaService;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Dựng sổ booking của lễ tân: lọc danh sách, đếm trạng thái, phân trang và hiển thị chi tiết booking.
 *
 * <p>Layer: Service
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú
 * <p>UC: UC08
 * <p>BR: BR-03
 *
 * @author Phan Hải Minh
 */
public class ReceptionBookingServiceImpl implements ReceptionBookingService {

    private final BookingDao bookingDao = new BookingDaoImpl();
    private final CheckInService checkInService = new CheckInServiceImpl();
    private final VillaService villaService = new VillaServiceImpl();

    @Override
    public BookingListResponse search(BookingSearchRequest request) throws SQLException {
        // Lọc phạm vi theo ngày/loại villa/từ khóa, sau đó tính số lượng từng trạng thái và cắt trang kết quả.
        List<ArrivalRowResponse> scoped = new ArrayList<>();
        // DAO lấy booking cùng guest, package, room_booking và villa; Service áp dụng loại villa/từ khóa lên DTO.
        for (ArrivalRowResponse row : bookingDao.findAllBookings(request.getFrom(), request.getTo())) {
            if (matchesScope(row, request)) {
                scoped.add(row);
            }
        }
        BookingListResponse result = new BookingListResponse();
        // Khu vực khách đến hôm nay dùng cùng nguồn arrivals như màn hình check-in để trạng thái thống nhất.
        for (ArrivalRowResponse arrival : checkInService.getArrivals(java.time.LocalDate.now())) {
            if (!"Checked-In".equals(arrival.getStatus())) {
                result.getArrivingToday().add(arrival);
            }
        }
        result.setAll(scoped.size());
        List<ArrivalRowResponse> filtered = new ArrayList<>();
        String status = request.getStatus() == null ? "" : request.getStatus();
        for (ArrivalRowResponse row : scoped) {
            // Đếm trạng thái trên toàn phạm vi trước khi lọc trạng thái, để bộ đếm không bị giới hạn bởi tab đang xem.
            switch (row.getStatus()) {
                case "Pending" -> result.setPending(result.getPending() + 1);
                case "Confirmed" -> result.setConfirmed(result.getConfirmed() + 1);
                case "Checked-In" -> result.setCheckedIn(result.getCheckedIn() + 1);
                case "Checked-Out" -> result.setCheckedOut(result.getCheckedOut() + 1);
                case "Cancelled" -> result.setCancelled(result.getCancelled() + 1);
                case "No-Show" -> result.setNoShow(result.getNoShow() + 1);
                default -> { }
            }
            if (status.isEmpty() || status.equals(row.getStatus())) {
                filtered.add(row);
            }
        }
        int size = BookingSearchRequest.PAGE_SIZE;
        // Chặn page vượt quá số trang hiện có; subList chỉ cắt trang sau khi đã lọc danh sách hiển thị.
        int pageCount = Math.max(1, (filtered.size() + size - 1) / size);
        int page = Math.min(request.getPage(), pageCount);
        result.setTotal(filtered.size());
        result.setPageSize(size);
        result.setPageCount(pageCount);
        result.setPage(page);
        result.setRows(new ArrayList<>(filtered.subList((page - 1) * size, Math.min(filtered.size(), page * size))));
        return result;
    }

    @Override
    public BookingDetailResponse getDetail(int bookingId) throws SQLException {
        BookingDetailResponse detail = new BookingDetailResponse();
        // Chỉ trả dữ liệu cần cho lễ tân; không đưa thông tin sức khỏe/chế độ ăn và che số giấy tờ (BR-03, BR-06).
        detail.setArrival(checkInService.getArrivalDetail(bookingId));
        detail.setHistory(bookingDao.findOtherBookingsOfBooker(bookingId));
        // Thông tin mô tả villa lấy theo villa_category_id của suất ở, không theo villa vật lý được gán.
        VillaCategory category = villaService.getCategoryById(detail.getRow().getVillaCategoryId());
        if (category != null) {
            detail.setVillaImagePath(category.getImagePath());
            detail.setBedConfiguration(category.getBedConfiguration());
            detail.setViewType(category.getViewType());
            detail.setAreaSqm(category.getAreaSqm());
            detail.setBedroomCount(category.getBedroomCount());
            detail.setBathroomCount(category.getBathroomCount() == null ? 0 : category.getBathroomCount());
            detail.setMaxOccupancy(category.getMaxOccupancy());
        }
        return detail;
    }

    /** Lọc theo loại villa và chuỗi tìm kiếm; khoảng ngày đã được áp dụng trong DAO khi lấy danh sách nguồn. */
    private static boolean matchesScope(ArrivalRowResponse row, BookingSearchRequest request) {
        if (request.getCategoryId() != null && row.getVillaCategoryId() != request.getCategoryId()) {
            return false;
        }
        String q = request.getQuery() == null ? "" : request.getQuery().trim().toLowerCase(Locale.ROOT);
        if (q.isEmpty()) {
            return true;
        }
        return contains(row.getBookerName(), q) || contains(row.getBookerEmail(), q)
                || contains(row.getBookingCode(), q) || contains(row.getVillaNumber(), q)
                || contains(row.getCategoryName(), q) || contains(row.getPackageName(), q)
                || contains(row.getGuestDetails(), q);
    }

    private static boolean contains(String value, String lowerQuery) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(lowerQuery);
    }
}
