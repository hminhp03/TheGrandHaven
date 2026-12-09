package com.grandhaven.controller.admin;

import com.grandhaven.dto.response.StaffAccountDto;
import com.grandhaven.service.StaffService;
import com.grandhaven.service.impl.StaffServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

/**
 * Controller for Admin Overview Dashboard.
 * AuthFilter (web.xml) đã đảm bảo chỉ ADMIN/MANAGER đến được đây — BR-03.
 *
 * Layer: Controller
 * Module: 1
 * UC: UC03, UC04
 * BR: BR-03
 * @author TheGrandHaven Team
 */
@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends HttpServlet {

    private final StaffService staffService = new StaffServiceImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // AuthFilter đã chặn nếu chưa login hoặc không có quyền.
        // Double-check theo BR-03 để đảm bảo không bị bypass.
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("accountId") == null) {
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return;
        }
        String roleStr = (String) session.getAttribute("role");
        if (roleStr == null || (!roleStr.equalsIgnoreCase("ADMIN") && !roleStr.equalsIgnoreCase("MANAGER"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền truy cập trang quản trị.");
            return;
        }

        // Load staff summary metrics
        try {
            List<StaffAccountDto> allStaff = staffService.searchStaff(null, null, null);
            long totalStaff = allStaff.size();
            long activeStaff = allStaff.stream().filter(StaffAccountDto::isActive).count();
            request.setAttribute("totalStaff", totalStaff);
            request.setAttribute("activeStaff", activeStaff);
            request.setAttribute("inactiveStaff", totalStaff - activeStaff);
            request.setAttribute("accessReviewStaff", allStaff);
        } catch (Exception e) {
            // Non-critical: dashboard still loads without stats
            request.setAttribute("totalStaff", "—");
            request.setAttribute("activeStaff", "—");
            request.setAttribute("inactiveStaff", "—");
            request.setAttribute("accessReviewError", true);
        }

        request.getRequestDispatcher("/views/admin/dashboard.jsp").forward(request, response);
    }
}
