// lớp thực hiện nghiệp vụ xác thực và tài khoản mà RegisterServlet gọi đến.
package com.grandhaven.service.impl;

import com.grandhaven.dao.AccountDao;
import com.grandhaven.dao.GuestProfileDao;
import com.grandhaven.dao.impl.AccountDaoImpl;
import com.grandhaven.dao.impl.GuestProfileDaoImpl;
import com.grandhaven.dto.request.LoginRequest;
import com.grandhaven.dto.request.RegisterRequest;
import com.grandhaven.dto.response.AccountResponse;
import com.grandhaven.model.Account;
import com.grandhaven.model.GuestProfile;
import com.grandhaven.service.AuthService;
import com.grandhaven.util.EmailUtil;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Implementation của AuthService.
 * Layer: Service
 * Module: 1
 * UC: UC01, UC02
 * BR: BR-01 (mật khẩu BCrypt), BR-02 (lockout 5 lần sai), BR-03 (xác minh email OTP)
 * @author TheGrandHaven Team
 */
public class AuthServiceImpl implements AuthService {

    // Logger của lớp (không ghi email hay mật khẩu vào log).
    // công cụ ghi lại thông tin và lỗi của chương trình để lập trình viên kiểm tra.
    private static final Logger LOGGER = Logger.getLogger(AuthServiceImpl.class.getName());
    private static final int OTP_LENGTH = 6;
    private static final int OTP_EXPIRE_MINUTES = 16;
    private static final String DUPLICATE_PHONE_MESSAGE = "This phone number is already registered.";

    private final AccountDao accountDao;
    private final GuestProfileDao guestProfileDao = new GuestProfileDaoImpl();

    public AuthServiceImpl() { this(new AccountDaoImpl()); }

    public AuthServiceImpl(AccountDao accountDao) { this.accountDao = accountDao; }

