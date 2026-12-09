package com.grandhaven.dto.request;

/**
 * Dữ liệu gửi từ biểu mẫu đăng nhập.
 *
 * Layer: DTO Request
 * Module: 1
 * UC: UC01
 * BR: Không có
 * @author TheGrandHaven Team
 */
public class LoginRequest {
    private String email;
    private String password;

    public LoginRequest() {}

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
