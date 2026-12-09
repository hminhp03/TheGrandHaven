package com.grandhaven.service.impl;

import com.grandhaven.dao.AccountPrivacyDao;
import com.grandhaven.dao.impl.AccountPrivacyDaoImpl;
import com.grandhaven.dto.response.AccountDataResponse;
import com.grandhaven.model.Account;
import com.grandhaven.service.AccountPrivacyService;
import com.grandhaven.util.DbContext;
import com.grandhaven.util.JdbcConnectionProvider;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.UUID;
import org.mindrot.jbcrypt.BCrypt;

/**
 * Xuất hoặc xóa dữ liệu tài khoản trong giao dịch sau khi xác minh mật khẩu thực.
 *
 * Layer: Service. Module: 1. UC: UC01, UC05. BR: BR-03, BR-05.
 * @author TheGrandHaven Team
 */
public class AccountPrivacyServiceImpl implements AccountPrivacyService {
    private final AccountPrivacyDao dao;
    private final JdbcConnectionProvider connections;

    public AccountPrivacyServiceImpl() {
        this(new AccountPrivacyDaoImpl(), DbContext::getConnection);
    }

    public AccountPrivacyServiceImpl(AccountPrivacyDao dao, JdbcConnectionProvider connections) {
        this.dao = dao;
        this.connections = connections;
    }

    @Override
    // Đọc hiểu: Xác nhận mật khẩu trước khi đọc và xuất dữ liệu thuộc tài khoản đang đăng nhập.
    public AccountDataResponse exportData(int accountId, String password) throws SQLException {
        // BR-03: Khóa, xác minh và xuất dữ liệu của tài khoản trong phiên bằng cùng một giao dịch.
        try (Connection connection = connections.open()) {
            connection.setAutoCommit(false);
            try {
                verify(connection, accountId, password);
                AccountDataResponse result = dao.exportData(connection, accountId);
                dao.audit(connection, accountId, "READ");
                connection.commit();
                return result;
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    @Override
    // Đọc hiểu: Chỉ xóa tài khoản khách đủ điều kiện; xử lý dữ liệu cá nhân và audit cùng giao dịch.
    public void deleteAccount(int accountId, String password, boolean confirmed) throws SQLException {
        // BR-04: Máy chủ yêu cầu xác nhận rõ ràng dù giao diện đã kiểm tra ô đồng ý.
        if (!confirmed) { throw new IllegalArgumentException("CONFIRM_REQUIRED"); }
        // BR-05: Xác minh, kiểm tra điều kiện, xóa và ghi nhật ký cùng được xác nhận hoặc hoàn tác.
        try (Connection connection = connections.open()) {
            int previousIsolation = connection.getTransactionIsolation();
            connection.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
            connection.setAutoCommit(false);
            try {
                Account account = verify(connection, accountId, password);
                if (!"Guest".equalsIgnoreCase(account.getAccountType()) || dao.hasStaffRole(connection, accountId)) {
                    throw new IllegalArgumentException("STAFF_ACCOUNT");
                }
                if (dao.hasOutstandingStay(connection, accountId)) {
                    throw new IllegalArgumentException("OUTSTANDING_STAY");
                }
                dao.eraseData(connection, accountId, "deleted-" + UUID.randomUUID() + "@account.invalid");
                dao.audit(connection, accountId, "DELETE");
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setTransactionIsolation(previousIsolation);
            }
        }
    }

    private Account verify(Connection connection, int accountId, String password) throws SQLException {
        Account account = dao.lockAccount(connection, accountId);
        if (account == null || !passwordMatches(password, account.getPasswordHash())) {
            throw new IllegalArgumentException("PASSWORD_INCORRECT");
        }
        return account;
    }

    private boolean passwordMatches(String password, String stored) {
        if (password == null || password.isBlank() || stored == null || stored.isBlank()
                || "TEMPORARY_HASH".equals(stored)) { return false; }
        if (stored.startsWith("$2")) {
            try { return BCrypt.checkpw(password, stored); }
            catch (IllegalArgumentException e) { return false; }
        }
        return MessageDigest.isEqual(password.getBytes(StandardCharsets.UTF_8), stored.getBytes(StandardCharsets.UTF_8));
    }
}
