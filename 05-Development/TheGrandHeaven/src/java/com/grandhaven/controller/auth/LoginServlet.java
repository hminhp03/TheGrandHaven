package com.grandhaven.controller.auth;

import com.grandhaven.dto.request.LoginRequest;
import com.grandhaven.dto.response.AccountResponse;
import com.grandhaven.service.AuthService;
import com.grandhaven.service.impl.AuthServiceImpl;
import com.grandhaven.util.BookingContinuation;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * UC01 — Đăng nhập tài khoản.
 *
 * Layer: Controller
 * Module: 1 (authentication handoff for Module 2)
 * UC: UC01
 * BR: BR-03
 * @author TheGrandHaven Team
 */
@WebServlet("/auth/login")
public class LoginServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(LoginServlet.class.getName());

    private final AuthService authService = new AuthServiceImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Lấy tham số continue (trang cần quay lại sau đăng nhập) và làm sạch bằng sanitize (chỉ giữ đường dẫn nằm trong danh sách cho phép).
        String continueTo = BookingContinuation.sanitize(request.getParameter("continue"));
        request.setAttribute("continueTo", continueTo);
        applyPaymentNotice(request);

        if ("deactivated".equals(request.getParameter("error"))) {
            request.setAttribute("error", "Tài khoản của bạn đã bị vô hiệu hóa (Deactivated). Phiên làm việc đã kết thúc.");
        }
        
        request.getRequestDispatcher("/views/auth/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String continueTo = BookingContinuation.sanitize(request.getParameter("continue"));
        applyPaymentNotice(request);
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setEmail(request.getParameter("email"));
        loginRequest.setPassword(request.getParameter("password"));

        try {
            AccountResponse accountResponse = authService.login(loginRequest);
            
            HttpSession oldSession = request.getSession(false);
            if (oldSession != null) {
                // Huỷ session cũ: tránh tấn công cố định session (session fixation).
                // Hủy phiên cũ trước khi tạo phiên đã xác thực để tránh tái sử dụng mã phiên.
                oldSession.invalidate();
            }
            
            HttpSession newSession = request.getSession(true);
            newSession.setMaxInactiveInterval(30 * 60);
            newSession.setAttribute("accountId", accountResponse.getAccountId());
            // lưu role đó vào session
            newSession.setAttribute("role", accountResponse.getRole());
            newSession.setAttribute("user", accountResponse);

            String csrfToken = java.util.UUID.randomUUID().toString();
            newSession.setAttribute("csrfToken", csrfToken);

            String loginRole = accountResponse.getRole();
            boolean isAdminRole = loginRole != null &&
                    (loginRole.equalsIgnoreCase("ADMIN") || loginRole.equalsIgnoreCase("MANAGER"));

            if (!isAdminRole) {
                try {
                    newSession.setAttribute("guestProfileId",
                            authService.ensureGuestProfile(accountResponse.getAccountId()));
                } catch (Exception ex) {
                    LOGGER.log(Level.WARNING, "UC01: could not ensure the guest profile after login", ex);
                }
            }

            String staffRoleParam = request.getParameter("staffRole");
            String userRole = accountResponse.getRole() != null ? accountResponse.getRole().trim() : "";
            if ("Maintenance Staff".equalsIgnoreCase(userRole) || "MAINTENANCE".equalsIgnoreCase(userRole) || "MAINTENANCE_STAFF".equalsIgnoreCase(staffRoleParam)) {
                newSession.setAttribute("staffRole", "MAINTENANCE_STAFF");
            } else if ("housekeeper".equalsIgnoreCase(userRole)) {
                newSession.setAttribute("staffRole", "HOUSEKEEPER");
            }

            // BR-03: chuyển trang theo vai trò.
            // BR-03: Chuyển trang theo vai trò.
            response.sendRedirect(destination(request, accountResponse, continueTo));
        } catch (SecurityException e) {
            String msg = e.getMessage() != null ? e.getMessage() : "";
            if (msg.startsWith("PASSWORD_NOT_SET:")) {
                String accId = msg.substring("PASSWORD_NOT_SET:".length());
                request.setAttribute("showSetPassword", true);
                request.setAttribute("setPasswordAccountId", accId);
                request.setAttribute("error", "Tài khoản này chưa có mật khẩu trong database. Vui lòng nhập mật khẩu vào ô bên dưới để lưu vào database (dạng chữ) và đăng nhập.");
            } else if ("EMAIL_NOT_VERIFIED".equals(msg)) {
                request.setAttribute("error", "Email chưa được xác thực. Vui lòng kiểm tra hộp thư và bấm vào link xác thực.");
                request.setAttribute("showResend", true);
            } else {
                request.setAttribute("error", msg);
            }
            request.setAttribute("emailValue", request.getParameter("email"));
            request.setAttribute("continueTo", continueTo);
            request.getRequestDispatcher("/views/auth/login.jsp").forward(request, response);
        } catch (Exception e) {
            java.util.logging.Logger.getLogger(LoginServlet.class.getName())
                .log(java.util.logging.Level.SEVERE, "Login error", e);
            request.setAttribute("error", "Lỗi hệ thống: " + e.getMessage());
            request.setAttribute("continueTo", continueTo);
            request.getRequestDispatcher("/views/auth/login.jsp").forward(request, response);
        }
    }

    private static void applyPaymentNotice(HttpServletRequest request) {
        String payment = request.getParameter("payment");
        if ("success".equals(payment) || "failed".equals(payment)) {
            request.setAttribute("paymentNotice", payment);
        }
    }

    private static String destination(HttpServletRequest request, AccountResponse account, String continueTo) {
        String role = account.getRole() == null ? "" : account.getRole().trim().toLowerCase();
        boolean guest = "guest".equals(role);
        boolean receptionist = "receptionist".equals(role) || "admin".equals(role);
        boolean admin = "admin".equals(role) || "manager".equals(role);
        boolean maintenance = "maintenance staff".equals(role) || "maintenance".equals(role);

        if (continueTo != null
                && ((guest && (continueTo.startsWith("/booking/") || "/my-bookings".equals(continueTo)))
                || (receptionist && continueTo.startsWith("/reception/"))
                || (admin && continueTo.startsWith("/admin/"))
                || (maintenance && continueTo.startsWith("/housekeeping/maintenance")))) {
            return request.getContextPath() + continueTo;
        }
        if (admin) {
            return request.getContextPath() + "/admin/dashboard";
        }
        if ("receptionist".equals(role)) {
            return request.getContextPath() + "/reception/dashboard";
        }
        if (maintenance) {
            return request.getContextPath() + "/housekeeping/maintenance";
        }
        HttpSession session = request.getSession(false);
        if (session != null && "MAINTENANCE_STAFF".equalsIgnoreCase((String) session.getAttribute("staffRole"))) {
            return request.getContextPath() + "/housekeeping/maintenance";
        }
        if ("housekeeper".equals(role)) {
            return request.getContextPath() + "/housekeeping/dashboard";
        }
        return request.getContextPath() + "/dashboard";
    }
}
