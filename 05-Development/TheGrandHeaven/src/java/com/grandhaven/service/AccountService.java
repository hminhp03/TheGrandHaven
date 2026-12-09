package com.grandhaven.service;

import com.grandhaven.constant.PasswordChangeStatus;
import com.grandhaven.constant.ResetTokenStatus;
import com.grandhaven.dto.response.AccountResponse;
import com.grandhaven.dto.response.ForgotPasswordResponse;
import java.sql.SQLException;

/**
 * Dịch vụ cài đặt tài khoản, đặt lại mật khẩu và xử lý mật khẩu demo.
 *
 * Layer: Service
 * Module: 1 — Xác thực
 * UC: UC01, UC02
 * BR: BR-01 (kiểm tra mật khẩu), BR-03 (mã đặt lại mật khẩu)
 * @author TheGrandHaven Team
 */
public interface AccountService {

    AccountResponse getAccountDetails(int accountId) throws SQLException;

    /** BR-03: Kiểm tra tài khoản còn tồn tại và hoạt động để thu hồi phiên khi tài khoản bị vô hiệu hóa. */
    boolean isAccountActive(int accountId) throws SQLException;

    /** BR-01: Đối chiếu mật khẩu người dùng nhập với giá trị đang lưu. */
    boolean verifyPassword(int accountId, String password) throws SQLException;

    void updatePassword(int accountId, String newPassword) throws SQLException;

    /** BR-01: Đổi mật khẩu trong phần cài đặt sau khi kiểm tra mật khẩu hiện tại, mật khẩu mới và phần xác nhận. */
    PasswordChangeStatus changePassword(int accountId, String currentPassword, String newPassword,
            String confirmPassword) throws SQLException;

    /** UC01 — Gửi liên kết đặt lại cho email đã xác minh. Trả trạng thái tương ứng nếu email chưa xác minh hoặc không tồn tại. */
    ForgotPasswordResponse issuePasswordResetLink(String email, String baseUrl) throws SQLException;

    void updateContact(int accountId, String fullName, String phone) throws SQLException;

    void requestPasswordReset(String email, String baseUrl) throws SQLException;

    /** BR-03: Kiểm tra mã đặt lại tồn tại, còn hạn và chưa được sử dụng. */
    ResetTokenStatus checkResetToken(String token) throws SQLException;

    ResetTokenStatus resetPassword(String token, String newPassword) throws SQLException;

    AccountResponse setDemoPassword(int accountId, String newPassword) throws SQLException;
}
