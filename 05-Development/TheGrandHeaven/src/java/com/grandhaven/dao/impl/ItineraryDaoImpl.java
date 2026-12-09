package com.grandhaven.dao.impl;

import com.grandhaven.dao.ItineraryDao;
import com.grandhaven.dto.response.ItineraryItemDto;
import com.grandhaven.util.DbContext;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * DAO Implementation đọc lịch trình (spa + bữa ăn) của một booking.
 *
 * <p>Layer: DAO
 * <p>Module: 2
 * <p>UC: UC10
 * <p>BR: Không có
 *
 * @author Phan Hải Minh
 */
public class ItineraryDaoImpl implements ItineraryDao {

    @Override
    public Map<LocalDate, List<ItineraryItemDto>> findSpaSessions(int bookingId) throws SQLException {
        // Q-ITIN-SPA
        // Nối spa_session.room_booking_id về booking_id, rồi spa_service để lấy tên dịch vụ; các buổi Cancelled bị ẩn.
        String sql = """
            SELECT s.session_date, s.start_time, sv.service_name, s.session_status
            FROM spa_session s
            JOIN room_booking rb ON rb.room_booking_id = s.room_booking_id
            JOIN spa_service sv ON sv.spa_service_id = s.spa_service_id
            WHERE rb.booking_id = ? AND s.session_status <> 'Cancelled'
            ORDER BY s.session_date, s.start_time
            """;
        Map<LocalDate, List<ItineraryItemDto>> byDay = new TreeMap<>();
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LocalDate day = rs.getDate("session_date").toLocalDate();
                    LocalTime time = rs.getTimestamp("start_time").toLocalDateTime().toLocalTime();
                    byDay.computeIfAbsent(day, d -> new ArrayList<>()).add(new ItineraryItemDto(
                            time, "SPA", rs.getString("service_name"), rs.getString("session_status")));
                }
            }
        }
        return byDay;
    }

    @Override
    public Map<LocalDate, List<ItineraryItemDto>> findMeals(int bookingId) throws SQLException {
        // Q-ITIN-MEAL
        // Nối daily_meal_order qua room_booking để gom bữa theo booking; không hiển thị đơn đã Cancelled.
        String sql = """
            SELECT m.order_date, m.meal_time, m.order_status
            FROM daily_meal_order m
            JOIN room_booking rb ON rb.room_booking_id = m.room_booking_id
            WHERE rb.booking_id = ? AND m.order_status <> 'Cancelled'
            ORDER BY m.order_date, m.meal_order_id
            """;
        Map<LocalDate, List<ItineraryItemDto>> byDay = new TreeMap<>();
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    // Cột SQL order_date tạo khóa ngày; meal_time/order_status được đưa vào item lịch trình cùng ngày.
                    LocalDate day = rs.getDate("order_date").toLocalDate();
                    byDay.computeIfAbsent(day, d -> new ArrayList<>()).add(new ItineraryItemDto(
                            null, "MEAL", rs.getString("meal_time"), rs.getString("order_status")));
                }
            }
        }
        return byDay;
    }

    @Override
    public Integer findCheckedInRoomBookingId(int bookingId) throws SQLException {
        // Q-ITIN-ROOM
        return findInt("SELECT TOP 1 room_booking_id FROM room_booking WHERE booking_id = ? AND status = N'Checked-In' "
                + "ORDER BY room_booking_id", bookingId);
    }

    @Override
    public Integer findBookingIdByRoomBooking(int roomBookingId) throws SQLException {
        // Q-ITIN-BOOKING
        return findInt("SELECT booking_id FROM room_booking WHERE room_booking_id = ?", roomBookingId);
    }

    private Integer findInt(String sql, int id) throws SQLException {
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : null;
            }
        }
    }
}
