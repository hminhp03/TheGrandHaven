package com.grandhaven.controller.auth;

import com.grandhaven.service.AuthService;
import com.grandhaven.service.impl.AuthServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * UC02 — Xác minh email qua link sau khi đăng ký.
 * Khi user click vào link trong email, servlet này sẽ:
 * 1. Xác thực token
 * 2. Kích hoạt tài khoản (is_verified = true)
 * 3. Tự động đăng nhập (tạo session)
 * 4. Redirect về Homepage
 *
 * Layer: Controller
 * Module: 1
 * UC: UC02
 * BR: BR-03
 * @author TheGrandHaven Team
 */
/** Giữ đường dẫn xác minh cũ để tương thích. */
@WebServlet("/auth/verify-email-legacy")
public class VerifyOtpServlet extends HttpServlet {

    private final AuthService authService = new AuthServiceImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String token = request.getParameter("token");

        if (token == null || token.isBlank()) {
            request.setAttribute("error", "Đường link xác nhận không hợp lệ.");
            request.getRequestDispatcher("/views/auth/login.jsp").forward(request, response);
            return;
        }

        try {
            // Xác thực tài khoản
            authService.verifyEmail(token);

            // Redirect về trang Login với thông báo thành công
            response.sendRedirect(request.getContextPath() + "/auth/login?verified=true");

        } catch (Exception e) {
            request.setAttribute("error", e.getMessage());
            request.getRequestDispatcher("/views/auth/login.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
    }
}
