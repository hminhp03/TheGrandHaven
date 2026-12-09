package com.grandhaven.controller.housekeeping;

import com.grandhaven.dto.HousekeepingActor;
import com.grandhaven.dto.request.CompleteTaskRequest;
import com.grandhaven.dto.request.DashboardFilter;
import com.grandhaven.dto.response.DashboardItem;
import com.grandhaven.dto.response.DashboardResponse;
import com.grandhaven.exception.BusinessException;
import com.grandhaven.service.HousekeepingService;
import com.grandhaven.service.MaintenanceService;
import com.grandhaven.service.impl.HousekeepingServiceFactory;
import com.grandhaven.service.impl.MaintenanceServiceImpl;
import com.grandhaven.util.HousekeepingPolicy;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * ============================================================================
 * SERVLET ĐIỀU PHỐI CHECKLIST VÀ NGHIỆM THU TÁC VỤ DỌN PHÒNG (CONTROLLER LAYER)
 * ============================================================================
 * Layer   : Controller (Servlet)
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC27 (Thực hiện danh mục kiểm tra vệ sinh buồng phòng và xác nhận Clean)
 * BR      : BR-03 (Phân quyền 2 tầng), BR-08 (Thứ tự ưu tiên P1-P4), BR-11 (Bắt buộc hoàn thành 100% Checklist)
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Tiếp nhận yêu cầu xem chi tiết tác vụ dọn phòng được giao cho nhân viên (GET).
 * - Lưu tiến độ kiểm tra (Draft Progress): Nhân viên đã dọn được một số hạng mục và tạm lưu để không mất dữ liệu (POST action=save).
 * - Nghiệm thu hoàn thành tác vụ (Complete Task): Kiểm tra nghiêm ngặt 100% hạng mục checklist đã được tích chọn (BR-11),
 *   cập nhật trạng thái phòng từ Dirty/Cleaning sang CLEAN và đồng bộ thời gian thực sang Lễ tân (POST action=complete).
 * ============================================================================
 */
@WebServlet(urlPatterns = {"/housekeeping/tasks", "/housekeeping/tasks/detail", "/housekeeping/tasks/complete"})
public class CompleteCleaningTaskServlet extends HttpServlet {
    // Dịch vụ nghiệp vụ buồng phòng được khởi tạo thông qua Factory Pattern
    private HousekeepingService service;
    // Dịch vụ nghiệp vụ bảo trì để đối chiếu các phòng đang bị khóa kỹ thuật
    private MaintenanceService maintenanceService;

    /**
     * Vòng đời Servlet: Khởi tạo các Service dependencies dựa trên cấu hình hệ thống
     */
    @Override
    public void init() throws ServletException {
        Object configuredPolicy = getServletContext().getAttribute("housekeepingPolicy");
        HousekeepingPolicy policy = configuredPolicy instanceof HousekeepingPolicy
                ? (HousekeepingPolicy) configuredPolicy : HousekeepingPolicy.defaults();
        service = HousekeepingServiceFactory.create(policy);
        maintenanceService = new MaintenanceServiceImpl();
    }

