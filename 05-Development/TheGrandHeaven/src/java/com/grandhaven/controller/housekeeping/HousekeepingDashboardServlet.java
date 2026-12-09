package com.grandhaven.controller.housekeeping;

import com.grandhaven.dto.HousekeepingActor;
import com.grandhaven.dto.request.DashboardFilter;
import com.grandhaven.dto.request.StartTaskRequest;
import com.grandhaven.dto.response.DashboardResponse;
import com.grandhaven.exception.BusinessException;
import com.grandhaven.service.HousekeepingService;
import com.grandhaven.service.MaintenanceService;
import com.grandhaven.service.impl.MaintenanceServiceImpl;
import com.grandhaven.service.impl.HousekeepingServiceFactory;
import com.grandhaven.util.HousekeepingPolicy;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.Collections;

/**
 * ============================================================================
 * SERVLET ĐIỀU PHỐI VÀ GIÁM SÁT DASHBOARD BUỒNG PHÒNG (CONTROLLER LAYER)
 * ============================================================================
 * Layer   : Controller (Servlet)
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC26 (Giám sát điều phối và phân chia tác vụ dọn dẹp buồng phòng)
 * BR      : BR-03 (Phân quyền 2 tầng RBAC: Housekeeper thao tác, Thợ kỹ thuật chỉ xem Read-only),
 *           BR-08 (Quy trình dọn phòng: tiếp nhận -> dọn dẹp -> hoàn tất chuyển trạng thái Clean)
 * Actor   : Nhân viên buồng phòng (Housekeeper), Trưởng bộ phận (Supervisor), Thợ kỹ thuật (Maintenance)
 * 
 * LUỒNG TRUY VẾT:
 *   [Client Browser / Mobile Web]
 *         │  GET /housekeeping/dashboard (Tải toàn bộ Kanban Dashboard 4 làn)
 *         │  GET /housekeeping/dashboard/refresh (AJAX polling tự động cập nhật thẻ công việc)
 *         │  GET /housekeeping/dashboard/export (Xuất file CSV danh sách phòng cần dọn)
 *         │  POST /housekeeping/tasks/start (Nhận phòng dọn -> chuyển trạng thái In-Progress)
 *         │  POST /housekeeping/tasks/skip (Tạm hoãn dọn phòng hôm nay với lý do)
 *         │  POST /housekeeping/tasks/unskip (Hủy tạm hoãn, đưa phòng trở lại hàng đợi)
 *         ▼
 *   HousekeepingDashboardServlet
 *         │  Kiểm tra session HousekeepingActor & phân quyền RBAC (BR-03)
 *         │  Gọi HousekeepingService.getDashboard() / startTask() / skipCleaningToday()
 *         ▼
 *   JSP View (/views/housekeeping/dashboard.jsp hoặc /WEB-INF/views/housekeeping/dashboard-content.jsp)
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Cung cấp bảng điều khiển Kanban trực quan 4 làn công việc (Dashboard Lanes):
 *   1. Việc của tôi (My Tasks): Các villa nhân viên đang trực tiếp phụ trách dọn.
 *   2. Hàng đợi (Queue): Các villa bẩn (Dirty) sẵn sàng để nhân viên nhận việc.
 *   3. Chờ khách trả phòng (Waiting Checkout): Villa có khách sắp check-out trong ngày.
 *   4. Đang khóa bảo trì (Locked): Villa hỏng hóc hoặc bảo trì định kỳ OOO/OOS (BR-09).
 * - Hỗ trợ lọc theo loại villa, phân khu (Zone), và lọc riêng các tác vụ của bản thân.
 * ============================================================================
 * @author Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * @since v1.0
 */
@WebServlet(urlPatterns = {
    "/housekeeping/dashboard", "/housekeeping/dashboard/refresh",
    "/housekeeping/dashboard/export", "/housekeeping/tasks/start",
    "/housekeeping/tasks/skip", "/housekeeping/tasks/unskip"
})
public class HousekeepingDashboardServlet extends HttpServlet {
    private HousekeepingService service;
    private final MaintenanceService maintenanceService = new MaintenanceServiceImpl();

