package com.grandhaven.controller.housekeeping;

import com.grandhaven.constant.LaundryStatus;
import com.grandhaven.dto.HousekeepingActor;
import com.grandhaven.dto.request.LaundryLineRequest;
import com.grandhaven.dto.request.LaundryRecordRequest;
import com.grandhaven.dto.request.LaundryTicketFilter;
import com.grandhaven.exception.BusinessException;
import com.grandhaven.service.ConsumptionService;
import com.grandhaven.service.impl.ConsumptionServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * ============================================================================
 * SERVLET TIẾP NHẬN VÀ QUẢN LÝ DỊCH VỤ GIẶT LÀ BUỒNG PHÒNG (CONTROLLER LAYER)
 * ============================================================================
 * Layer   : Controller (Servlet)
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC30 (Tiếp nhận yêu cầu giặt ủi, in phiếu biên nhận và giao trả đồ sạch)
 * BR      : BR-02 (Biểu giá niêm yết DB), BR-03 (Phân quyền 2 tầng Housekeeper),
 *           BR-07 (Đẩy tự động chi phí dịch vụ giặt là vào Folio khách hàng),
 *           BR-10 (Chống gian lận sửa giá - staff chỉ chọn số lượng trang phục)
 * Actor   : Nhân viên buồng phòng (Housekeeper)
 * 
 * LUỒNG TRUY VẾT:
 *   [Client Browser]
 *         │  GET /housekeeping/laundry (Danh sách phiếu giặt là kèm bộ lọc & thống kê)
 *         │  GET /housekeeping/laundry/new?villaId=X (Form tạo phiếu thu gom đồ giặt tại villa)
 *         │  GET /housekeeping/laundry/confirmation?id=X (Xem chi tiết biên nhận phiếu giặt là)
 *         │  POST /housekeeping/laundry (Ghi nhận số lượng từng loại quần áo -> sinh Folio)
 *         │  POST /housekeeping/laundry/deliver (Xác nhận giao đồ giặt sạch cho khách tại phòng)
 *         ▼
 *   RecordLaundryServlet
 *         │  Bảo vệ an ninh MoneyParameterGuard (chặn mọi tham số giá gửi lên từ Client)
 *         │  Bảo vệ Token chống tấn công CSRF
 *         │  Gọi ConsumptionService.recordLaundry() trong JDBC Transaction toàn vẹn
 *         ▼
 *   JSP View (/views/housekeeping/laundry-list.jsp / laundry-create.jsp / laundry-ticket.jsp)
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Số hóa toàn diện quy trình giặt ủi cao cấp chuẩn resort 5 sao:
 *   1. Phân loại dịch vụ: Giặt ướt (WASH), Giặt khô (DRY_CLEAN), Ủi phẳng (PRESS_ONLY).
 *   2. Tùy chọn thời gian: Tiêu chuẩn (STANDARD - 24h), Hỏa tốc (EXPRESS - 4h phụ thu +50%).
 *   3. Phân loại trang phục: Áo sơ mi, quần tây, đầm dạ hội, veston... với hệ số giá riêng.
 * - Tự động tính toán tổng tiền dựa trên biểu giá niêm yết và đẩy tức thì một khoản nợ
 *   vào Folio của khách tại Lễ tân (Module 5), bảo đảm không thất thoát doanh thu khi check-out.
 * ============================================================================
 * @author Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * @since v1.0
 */
@WebServlet(urlPatterns = {
    "/housekeeping/laundry", "/housekeeping/laundry/new",
    "/housekeeping/laundry/confirmation", "/housekeeping/laundry/deliver"
})
public class RecordLaundryServlet extends HttpServlet {
    private final ConsumptionService service = new ConsumptionServiceImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            HousekeepingActor actor = HousekeepingWebSupport.requireActor(request, response, true);
            if (actor == null) {
                return;
            }
            HousekeepingWebSupport.provideCsrfToken(request);
            String path = request.getServletPath();
            if (path.endsWith("/new")) {
                List<com.grandhaven.dto.response.VillaStayView> stays = service.getOpenActiveStays(actor);
                request.setAttribute("stays", stays);
                String villaIdStr = request.getParameter("villaId");
                int villaId;
                if (villaIdStr != null && !villaIdStr.trim().isEmpty()) {
                    villaId = HousekeepingWebSupport.positiveInt(villaIdStr, "villaId");
                } else if (!stays.isEmpty()) {
                    villaId = stays.get(0).getVillaId();
                } else {
                    response.sendRedirect(request.getContextPath()
                            + "/housekeeping/laundry?error=no_active_stays");
                    return;
                }
                request.setAttribute("page", service.getLaundryPage(actor, villaId));
                request.getRequestDispatcher(
                        "/views/housekeeping/laundry-create.jsp").forward(request, response);
                return;
            }
            if (path.endsWith("/confirmation")) {
                int laundryId = HousekeepingWebSupport.positiveInt(
                        request.getParameter("id"), "id");
                request.setAttribute("ticket", service.getLaundryTicket(actor, laundryId));
                request.getRequestDispatcher(
                        "/views/housekeeping/laundry-ticket.jsp").forward(request, response);
                return;
            }

