package com.grandhaven.dto.request;

/**
 * DTO dùng cho UC01 — Register Account.
 * Layer: DTO Request
 * Module: 1
 * UC: UC01
 * BR: Không có
 * @author TheGrandHaven Team
 */
public class RegisterRequest {
    private String fullName;
    private String phone;
    private String email;
    private String password;
    private String confirmPassword;
    private boolean termsAccepted;
    private boolean privacyAccepted;

    public boolean isTermsAccepted() { return termsAccepted; }
    public void setTermsAccepted(boolean accepted) { termsAccepted = accepted; }
    public boolean isPrivacyAccepted() { return privacyAccepted; }
    public void setPrivacyAccepted(boolean accepted) { privacyAccepted = accepted; }

    public RegisterRequest() {}

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getConfirmPassword() { return confirmPassword; }
    public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }

    private String baseUrl;
    public String getBaseUrl() { return baseUrl; }
    public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }

    private String continueTo;
    public String getContinueTo() { return continueTo; }
    public void setContinueTo(String continueTo) { this.continueTo = continueTo; }
}