    @Override
    public void init() throws ServletException {
        Object configuredPolicy = getServletContext().getAttribute("housekeepingPolicy");
        HousekeepingPolicy policy = configuredPolicy instanceof HousekeepingPolicy
                ? (HousekeepingPolicy) configuredPolicy : HousekeepingPolicy.defaults();
        service = HousekeepingServiceFactory.create(policy);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            HousekeepingActor actor = HousekeepingWebSupport.requireActor(request, response, false);
            if (actor == null) {
                return;
            }
            HousekeepingWebSupport.provideCsrfToken(request);
            DashboardFilter filter = dashboardFilter(request);
            DashboardResponse dashboard =
                    service.getDashboard(actor, filter);
            if (HousekeepingWebSupport.isMaintenanceStaff(request)) {
                dashboard.setReadOnly(true);
            }
            if (request.getServletPath().endsWith("/export")) {
                exportDashboard(response, dashboard);
                return;
            }
            request.setAttribute("dashboard", dashboard);
            request.setAttribute("dashboardLanes", dashboardLanes(dashboard));
            request.setAttribute("maintenanceQueue", maintenanceService.getQueue(actor, true));
            if (request.getServletPath().endsWith("/refresh")) {
                response.setContentType("text/html;charset=UTF-8");
                response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
                request.getRequestDispatcher(
                        "/WEB-INF/views/housekeeping/dashboard-content.jsp")
                        .forward(request, response);
            } else {
                request.getRequestDispatcher("/views/housekeeping/dashboard.jsp")
                        .forward(request, response);
            }
        } catch (BusinessException exception) {
            HousekeepingWebSupport.renderError(request, response, exception);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            HousekeepingActor actor = HousekeepingWebSupport.requireActor(request, response, true);
            if (actor == null) {
                return;
            }
            HousekeepingWebSupport.requireCsrfToken(request);

            if (request.getServletPath().endsWith("/skip")) {
                Integer villaId = optionalPositiveInt(request.getParameter("villaId"), "villaId");
                if (villaId == null) {
                    throw new BusinessException("M6-001", "Chỉ định villaId hợp lệ", 400);
                }
                String reason = request.getParameter("reason");
                service.skipCleaningToday(actor, villaId, reason);
                response.sendRedirect(request.getContextPath() + "/housekeeping/dashboard?skipped=" + villaId);
                return;
            }

            if (request.getServletPath().endsWith("/unskip")) {
                Integer villaId = optionalPositiveInt(request.getParameter("villaId"), "villaId");
                if (villaId == null) {
                    throw new BusinessException("M6-001", "Chỉ định villaId hợp lệ", 400);
                }
                service.unskipCleaningToday(actor, villaId);
                response.sendRedirect(request.getContextPath() + "/housekeeping/dashboard?unskipped=" + villaId);
                return;
            }

            Integer villaId = optionalPositiveInt(request.getParameter("villaId"), "villaId");
            if (villaId == null) {
                throw new BusinessException("M6-001", "Chỉ định villaId hợp lệ", 400);
            }
            StartTaskRequest startRequest = new StartTaskRequest(villaId);
            int taskId = service.startTask(actor, startRequest).getTaskId();
            response.sendRedirect(request.getContextPath()
                    + "/housekeeping/tasks/detail?taskId=" + taskId);
        } catch (BusinessException exception) {
            HousekeepingWebSupport.renderError(request, response, exception);
        } catch (IllegalArgumentException exception) {
            HousekeepingWebSupport.renderError(request, response,
                    new BusinessException("M6-001", "Dữ liệu không hợp lệ: villaId", 400));
        }
    }

    private Integer optionalPositiveInt(String value, String field) {
        return value == null || value.trim().isEmpty()
                ? null : HousekeepingWebSupport.positiveInt(value, field);
    }

    private DashboardFilter dashboardFilter(HttpServletRequest request) {
        Integer categoryId = optionalPositiveInt(request.getParameter("type"), "type");
        return new DashboardFilter(categoryId, request.getParameter("zone"),
                request.getParameter("scope"));
    }

    private void exportDashboard(HttpServletResponse response, DashboardResponse dashboard)
            throws IOException {
        response.setContentType("text/csv;charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=housekeeping-queue.csv");
        try (PrintWriter writer = response.getWriter()) {
            writer.println("Location,Zone,Type,Priority,Status,Assignee,Due");
            for (DashboardLaneView lane : dashboardLanes(dashboard)) {
                for (com.grandhaven.dto.response.DashboardItem item : lane.getItems()) {
                    String location = "Villa " + (item.getVillaNumber() != null ? item.getVillaNumber() : "");
                    writer.println(csv(location) + ',' + csv(item.getZone()) + ','
                            + csv(String.valueOf(item.getTaskType())) + ','
                            + csv(String.valueOf(item.getPriority())) + ','
                            + csv(item.getCleaningStatus()) + ',' + csv(item.getAssigneeName()) + ','
                            + csv(item.getDueAt() == null ? "" : item.getDueAt().toString()));
                }
            }
        }
    }

    private String csv(String value) {
        String safe = value == null ? "" : value.replace("\"", "\"\"");
        return '"' + safe + '"';
    }

    private java.util.List<DashboardLaneView> dashboardLanes(DashboardResponse dashboard) {
        return Collections.unmodifiableList(Arrays.asList(
                new DashboardLaneView("Việc của tôi", dashboard.getMyTasks()),
                new DashboardLaneView("Hàng đợi", dashboard.getQueue()),
                new DashboardLaneView("Chờ khách trả phòng", dashboard.getWaitingCheckout()),
                new DashboardLaneView("Đang khóa bảo trì", dashboard.getLocked())));
    }
}
