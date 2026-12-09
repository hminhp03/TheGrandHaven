package com.grandhaven.dao.impl;

import com.grandhaven.dao.StaffKpiDao;
import com.grandhaven.util.DbContext;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * DAO Implementation cho các số liệu tổng quan theo vai trò nhân viên (UC03).
 *
 * <p>Layer:   DAO
 * <p>Module:  1 — Authentication & Master Data
 * <p>UC:      UC03
 * <p>BR:      BR-03
 *
 * @author TheGrandHaven Team
 */
public class StaffKpiDaoImpl implements StaffKpiDao {

    @Override
    public long[] countReceptionKpis(boolean month) throws SQLException {
        String checkIns = month
                ? "SELECT COUNT(*) FROM room_booking WHERE MONTH(check_in_date) = MONTH(GETDATE()) AND YEAR(check_in_date) = YEAR(GETDATE())"
                : "SELECT COUNT(*) FROM room_booking WHERE CAST(check_in_date AS DATE) = CAST(GETDATE() AS DATE) OR status = 'CHECKED_IN'";
        String checkOuts = month
                ? "SELECT COUNT(*) FROM room_booking WHERE MONTH(check_out_date) = MONTH(GETDATE()) AND YEAR(check_out_date) = YEAR(GETDATE())"
                : "SELECT COUNT(*) FROM room_booking WHERE CAST(check_out_date AS DATE) = CAST(GETDATE() AS DATE)";
        try (Connection conn = DbContext.getConnection()) {
            return new long[]{
                count(conn, checkIns),
                count(conn, checkOuts),
                count(conn, "SELECT COUNT(*) FROM villa WHERE front_desk_status = 'OCCUPIED'"),
                count(conn, "SELECT COUNT(*) FROM villa WHERE housekeeping_status = 'CLEAN'")
            };
        }
    }

    @Override
    public long[] countHousekeepingKpis(boolean month) throws SQLException {
        String cleaned = month
                ? "SELECT COUNT(*) FROM cleaning_task WHERE status = 'COMPLETED' AND MONTH(completed_at) = MONTH(GETDATE())"
                : "SELECT COUNT(*) FROM cleaning_task WHERE status = 'COMPLETED' AND CAST(completed_at AS DATE) = CAST(GETDATE() AS DATE)";
        try (Connection conn = DbContext.getConnection()) {
            return new long[]{
                count(conn, cleaned),
                count(conn, "SELECT COUNT(*) FROM villa WHERE housekeeping_status = 'DIRTY'"),
                count(conn, "SELECT COUNT(*) FROM laundry_request"),
                count(conn, "SELECT COUNT(*) FROM maintenance_report")
            };
        }
    }

    @Override
    public long[] countSpaKpis(boolean month) throws SQLException {
        String completed = month
                ? "SELECT COUNT(*) FROM spa_session WHERE session_status = 'Completed' AND MONTH(start_time) = MONTH(GETDATE()) AND YEAR(start_time) = YEAR(GETDATE())"
                : "SELECT COUNT(*) FROM spa_session WHERE session_status = 'Completed' AND CAST(start_time AS DATE) = CAST(GETDATE() AS DATE)";
        String noShow = month
                ? "SELECT COUNT(*) FROM spa_session WHERE session_status = 'No-Show' AND MONTH(start_time) = MONTH(GETDATE()) AND YEAR(start_time) = YEAR(GETDATE())"
                : "SELECT COUNT(*) FROM spa_session WHERE session_status = 'No-Show' AND CAST(start_time AS DATE) = CAST(GETDATE() AS DATE)";
        try (Connection conn = DbContext.getConnection()) {
            return new long[]{
                count(conn, completed),
                count(conn, "SELECT COUNT(*) FROM spa_session WHERE session_status = 'Scheduled'"),
                count(conn, noShow)
            };
        }
    }

    /** Runs one fixed (parameter-free) {@code SELECT COUNT(*)} statement. */
    private static long count(Connection conn, String sql) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getLong(1) : 0L;
        }
    }
}
