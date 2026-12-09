package com.grandhaven.service;

import com.grandhaven.dto.request.BookingSearchRequest;
import com.grandhaven.dto.response.BookingDetailResponse;
import com.grandhaven.dto.response.BookingListResponse;

import java.sql.SQLException;

/**
 * Hợp đồng Service cho sổ booking của lễ tân: danh sách có thể lọc và phần chi tiết chỉ đọc.
 *
 * <p>Layer: Service
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú
 * <p>UC: UC08
 * <p>BR: BR-03
 *
 * @author Phan Hải Minh
 */
public interface ReceptionBookingService {

    /** Trả một trang booking khớp bộ lọc cùng số lượng từng trạng thái trong tập kết quả. */
    BookingListResponse search(BookingSearchRequest request) throws SQLException;

    /** Trả chi tiết booking cho lễ tân; ném BusinessException 404 nếu booking không tồn tại. */
    BookingDetailResponse getDetail(int bookingId) throws SQLException;
}
