package com.grandhaven.service;

import com.grandhaven.dto.request.CreateBookingRequest;
import com.grandhaven.dto.response.BookingConfirmationResponse;

import java.sql.SQLException;
import java.util.List;

/**
 * Service Interface cho luồng đặt phòng của Guest.
 *
 * <p>Layer: Service
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú
 * <p>UC: UC07
 * <p>BR: Data BR #8, #14
 *
 * @author Phan Hải Minh
 */
public interface BookingService {

    /**
     * Tạo booking cho tài khoản guest: mỗi villa là một booking, tất cả trong một transaction
     * (hoặc tạo hết, hoặc không tạo gì).
     *
     * @throws com.grandhaven.exception.BusinessException khi dữ liệu không hợp lệ hoặc hết villa
     */
    List<BookingConfirmationResponse> createBookings(int accountId, CreateBookingRequest request)
            throws SQLException;

    /**
     * Tạo booking cho khách walk-in và đặt trạng thái Confirmed ngay vì lễ tân thu đủ tiền tại quầy,
     * không qua bước thanh toán trực tuyến.
     */
    List<BookingConfirmationResponse> createConfirmedBookings(int accountId, CreateBookingRequest request)
            throws SQLException;

    /** Trả các booking thuộc tài khoản khách theo danh sách ID; không trả booking của tài khoản khác. */
    List<BookingConfirmationResponse> getConfirmations(int accountId, List<Integer> bookingIds)
            throws SQLException;
}
