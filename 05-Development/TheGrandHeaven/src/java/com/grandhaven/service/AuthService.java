// Interface — khai báo các thao tác
package com.grandhaven.service;

import com.grandhaven.dto.request.LoginRequest;
import com.grandhaven.dto.request.RegisterRequest;
import com.grandhaven.dto.response.AccountResponse;

/**
 * Giao diện dịch vụ xác thực tài khoản.
 *
 * Layer: Service
 * Module: 1
 * UC: UC01, UC02
 * BR: Không có
 * @author TheGrandHaven Team
 */
public interface AuthService {
    AccountResponse register(RegisterRequest request) throws Exception;
    boolean verifyOtp(String email, String otpCode) throws Exception;
    void resendOtp(String email, String baseUrl) throws Exception;
    boolean verifyEmail(String token) throws Exception;
    AccountResponse login(LoginRequest request) throws Exception;
    int ensureGuestProfile(int accountId) throws Exception;
    void logout(String sessionId) throws Exception;
}
