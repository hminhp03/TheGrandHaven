package com.grandhaven.service.impl;

import com.grandhaven.exception.BusinessException;
import com.grandhaven.util.DbContext;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * ============================================================================
 * BỘ ĐIỀU PHỐI GIAO DỊCH CƠ SỞ DỮ LIỆU BUỒNG PHÒNG (TRANSACTION MANAGER)
 * ============================================================================
 * Layer   : Service Support / Transaction Management
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC26–UC30
 * BR      : BR-02, BR-07 (Đảm bảo tính nguyên tử ACID trong hạch toán và cập nhật trạng thái)
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Quản lý ranh giới giao dịch (Transaction Boundary) cho các thao tác đa bảng.
 * - Tự động thiết lập setAutoCommit(false), commit() khi thành công và rollback() khi có ngoại lệ.
 * ============================================================================
 */
public final class HousekeepingTx {
    private static final Logger LOGGER = Logger.getLogger(HousekeepingTx.class.getName());
    private final int lockTimeoutMs;

    public HousekeepingTx() {
        this(5000);
    }

    public HousekeepingTx(int lockTimeoutMs) {
        if (lockTimeoutMs <= 0) {
            throw new IllegalArgumentException("Lock timeout must be positive");
        }
        this.lockTimeoutMs = lockTimeoutMs;
    }

    @FunctionalInterface
    public interface Work<T> {
        T run(Connection connection) throws Exception;
    }

    public <T> T inTransaction(Work<T> work) {
        try (Connection connection = DbContext.getConnection()) {
            connection.setAutoCommit(false);
            try (Statement statement = connection.createStatement()) {
                statement.execute("SET LOCK_TIMEOUT " + lockTimeoutMs);
            }
            try {
                T result = work.run(connection);
                connection.commit();
                return result;
            } catch (Exception exception) {
                rollback(connection, exception);
                if (exception instanceof BusinessException) {
                    throw (BusinessException) exception;
                }
                if (exception instanceof SQLException) {
                    throw mapSqlException((SQLException) exception);
                }
                throw internalError(exception);
            }
        } catch (SQLException exception) {
            throw mapSqlException(exception);
        }
    }

    private void rollback(Connection connection, Exception original) {
        try {
            connection.rollback();
        } catch (SQLException rollbackFailure) {
            original.addSuppressed(rollbackFailure);
            LOGGER.log(Level.SEVERE, "M6 transaction rollback failed", rollbackFailure);
        }
    }

    public static BusinessException mapSqlException(SQLException exception) {
        for (SQLException current = exception; current != null; current = current.getNextException()) {
            switch (current.getErrorCode()) {
                case 1205:
                case 1222:
                    return new BusinessException("M6-016",
                            "Có người đang thao tác trên phòng này — vui lòng thử lại", 409);
                case 2601:
                case 2627:
                    return new BusinessException("M6-004",
                            "Phòng vừa được một nhân viên khác nhận dọn", 409);
                case 207:
                case 208:
                    return new BusinessException("M6-014",
                            "Chức năng chưa được bật — cơ sở dữ liệu chưa cập nhật", 503);
                case 547:
                    return new BusinessException("M6-001",
                            "Dữ liệu không hợp lệ hoặc không còn tồn tại", 400);
                default:
                    break;
            }
        }
        return internalError(exception);
    }

    public static BusinessException internalError(Throwable cause) {
        String correlationId = UUID.randomUUID().toString();
        LOGGER.log(Level.SEVERE, "M6-015 correlationId=" + correlationId, cause);
        return new BusinessException("M6-015",
                "Lỗi hệ thống. Mã tra cứu: " + correlationId, cause);
    }
}
