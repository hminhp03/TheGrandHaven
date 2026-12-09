package com.grandhaven.controller.auth;

import com.grandhaven.constant.PasswordChangeStatus;
import com.grandhaven.dto.response.AccountResponse;
import com.grandhaven.service.AccountService;
import com.grandhaven.service.impl.AccountServiceImpl;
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
 * UC01 / UC02 — Cài đặt và tùy chọn tài khoản.
 *
 * Layer: Controller
 * Module: 1
 * UC: UC01, UC02
 * BR: BR-01 (mật khẩu BCrypt)
 * @author TheGrandHaven Team
 */
@WebServlet(urlPatterns = {"/account/settings", "/account", "/profile"})
public class AccountSettingsServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(AccountSettingsServlet.class.getName());

    private final AccountService accountService = new AccountServiceImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return;
        }
        response.setHeader("Cache-Control", "no-store, private");
        if (session.getAttribute("accountPrivacyCsrf") == null) {
            session.setAttribute("accountPrivacyCsrf", java.util.UUID.randomUUID().toString());
        }
        AccountResponse user = null;
        if (session != null) {
            user = (AccountResponse) session.getAttribute("user");
        }

        if (user != null) {
            try {
                AccountResponse account = accountService.getAccountDetails(user.getAccountId());
                if (account != null) {
                    request.setAttribute("accountDetails", account);
                }
            } catch (Exception ex) {
                LOGGER.log(Level.WARNING, "UC01: could not refresh the account settings data", ex);
            }
        }

        request.getRequestDispatcher("/views/auth/account-settings.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return;
        }

        AccountResponse user = (AccountResponse) session.getAttribute("user");
        String action = request.getParameter("action");

        try {
            if (accountService.getAccountDetails(user.getAccountId()) == null) {
                request.setAttribute("error", "Không tìm thấy tài khoản.");
                doGet(request, response);
                return;
            }

            String currentLang = (String) session.getAttribute("lang");
            boolean isVi = "vi".equalsIgnoreCase(currentLang);

            if ("updatePassword".equals(action)) {
                // BR-01: Dịch vụ kiểm tra mật khẩu hiện tại, độ dài và nội dung xác nhận.
                PasswordChangeStatus status = accountService.changePassword(user.getAccountId(),
                        request.getParameter("currentPassword"), request.getParameter("newPassword"),
                        request.getParameter("confirmPassword"));
                if (status != PasswordChangeStatus.SUCCESS) {
                    request.setAttribute("error", passwordError(status, isVi));
                    doGet(request, response);
                    return;
                }
                request.setAttribute("passwordSuccess", true);
                request.setAttribute("message", isVi ? "Cập nhật mật khẩu thành công vào cơ sở dữ liệu!" : "Password successfully updated in database!");
            } else if ("updateContact".equals(action)) {
                String fullNameParam = request.getParameter("fullName");
                String firstName = request.getParameter("firstName");
                String lastName = request.getParameter("lastName");
                String phone = request.getParameter("phone");

                String fullName = "";
                if (fullNameParam != null && !fullNameParam.isBlank()) {
                    fullName = fullNameParam.trim();
                } else if (firstName != null || lastName != null) {
                    fullName = ((firstName != null ? firstName.trim() : "") + " " + (lastName != null ? lastName.trim() : "")).trim();
                }

                accountService.updateContact(user.getAccountId(), fullName, phone);
                if (!fullName.isEmpty()) {
                    user.setFullName(fullName);
                }
                session.setAttribute("user", user);
                request.setAttribute("contactSuccess", true);
                request.setAttribute("message", isVi ? "Cập nhật thông tin liên hệ thành công!" : "Contact details updated successfully!");
            }
        } catch (Exception e) {
            request.setAttribute("error", "Lỗi cập nhật: " + e.getMessage());
        }

        doGet(request, response);
    }

    private static String passwordError(PasswordChangeStatus status, boolean isVi) {
        return switch (status) {
            case CURRENT_REQUIRED -> isVi ? "Vui lòng nhập mật khẩu hiện tại." : "Please enter your current password.";
            case CURRENT_INCORRECT -> isVi ? "Mật khẩu hiện tại không chính xác." : "Current password is incorrect.";
            case NEW_TOO_SHORT, NEW_POLICY_VIOLATION -> isVi
                    ? "Mật khẩu mới phải có 8–32 ký tự, gồm ít nhất một chữ hoa, một chữ thường, một chữ số và một ký tự đặc biệt."
                    : "New password must contain 8–32 characters, including at least one uppercase letter, one lowercase letter, one digit and one special character.";
            case CONFIRM_MISMATCH -> isVi ? "Mật khẩu xác nhận không khớp." : "Confirmation password does not match.";
            default -> "Không tìm thấy tài khoản.";
        };
    }
}
