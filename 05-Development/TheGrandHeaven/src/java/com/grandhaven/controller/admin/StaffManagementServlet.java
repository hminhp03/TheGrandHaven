package com.grandhaven.controller.admin;

import com.grandhaven.constant.RoleName;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Controller quản lý nhân viên và gán vai trò (UC03).
 *
 * Layer: Controller
 * Module: 1
 * UC: UC03
 * BR: BR-03
 * @author TheGrandHaven Team
 */
@WebServlet({"/admin/staff", "/admin/staff/save", "/admin/staff/toggle"})
public class StaffManagementServlet extends HttpServlet {

    private final StaffService staffService = new StaffServiceImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("accountId") == null) {
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return;
        }

        // BR-03: Chỉ cho phép Admin hoặc Manager thực hiện thao tác.
        String roleStr = (String) session.getAttribute("role");
        if (roleStr == null || (!roleStr.equalsIgnoreCase("ADMIN") && !roleStr.equalsIgnoreCase("MANAGER"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền truy cập trang quản lý nhân viên.");
            return;
        }

        String requestedRole = request.getParameter("role");
        String requestedView = request.getParameter("view");
        // UC03: Giữ vai trò dùng để lọc khi hiển thị lại danh sách nhân viên.



        // UC03: Kết xuất màn hình nghiệp vụ của lễ tân và buồng phòng theo vai trò.



        boolean isOperationalView = ("Receptionist".equalsIgnoreCase(requestedRole)
                || "Housekeeper".equalsIgnoreCase(requestedRole)
                || "Chef".equalsIgnoreCase(requestedRole)
                || "Spa Therapist".equalsIgnoreCase(requestedRole)
                || "F&B Staff".equalsIgnoreCase(requestedRole))
                && requestedView != null
                && !requestedView.trim().isEmpty()
                && !"staff".equalsIgnoreCase(requestedView);
        if (isOperationalView) {
            request.getRequestDispatcher("/views/admin/staff-management.jsp").forward(request, response);
            return;
        }

        try {
            String roleFilter = request.getParameter("role");
            String statusParam = request.getParameter("status");
            String query = request.getParameter("q");

            Boolean isActive = null;
            if ("active".equalsIgnoreCase(statusParam)) isActive = true;
            else if ("inactive".equalsIgnoreCase(statusParam)) isActive = false;

            String period = request.getParameter("period");
            if (period == null || period.trim().isEmpty()) {
                period = "today";
            }
            request.setAttribute("selectedPeriod", period);

            List<StaffAccountDto> staffList = staffService.searchStaff(roleFilter, isActive, query);
            request.setAttribute("staffList", staffList);


            int total = staffList.size();
            long therapists = staffList.stream().filter(s -> s.getRoleName() != null && s.getRoleName().toLowerCase().contains("therapist")).count();
            long chefs = staffList.stream().filter(s -> s.getRoleName() != null && s.getRoleName().toLowerCase().contains("chef")).count();
            long receptionists = staffList.stream().filter(s -> s.getRoleName() != null && s.getRoleName().toLowerCase().contains("receptionist")).count();
            long housekeepers = staffList.stream().filter(s -> s.getRoleName() != null && s.getRoleName().toLowerCase().contains("housekeep")).count();
            long activeCount = staffList.stream().filter(StaffAccountDto::isActive).count();

            request.setAttribute("metricTotal", total);
            request.setAttribute("metricTherapists", therapists);
            request.setAttribute("metricChefs", chefs);
            request.setAttribute("metricReceptionists", receptionists);
            request.setAttribute("metricHousekeepers", housekeepers);
            request.setAttribute("metricActive", activeCount);


            populateRoleOverview(request, roleFilter, period);

            request.getRequestDispatcher("/views/admin/staff-management.jsp").forward(request, response);
        } catch (Exception e) {
            request.setAttribute("error", "Lỗi tải danh sách nhân viên: " + e.getMessage());
            request.getRequestDispatcher("/views/admin/staff-management.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("accountId") == null) {
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return;
        }

        int operatorId = (int) session.getAttribute("accountId");
        String path = request.getServletPath();

        String operatorRole = String.valueOf(session.getAttribute("role"));
        if (!"Admin".equalsIgnoreCase(operatorRole) && !"Manager".equalsIgnoreCase(operatorRole)) {
            response.sendError(403);
            return;
        }
        if (session.getAttribute("csrfToken") == null
                || !session.getAttribute("csrfToken").equals(request.getParameter("_csrf"))) {
            response.sendError(403);
            return;
        }

        try {
            if ("/admin/staff/toggle".equals(path)) {
                int targetId = Integer.parseInt(request.getParameter("targetId"));
                boolean newStatus = Boolean.parseBoolean(request.getParameter("isActive"));
                // Module 3 (gói B): khoá therapist còn buổi spa sắp tới → cảnh báo kèm danh sách, Admin xác nhận
                // lần hai mới khoá (không chặn hẳn). Buổi không tự huỷ: Admin đổi người / huỷ ở màn spa.
                if (!newStatus && !"1".equals(request.getParameter("confirmSpa"))) {
                    List<com.grandhaven.dto.response.TherapistSessionResponse> upcoming =
                            com.grandhaven.controller.spa.SpaComponents.get(getServletContext()).therapist()
                                    .findUpcomingForTherapist(targetId);
                    if (!upcoming.isEmpty()) {
                        request.setAttribute("spaWarnTargetId", targetId);
                        request.setAttribute("spaWarnName", upcoming.get(0).getTherapistName());
                        request.setAttribute("spaWarnSessions", upcoming);
                        doGet(request, response);
                        return;
                    }
                }
                staffService.toggleStaffStatus(targetId, newStatus, operatorId);
                response.sendRedirect(request.getContextPath() + "/admin/staff?message=status_updated");
                return;
            }


            String accountIdParam = request.getParameter("accountId");
            String fullName = request.getParameter("fullName");
            String email = request.getParameter("email");
            String phone = request.getParameter("phone");
            String roleName = request.getParameter("roleName");

            if (accountIdParam != null && !accountIdParam.trim().isEmpty() && !accountIdParam.equals("0")) {
                int accountId = Integer.parseInt(accountIdParam.trim());
                staffService.updateStaff(accountId, fullName, email, phone, roleName, operatorId);
                // Servlet phân nhánh thêm hay sửa
                response.sendRedirect(request.getContextPath() + "/admin/staff?message=staff_updated");
            } else {
                staffService.createStaff(fullName, email, phone, roleName, operatorId);
                response.sendRedirect(request.getContextPath() + "/admin/staff?message=staff_created");
            }

        } catch (IllegalArgumentException | IllegalStateException e) {
            request.setAttribute("error", e.getMessage());
            doGet(request, response);
        } catch (Exception e) {
            request.setAttribute("error", "Lỗi xử lý tài khoản nhân viên: " + e.getMessage());
            doGet(request, response);
        }
    }

    private void populateRoleOverview(HttpServletRequest request, String roleFilter, String period) {
        if (roleFilter == null || roleFilter.trim().isEmpty() || "ALL".equalsIgnoreCase(roleFilter)) {
            return;
        }

        boolean isMonth = "month".equalsIgnoreCase(period);
        request.setAttribute("currentPeriod", isMonth ? "month" : "today");

        if (roleFilter.equalsIgnoreCase("Receptionist")) {
            request.setAttribute("roleOverviewTitle", "Tổng quan Quản lý Nghiệp vụ Lễ tân (Receptionists)");
            request.setAttribute("roleOverviewDesc", "Admin theo dõi đội ngũ lễ tân, ca làm và lịch sử vận hành; có thể cập nhật thông tin, trạng thái tài khoản, phạm vi quyền và phân ca khi chức năng này được triển khai.");

            List<Map<String, String>> caps = new ArrayList<>();
            caps.add(Map.of("title", "Nhân sự & ca làm", "desc", "Xem danh sách lễ tân, ca làm và trạng thái nhận việc của từng nhân viên.", "icon", "reception"));
            caps.add(Map.of("title", "Lịch sử vận hành", "desc", "Theo dõi các lần check-in, check-out, phân villa và xử lý thanh toán do lễ tân thực hiện.", "icon", "villa"));
            caps.add(Map.of("title", "Quyền & trạng thái tài khoản", "desc", "Cập nhật hồ sơ nhân viên, kích hoạt/vô hiệu hóa tài khoản và giới hạn phạm vi quyền lễ tân.", "icon", "residence"));
            caps.add(Map.of("title", "Điều phối ca trực", "desc", "Phân ca cho lễ tân khi nhóm triển khai chức năng quản lý ca làm.", "icon", "folio"));
            request.setAttribute("roleCapabilities", caps);

            long[] kpi = staffService.getReceptionKpis(isMonth);
            long checkIns = kpi[0];
            long checkOuts = kpi[1];
            long occupiedVillas = kpi[2];
            long cleanVillas = kpi[3];

            request.setAttribute("kpi1_title", "Lượt Check-in");
            request.setAttribute("kpi1_val", checkIns);
            request.setAttribute("kpi1_sub", isMonth ? "Tổng trong tháng này" : "Đã hoàn tất hôm nay");

            request.setAttribute("kpi2_title", "Lượt Check-out");
            request.setAttribute("kpi2_val", checkOuts);
            request.setAttribute("kpi2_sub", isMonth ? "Tổng trong tháng này" : "Đã trả phòng hôm nay");

            request.setAttribute("kpi3_title", "Biệt thự Đang ở");
            request.setAttribute("kpi3_val", occupiedVillas + " Villas");
            request.setAttribute("kpi3_sub", "Khách đang lưu trú");

            request.setAttribute("kpi4_title", "Biệt thự Sẵn sàng");
            request.setAttribute("kpi4_val", cleanVillas + " Villas");
            request.setAttribute("kpi4_sub", "Đã dọn sạch & sẵn sàng đón khách");

        } else if (roleFilter.equalsIgnoreCase("Housekeeper")) {
            request.setAttribute("roleOverviewTitle", "Tổng quan Quản lý Nghiệp vụ Buồng phòng (Housekeepers)");
            request.setAttribute("roleOverviewDesc", "Admin theo dõi nhân viên buồng phòng, villa và nhiệm vụ được giao; có thể điều phối, chuyển nhiệm vụ, đặt mức ưu tiên và theo dõi việc chưa hoàn thành.");

            List<Map<String, String>> caps = new ArrayList<>();
            caps.add(Map.of("title", "Nhiệm vụ villa & phòng spa", "desc", "Xem villa/phòng spa và trạng thái dọn dẹp được giao cho từng nhân viên.", "icon", "cleaning"));
            caps.add(Map.of("title", "Phân công & chuyển nhiệm vụ", "desc", "Giao hoặc chuyển nhiệm vụ giữa nhân viên, đồng thời điều chỉnh mức ưu tiên.", "icon", "spa"));
            caps.add(Map.of("title", "Theo dõi tiến độ", "desc", "Theo dõi các việc Pending, In Progress, Completed và các nhiệm vụ chưa hoàn thành.", "icon", "laundry"));
            caps.add(Map.of("title", "Minibar & giặt là", "desc", "Xem các lần ghi nhận minibar và phiếu laundry liên quan đến nhiệm vụ buồng phòng.", "icon", "minibar"));
            caps.add(Map.of("title", "Báo cáo hư hỏng", "desc", "Theo dõi sự cố bảo trì được ghi nhận trong quá trình dọn phòng.", "icon", "maintenance"));
            request.setAttribute("roleCapabilities", caps);

            long[] kpi = staffService.getHousekeepingKpis(isMonth);
            long cleanedCount = kpi[0];
            long dirtyCount = kpi[1];
            long laundryCount = kpi[2];
            long maintenanceCount = kpi[3];

            request.setAttribute("kpi1_title", "Phòng đã Dọn sạch");
            request.setAttribute("kpi1_val", cleanedCount + " lượt");
            request.setAttribute("kpi1_sub", isMonth ? "Hoàn thành trong tháng" : "Đã hoàn thành hôm nay");

            request.setAttribute("kpi2_title", "Phòng đang Chờ dọn");
            request.setAttribute("kpi2_val", dirtyCount + " Villas");
            request.setAttribute("kpi2_sub", "Cần xử lý trong ca trực");

            request.setAttribute("kpi3_title", "Phiếu Giặt là");
            request.setAttribute("kpi3_val", laundryCount + " yêu cầu");
            request.setAttribute("kpi3_sub", isMonth ? "Tổng phiếu trong tháng" : "Tiếp nhận trong ngày");

            request.setAttribute("kpi4_title", "Bảo trì & Sự cố");
            request.setAttribute("kpi4_val", maintenanceCount + " phiếu");
            request.setAttribute("kpi4_sub", "Đã xử lý & ghi nhận");

        } else if (roleFilter.toLowerCase().contains("therapist") || roleFilter.toLowerCase().contains("spa")) {
            request.setAttribute("roleOverviewTitle", "Tổng quan Quản lý Nghiệp vụ Spa & Trị liệu (Spa Therapists)");
            request.setAttribute("roleOverviewDesc", "Admin theo dõi kỹ thuật viên, dịch vụ phụ trách, lịch hẹn và số buổi Completed/No-Show; có thể cập nhật chuyên môn, thời gian làm việc và điều phối lịch không trùng.");

            List<Map<String, String>> caps = new ArrayList<>();
            caps.add(Map.of("title", "Hồ sơ & chuyên môn", "desc", "Cập nhật thông tin kỹ thuật viên, dịch vụ có thể thực hiện và thời gian làm việc.", "icon", "massage"));
            caps.add(Map.of("title", "Lịch hẹn được giao", "desc", "Xem lịch hẹn, số buổi Completed/No-Show và khối lượng công việc của từng kỹ thuật viên.", "icon", "health"));
            caps.add(Map.of("title", "Phân công an toàn", "desc", "Phân công hoặc đổi kỹ thuật viên cho lịch hẹn sau khi kiểm tra trùng lịch.", "icon", "schedule"));
            caps.add(Map.of("title", "Giới hạn dữ liệu", "desc", "Admin chỉ quản lý vận hành; ghi chú sức khỏe chi tiết chỉ dành cho kỹ thuật viên được phân công theo BR-03.", "icon", "yoga"));
            request.setAttribute("roleCapabilities", caps);

            long[] kpi = staffService.getSpaKpis(isMonth);
            long sessionsCount = kpi[0];
            long scheduledCount = kpi[1];
            long noShowCount = kpi[2];

            request.setAttribute("kpi1_title", "Ca Trị liệu Hoàn thành");
            request.setAttribute("kpi1_val", sessionsCount + " sessions");
            request.setAttribute("kpi1_sub", isMonth ? "Hoàn thành trong tháng" : "Đã trị liệu hôm nay");

            request.setAttribute("kpi2_title", "Ca Trực Đang / Sắp tới");
            request.setAttribute("kpi2_val", scheduledCount + " lịch hẹn");
            request.setAttribute("kpi2_sub", "Đang trong tiến trình");

            request.setAttribute("kpi3_title", "Kỹ thuật viên được quản lý");
            request.setAttribute("kpi3_val", request.getAttribute("metricTherapists"));
            request.setAttribute("kpi3_sub", "Tài khoản Spa Therapist trong danh sách");

            request.setAttribute("kpi4_title", "No-Show");
            request.setAttribute("kpi4_val", noShowCount + " buổi");
            request.setAttribute("kpi4_sub", isMonth ? "Ghi nhận trong tháng này" : "Ghi nhận hôm nay");

        } else if (roleFilter.equalsIgnoreCase("Chef")) {
            request.setAttribute("roleOverviewTitle", "Tổng quan Quản lý Nghiệp vụ Bếp (Chefs)");
            request.setAttribute("roleOverviewDesc", "Admin theo dõi đầu bếp, đơn bếp và khối lượng công việc; có thể cập nhật thông tin, phân công bếp/đơn, thời gian làm việc và trạng thái nhận việc.");

            List<Map<String, String>> caps = new ArrayList<>();
            caps.add(Map.of("title", "Đơn bếp được giao", "desc", "Xem các đơn theo trạng thái Ordered, Preparing và Ready for Delivery cùng khối lượng công việc.", "icon", "meal"));
            caps.add(Map.of("title", "Phân công bếp", "desc", "Phân công đầu bếp phụ trách khu bếp hoặc đơn món và cập nhật thời gian làm việc.", "icon", "allergy"));
            caps.add(Map.of("title", "Luồng chế biến", "desc", "Chef xử lý chế biến: Ordered → Preparing → Ready for Delivery; F&B Staff tiếp nhận bước giao món.", "icon", "fnb"));
            request.setAttribute("roleCapabilities", caps);

            request.setAttribute("kpi1_title", "Khẩu phần Phục vụ");
            request.setAttribute("kpi1_val", "—");
            request.setAttribute("kpi1_sub", "Sẽ lấy từ đơn được phân công");

            request.setAttribute("kpi2_title", "Hồ sơ Dị ứng Kiểm soát");
            request.setAttribute("kpi2_val", "—");
            request.setAttribute("kpi2_sub", "Chỉ Chef được cấp quyền xem theo BR-03");

            request.setAttribute("kpi3_title", "Đơn F&B Phát sinh");
            request.setAttribute("kpi3_val", "—");
            request.setAttribute("kpi3_sub", "Sẽ lấy từ đơn F&B được giao");

            request.setAttribute("kpi4_title", "Đánh giá Hương vị");
            request.setAttribute("kpi4_val", "—");
            request.setAttribute("kpi4_sub", "Theo dữ liệu đánh giá khi có");
        } else if (roleFilter.toLowerCase().contains("f&b")) {
            request.setAttribute("roleOverviewTitle", "Tổng quan Quản lý Phục vụ (F&B Staff)");
            request.setAttribute("roleOverviewDesc", "Admin theo dõi nhân viên phục vụ, các đơn chờ giao/đã giao và khu vực phục vụ; có thể phân công, chuyển người phụ trách và theo dõi trạng thái nhận việc.");

            List<Map<String, String>> caps = new ArrayList<>();
            caps.add(Map.of("title", "Đơn chờ giao & đã giao", "desc", "Xem các đơn Ready for Delivery và Delivered theo nhân viên phục vụ.", "icon", "meal"));
            caps.add(Map.of("title", "Khu vực phục vụ", "desc", "Quản lý khu vực/biệt thự được giao cho nhân viên phục vụ.", "icon", "fnb"));
            caps.add(Map.of("title", "Điều phối giao món", "desc", "Phân công hoặc chuyển người phụ trách để bảo đảm đơn được giao đúng khách.", "icon", "allergy"));
            request.setAttribute("roleCapabilities", caps);

            request.setAttribute("kpi1_title", "Đơn chờ giao");
            request.setAttribute("kpi1_val", "—");
            request.setAttribute("kpi1_sub", "Sẽ lấy từ đơn Ready for Delivery");
            request.setAttribute("kpi2_title", "Đơn đã giao");
            request.setAttribute("kpi2_val", "—");
            request.setAttribute("kpi2_sub", "Sẽ lấy từ đơn Delivered");
            request.setAttribute("kpi3_title", "Khu vực phục vụ");
            request.setAttribute("kpi3_val", "—");
            request.setAttribute("kpi3_sub", "Theo phân công hiện hành");
            request.setAttribute("kpi4_title", "Trạng thái nhận việc");
            request.setAttribute("kpi4_val", "—");
            request.setAttribute("kpi4_sub", "Theo từng nhân viên phục vụ");
        }
    }
}