    @Override
    // Đăng ký tài khoản hoặc cập nhật tài khoản chưa xác minh, sau đó gửi link xác minh.
    public AccountResponse register(RegisterRequest request) throws Exception {
        // BR-04: Yêu cầu đồng ý rõ ràng trước khi tạo hoặc cập nhật đăng ký.
        if (!request.isTermsAccepted() || !request.isPrivacyAccepted()) {
            throw new IllegalArgumentException("Please accept the Terms and Conditions and Privacy Policy to register.");
        }
        // BR-01: kiểm tra dữ liệu đầu vào.
        if (request.getEmail() == null || request.getEmail().isBlank()) {
            throw new IllegalArgumentException("Email is required.");
        }
        // Kiểm tra định dạng email ở cả phía máy chủ (kiểm tra ở trình duyệt có thể bị qua mặt).

        // Chuẩn hóa email trước khi kiểm tra và tra cứu tài khoản.
        String email = request.getEmail().trim();
        if (!com.grandhaven.util.EmailPolicy.isValid(email)) {
            throw new IllegalArgumentException("Please enter a valid email address.");
        }
        request.setEmail(email);
        // Kiểm tra mật khẩu theo chính sách dùng chung ở phía máy chủ.
        String password = request.getPassword();
        boolean validPassword = com.grandhaven.util.PasswordPolicy.isValid(password);

        if (!validPassword) {
            throw new IllegalArgumentException("Password must be at least 8 characters. Must contain: lowercase (a-z), uppercase (A-Z), at least one number (0-9) and one special character.");
        }
        if (!password.equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match.");
        }

        // Tạo token mới và thời hạn xác minh 16 phút.
        String verificationToken = generateVerificationToken();
        LocalDateTime tokenExpiresAt = LocalDateTime.now().plusMinutes(OTP_EXPIRE_MINUTES);
        int id;

        // Tìm tài khoản theo email để phân biệt đăng ký mới và đăng ký lại chưa xác minh.
        Account existingAccount = accountDao.findByEmail(request.getEmail());
        String phone = request.getPhone() == null ? null : request.getPhone().trim();
        // Email chưa xác minh có thể đăng ký lại trên cùng tài khoản. Chỉ từ chối số điện thoại nếu số thuộc tài khoản khác.
        if (existingAccount != null) {
            if (existingAccount.isVerified()) {
                throw new IllegalArgumentException("This email is already registered.");
            }
            // Tài khoản tồn tại nhưng CHƯA xác minh: cho đăng ký lại bằng cách cập nhật thông tin.
            existingAccount.setFullName(request.getFullName());
            existingAccount.setPhone(phone);
            existingAccount.setPasswordHash(request.getPassword());
            existingAccount.setVerificationToken(verificationToken);
            existingAccount.setTokenExpiresAt(tokenExpiresAt);
            if (!accountDao.updateRegistration(existingAccount)) {
                Account currentAccount = accountDao.findById(existingAccount.getAccountId());
                if (currentAccount == null || currentAccount.isVerified()) {
                    throw new IllegalArgumentException("This email is already registered.");
                }
                throw new IllegalArgumentException(DUPLICATE_PHONE_MESSAGE);
            }
            id = existingAccount.getAccountId();
        } else {
            // Email chưa tồn tại: khởi tạo tài khoản Guest ở trạng thái chưa xác minh.
            Account account = new Account();
            account.setFullName(request.getFullName());
            account.setPhone(phone);
            account.setEmail(request.getEmail());
            account.setPasswordHash(request.getPassword());
            account.setVerified(false);
            account.setActive(true);
            account.setCreatedAt(LocalDateTime.now());
            account.setVerificationToken(verificationToken);
            account.setTokenExpiresAt(tokenExpiresAt);

            // Lưu tài khoản mới và gán vai trò Guest.
            id = accountDao.insertRegistration(account);
            if (id == 0) {
                throw new IllegalArgumentException(DUPLICATE_PHONE_MESSAGE);
            }
            // Service gọi accountDao.assignRole(id, "Guest") để gắn vai trò guest
            accountDao.assignRole(id, "Guest");
        }

        // BR-03: lưu token xác thực vào bảng account_token (lưu dạng băm SHA-256).
        accountDao.updateVerificationToken(id, verificationToken, tokenExpiresAt);

        try {
            // Gửi liên kết xác minh qua email; không ghi token hoặc email vào log.
            EmailUtil.sendVerificationLinkEmail(request.getEmail(), request.getFullName(), verificationToken, request.getBaseUrl());
            // SECURITY: không ghi email hay link xác minh (chứa token) vào log
            LOGGER.info("UC01: verification link emailed to accountId=" + id);
        } catch (Exception e) {
            // BR-03: ghi log cảnh báo nhưng vẫn cho đăng ký thành công.
            LOGGER.log(Level.WARNING, "UC01: failed to send verification email to accountId={0}: {1}", new Object[]{id, e.getMessage()});
        }

        // Chỉ trả thông tin cần thiết về Controller, không trả mật khẩu hay token.
        AccountResponse response = new AccountResponse();
        response.setAccountId(id);
        response.setFullName(request.getFullName());
        response.setEmail(request.getEmail());
        response.setStatus("UNVERIFIED");

        return response;
    }

    @Override
    // Luồng OTP cũ đã ngừng sử dụng; hiện xác minh bằng liên kết chứa token.
    public boolean verifyOtp(String email, String otpCode) throws Exception {
        return false; // Deprecated, dùng verifyEmail(token)
    }

