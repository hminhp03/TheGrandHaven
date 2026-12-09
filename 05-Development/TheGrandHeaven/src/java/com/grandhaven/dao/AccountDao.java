package com.grandhaven.dao;

import com.grandhaven.model.Account;
import java.sql.SQLException;
import java.time.LocalDateTime;

/**
 * Giao diện truy cập dữ liệu của bảng account.
 * Layer: DAO
 * Module: 1
 * UC: UC01, UC02
 * BR: Không có
 * @author TheGrandHaven Team
 */
public interface AccountDao {
    /** Tìm tài khoản theo email; trả về null nếu không tìm thấy. */
    Account findByEmail(String email) throws SQLException;
    /** Tìm tài khoản theo email hoặc định danh vai trò được hỗ trợ. */
    Account findByEmailOrRoleName(String identifier) throws SQLException;
    /** Tìm tài khoản theo mã tài khoản. */
    Account findById(int accountId) throws SQLException;
    /** Tìm tài khoản sở hữu mã xác minh còn hạn và chưa được sử dụng. */
    Account findByVerificationToken(String token) throws SQLException;
    /** Thêm tài khoản thông thường. */
    int insert(Account account) throws SQLException;

    // Kiểm tra số điện thoại ngay khi ghi. Thêm trả 0 nếu số trùng; cập nhật chỉ áp dụng cho đăng ký chưa xác minh.
    /** Thêm tài khoản đăng ký, trả về mã tài khoản hoặc 0 nếu không thêm được. */
    int insertRegistration(Account account) throws SQLException;
    /** Cập nhật thông tin đăng ký của tài khoản chưa xác minh. */
    boolean updateRegistration(Account account) throws SQLException;

    /** Gán một vai trò cho tài khoản. */
    void assignRole(int accountId, String roleName) throws SQLException;
    /** Kiểm tra email đã được tài khoản nào sử dụng chưa. */
    boolean existsByEmail(String email) throws SQLException;
    /** Đếm số lần đăng nhập thất bại kể từ thời điểm chỉ định. */
    int countFailedAttempts(int accountId, LocalDateTime since) throws SQLException;

    // Cập nhật bộ đếm và khóa trong cùng thao tác. Đặt lại bộ đếm chỉ khi chưa có khóa có hiệu lực.
    /** Ghi nhận lần đăng nhập sai và áp dụng khóa khi đạt ngưỡng. */
    LocalDateTime registerFailedLogin(int accountId, int maximumAttempts, int lockMinutes) throws SQLException;
    /** Xóa bộ đếm đăng nhập sai nếu tài khoản không còn bị khóa. */
    boolean resetLoginFailures(int accountId) throws SQLException;

    /** Cập nhật thông tin tài khoản. */
    void update(Account account) throws SQLException;
    /** Lấy tên vai trò của tài khoản. */
    String getRoleName(int accountId) throws SQLException;

    // Chỉ lưu mã băm. Phiên bản có tham số purpose hỗ trợ cả xác minh email và đặt lại mật khẩu.
    void updateVerificationToken(int accountId, String token, LocalDateTime expiresAt) throws SQLException;
    void updateVerificationToken(int accountId, String token, LocalDateTime expiresAt, String purpose) throws SQLException;
    /** Đánh dấu email của tài khoản đã được xác minh. */
    void markAsVerified(int accountId) throws SQLException;
    /** Đánh dấu token xác minh đã được sử dụng. */
    void markTokenAsUsed(int accountId, String token) throws SQLException;
    /** Cập nhật mật khẩu đã được xử lý/băm của tài khoản. */
    void updatePasswordHash(int accountId, String newPasswordHash) throws SQLException;
    /** Tìm kiếm tài khoản nhân viên theo vai trò, trạng thái và từ khóa. */
    java.util.List<com.grandhaven.dto.response.StaffAccountDto> searchStaff(String role, Boolean isActive, String query) throws SQLException;
    /** Tạo tài khoản nhân viên và gán vai trò. */
    int createStaffAccount(String fullName, String email, String phone, String roleName) throws SQLException;
    /** Cập nhật thông tin và vai trò của tài khoản nhân viên. */
    void updateStaffAccount(int accountId, String fullName, String email, String phone, String roleName) throws SQLException;
    /** Bật hoặc vô hiệu hóa tài khoản nhân viên. */
    void toggleStaffStatus(int accountId, boolean isActive) throws SQLException;
    /** UC03 — Đếm số quản trị viên đang hoạt động, ngoại trừ tài khoản được chỉ định. */
    int countActiveManagersExcept(int accountId) throws SQLException;
    /** Kiểm tra email đã thuộc một tài khoản khác với mã được chỉ định hay chưa. */
    boolean existsByEmailAndExcludeId(String email, int excludeAccountId) throws SQLException;
}
