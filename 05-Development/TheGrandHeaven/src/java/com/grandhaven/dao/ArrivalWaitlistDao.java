package com.grandhaven.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Map;

/**
 * DAO thao tác bảng {@code arrival_waitlist}, lưu các booking đang chờ villa sạch theo UC08 AF08-2.
 *
 * <p>Layer: DAO
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú
 * <p>UC: UC08
 * <p>BR: BR-11
 *
 * @author Phan Hải Minh
 */
public interface ArrivalWaitlistDao {

    /** Thêm suất ở vào hàng chờ; trả false nếu suất đó đã có trong danh sách chờ. */
    boolean enqueue(Connection conn, int roomBookingId, int accountId) throws SQLException;

    /** Đóng mục chờ bằng trạng thái {@code Assigned} hoặc {@code Removed}; trả số dòng được cập nhật. */
    int resolve(Connection conn, int roomBookingId, String status) throws SQLException;

    /** Trả vị trí hàng chờ của từng room_booking_id (1 là đầu hàng), yêu cầu cũ nhất trước. */
    Map<Integer, Integer> findWaitingPositions() throws SQLException;
}
