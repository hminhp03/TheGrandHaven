package com.grandhaven.controller.spa;

import com.grandhaven.constant.SpaSessionStatus;
import com.grandhaven.dto.request.OutcomeCorrectionRequest;
import com.grandhaven.spa.support.BusinessException;
import com.grandhaven.util.SpaI18n;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * CorrectSessionOutcomeServlet — gói A: Admin hiệu chỉnh kết quả của buổi đã đóng (Completed ↔ No-Show, hoặc chuyển
 * thành Cancelled), bắt buộc lý do, từ trang chi tiết buổi trong workspace Therapist của Admin.
 *
 * <p>Servlet nhận diện Admin theo vai trò (therapist thường không hiệu chỉnh được — trả 403 M3-004); Service kiểm tra
 * lại quyền Admin trong SQL. {@code embed=admin} chỉ quyết định giao diện nhúng khi quay lại trang.
 *
 * <p>Layer:   Controller
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC14
 * <p>BR:      BR-03, BR-07
 * <p>Actor:   Admin
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   session-detail.jsp (Admin) → POST /spa/therapist/session/correct → [CorrectSessionOutcomeServlet]
 *     → TherapistSessionService.correctOutcomeForAdmin() → SpaSessionDao / SpaBookingEngine → DB
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
// [GIẢI THÍCH] Nút "Save correction" (S9, chỉ Admin): POST; không phải Admin -> 403 M3-004 ngay tại servlet.
// Chỉ sửa buổi đã đóng (Completed <-> No-Show <-> Cancelled), bắt buộc có lý do, ghi audit.
@WebServlet("/spa/therapist/session/correct")
public class CorrectSessionOutcomeServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    // [GIẢI THÍCH] NÓI GỌN: sửa kết quả một buổi ĐÃ đóng (vd ghi nhầm No-Show). Chỉ Admin: kiểm ngay đầu hàm, sai vai trò -> 403 M3-004
    // trước khi đụng DB; Service kiểm thêm một lần nữa. Bắt buộc lý do, ghi audit trạng thái cũ -> mới.
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // BR-03: Admin theo vai trò (đồng bộ MarkSessionStatusServlet); embed=admin chỉ là giao diện nhúng.
        // Service kiểm tra lại quyền Admin trong SQL (requireAdminAccess).
        boolean adminAccess = SpaServletSupport.user(req).isManager();
        String embed = "admin".equals(req.getParameter("embed")) ? "embed=admin" : "";
        if (!adminAccess) {
            SpaMessages.forwardError(req, resp, HttpServletResponse.SC_FORBIDDEN, "M3-004");
            return;
        }
        SpaComponents components = SpaComponents.get(getServletContext());
        int sessionId = SpaServletSupport.requiredInt(req, "sessionId");
        String raw = req.getParameter("newStatus");
        // [GIẢI THÍCH] Trạng thái mới chọn trong dropdown: COMPLETED / NO_SHOW / CANCELLED; giá trị khác -> null -> Service báo M3-001.
        SpaSessionStatus status = "COMPLETED".equals(raw) ? SpaSessionStatus.COMPLETED
                : "NO_SHOW".equals(raw) ? SpaSessionStatus.NO_SHOW
                : "CANCELLED".equals(raw) ? SpaSessionStatus.CANCELLED : null;
        boolean isDone = false;
        try {
            // [GIẢI THÍCH] Service kiểm lại quyền Admin trong DB, buổi phải đã đóng, lý do không rỗng; ghi audit (trạng thái cũ -> mới).
            components.therapist().correctOutcomeForAdmin(SpaServletSupport.user(req).getAccountId(),
                    new OutcomeCorrectionRequest(sessionId, status, req.getParameter("reason")));
            SpaServletSupport.flashSuccess(req, SpaI18n.t("flash.outcomeCorrected", sessionId));
            isDone = true;
        } catch (BusinessException e) {
            SpaServletSupport.flashError(req, e.getCode());
        }
        // Buổi đã chuyển thành huỷ không còn hiện ở trang chi tiết → quay về lịch trong ngày của workspace
        if (isDone && status == SpaSessionStatus.CANCELLED) {
            resp.sendRedirect(req.getContextPath() + "/spa/therapist/schedule" + (embed.isEmpty() ? "" : "?" + embed));
            return;
        }
        resp.sendRedirect(req.getContextPath() + "/spa/therapist/session?id=" + sessionId
                + (embed.isEmpty() ? "" : "&" + embed));
    }
}
