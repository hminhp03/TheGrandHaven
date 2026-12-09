package com.grandhaven.service.impl;

import com.grandhaven.spa.support.BusinessException;
import com.grandhaven.spa.support.SpaCryptoException;
import com.grandhaven.util.SpaConnectionProvider;
import com.grandhaven.util.SpaSchedulingPolicy;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * SpaTransaction — khung transaction bắt buộc cho mọi thao tác ghi của Module 3 (TS §11.3 chặng 3).
 *
 * <p>{@code setAutoCommit(false)} → {@code SET LOCK_TIMEOUT} (số từ cấu hình) → công việc → commit; lỗi thì
 * rollback. SQL Server 1205 (deadlock victim) / 1222 (lock timeout) → {@code M3-007}; lỗi SQL khác → {@code M3-017}
 * (log có correlationId, KHÔNG log notes / dữ liệu sức khoẻ).
 *
 * <p>Layer:   Service (hạ tầng transaction)
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11, UC13, UC14, UC15
 * <p>BR:      BR-01 (khoá therapist + phòng trong cùng transaction, có timeout khoá)
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>ADR: ADR-M3-001
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaSessionServiceImpl / ReceptionSpaServiceImpl / TherapistSessionServiceImpl → [SpaTransaction].execute()
 *     → SpaBookingEngine / DAO (cùng một Connection) → commit / rollback
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
final class SpaTransaction {

    /** Công việc chạy trong transaction. */
    @FunctionalInterface
    interface Work<T> {
        /**
         * Chạy công việc trên connection do {@link SpaTransaction} quản lý.
         *
         * @param conn connection dùng chung cho cả công việc
         * @return kết quả công việc
         * @throws SQLException khi lỗi database
         */
        T run(Connection conn) throws SQLException;
    }

    private static final Logger LOGGER = Logger.getLogger(SpaTransaction.class.getName());

    private final SpaConnectionProvider connections;
    private final SpaSchedulingPolicy policy;

    SpaTransaction(SpaConnectionProvider connections, SpaSchedulingPolicy policy) {
        this.connections = connections;
        this.policy = policy;
    }

    /**
     * BR-01 — chạy {@code work} trong một transaction có {@code LOCK_TIMEOUT}; commit khi xong, rollback khi lỗi.
     *
     * @param correlationId mã tương quan để ghi log
     * @param work          công việc cần chạy
     * @param <T>           kiểu kết quả
     * @return kết quả của {@code work}
     * @throws BusinessException mã nghiệp vụ do {@code work} ném; M3-007 khi deadlock / hết thời gian chờ khoá;
     *                           M3-017 khi lỗi SQL khác hoặc lỗi mã hoá
     */
    // [GIẢI THÍCH] Khuôn mẫu transaction dùng chung: mở connection -> tắt auto-commit -> chạy work -> commit.
    // Lỗi bất kỳ -> rollback toàn bộ rồi ném lỗi nghiệp vụ. finally luôn trả connection về trạng thái cũ và đóng lại.
    // [GIẢI THÍCH] NÓI GỌN: mọi thao tác ghi của Module 3 đều chạy qua đây để có cùng một hành vi: hoặc thành công TOÀN BỘ (commit),
    // hoặc không có gì thay đổi (rollback). Lỗi tranh khoá được dịch thành thông báo dễ hiểu M3-007 thay vì lỗi hệ thống.
    <T> T execute(String correlationId, Work<T> work) {
        Connection conn = null;
        try {
            conn = connections.get();
            // BR-01: mọi bước khoá + ghi nằm trong CÙNG một transaction
            // [GIẢI THÍCH] setAutoCommit(false): các câu SQL sau chưa được lưu thật cho tới khi gọi commit().
            conn.setAutoCommit(false);
            try (Statement st = conn.createStatement()) {
                // BR-01: giới hạn thời gian chờ khoá — số nguyên từ cấu hình, KHÔNG từ request
                // [GIẢI THÍCH] Chờ khoá tối đa 5 giây (cấu hình). Quá thời gian -> SQL Server báo lỗi 1222 -> đổi thành M3-007 "slot vừa được đặt".
                st.execute("SET LOCK_TIMEOUT " + policy.lockTimeoutMs());
            }
            // [GIẢI THÍCH] work = đoạn lambda "conn -> { ... }" mà Service truyền vào (khoá, kiểm tra, INSERT...), dùng chung conn này.
            T result = work.run(conn);
            conn.commit();
            return result;
        } catch (BusinessException e) {
            rollbackQuietly(conn);
            throw e;
        } catch (SpaCryptoException e) {
            rollbackQuietly(conn);
            // SECURITY: chỉ log correlationId, không log notes / dữ liệu sức khoẻ
            LOGGER.log(Level.SEVERE, "M3 crypto failure, correlationId=" + correlationId, e);
            throw new BusinessException("M3-017");
        } catch (SQLException e) {
            rollbackQuietly(conn);
            throw mapSql(e, correlationId);
        } finally {
            if (conn != null) {
                try (Statement st = conn.createStatement()) {
                    st.execute("SET LOCK_TIMEOUT -1");
                } catch (SQLException ignore) {
                    LOGGER.log(Level.FINE, "Cannot reset LOCK_TIMEOUT", ignore);
                }
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignore) {
                    LOGGER.log(Level.FINE, "Cannot close connection", ignore);
                }
            }
        }
    }

    /**
     * Đọc trên một connection thường (auto-commit), dùng khi DAO cần {@code Connection}.
     *
     * @param correlationId mã tương quan để ghi log
     * @param work          công việc chỉ đọc
     * @param <T>           kiểu kết quả
     * @return kết quả của {@code work}
     * @throws BusinessException M3-007 / M3-017 khi lỗi database
     */
    <T> T read(String correlationId, Work<T> work) {
        try (Connection conn = connections.get()) {
            return work.run(conn);
        } catch (SQLException e) {
            throw mapSql(e, correlationId);
        }
    }

    /**
     * Ánh xạ lỗi SQL Server (ADR-M3-001).
     *
     * @param e             lỗi SQL gốc
     * @param correlationId mã tương quan để ghi log
     * @return M3-007 khi deadlock (1205) / hết thời gian chờ khoá (1222); M3-017 cho lỗi khác
     */
    static BusinessException mapSql(SQLException e, String correlationId) {
        // BR-01: tranh chấp khoá → báo "slot vừa được đặt" thay vì lỗi hệ thống
        // [GIẢI THÍCH] 1205 = deadlock, 1222 = hết thời gian chờ khoá: người dùng chỉ thấy "slot vừa được người khác đặt" (M3-007).
        // Lỗi SQL khác -> M3-017 (lỗi hệ thống), chỉ ghi log mã correlationId, không log dữ liệu khách.
        if (e.getErrorCode() == 1205 || e.getErrorCode() == 1222) {
            return new BusinessException("M3-007");
        }
        LOGGER.log(Level.SEVERE, "M3 database failure, correlationId=" + correlationId, e);
        return new BusinessException("M3-017");
    }

    private static void rollbackQuietly(Connection conn) {
        if (conn == null) {
            return;
        }
        try {
            conn.rollback();
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Rollback failed", e);
        }
    }
}
