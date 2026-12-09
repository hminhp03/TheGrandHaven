package com.grandhaven.service.impl;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mindrot.jbcrypt.BCrypt;

/**
 * BR-01 — the "current password" check of the change-password form
 * ({@code AccountServiceImpl.isCurrentPasswordAccepted}). Before the fix any wrong value was accepted when the stored
 * password was plain text (the last branch returned {@code true}), and {@code Staff@123} was accepted for every account.
 */
class AccountPasswordCheckTest {

    private static final String SEED_HASH = BCrypt.hashpw("Staff@123", BCrypt.gensalt(4));

    @Test
    @DisplayName("Mật khẩu lưu dạng chữ: chỉ đúng mật khẩu đó mới qua; sai, khác hoa thường, rỗng, null đều bị từ chối")
    void plainTextStoredPassword() {
        assertTrue(AccountServiceImpl.isCurrentPasswordAccepted("Secret99", "Secret99"));
        assertFalse(AccountServiceImpl.isCurrentPasswordAccepted("Secret99", "wrong"));
        assertFalse(AccountServiceImpl.isCurrentPasswordAccepted("Secret99", "secret99"), "phân biệt hoa thường");
        assertFalse(AccountServiceImpl.isCurrentPasswordAccepted("Secret99", "Secret9"));
        assertFalse(AccountServiceImpl.isCurrentPasswordAccepted("Secret99", "Secret999"));
        assertFalse(AccountServiceImpl.isCurrentPasswordAccepted("Secret99", ""));
        assertFalse(AccountServiceImpl.isCurrentPasswordAccepted("Secret99", "   "));
        assertFalse(AccountServiceImpl.isCurrentPasswordAccepted("Secret99", null));
    }

    @Test
    @DisplayName("Khoảng trắng thừa ở đầu / cuối khi nhập vẫn khớp (mật khẩu mới được lưu đã cắt khoảng trắng)")
    void surroundingSpacesAreTolerated() {
        assertTrue(AccountServiceImpl.isCurrentPasswordAccepted("Secret99", "  Secret99 "));
        assertFalse(AccountServiceImpl.isCurrentPasswordAccepted("Secret99", "Secret 99"));
    }

    @Test
    @DisplayName("Mật khẩu lưu dạng BCrypt: đúng mật khẩu gốc mới qua")
    void bcryptStoredPassword() {
        assertTrue(AccountServiceImpl.isCurrentPasswordAccepted(SEED_HASH, "Staff@123"));
        assertFalse(AccountServiceImpl.isCurrentPasswordAccepted(SEED_HASH, "wrong"));
        assertFalse(AccountServiceImpl.isCurrentPasswordAccepted(SEED_HASH, "staff@123"));
        assertFalse(AccountServiceImpl.isCurrentPasswordAccepted(SEED_HASH, SEED_HASH.substring(1)));
    }

    @Test
    @DisplayName("Không có mật khẩu vạn năng: Staff@123 không qua nếu không phải mật khẩu thật của tài khoản")
    void noMasterPassword() {
        assertFalse(AccountServiceImpl.isCurrentPasswordAccepted("Secret99", "Staff@123"));
        String other = BCrypt.hashpw("Other#456", BCrypt.gensalt(4));
        assertFalse(AccountServiceImpl.isCurrentPasswordAccepted(other, "Staff@123"));
        assertTrue(AccountServiceImpl.isCurrentPasswordAccepted(other, "Other#456"));
    }

    @Test
    @DisplayName("Giá trị lưu hỏng (BCrypt sai định dạng) hoặc lạ: từ chối, không mặc định cho qua")
    void malformedOrUnknownStoredValue() {
        assertFalse(AccountServiceImpl.isCurrentPasswordAccepted("$2a$10$not-a-valid-hash", "anything"));
        assertFalse(AccountServiceImpl.isCurrentPasswordAccepted("$2a$10$not-a-valid-hash", "Staff@123"));
    }

    @Test
    @DisplayName("Tài khoản chưa có mật khẩu: không có gì để so sánh nên cho qua (để tạo mật khẩu lần đầu)")
    void accountWithoutPassword() {
        assertTrue(AccountServiceImpl.isCurrentPasswordAccepted(null, "x"));
        assertTrue(AccountServiceImpl.isCurrentPasswordAccepted("  ", "x"));
    }
}
