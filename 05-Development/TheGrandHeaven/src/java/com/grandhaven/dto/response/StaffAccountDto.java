package com.grandhaven.dto.response;

import java.time.LocalDateTime;

/**
 * Dữ liệu tài khoản nhân viên dùng cho giao diện UC03.
 *
 * Layer: DTO
 * Module: 1
 * UC: UC03
 * BR: BR-03
 * @author TheGrandHaven Team
 */
public class StaffAccountDto {
    private int accountId;
    private String fullName;
    private String email;
    private String phone;
    private String roleName;
    private boolean active;
    private boolean verified;
    private LocalDateTime createdAt;

    public StaffAccountDto() {}

    public int getAccountId() { return accountId; }
    public void setAccountId(int accountId) { this.accountId = accountId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getRoleName() { return roleName; }
    public void setRoleName(String roleName) { this.roleName = roleName; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public boolean isVerified() { return verified; }

    public void setVerified(boolean verified) { this.verified = verified; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
