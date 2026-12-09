package com.grandhaven.dao.impl;

import com.grandhaven.dao.ArrivalWaitlistDao;
import com.grandhaven.util.DbContext;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Triển khai truy vấn danh sách chờ villa cho bảng {@code arrival_waitlist}.
 *
 * <p>Layer: DAO
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú
 * <p>UC: UC08
 * <p>BR: BR-11
 *
 * @author Phan Hải Minh
 */
public class ArrivalWaitlistDaoImpl implements ArrivalWaitlistDao {

    @Override
    public boolean enqueue(Connection conn, int roomBookingId, int accountId) throws SQLException {
        // Chỉ thêm một dòng chờ cho mỗi suất lưu trú; chỉ mục duy nhất của DB bảo vệ trường hợp gửi lặp.
        String sql = "INSERT INTO arrival_waitlist (room_booking_id, queued_by_account_id) "
                + "SELECT ?, ? WHERE NOT EXISTS (SELECT 1 FROM arrival_waitlist "
                + "WHERE room_booking_id = ? AND status = N'Waiting')";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, roomBookingId);
            ps.setInt(2, accountId);
            ps.setInt(3, roomBookingId);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public int resolve(Connection conn, int roomBookingId, String status) throws SQLException {
        // Đánh dấu dòng chờ đã được xử lý khi khách được gán villa hoặc bị gỡ khỏi hàng chờ.
        String sql = "UPDATE arrival_waitlist SET status = ?, resolved_at = SYSDATETIME() "
                + "WHERE room_booking_id = ? AND status = N'Waiting'";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, roomBookingId);
            return ps.executeUpdate();
        }
    }

    @Override
    public Map<Integer, Integer> findWaitingPositions() throws SQLException {
        // Lấy danh sách chờ theo thứ tự tạo để lễ tân ưu tiên khách đến trước.
        String sql = "SELECT room_booking_id FROM arrival_waitlist WHERE status = N'Waiting' "
                + "ORDER BY queued_at, waitlist_id";
        Map<Integer, Integer> positions = new LinkedHashMap<>();
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                positions.put(rs.getInt("room_booking_id"), positions.size() + 1);
            }
        }
        return positions;
    }
}
