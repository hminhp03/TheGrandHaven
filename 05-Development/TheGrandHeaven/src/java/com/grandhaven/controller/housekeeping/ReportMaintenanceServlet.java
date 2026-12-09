package com.grandhaven.controller.housekeeping;

import com.grandhaven.constant.ImpactLevel;
import com.grandhaven.constant.MaintenanceSeverity;
import com.grandhaven.constant.MaintenanceStatus;
import com.grandhaven.dto.HousekeepingActor;
import com.grandhaven.dto.request.MaintenanceReportRequest;
import com.grandhaven.dto.request.ResolveMaintenanceRequest;
import com.grandhaven.dto.response.MaintenanceTicketResponse;
import com.grandhaven.dto.response.MaintenanceVillaOption;
import com.grandhaven.exception.BusinessException;
import com.grandhaven.service.MaintenanceService;
import com.grandhaven.service.impl.MaintenanceServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;

/**
 * ============================================================================
 * SERVLET ĐIỀU PHỐI BÁO CÁO VÀ XỬ LÝ SỰ CỐ BẢO TRÌ (CONTROLLER LAYER)
 * ============================================================================
 * Layer   : Controller (Servlet)
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC29 (Báo cáo sự cố, xếp hàng chờ kỹ thuật và nghiệm thu sửa chữa)
 * BR      : BR-03 (Kiểm soát phân quyền 2 tầng), BR-09 (Chính sách tự động khóa phòng OOO/OOS)
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Tiếp nhận mọi yêu cầu HTTP liên quan đến chu trình bảo trì trang thiết bị resort:
 *   1. Xem danh sách hàng đợi sự cố & lịch sử đã xử lý 7 ngày (GET).
 *   2. Báo cáo sự cố mới và tự động đánh giá tác động khóa phòng (POST /housekeeping/maintenance).
 *   3. Kỹ thuật viên tiếp nhận xử lý sự cố (POST /housekeeping/maintenance/start-work).
 *   4. Kỹ thuật viên hoàn tất sửa chữa, mở khóa phòng và sinh tác vụ dọn phòng (POST /housekeeping/maintenance/resolve).
 * - Đảm bảo tuân thủ kiến trúc phân tầng: Servlet chỉ đóng gói DTO và gọi Service, không gọi DAO.
 * ============================================================================
 */
@WebServlet(urlPatterns = {
    "/housekeeping/maintenance", "/housekeeping/maintenance/new",
    "/housekeeping/maintenance/start-work", "/housekeeping/maintenance/resolve"
})
public class ReportMaintenanceServlet extends HttpServlet {
    // Tiêm phụ thuộc (Dependency) tầng Service xử lý toàn bộ logic nghiệp vụ bảo trì
    private final MaintenanceService service = new MaintenanceServiceImpl();

