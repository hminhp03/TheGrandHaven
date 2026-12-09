package com.grandhaven.controller.dashboard;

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
 * Controller điều hướng Dashboard theo Role của tài khoản đăng nhập.
 * Layer: Controller
 * Module: 1 + 2 (merged)
 * UC: N/A
 * BR: BR-03 (chấm dứt phiên nếu tài khoản bị Deactivate)
 * @author TheGrandHaven Team (merged: Module 1 + Module 2)
 */
@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(DashboardServlet.class.getName());

    private final AccountService accountService = new AccountServiceImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return;
        }

        // BR-03 (Module 1): Chấm dứt phiên làm việc nếu tài khoản đã bị Deactivate trong DB
        Integer accId = (Integer) session.getAttribute("accountId");
        if (accId != null) {
            try {
                if (!accountService.isAccountActive(accId)) {
                    session.invalidate();
                    response.sendRedirect(request.getContextPath() + "/auth/login?error=deactivated");
                    return;
                }
            } catch (Exception ex) {
                LOGGER.log(Level.WARNING, "Dashboard: could not load the guest profile", ex);
            }
        }

        String role = (String) session.getAttribute("role");
        if (role == null && session.getAttribute("user") instanceof AccountResponse) {
            role = ((AccountResponse) session.getAttribute("user")).getRole();
        }

        if (role != null) {
            String roleLower = role.toLowerCase().trim();
            if (roleLower.contains("therapist") || roleLower.contains("spa")) {
                // Module 3: therapist's own schedule replaces the static demo dashboard
                response.sendRedirect(request.getContextPath() + "/spa/therapist/schedule");
                return;
            } else if (roleLower.contains("reception")) {
                // Module 2: redirect to real reception dashboard (UC08)
                response.sendRedirect(request.getContextPath() + "/reception/dashboard");
                return;
            } else if (roleLower.contains("chef") || roleLower.contains("f&b")) {
                // Module 4: bảng điều phối bếp — Chef nấu, F&B Staff mang món tới villa (spec M4 §0.7)
                response.sendRedirect(request.getContextPath() + "/fnb/chef/dashboard");
                return;
            } else if (roleLower.contains("housekeep")) {
                // Module 6: housekeeping task dashboard (UC26)
                response.sendRedirect(request.getContextPath() + "/housekeeping/dashboard");
                return;
            } else if (roleLower.contains("admin") || roleLower.contains("manager")
                    || roleLower.contains("system")) {
                // Module 1: redirect to admin dashboard
                response.sendRedirect(request.getContextPath() + "/admin/dashboard");
                return;
            }
        }

        // Mặc định hoặc role Guest
        request.getRequestDispatcher("/views/dashboard.jsp").forward(request, response);
    }
}
