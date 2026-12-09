package com.grandhaven.service;

import com.grandhaven.dto.response.ItineraryResponse;
import java.sql.SQLException;

/**
 * Hợp đồng Service tổng hợp lịch trình thuộc các booking của khách.
 *
 * <p>Layer: Service
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú
 * <p>UC: UC10
 * <p>BR: Không có
 *
 * @author TheGrandHaven Team
 */
public interface ItineraryService {
    /** Lịch trình của kỳ đang lưu trú; nếu không có thì chọn kỳ sắp tới gần nhất của khách. */
    ItineraryResponse getItinerary(int accountId) throws SQLException;

    /**
     * Lịch trình của một kỳ lưu trú khách chọn; một tài khoản có thể có nhiều booking riêng biệt.
     *
     * @param accountId tài khoản Guest đã đăng nhập
     * @param bookingId booking cần hiển thị; nếu null/không hợp lệ/không thuộc khách thì dùng kỳ mặc định,
     *                  nhờ đó không thể đọc lịch trình của tài khoản khác
     */
    ItineraryResponse getItinerary(int accountId, Integer bookingId) throws SQLException;

    /**
     * Tra booking chứa một room_booking để các trang dịch vụ quay về đúng lịch trình theo mã phòng.
     * Phương thức chỉ tra ID; quyền xem vẫn được kiểm tra bởi {@link #getItinerary(int, Integer)}.
     *
     * @return ID booking hoặc {@code null} nếu không tìm thấy room_booking
     */
    Integer bookingOfStay(int roomBookingId) throws SQLException;
}
