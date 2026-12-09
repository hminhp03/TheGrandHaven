package com.grandhaven.util;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * SpaConnectionProvider — nguồn connection cho transaction của Module 3.
 *
 * <p>Mặc định {@code DbContext::getConnection}; test truyền connection giả để kiểm tra commit / rollback
 * (ADR-M3-005: inject qua constructor).
 *
 * <p>Layer:   Utility
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11–UC15
 * <p>BR:      BR-01 (khoá therapist + phòng trong cùng một transaction / một connection)
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaComponents → SpaConnectionProvider.dbContext() → SpaServiceFactory → SpaTransaction → [get()] → DB
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
@FunctionalInterface
public interface SpaConnectionProvider {

    /**
     * Mở một connection mới cho transaction.
     *
     * @return connection chưa dùng; người gọi chịu trách nhiệm đóng
     * @throws SQLException khi không kết nối được database
     */
    Connection get() throws SQLException;

    /**
     * Provider mặc định dùng {@code DbContext.getConnection()} (Module 1).
     *
     * @return provider lấy connection từ {@code DbContext}
     */
    static SpaConnectionProvider dbContext() {
        return DbContext::getConnection;
    }
}
