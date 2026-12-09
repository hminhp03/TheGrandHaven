package com.grandhaven.dto.response;

/**
 * Thông tin tài khoản gửi cho giao diện, không chứa thông tin xác thực.
 *
 * Layer: DTO Response
 * Module: 1
 * UC: UC01, UC02
 * BR: Không có
 * @author TheGrandHaven Team
 */
public class AccountResponse {
    private int accountId;
    private String fullName;
    private String email;
    private String status;
    private String role;
    private String phone;
    
    public AccountResponse() {}

    public int getAccountId() { return accountId; }
    public void setAccountId(int accountId) { this.accountId = accountId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}