    /**
     * Xử lý các yêu cầu HTTP GET: Hiển thị danh sách phiếu bảo trì, bộ lọc và form báo cáo
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            // Bước 1: Xác thực người dùng và kiểm tra quyền xem dữ liệu (write = false)
            HousekeepingActor actor = HousekeepingWebSupport.requireActor(request, response, false);
            if (actor == null) {
                return; // Nếu chưa đăng nhập, hàm requireActor đã tự chuyển hướng về /auth/login
            }

            // Bước 2: Khởi tạo mã CSRF Token đẩy vào phiên làm việc để bảo vệ các Form POST tiếp theo
            HousekeepingWebSupport.provideCsrfToken(request);

            // Bước 3: Đọc cờ lọc hiển thị: true = xem tab Lịch sử đã giải quyết, false = tab Sự cố đang mở
            boolean isHistoryView = "true".equalsIgnoreCase(request.getParameter("resolved"));
            request.setAttribute("maintenanceHistory", isHistoryView);

            // Bước 4: Gọi Service lấy toàn bộ danh sách phiếu (bao gồm cả các phiếu đã giải quyết trong 7 ngày gần nhất)
            List<MaintenanceTicketResponse> allTickets = service.getQueue(actor, true);

            // Phân tách danh sách phiếu đang mở (Chờ xử lý hoặc Đang sửa chữa)
            List<MaintenanceTicketResponse> openTickets = allTickets.stream()
                    .filter(t -> t.getStatus() != MaintenanceStatus.RESOLVED)
                    .toList();

            // Phân tách danh sách phiếu đã giải quyết, sắp xếp theo thời gian giải quyết mới nhất lên đầu
            List<MaintenanceTicketResponse> resolvedTickets = allTickets.stream()
                    .filter(t -> t.getStatus() == MaintenanceStatus.RESOLVED)
                    .sorted((a, b) -> {
                        if (a.getResolvedAt() != null && b.getResolvedAt() != null) {
                            return b.getResolvedAt().compareTo(a.getResolvedAt());
                        }
                        return 0;
                    })
                    .toList();

            // Quyết định danh sách vé hiển thị chính trên giao diện tùy theo tab người dùng đang chọn
            List<MaintenanceTicketResponse> displayedTickets = isHistoryView ? allTickets : openTickets;
            request.setAttribute("tickets", displayedTickets);
            request.setAttribute("resolvedTickets", resolvedTickets);

            // Lấy danh sách số hiệu căn phòng (Villa Number) duy nhất để phục vụ dropdown lọc nhanh ở frontend
            List<String> ticketVillaNumbers = (isHistoryView ? allTickets : openTickets).stream()
                    .map(MaintenanceTicketResponse::getVillaNumber)
                    .filter(Objects::nonNull)
                    .distinct()
                    .sorted()
                    .toList();
            request.setAttribute("ticketVillaNumbers", ticketVillaNumbers);

            // Lấy danh sách các Villa sẵn sàng cho việc báo cáo sự cố (dùng cho modal tạo phiếu mới)
            List<MaintenanceVillaOption> villas = service.getVillasForReporting(actor);
            request.setAttribute("villas", villas);

            // Bước 5: Tính toán các chỉ số thống kê (KPIs & Metrics) hiển thị trên thanh Dashboard bảo trì
            long openCount = openTickets.size();                                // Tổng số sự cố đang cần xử lý
            long resolvedCount = resolvedTickets.size();                        // Tổng số sự cố đã giải quyết trong tuần
            // BR-09: Thống kê sự cố khẩn cấp (CRITICAL hoặc MAJOR) cần ưu tiên kỹ thuật đến ngay
            long urgentCount = openTickets.stream().filter(t -> t.getSeverity() == MaintenanceSeverity.CRITICAL || t.getSeverity() == MaintenanceSeverity.MAJOR).count();
            // Thống kê số phòng bị khóa dạng OOO (Out of Order - Hư hỏng nặng không thể ở)
            long oooCount = openTickets.stream().filter(t -> t.getImpact() == ImpactLevel.OOO).count();
            // Thống kê số phòng bị khóa dạng OOS (Out of Service - Lỗi chức năng nhỏ)
            long oosCount = openTickets.stream().filter(t -> t.getImpact() == ImpactLevel.OOS).count();
            long lockedCount = oooCount + oosCount;                            // Tổng số phòng đang bị hệ thống khóa đón khách
            long noLockCount = openTickets.stream().filter(t -> t.getImpact() == ImpactLevel.NONE || t.getImpact() == null).count();

            // Đẩy toàn bộ các chỉ số thống kê sang JSP
            request.setAttribute("resolvedTickets", resolvedTickets);
            request.setAttribute("resolvedCount", resolvedCount);
            request.setAttribute("openCount", openCount);
            request.setAttribute("urgentCount", urgentCount);
            request.setAttribute("oooCount", oooCount);
            request.setAttribute("oosCount", oosCount);
            request.setAttribute("lockedCount", lockedCount);
            request.setAttribute("noLockCount", noLockCount);

            // Bước 6: Xác định phiếu sự cố được chọn (Selected Ticket) để hiển thị chi tiết ở khung xem nhanh bên phải
            Integer reportId = optionalPositiveInt(request.getParameter("reportId"), "reportId");
            MaintenanceTicketResponse selectedTicket = null;
            if (reportId != null) {
                for (MaintenanceTicketResponse t : displayedTickets) {
                    if (t.getReportId() == reportId) {
                        selectedTicket = t;
                        break;
                    }
                }
            }
            // Nếu không truyền reportId cụ thể thì mặc định chọn phiếu đầu tiên trong danh sách
            if (selectedTicket == null && !displayedTickets.isEmpty()) {
                selectedTicket = displayedTickets.get(0);
            }
            request.setAttribute("selectedTicket", selectedTicket);

            // Bước 7: Nếu người dùng mở form tạo sự cố cho một phòng cụ thể (truyền tham số villaId)
            String villaIdParameter = request.getParameter("villaId");
            if (villaIdParameter != null && !villaIdParameter.trim().isEmpty()) {
                String value = villaIdParameter.trim();
                Integer villaId = null;
                // Cho phép truyền theo ID số hoặc mã căn phòng (ví dụ "101", "V-102")
                if (value.matches("\\d+")) {
                    villaId = HousekeepingWebSupport.positiveInt(value, "villaId");
                } else {
                    for (MaintenanceVillaOption opt : villas) {
                        if (opt.getVillaNumber().equalsIgnoreCase(value)) {
                            villaId = opt.getVillaId();
                            break;
                        }
                    }
                }
                if (villaId == null) {
                    throw new BusinessException("M6-001",
                            "Dữ liệu không hợp lệ: villaId", 400);
                }
                // Tải dữ liệu gợi ý ban đầu cho form báo cáo của căn phòng này
                request.setAttribute("form", service.getReportForm(actor, villaId));
            }

            // Chuyển tiếp (Forward) dữ liệu sang giao diện JSP hiển thị danh sách bảo trì
            request.getRequestDispatcher("/views/housekeeping/maintenance-list.jsp")
                    .forward(request, response);
        } catch (BusinessException exception) {
            // Xử lý lỗi nghiệp vụ và render trang thông báo lỗi chuẩn hóa
            HousekeepingWebSupport.renderError(request, response, exception);
        }
    }

    /**
     * Xử lý các yêu cầu HTTP POST: Tiếp nhận hành động thay đổi dữ liệu (Ghi phiếu mới, Bắt đầu sửa, Nghiệm thu sửa)
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            // Bước 1: Xác thực người dùng và kiểm tra quyền GHI dữ liệu (write = true)
            HousekeepingActor actor = HousekeepingWebSupport.requireActor(request, response, true);
            if (actor == null) {
                return;
            }

            // Bước 2: Kiểm tra bắt buộc CSRF Token để bảo vệ chống giả mạo request từ nguồn ngoài
            HousekeepingWebSupport.requireCsrfToken(request);

            String path = request.getServletPath();

            // ========================================================================
            // NHÁNH 1: KỸ THUẬT VIÊN BẮT ĐẦU SỬA CHỮA (/start-work)
            // ========================================================================
            if (path.endsWith("/start-work")) {
                // BR-03: Kiểm tra phân quyền nghiệp vụ - Chỉ kỹ thuật viên bảo trì hoặc Quản lý mới được bấm nhận việc
                if (!HousekeepingWebSupport.isMaintenanceStaff(request) && !actor.isManager()) {
                    throw new BusinessException("M6-003",
                            "Chỉ nhân viên bảo trì (Maintenance Staff) mới có quyền tiếp nhận xử lý sự cố.", 403);
                }
                // Lấy ID phiếu sự cố và chuyển trạng thái từ OPEN sang IN_PROGRESS
                int reportId = HousekeepingWebSupport.positiveInt(
                        request.getParameter("reportId"), "reportId");
                service.startWork(actor, reportId);
                
                // Áp dụng mô hình PRG (Post-Redirect-Get) để tránh lỗi người dùng F5 bị nộp trùng dữ liệu
                response.sendRedirect(request.getContextPath() + "/housekeeping/maintenance?reportId=" + reportId);
                return;
            }

            // ========================================================================
            // NHÁNH 2: KỸ THUẬT VIÊN NGHIỆM THU HOÀN TẤT SỬA CHỮA (/resolve)
            // ========================================================================
            if (path.endsWith("/resolve")) {
                // BR-03: Kiểm tra phân quyền - Chỉ kỹ thuật viên hoặc Quản lý mới có quyền nghiệm thu hoàn thành
                if (!HousekeepingWebSupport.isMaintenanceStaff(request) && !actor.isManager()) {
                    throw new BusinessException("M6-003",
                            "Chỉ nhân viên bảo trì (Maintenance Staff) mới có quyền xác nhận đã sửa và mở khóa phòng.", 403);
                }
                int reportId = HousekeepingWebSupport.positiveInt(
                        request.getParameter("reportId"), "reportId");
                String resolutionNote = request.getParameter("resolutionNote");

                // BR-09: Gọi Service xử lý nghiệm thu -> Chuyển trạng thái phiếu sang RESOLVED,
                // giải phóng khóa phòng (mở khóa) và tự động sinh tác vụ dọn phòng hậu bảo trì
                service.resolve(actor, new ResolveMaintenanceRequest(reportId, resolutionNote));

                // Chuyển hướng về tab Lịch sử kèm thông báo cập nhật thành công
                response.sendRedirect(request.getContextPath()
                        + "/housekeeping/maintenance?resolved=true&updated=" + reportId);
                return;
            }

            // ========================================================================
            // NHÁNH 3: TẠO PHIẾU BÁO CÁO SỰ CỐ MỚI (Mặc định POST vào /housekeeping/maintenance)
            // ========================================================================
            int villaId = HousekeepingWebSupport.positiveInt(
                    request.getParameter("villaId"), "villaId");
            
            // Xử lý tùy chọn khóa phòng do nhân viên chỉ định nếu muốn ghi đè
            String lockOption = request.getParameter("lockOption");
            ImpactLevel impactOverride = "NONE".equalsIgnoreCase(lockOption) ? ImpactLevel.NONE : null;

            String description = request.getParameter("description");
            String evidenceImagePath = request.getParameter("evidenceImagePath");

            // Kiểm tra tính hợp lệ và an toàn của đường dẫn ảnh bằng chứng hư hại trước khi lưu vết
            if (evidenceImagePath != null && !evidenceImagePath.trim().isEmpty()) {
                String cleanPath = evidenceImagePath.trim();
                // Phòng chống tấn công Path Traversal: đường dẫn phải bắt đầu bằng images/uploads/ và không chứa ".."
                if (cleanPath.startsWith("images/uploads/") && !cleanPath.contains("..")) {
                    description = (description != null ? description.trim() : "")
                            + "\n\n[Ảnh đính kèm: " + cleanPath + "]";
                }
            }

            // Đóng gói thông tin vào DTO MaintenanceReportRequest và gọi tầng Service thực thi nghiệp vụ
            MaintenanceTicketResponse created =
                    service.reportIssue(actor, new MaintenanceReportRequest(villaId,
                    request.getParameter("equipmentName"), description,
                    parseSeverity(request.getParameter("severity")), impactOverride));

            // PRG: Chuyển hướng kèm các thông số kết quả (kết quả khóa phòng, có ảnh hưởng khách đang ở hay khách sắp đến không)
            response.sendRedirect(request.getContextPath()
                    + "/housekeeping/maintenance?created=" + created.getReportId()
                    + "&reportId=" + created.getReportId()
                    + "&lockOutcome=" + URLEncoder.encode(
                            created.getLockOutcome(), StandardCharsets.UTF_8)
                    + "&guestInVilla=" + created.isGuestInVilla()
                    + "&arrivalAffected=" + created.isArrivalAffected());
        } catch (BusinessException exception) {
            HousekeepingWebSupport.renderError(request, response, exception);
        }
    }

    /**
     * Tiện ích chuyển đổi chuỗi tham số thành số nguyên dương tùy chọn (cho phép null nếu không truyền)
     */
    private Integer optionalPositiveInt(String value, String field) {
        return value == null || value.trim().isEmpty()
                ? null : HousekeepingWebSupport.positiveInt(value, field);
    }

    /**
     * Chuyển đổi mức độ nghiêm trọng từ chuỗi String sang Enum MaintenanceSeverity chuẩn.
     * Mặc định là MINOR nếu không tìm thấy giá trị phù hợp.
     */
    private MaintenanceSeverity parseSeverity(String value) {
        if (value != null) {
            for (MaintenanceSeverity severity : MaintenanceSeverity.values()) {
                if (severity.name().equalsIgnoreCase(value)
                        || severity.toDbValue().equalsIgnoreCase(value)) {
                    return severity;
                }
            }
        }
        return MaintenanceSeverity.MINOR;
    }
}