            // Default list view: compute top metrics & load stays
            List<com.grandhaven.dto.response.VillaStayView> stays = service.getOpenActiveStays(actor);
            request.setAttribute("stays", stays);

            List<com.grandhaven.dto.response.LaundryTicketResponse> allTickets =
                    service.getLaundryTickets(actor, new LaundryTicketFilter(null, null));
            int processingCount = 0;
            int deliveredCount = 0;
            int totalGarments = 0;
            int expressCount = 0;
            for (com.grandhaven.dto.response.LaundryTicketResponse t : allTickets) {
                totalGarments += t.getItemCount();
                if (t.getStatus() == LaundryStatus.PROCESSING) {
                    processingCount++;
                } else if (t.getStatus() == LaundryStatus.DELIVERED) {
                    deliveredCount++;
                }
                if (t.getTurnaround() == com.grandhaven.constant.LaundryTurnaround.EXPRESS) {
                    expressCount++;
                }
            }
            request.setAttribute("processingCount", processingCount);
            request.setAttribute("deliveredCount", deliveredCount);
            request.setAttribute("totalGarments", totalGarments);
            request.setAttribute("expressCount", expressCount);

            Integer villaId = optionalPositiveInt(request.getParameter("villaId"), "villaId");
            String statusValue = request.getParameter("status");
            LaundryStatus filterStatus = null;
            if (statusValue != null && !statusValue.trim().isEmpty() && !"ALL".equalsIgnoreCase(statusValue)) {
                filterStatus = HousekeepingWebSupport.laundryStatus(statusValue);
            }
            request.setAttribute("tickets",
                    service.getLaundryTickets(actor, new LaundryTicketFilter(villaId, filterStatus)));
            request.setAttribute("currentStatus", statusValue != null ? statusValue : "ALL");
            request.getRequestDispatcher(
                    "/views/housekeeping/laundry-list.jsp").forward(request, response);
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
            MoneyParameterGuard.rejectIfPresent(request);
            if (request.getServletPath().endsWith("/deliver")) {
                int laundryId = HousekeepingWebSupport.positiveInt(
                        request.getParameter("laundryId"), "laundryId");
                service.deliverLaundry(actor, laundryId);
                response.sendRedirect(request.getContextPath()
                        + "/housekeeping/laundry?delivered=" + laundryId);
                return;
            }
            String[] categories = request.getParameterValues("category");
            String[] quantities = request.getParameterValues("quantity");
            if (categories == null || quantities == null || categories.length != quantities.length) {
                throw new BusinessException("M6-001", "Chưa ghi nhận đồ giặt là", 400);
            }
            List<LaundryLineRequest> lines = new ArrayList<>();
            for (int index = 0; index < categories.length; index++) {
                int quantity = HousekeepingWebSupport.nonNegativeInt(
                        quantities[index], "quantity");
                if (quantity > 0) {
                    lines.add(new LaundryLineRequest(
                            HousekeepingWebSupport.garmentCategory(categories[index]), quantity));
                }
            }
            if (lines.isEmpty()) {
                throw new BusinessException("M6-001", "Chưa ghi nhận đồ giặt là", 400);
            }
            LaundryRecordRequest form = new LaundryRecordRequest(
                    parseSubmissionId(request.getParameter("submissionId")),
                    HousekeepingWebSupport.positiveInt(request.getParameter("villaId"), "villaId"),
                    HousekeepingWebSupport.laundryServiceType(request.getParameter("serviceType")),
                    HousekeepingWebSupport.laundryTurnaround(request.getParameter("turnaround")),
                    lines);
            com.grandhaven.dto.response.LaundryTicketResponse ticket =
                    service.recordLaundry(actor, form);
            response.sendRedirect(request.getContextPath()
                    + "/housekeeping/laundry/confirmation?id=" + ticket.getLaundryId());
        } catch (BusinessException exception) {
            HousekeepingWebSupport.renderError(request, response, exception);
        }
    }

    private Integer optionalPositiveInt(String value, String field) {
        return value == null || value.trim().isEmpty()
                ? null : HousekeepingWebSupport.positiveInt(value, field);
    }

    private UUID parseSubmissionId(String value) {
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException | NullPointerException exception) {
            throw new BusinessException("M6-001", "Dữ liệu không hợp lệ: submissionId", 400);
        }
    }
}
