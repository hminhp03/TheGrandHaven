package com.grandhaven.spa.support.dao;

import com.grandhaven.model.AuditLog;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * AuditLogDao — ghi {@code audit_log} trên CÙNG connection với thay đổi dữ liệu (ADR-001 quy tắc 9).
 *
 * <p>{@code AuditLogDao} bản cũ của Module 1 tự mở connection nên không dùng được. Bản TẠM của Module 3.
 *
 * <p>Layer:   DAO
 * <p>Module:  3 — Spa & Therapy Scheduling (hạ tầng tạm thay Module 1, xoá khi merge)
 * <p>UC:      UC11–UC15
 * <p>BR:      Data BR #9 (chỉ INSERT, cùng transaction với thay đổi dữ liệu)
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaBookingEngine / TherapistSessionServiceImpl → [AuditLogDao].insert() → DB (audit_log)
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public interface AuditLogDao {

    /**
     * Ghi một dòng nhật ký kiểm toán trên connection của transaction đang chạy (Data BR #9).
     *
     * @param conn connection của transaction gọi tới (DAO không commit / không đóng)
     * @param log  nội dung nhật ký: tài khoản thực hiện, hành động, thực thể, chi tiết
     * @return {@code log_id} vừa tạo
     * @throws SQLException khi lỗi truy vấn database
     */
    int insert(Connection conn, AuditLog log) throws SQLException;
}
