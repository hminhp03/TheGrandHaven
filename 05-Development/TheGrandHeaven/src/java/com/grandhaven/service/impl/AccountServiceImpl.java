package com.grandhaven.service.impl;

import com.grandhaven.constant.ForgotPasswordStatus;
import com.grandhaven.constant.PasswordChangeStatus;
import com.grandhaven.constant.ResetTokenStatus;
import com.grandhaven.dao.AccountDao;
import com.grandhaven.dao.impl.AccountDaoImpl;
import com.grandhaven.dto.response.AccountResponse;
import com.grandhaven.dto.response.ForgotPasswordResponse;
import com.grandhaven.model.Account;
import com.grandhaven.service.AccountService;
import com.grandhaven.util.EmailUtil;
import com.grandhaven.util.PasswordHasher;

import java.security.SecureRandom;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Cài đặt {@link AccountService}.
 *
 * Layer: Service
 * Module: 1 — Xác thực
 * UC: UC01, UC02
 * BR: BR-01 (kiểm tra mật khẩu), BR-03 (mã đặt lại mật khẩu)
 * @author TheGrandHaven Team
 */
public class AccountServiceImpl implements AccountService {

    private static final Logger LOGGER = Logger.getLogger(AccountServiceImpl.class.getName());
    private static final int RESET_TOKEN_MINUTES = 16;
    private static final String TOKEN_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final AccountDao accountDao;

    public AccountServiceImpl() { this(new AccountDaoImpl()); }

    public AccountServiceImpl(AccountDao accountDao) { this.accountDao = accountDao; }

    @Override
    public AccountResponse getAccountDetails(int accountId) throws SQLException {
        Account account = accountDao.findById(accountId);
        if (account == null) {
            return null;
        }
        AccountResponse response = new AccountResponse();
        response.setAccountId(account.getAccountId());
        response.setFullName(account.getFullName());
        response.setEmail(account.getEmail());
        response.setPhone(account.getPhone());
        return response;
    }

    @Override
    public boolean isAccountActive(int accountId) throws SQLException {
        // BR-03: Xem tài khoản không tồn tại hoặc bị vô hiệu hóa là không hoạt động.
        Account account = accountDao.findById(accountId);
        return account != null && account.isActive();
    }

    @Override
    public boolean verifyPassword(int accountId, String password) throws SQLException {
        Account account = accountDao.findById(accountId);
        if (account == null) {
            return false;
        }
        // BR-01: Đối chiếu với mật khẩu lưu dạng chữ thường hoặc mã băm BCrypt.
        String stored = account.getPasswordHash();
        if (stored == null || stored.isBlank()) {
            return false;
        }
        return password != null && PasswordHasher.verify(password, stored);
    }

    @Override
    // Đọc hiểu: Kiểm tra mật khẩu hiện tại, chính sách mật khẩu mới và xác nhận trước khi cập nhật.
    public PasswordChangeStatus changePassword(int accountId, String currentPassword, String newPassword,
            String confirmPassword) throws SQLException {
        Account account = accountDao.findById(accountId);
        if (account == null) {
            return PasswordChangeStatus.ACCOUNT_NOT_FOUND;
        }
        if (currentPassword == null || currentPassword.isBlank()) {
            return PasswordChangeStatus.CURRENT_REQUIRED;
        }
        if (!isCurrentPasswordAccepted(account.getPasswordHash(), currentPassword)) {
            return PasswordChangeStatus.CURRENT_INCORRECT;
        }
        if (newPassword == null || newPassword.length() < 8) {
            return PasswordChangeStatus.NEW_TOO_SHORT;
        }
        if (!com.grandhaven.util.PasswordPolicy.isValid(newPassword)) {
            return PasswordChangeStatus.NEW_POLICY_VIOLATION;
        }
        if (!newPassword.equals(confirmPassword)) {
            return PasswordChangeStatus.CONFIRM_MISMATCH;
        }

        accountDao.updatePasswordHash(accountId, newPassword);
        return PasswordChangeStatus.SUCCESS;
    }

    /** BR-01: So mật khẩu hiện tại với giá trị lưu trữ, hỗ trợ dữ liệu chữ thường và mã băm BCrypt. */
    static boolean isCurrentPasswordAccepted(String stored, String currentPassword) {
        if (stored == null || stored.isBlank()) {
            return false;
        }
        if (currentPassword == null) {
            return false;
        }

        return PasswordHasher.verify(currentPassword, stored) || PasswordHasher.verify(currentPassword.trim(), stored);
    }

