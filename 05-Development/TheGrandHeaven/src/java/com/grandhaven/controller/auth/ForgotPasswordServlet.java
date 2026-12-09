package com.grandhaven.controller.auth;

import com.grandhaven.dto.response.ForgotPasswordResponse;
import com.grandhaven.service.AccountService;
import com.grandhaven.service.impl.AccountServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * UC — Forgot Password (Step 1): Nhập email, gửi link reset.
 * Layer: Controller
 * Module: 1
 * UC: UC01
 * BR: Không có
 * @author TheGrandHaven Team
 */
@WebServlet("/auth/forgot-password")
public class ForgotPasswordServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(ForgotPasswordServlet.class.getName());
    private final AccountService accountService = new AccountServiceImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/views/auth/forgot-password.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String email = request.getParameter("email");
        if (email == null || email.isBlank()) {
            request.setAttribute("error", "Vui lòng nhập email.");
            request.getRequestDispatcher("/views/auth/forgot-password.jsp").forward(request, response);
            return;
        }

        try {
            String baseUrl = request.getScheme() + "://" + request.getServerName()
                           + ":" + request.getServerPort()
                           + request.getContextPath();
            ForgotPasswordResponse result = accountService.issuePasswordResetLink(email, baseUrl);

            // Chỉ gửi email forgot password khi tài khoản đã đăng ký và đã xác thực
            switch (result.getStatus()) {
                case UNKNOWN_EMAIL -> {
                    request.setAttribute("error", "Email này chưa được đăng ký tài khoản trong hệ thống.");
                    request.setAttribute("emailValue", email);
                    request.getRequestDispatcher("/views/auth/forgot-password.jsp").forward(request, response);
                    return;
                }
                case NOT_VERIFIED -> {
                    request.setAttribute("error", "Tài khoản của bạn chưa được xác thực email. Vui lòng kiểm tra hộp thư để xác thực trước khi đặt lại mật khẩu.");
                    request.setAttribute("emailValue", email);
                    request.getRequestDispatcher("/views/auth/forgot-password.jsp").forward(request, response);
                    return;
                }
                default -> {
                    request.getSession().setAttribute("devResetLink", result.getResetLink());
                    // SECURITY: không ghi email hay link đặt lại mật khẩu (chứa token) vào log
                    LOGGER.info("UC01: password reset link issued");
                }
            }

            response.sendRedirect(request.getContextPath() + "/auth/forgot-password?sent=true");

        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Forgot password error", e);
            request.setAttribute("error", "Lỗi hệ thống. Vui lòng thử lại.");
            request.getRequestDispatcher("/views/auth/forgot-password.jsp").forward(request, response);
        }
    }
}