    /**
     * Xử lý yêu cầu HTTP GET: Tải thông tin chi tiết tác vụ, danh mục checklist và danh sách hàng đợi
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            // Bước 1: Xác thực người dùng và kiểm tra quyền đọc dữ liệu
            HousekeepingActor actor = HousekeepingWebSupport.requireActor(request, response, false);
            if (actor == null) {
                return;
            }
            // Bước 2: Sinh mã bảo mật CSRF Token
            HousekeepingWebSupport.provideCsrfToken(request);

            // Bước 3: Lấy bộ lọc từ HTTP query params (loại phòng, khu vực...) và tải dữ liệu Dashboard
            DashboardFilter filter = dashboardFilter(request);
            DashboardResponse dashboard = service.getDashboard(actor, filter);
            
            // Nếu là kỹ thuật viên bảo trì truy cập thì chỉ cho phép ở chế độ xem (Read-only)
            if (HousekeepingWebSupport.isMaintenanceStaff(request)) {
                dashboard.setReadOnly(true);
            }
            request.setAttribute("dashboard", dashboard);
            request.setAttribute("dashboardLanes", dashboardLanes(dashboard));

            // Tải danh sách các phòng đang trong hàng đợi bảo trì để nhân viên buồng phòng nắm thông tin
            request.setAttribute("maintenanceQueue", maintenanceService.getQueue(actor, true));

            // Tải lịch sử các villa đã hoàn thành dọn dẹp trong vòng 7 ngày gần nhất
            request.setAttribute("cleaningHistory", service.getCleanedVillasHistory(actor, 7));

            // BR-08: Lấy danh sách tác vụ đã được hệ thống sắp xếp tự động theo mức độ ưu tiên từ cao xuống thấp (P1 -> P2 -> P3 -> P4)
            List<DashboardItem> priorityOrderedTasks = dashboard.getPriorityOrderedQueue();
            request.setAttribute("priorityOrderedTasks", priorityOrderedTasks);

            // Bước 4: Xác định taskId cần hiển thị chi tiết
            Integer taskId = optionalPositiveInt(request.getParameter("taskId"), "taskId");
            if (taskId == null) {
                // Nếu người dùng không truyền taskId cụ thể -> Tự động chọn tác vụ đầu tiên có độ ưu tiên cao nhất trong hàng đợi
                for (DashboardItem item : priorityOrderedTasks) {
                    if (item.getTaskId() != null && item.getTaskId() > 0) {
                        taskId = item.getTaskId();
                        break;
                    }
                }
            }

            // Bước 5: Gọi Service lấy chi tiết tác vụ bao gồm: Thông tin phòng, loại dọn dẹp, danh sách checklist và các mục đã tích
            if (taskId != null) {
                try {
                    request.setAttribute("task", service.getTaskDetail(actor, taskId));
                } catch (BusinessException ex) {
                    // Phòng có thể đã hoàn thành xong hoặc người dùng không có quyền truy cập
                    request.setAttribute("taskError", ex.getMessage());
                }
            }

            // Chuyển tiếp sang trang JSP hiển thị màn hình làm việc checklist dọn phòng
            request.getRequestDispatcher("/views/housekeeping/cleaning-task-detail.jsp")
                    .forward(request, response);
        } catch (BusinessException exception) {
            HousekeepingWebSupport.renderError(request, response, exception);
        }
    }

    /**
     * Xử lý yêu cầu HTTP POST: Tiếp nhận hành động Lưu tiến độ dọn phòng hoặc Nghiệm thu hoàn thành phòng sạch
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int taskId = 0;
        try {
            // Bước 1: Xác thực người dùng và kiểm tra quyền GHI dữ liệu buồng phòng
            HousekeepingActor actor = HousekeepingWebSupport.requireActor(request, response, true);
            if (actor == null) {
                return;
            }
            // Bước 2: Kiểm tra CSRF Token bắt buộc
            HousekeepingWebSupport.requireCsrfToken(request);

            // Bước 3: Lấy mã tác vụ dọn phòng từ form
            taskId = HousekeepingWebSupport.positiveInt(
                    request.getParameter("taskId"), "taskId");
            
            // Bước 4: Lấy danh sách các mã hạng mục checklist mà nhân viên đã tích chọn (ví dụ: BED_LINEN, BATHROOM_DISINFECT...)
            String[] values = request.getParameterValues("checked");
            Set<String> checked = new LinkedHashSet<>();
            if (values != null) {
                for (String value : values) {
                    if (value != null && !value.isBlank()) {
                        checked.add(value.trim());
                    }
                }
            }

            // Lấy ghi chú bàn giao (nếu có) và hành động người dùng yêu cầu
            String note = request.getParameter("note");
            String action = request.getParameter("action");

            // ========================================================================
            // TRƯỜNG HỢP 1: LƯU TIẾN ĐỘ DỌN DẸP (action = save hoặc save_progress)
            // ========================================================================
            if ("save".equalsIgnoreCase(action) || "save_progress".equalsIgnoreCase(action)) {
                // Gọi Service lưu tạm các mục đã hoàn thành vào cơ sở dữ liệu (chưa đổi trạng thái phòng sang Clean)
                service.saveTaskProgress(actor, new CompleteTaskRequest(taskId, checked, note));
                
                // PRG: Chuyển hướng người dùng về trang chi tiết kèm thông báo số lượng mục đã lưu thành công
                response.sendRedirect(request.getContextPath()
                        + "/housekeeping/tasks?taskId=" + taskId + "&saved=true&savedCount=" + checked.size());
                return;
            }

            // ========================================================================
            // TRƯỜNG HỢP 2: NGHIỆM THU HOÀN THÀNH TÁC VỤ DỌN PHÒNG (action = complete)
            // ========================================================================
            // BR-11: Tầng Service sẽ kiểm tra bắt buộc 100% hạng mục checklist phải được tích chọn đầy đủ
            // Sau khi kiểm tra thành công: Cập nhật task status = COMPLETED, villa housekeeping_status = CLEAN,
            // ghi log kiểm toán (audit log) và đồng bộ trạng thái phòng sẵn sàng đón khách cho Lễ tân
            service.completeTask(actor, new CompleteTaskRequest(taskId, checked, note));

            // PRG: Chuyển hướng thông báo hoàn tất tác vụ
            response.sendRedirect(request.getContextPath()
                    + "/housekeeping/tasks?completed=" + taskId);
        } catch (BusinessException exception) {
            if ("M6-006".equals(exception.getErrorCode()) && taskId > 0) {
                response.sendRedirect(request.getContextPath()
                        + "/housekeeping/tasks/detail?taskId=" + taskId + "&checklistError=1");
                return;
            }
            HousekeepingWebSupport.renderError(request, response, exception);
        } catch (IllegalArgumentException exception) {
            HousekeepingWebSupport.renderError(request, response,
                    new BusinessException("M6-001", "Dữ liệu không hợp lệ: task", 400));
        }
    }

    /** Chuyển đổi tham số số nguyên dương tùy chọn */
    private Integer optionalPositiveInt(String value, String field) {
        return value == null || value.trim().isEmpty()
                ? null : HousekeepingWebSupport.positiveInt(value, field);
    }

    /** Đóng gói các tham số lọc từ HTTP request thành DTO DashboardFilter */
    private DashboardFilter dashboardFilter(HttpServletRequest request) {
        Integer categoryId = optionalPositiveInt(request.getParameter("type"), "type");
        return new DashboardFilter(categoryId, request.getParameter("zone"),
                request.getParameter("scope"));
    }

    /** Phân nhóm hiển thị 4 làn công việc (Kanban Lanes) trên giao diện điều hành */
    private List<DashboardLaneView> dashboardLanes(DashboardResponse dashboard) {
        return Collections.unmodifiableList(Arrays.asList(
                new DashboardLaneView("Việc của tôi", dashboard.getMyTasks()),
                new DashboardLaneView("Hàng đợi", dashboard.getQueue()),
                new DashboardLaneView("Chờ khách trả phòng", dashboard.getWaitingCheckout()),
                new DashboardLaneView("Đang khóa bảo trì", dashboard.getLocked())));
    }
}
