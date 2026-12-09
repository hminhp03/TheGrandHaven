package com.grandhaven.dao.impl;

import com.grandhaven.dao.TherapistScheduleDao;
import com.grandhaven.dto.response.TherapistShift;
import com.grandhaven.util.DbContext;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * TherapistScheduleDaoImpl — đọc ca làm (Q-SHIFT, Q-SHIFT-COVER). L1: therapist hợp lệ = Staff, active, có role
 * Spa Therapist.
 *
 * <p>Layer:   DAO
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11, UC12, UC15
 * <p>BR:      BR-01 (kiểm tra ca làm dưới khoá)
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaAvailabilityServiceImpl / SpaBookingEngine → [TherapistScheduleDaoImpl] → DB (therapist_schedule, account)
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public class TherapistScheduleDaoImpl implements TherapistScheduleDao {

    private static final String Q_SHIFT =
            "SELECT ts.schedule_id, ts.therapist_account_id, a.full_name, ts.work_date, ts.start_time, ts.end_time "
            + "FROM therapist_schedule ts "
            + "JOIN account a ON a.account_id = ts.therapist_account_id "
            + "WHERE ts.work_date = ? AND ts.is_available = 1 "
            + "  AND a.account_type = N'Staff' AND a.is_active = 1 "
            + "  AND EXISTS (SELECT 1 FROM account_role ar JOIN role r ON r.role_id = ar.role_id "
            + "              WHERE ar.account_id = a.account_id AND r.role_name = ?) "
            + "ORDER BY ts.therapist_account_id, ts.start_time";

    private static final String Q_SHIFT_COVER =
            "SELECT CASE WHEN EXISTS ("
            + "    SELECT 1 FROM therapist_schedule "
            + "    WHERE therapist_account_id = ? AND work_date = ? AND is_available = 1 "
            + "      AND start_time <= ? AND end_time >= ?"
            + ") THEN 1 ELSE 0 END AS covered";

    @Override
    public List<TherapistShift> findAvailableShiftsByDate(LocalDate date, String therapistRoleDbValue)
            throws SQLException {
        List<TherapistShift> shifts = new ArrayList<>();
        // UC12 / L1: chỉ ca còn mở của therapist hợp lệ (Staff, active, role Spa Therapist) — lọc trong SQL
        try (Connection conn = DbContext.getConnection(); PreparedStatement ps = conn.prepareStatement(Q_SHIFT)) {
            ps.setDate(1, Date.valueOf(date));
            ps.setString(2, therapistRoleDbValue);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    shifts.add(new TherapistShift(rs.getInt("therapist_account_id"), rs.getString("full_name"),
                            rs.getTimestamp("start_time").toLocalDateTime(),
                            rs.getTimestamp("end_time").toLocalDateTime()));
                }
            }
        }
        return shifts;
    }

    @Override
    public boolean existsShiftCovering(Connection conn, int therapistAccountId, LocalDate date, LocalDateTime start,
            LocalDateTime end) throws SQLException {
        // Q11: buổi phải nằm trọn trong một ca làm — SpaBookingEngine gọi lại dưới khoá (BR-01)
        try (PreparedStatement ps = conn.prepareStatement(Q_SHIFT_COVER)) {
            ps.setInt(1, therapistAccountId);
            ps.setDate(2, Date.valueOf(date));
            ps.setTimestamp(3, Timestamp.valueOf(start));
            ps.setTimestamp(4, Timestamp.valueOf(end));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) == 1;
            }
        }
    }
}
