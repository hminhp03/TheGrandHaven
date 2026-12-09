package com.grandhaven.controller.housekeeping;

import com.grandhaven.dto.HousekeepingActor;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * ============================================================================
 * SERVLET CHUYỂN ĐỔI VAI TRÒ NỘI BỘ BUỒNG PHÒNG ↔ BẢO TRÌ (CONTROLLER LAYER)
 * ============================================================================
 * Layer   : Controller (Servlet)
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC26, UC29
 * BR      : BR-03 (Phân quyền tối thiểu - Role-Based Access Control)
 * Actor   : Nhân viên đa năng sở hữu đồng thời 2 vai trò Housekeeper và Maintenance Staff
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Cho phép nhân viên kỹ thuật hoặc buồng phòng chuyển đổi ngữ cảnh làm việc trong Session
 *   mà không cần đăng xuất (Logout) và đăng nhập lại hệ thống.
 * - Đảm bảo nguyên tắc phân quyền tối thiểu (Least Privilege): Tại mỗi thời điểm, giao diện
 *   chỉ hiển thị quyền hạn và tính năng của đúng vai trò đang kích hoạt.
 * ============================================================================
 * @author Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * @since v1.0
 */
@WebServlet("/housekeeping/switch-role")
public class HousekeepingRoleServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HousekeepingActor actor = HousekeepingWebSupport.requireActor(request, response, false);
        if (actor == null) {
            return;
        }

        // BR-03: Regular staff cannot switch roles arbitrarily; only Managers/Admins can toggle test views.
        if (actor.isHousekeeper()) {
            response.sendRedirect(request.getContextPath() + "/housekeeping/dashboard");
            return;
        }
        if (actor.isMaintenance()) {
            response.sendRedirect(request.getContextPath() + "/housekeeping/maintenance");
            return;
        }

        HttpSession session = request.getSession(false);
        if (session != null && actor.isManager()) {
            String roleParam = request.getParameter("role");
            if ("MAINTENANCE_STAFF".equalsIgnoreCase(roleParam) || "maintenance".equalsIgnoreCase(roleParam)) {
                session.setAttribute("staffRole", "MAINTENANCE_STAFF");
            } else {
                session.setAttribute("staffRole", "HOUSEKEEPER");
            }
        }

        String redirect = request.getParameter("redirect");
        if (redirect != null && (redirect.startsWith("/housekeeping/")
                || (!request.getContextPath().isEmpty() && redirect.startsWith(request.getContextPath() + "/housekeeping/")))) {
            response.sendRedirect(redirect);
            return;
        }

        boolean isMaint = session != null && "MAINTENANCE_STAFF".equalsIgnoreCase((String) session.getAttribute("staffRole"));
        if (isMaint) {
            response.sendRedirect(request.getContextPath() + "/housekeeping/maintenance");
        } else {
            response.sendRedirect(request.getContextPath() + "/housekeeping/dashboard");
        }
    }
}