    @Override
    public ForgotPasswordResponse issuePasswordResetLink(String email, String baseUrl) throws SQLException {
        Account account = accountDao.findByEmail(email.trim());
        if (account == null) {
            return new ForgotPasswordResponse(ForgotPasswordStatus.UNKNOWN_EMAIL, null);
        }
        if (!account.isVerified()) {
            return new ForgotPasswordResponse(ForgotPasswordStatus.NOT_VERIFIED, null);
        }
        // BR-03: Mã dùng một lần có thời hạn ngắn.
        String token = generateToken();
        accountDao.updateVerificationToken(account.getAccountId(), token,
                LocalDateTime.now().plusMinutes(RESET_TOKEN_MINUTES), "SET_PASSWORD");
        try {
            EmailUtil.sendPasswordResetEmail(account.getEmail(), account.getFullName(), token, baseUrl);
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Failed to send reset email for account " + account.getAccountId(), e);
        }
        LOGGER.info("UC01: reset link issued for accountId=" + account.getAccountId());
        return new ForgotPasswordResponse(ForgotPasswordStatus.SENT, baseUrl + "/auth/reset-password?token=" + token);
    }

    @Override
    public void updatePassword(int accountId, String newPassword) throws SQLException {
        accountDao.updatePasswordHash(accountId, newPassword);
    }

    @Override
    public void updateContact(int accountId, String fullName, String phone) throws SQLException {
        Account account = accountDao.findById(accountId);
        if (account == null) {
            return;
        }
        if (fullName != null && !fullName.isBlank()) {
            account.setFullName(fullName.trim());
        }
        if (phone != null) {
            account.setPhone(phone.trim());
        }
        accountDao.update(account);
    }

    @Override
    public void requestPasswordReset(String email, String baseUrl) throws SQLException {
        Account account = accountDao.findByEmail(email.trim());
        if (account == null) {
            return;
        }
        // BR-03: Mã dùng một lần có thời hạn ngắn.
        String token = generateToken();
        accountDao.updateVerificationToken(account.getAccountId(), token,
                LocalDateTime.now().plusMinutes(RESET_TOKEN_MINUTES), "SET_PASSWORD");
        try {
            EmailUtil.sendPasswordResetEmail(account.getEmail(), account.getFullName(), token, baseUrl);
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Failed to send reset email for account " + account.getAccountId(), e);
        }
        LOGGER.info("UC01: reset link issued for accountId=" + account.getAccountId());
    }

    @Override
    public ResetTokenStatus checkResetToken(String token) throws SQLException {
        Account account = accountDao.findByVerificationToken(token);
        if (account == null) {
            return ResetTokenStatus.INVALID;
        }
        if (account.getTokenExpiresAt() != null && account.getTokenExpiresAt().isBefore(LocalDateTime.now())) {
            return ResetTokenStatus.EXPIRED;
        }
        return ResetTokenStatus.VALID;
    }

    @Override
    public ResetTokenStatus resetPassword(String token, String newPassword) throws SQLException {
        ResetTokenStatus status = checkResetToken(token);
        if (status != ResetTokenStatus.VALID) {
            return status;
        }
        Account account = accountDao.findByVerificationToken(token);
        accountDao.updatePasswordHash(account.getAccountId(), newPassword);
        accountDao.markTokenAsUsed(account.getAccountId(), token);
        return ResetTokenStatus.VALID;
    }

    @Override
    public AccountResponse setDemoPassword(int accountId, String newPassword) throws SQLException {
        Account account = accountDao.findById(accountId);
        if (account == null) {
            throw new IllegalArgumentException("Tài khoản không tồn tại.");
        }
        if (!account.isActive()) {
            throw new IllegalStateException("Tài khoản đã bị vô hiệu hoá.");
        }
        // BR-03: Biểu mẫu chỉ dành cho tài khoản chưa có mật khẩu. Kiểm tra lại điều kiện khi nhận yêu cầu.

        if (account.getPasswordHash() != null && !account.getPasswordHash().isBlank()) {
            throw new IllegalStateException(
                    "Tài khoản này đã có mật khẩu. Hãy đăng nhập hoặc dùng chức năng Quên mật khẩu.");
        }
        accountDao.updatePasswordHash(accountId, newPassword);
        accountDao.markAsVerified(accountId);

        AccountResponse response = new AccountResponse();
        response.setAccountId(account.getAccountId());
        response.setFullName(account.getFullName());
        response.setEmail(account.getEmail());
        response.setStatus("ACTIVE");
        response.setRole(accountDao.getRoleName(accountId));
        LOGGER.info("UC01: demo password set for accountId=" + accountId);
        return response;
    }

    private static String generateToken() {
        StringBuilder sb = new StringBuilder(32);
        for (int i = 0; i < 32; i++) {
            sb.append(TOKEN_CHARS.charAt(RANDOM.nextInt(TOKEN_CHARS.length())));
        }
        return sb.toString();
    }
}
