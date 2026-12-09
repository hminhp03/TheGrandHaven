package com.grandhaven.spa.support.dao;

import com.grandhaven.model.AuditLog;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * AuditLogDaoImpl — bản TẠM của {@code AuditLogDao.insert(Connection, AuditLog)} (Module 1).
 *
 * <p>Chỉ INSERT; {@code [timestamp]} lấy mặc định của DB.
 *
 * <p>Layer:   DAO
 * <p>Module:  3 — Spa & Therapy Scheduling (hạ tầng tạm thay Module 1, xoá khi merge)
 * <p>UC:      UC11–UC15
 * <p>BR:      Data BR #9
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaBookingEngine / TherapistSessionServiceImpl → [AuditLogDaoImpl].insert() → DB (audit_log)
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public class AuditLogDaoImpl implements AuditLogDao {

    private static final String SQL_INSERT =
            "INSERT INTO audit_log (account_id, action, entity_affected, details) VALUES (?, ?, ?, ?)";

    @Override
    public int insert(Connection conn, AuditLog log) throws SQLException {
        // UC11–UC15 (Data BR #9): chỉ INSERT, dùng connection của transaction gọi tới (không tự mở, không commit)
        try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, log.getAccountId());
            ps.setString(2, log.getAction());
            ps.setString(3, log.getEntityAffected());
            ps.setString(4, log.getDetails());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : 0;
            }
        }
    }
}
