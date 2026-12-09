package com.grandhaven.dto;

/**
 * ============================================================================
 * ĐỐI TƯỢNG PHIÊN NGƯỜI DÙNG ĐĂNG NHẬP HỆ THỐNG (SESSION USER DTO)
 * ============================================================================
 * Layer   : DTO (Data Transfer Object)
 * Module  : Dùng chung toàn hệ thống (Module 1-6)
 * UC      : UC01, UC02 (Tạo phiên), xuyên suốt UC26–UC30 (Tiêu thụ trong Module 6)
 * BR      : BR-03 (Phân quyền tối thiểu RBAC)
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Đại diện cho phiên làm việc an toàn của người dùng (HttpSession) sau khi xác thực.
 * - Tuyệt đối không chứa passwordHash hay dữ liệu bảo mật nhạy cảm.
 * - Cung cấp ID tài khoản, vai trò và thông tin nhân viên cho các Service của Module 6.
 * ============================================================================
 */
public class SessionUser {

    private int accountId;
    private String fullName;
    private String email;
    /** Vai trò: HOUSEKEEPER | RECEPTIONIST | MANAGER | GUEST | SYSTEM. */
    private String role;

    public SessionUser() {}

    public SessionUser(int accountId, String fullName, String email, String role) {
        this.accountId = accountId;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
    }

    public int getAccountId() { return accountId; }
    public void setAccountId(int accountId) { this.accountId = accountId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    /** BR-08: HOUSEKEEPER được nhận và hoàn tất việc dọn. */
    public boolean isHousekeeper() { return "HOUSEKEEPER".equalsIgnoreCase(role); }

    /** MANAGER có toàn quyền xem và resolve bảo trì. */
    public boolean isManager() { return "MANAGER".equalsIgnoreCase(role); }

    /** RECEPTIONIST chỉ xem dashboard (readOnly). */
    public boolean isReceptionist() { return "RECEPTIONIST".equalsIgnoreCase(role); }

    /** True nếu có thể xem dashboard (HOUSEKEEPER | RECEPTIONIST | MANAGER). */
    public boolean canViewHousekeeping() {
        return isHousekeeper() || isReceptionist() || isManager();
    }

    /** True nếu có thể nhận việc dọn phòng (HOUSEKEEPER | MANAGER). */
    public boolean canClaimTask() {
        return isHousekeeper() || isManager();
    }
}
