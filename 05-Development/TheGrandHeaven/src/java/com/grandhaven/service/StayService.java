package com.grandhaven.service;

import com.grandhaven.dto.response.MyBookingsResponse;

import java.sql.SQLException;

/**
 * Service Interface cho UC10 — xem và huỷ booking của chính khách.
 *
 * <p>Layer: Service
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú
 * <p>UC: UC10
 * <p>BR: Không có
 *
 * @author Phan Hải Minh
 */
public interface StayService {

    /** Lấy booking thuộc tài khoản hiện tại và nhóm thành đang lưu trú, sắp tới, đã qua hoặc trạng thái khác. */
    MyBookingsResponse getMyBookings(int accountId) throws SQLException;


    /**
     * Hủy booking Pending hoặc Confirmed thuộc tài khoản Guest hiện tại.
     * Gói không hoàn tiền nên khách phải xác nhận đã hiểu chính sách và nhập đúng email tài khoản.
     *
     * @throws com.grandhaven.exception.BusinessException khi booking không thuộc khách, không thể hủy,
     *         chưa xác nhận chính sách hoặc email nhập không khớp
     */
    void cancelBooking(int accountId, int bookingId, String confirmEmail, boolean acknowledged) throws SQLException;
}
