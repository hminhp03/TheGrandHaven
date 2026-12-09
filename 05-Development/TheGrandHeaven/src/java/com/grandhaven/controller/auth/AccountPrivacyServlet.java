package com.grandhaven.controller.auth;

import com.grandhaven.dto.response.AccountDataResponse;
import com.grandhaven.dto.response.AccountResponse;
import com.grandhaven.service.AccountPrivacyService;
import com.grandhaven.service.impl.AccountPrivacyServiceImpl;
import com.grandhaven.util.AccountDataPdf;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Nhận POST để xuất thông tin cá nhân hoặc xóa tài khoản đã xác nhận.
 *
 * Layer: Controller. Module: 1. UC: UC01, UC05. BR: BR-03, BR-04, BR-05.
 * @author TheGrandHaven Team
 */
@WebServlet("/account/privacy")
public class AccountPrivacyServlet extends HttpServlet {
    private final AccountPrivacyService service;

    public AccountPrivacyServlet() { this(new AccountPrivacyServiceImpl()); }

    public AccountPrivacyServlet(AccountPrivacyService service) { this.service = service; }

    @Override
    // Đọc hiểu: Xử lý xuất hoặc xóa dữ liệu bằng danh tính lấy từ phiên đăng nhập.
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setHeader("Cache-Control", "no-store, private");
        response.setHeader("X-Content-Type-Options", "nosniff");
        HttpSession session = request.getSession(false);
        if (session == null || !(session.getAttribute("user") instanceof AccountResponse)) {
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return;
        }
        // BR-03: Lấy mã tài khoản từ phiên đã xác thực thay vì dữ liệu gửi lên.
        AccountResponse user = (AccountResponse) session.getAttribute("user");
        Object token = session.getAttribute("accountPrivacyCsrf");
        if (!(token instanceof String) || !token.equals(request.getParameter("csrfToken"))) {
            response.sendError(403);
            return;
        }
        String action = request.getParameter("action");
        if (!"export".equals(action) && !"delete".equals(action)) {
            response.sendError(400);
            return;
        }
        boolean vi = "vi".equalsIgnoreCase(String.valueOf(session.getAttribute("lang")));
        Long lockedUntil = (Long) session.getAttribute("privacyLockedUntil");
        if (lockedUntil != null && lockedUntil > System.currentTimeMillis()) {
            fail(request, response, vi ? "Quá nhiều lần xác nhận sai. Vui lòng thử lại sau 5 phút."
                    : "Too many incorrect confirmations. Please try again in 5 minutes.");
            return;
        }
        try {
            if ("export".equals(action)) {
                AccountDataResponse data = service.exportData(user.getAccountId(), request.getParameter("password"));
                session.removeAttribute("privacyFailures");
                byte[] pdf = AccountDataPdf.render(data.getJson(), vi ? "vi" : "en");
                response.setContentType("application/pdf");
                response.setHeader("Content-Disposition", "attachment; filename=\"grand-haven-account-data.pdf\"");
                response.setContentLength(pdf.length);
                response.getOutputStream().write(pdf);
            } else {
                // BR-04: Ô xác nhận mặc định để trống. Dịch vụ kiểm tra lại khi gửi.
                service.deleteAccount(user.getAccountId(), request.getParameter("password"),
                        "yes".equals(request.getParameter("confirmed")));
                String lang = String.valueOf(session.getAttribute("lang"));
                session.invalidate();
                HttpSession next = request.getSession(true);
                next.setAttribute("lang", lang);
                next.setAttribute("accountDeleted", true);
                response.sendRedirect(request.getContextPath() + "/auth/login");
            }
        } catch (IllegalArgumentException e) {
            String message;
            switch (e.getMessage()) {
                case "CONFIRM_REQUIRED":
                    message = vi ? "Vui lòng tích ô xác nhận xóa tài khoản." : "Please check the account deletion confirmation.";
                    break;
                case "STAFF_ACCOUNT":
                    message = vi ? "Tài khoản nhân viên cần được quản trị viên xử lý, không thể tự xóa."
                            : "Staff accounts must be managed by an administrator and cannot be deleted here.";
                    break;
                case "OUTSTANDING_STAY":
                    message = vi ? "Chưa thể xóa: bạn còn đặt phòng đang xử lý, kỳ lưu trú chưa kết thúc hoặc khoản chưa quyết toán."
                            : "Deletion is blocked by an active booking, unfinished stay or unsettled payment.";
                    break;
                default:
                    Integer failures = (Integer) session.getAttribute("privacyFailures");
                    int count = failures == null ? 1 : failures + 1;
                    session.setAttribute("privacyFailures", count);
                    if (count >= 5) {
                        session.setAttribute("privacyLockedUntil", System.currentTimeMillis() + 300_000L);
                        session.removeAttribute("privacyFailures");
                    }
                    message = vi ? "Mật khẩu xác nhận không chính xác. Nếu chưa có mật khẩu, hãy đặt lại qua email."
                            : "The confirmation password is incorrect. If you have no password, reset it by email first.";
                    break;
            }
            fail(request, response, message);
        } catch (Exception e) {

            fail(request, response, vi ? "Không thể hoàn tất thao tác. Vui lòng thử lại sau."
                    : "The operation could not be completed. Please try again later.");
        }
    }

    private void fail(HttpServletRequest request, HttpServletResponse response, String message)
            throws ServletException, IOException {
        request.setAttribute("error", message);
        request.getRequestDispatcher("/views/auth/account-settings.jsp").forward(request, response);
    }
}