    @Override
    // Gửi lại liên kết xác minh cho tài khoản tồn tại nhưng chưa xác minh.
    public void resendOtp(String email, String baseUrl) throws Exception {
        Account account = accountDao.findByEmail(email);
        if (account == null) {
            throw new IllegalArgumentException("Email chưa đăng ký trong hệ thống.");
        }
        if (account.isVerified()) {
            throw new IllegalArgumentException("Tài khoản đã được xác thực. Vui lòng đăng nhập.");
        }

        String verificationToken = generateVerificationToken();
        LocalDateTime tokenExpiresAt = LocalDateTime.now().plusMinutes(OTP_EXPIRE_MINUTES);

        accountDao.updateVerificationToken(account.getAccountId(), verificationToken, tokenExpiresAt);

        try {
            EmailUtil.sendVerificationLinkEmail(email, account.getFullName(), verificationToken, baseUrl);
            LOGGER.info("UC01: verification link re-sent to accountId=" + account.getAccountId());
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "UC01: failed to re-send verification email to accountId={0}: {1}",
                    new Object[]{account.getAccountId(), e.getMessage()});
        }
    }

    @Override
    // Tra token, xác minh tài khoản và đánh dấu token đã được sử dụng.
    public boolean verifyEmail(String token) throws Exception {
        Account account = accountDao.findByVerificationToken(token);
        if (account == null) {
            throw new IllegalArgumentException("Đường link xác nhận không hợp lệ, đã hết hạn hoặc đã được sử dụng.");
        }
        if (account.isVerified()) {
            return true; // Đã xác minh trước đó
        }
        accountDao.markAsVerified(account.getAccountId());
        accountDao.markTokenAsUsed(account.getAccountId(), token);
        return true;
    }

    @Override
    // Kiểm tra trạng thái tài khoản và mật khẩu, rồi trả dữ liệu tài khoản/role khi đăng nhập thành công.
    public AccountResponse login(LoginRequest request) throws Exception {
        Account account = accountDao.findByEmailOrRoleName(request.getEmail());
        if (account == null) {
            throw new SecurityException("Invalid email/role or password.");
        }

        // BR-02: khoá tạm thời áp dụng cho mọi tài khoản, kể cả tài khoản demo.
        if (account.getLockedUntil() != null && account.getLockedUntil().isAfter(LocalDateTime.now())) {
            throw locked(account.getLockedUntil());
        }

        // BR-03: Kiểm tra trạng thái hoạt động (Deactivated)
        if (!account.isActive()) {
            throw new SecurityException("Tài khoản của bạn đã bị vô hiệu hóa (Deactivated). Vui lòng liên hệ Quản lý Hệ thống để được hỗ trợ.");
        }

        // BR-03: phải xác minh email thì mới đăng nhập được.
        if (!account.isVerified()) {
            throw new SecurityException("EMAIL_NOT_VERIFIED");
        }

        // BR-01: kiểm tra mật khẩu.
        String storedHash = account.getPasswordHash();
        String inputPassword = request.getPassword() != null ? request.getPassword().trim() : "";
        // BR-01: Đối chiếu với đúng mật khẩu đã lưu.
        boolean passwordValid = AccountServiceImpl.isCurrentPasswordAccepted(storedHash, inputPassword);

        if (!passwordValid) {
            // BR-02: đếm lần sai và khoá khi sai lần thứ 5, thực hiện nguyên tử ngay trong DB.
            LocalDateTime lockedUntil = accountDao.registerFailedLogin(account.getAccountId(), 5, 15);
            if (lockedUntil != null) throw locked(lockedUntil);
            throw new SecurityException("Invalid email/role or password.");
        }

        // Chỉ xóa bộ đếm khi chưa có lệnh khóa có hiệu lực, kể cả khóa do yêu cầu đăng nhập đồng thời.
        if (!accountDao.resetLoginFailures(account.getAccountId())) {
            throw locked(LocalDateTime.now().plusMinutes(15));
        }

        AccountResponse response = new AccountResponse();
        response.setAccountId(account.getAccountId());
        response.setFullName(account.getFullName());
        response.setEmail(account.getEmail());
        response.setStatus("ACTIVE");

        String roleName = accountDao.getRoleName(account.getAccountId());
        response.setRole(roleName);

        return response;
    }

    private static SecurityException locked(LocalDateTime until) {
        long seconds = java.time.Duration.between(LocalDateTime.now(), until).getSeconds();
        long minutes = Math.max(1, (seconds + 59) / 60);
        return new SecurityException("Account temporarily locked. Try again in " + minutes + " minute(s).");
    }

    @Override
    public int ensureGuestProfile(int accountId) throws Exception {
        GuestProfile profile = guestProfileDao.findByAccountId(accountId);
        if (profile != null) {
            return profile.getGuestProfileId();
        }
        GuestProfile newProfile = new GuestProfile();
        newProfile.setAccountId(accountId);
        newProfile.setLoyaltyPoints(0);
        return guestProfileDao.insert(newProfile);
    }

    @Override
    public void logout(String sessionId) throws Exception {
    }

    private String generateVerificationToken() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder sb = new StringBuilder(10);
        SecureRandom random = new SecureRandom();
        for (int i = 0; i < 10; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }
}
