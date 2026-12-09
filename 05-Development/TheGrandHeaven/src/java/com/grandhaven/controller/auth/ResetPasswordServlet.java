package com.grandhaven.controller.auth;

import com.grandhaven.constant.ResetTokenStatus;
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
 * UC — Forgot Password (Step 2): Xác nhận token, đặt lại mật khẩu.
 * Layer: Controller
 * Module: 1
 * UC: UC01
 * BR: BR-01 (mật khẩu mới tối thiểu 8 ký tự, BCrypt)
 * @author TheGrandHaven Team
 */
@WebServlet("/auth/reset-password")
public class ResetPasswordServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(ResetPasswordServlet.class.getName());
    private final AccountService accountService = new AccountServiceImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String token = request.getParameter("token");
        if (token == null || token.isBlank()) {
            response.sendRedirect(request.getContextPath() + "/auth/forgot-password");
            return;
        }

        try {
            ResetTokenStatus status = accountService.checkResetToken(token);
            if (status != ResetTokenStatus.VALID) {
                request.setAttribute("error", tokenError(status));
                request.getRequestDispatcher("/views/auth/reset-password.jsp").forward(request, response);
                return;
            }
            request.setAttribute("token", token);
            request.getRequestDispatcher("/views/auth/reset-password.jsp").forward(request, response);

        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Reset password GET error", e);
            response.sendRedirect(request.getContextPath() + "/auth/forgot-password");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String token = request.getParameter("token");
        String newPassword = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");

        request.setAttribute("token", token);


        boolean validPassword = newPassword != null
                && newPassword.length() >= 8
                && newPassword.length() <= 32
                && newPassword.matches(".*[A-Z].*")
                && newPassword.matches(".*[a-z].*")
                && newPassword.matches(".*[0-9].*")
                && newPassword.matches(".*[^A-Za-z0-9].*");

        if (!validPassword) {
            request.setAttribute("error", "Mật khẩu phải từ 8–32 ký tự, bao gồm chữ hoa, chữ thường, chữ số và ký tự đặc biệt.");
            request.getRequestDispatcher("/views/auth/reset-password.jsp").forward(request, response);
            return;
        }
        if (!newPassword.equals(confirmPassword)) {
            request.setAttribute("error", "Mật khẩu xác nhận không khớp.");
            request.getRequestDispatcher("/views/auth/reset-password.jsp").forward(request, response);
            return;
        }

        try {
            // BR-03: Dịch vụ kiểm tra lại mã, lưu mật khẩu mới và đánh dấu mã đã dùng.
            ResetTokenStatus status = accountService.resetPassword(token, newPassword);
            if (status != ResetTokenStatus.VALID) {
                request.setAttribute("error", tokenError(status));
                request.getRequestDispatcher("/views/auth/reset-password.jsp").forward(request, response);
                return;
            }

            // Redirect về login với thông báo thành công
            response.sendRedirect(request.getContextPath() + "/auth/login?reset=true");

        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Reset password POST error", e);
            request.setAttribute("error", "L&#7895;i h&#7879; th&#7889;ng. Vui l&ograve;ng th&#7917; l&#7841;i.");
            request.getRequestDispatcher("/views/auth/reset-password.jsp").forward(request, response);
        }
    }

    private static String tokenError(ResetTokenStatus status) {
        return status == ResetTokenStatus.EXPIRED
                ? "Link &#273;&#227; h&#7871;t h&#7841;n. Vui l&ograve;ng y&ecirc;u c&#7847;u g&#7917;i l&#7841;i."
                : "Link kh&ocirc;ng h&#7907;p l&#7879; ho&#7863;c &#273;&#227; &#273;&#432;&#7907;c s&#7917; d&#7909;ng.";
    }
}
