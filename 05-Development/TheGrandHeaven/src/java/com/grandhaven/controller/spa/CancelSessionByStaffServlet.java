package com.grandhaven.controller.spa;

import com.grandhaven.dto.request.StaffCancelRequest;
import com.grandhaven.spa.support.BusinessException;
import com.grandhaven.util.SpaI18n;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * CancelSessionByStaffServlet — gói B: therapist huỷ buổi CỦA MÌNH, hoặc Admin huỷ buổi từ workspace Therapist,
 * tới hết GIỜ KẾT THÚC buổi (sau đó Admin dùng hiệu chỉnh kết quả — M3-022).
 *
 * <p>Lý do chọn từ danh sách cố định. Therapist: ghi chú riêng tuỳ chọn, MÃ HOÁ, chỉ therapist / Admin xem (khách chỉ
 * thấy nhãn trung tính). Admin: lý do bắt buộc. Hoàn lại toàn bộ: buổi trong gói trả lại lượt, buổi trả phí ghi dòng
 * phí âm.
 *
 * <p>Admin được nhận diện theo VAI TRÒ (như {@code MarkSessionStatusServlet}); {@code embed=admin} chỉ quyết định
 * giao diện nhúng khi quay lại trang. Service kiểm tra lại quyền Admin trong SQL ({@code requireAdminAccess}).
 *
 * <p>Layer:   Controller
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC14
 * <p>BR:      BR-03, BR-07
 * <p>Actor:   Spa Therapist, Admin
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   session-detail.jsp → POST /spa/therapist/session/cancel → [CancelSessionByStaffServlet]
 *     → TherapistSessionService.cancelByTherapist() / cancelForAdmin() → SpaBookingEngine.cancel() → DB
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
// [GIẢI THÍCH] Nút "Cancel session" (S9): POST kèm mã lý do. Therapist chỉ huỷ buổi của mình; buổi đã kết thúc -> M3-022.
@WebServlet("/spa/therapist/session/cancel")
public class CancelSessionByStaffServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    // [GIẢI THÍCH] NÓI GỌN: nhân viên huỷ buổi (vd khách ốm, therapist bận). Bắt buộc mã lý do; ghi chú được mã hoá. Therapist chỉ huỷ buổi
    // của mình và trước giờ kết thúc. Huỷ xong buổi biến mất khỏi trang chi tiết nên về lịch trong ngày; lỗi thì ở lại sửa.
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // BR-03: Admin theo vai trò (đồng bộ MarkSessionStatusServlet); embed=admin chỉ là giao diện nhúng
        boolean adminAccess = SpaServletSupport.user(req).isManager();
        boolean adminEmbed = "admin".equals(req.getParameter("embed"));
        SpaComponents components = SpaComponents.get(getServletContext());
        int sessionId = SpaServletSupport.requiredInt(req, "sessionId");
        int actorId = SpaServletSupport.user(req).getAccountId();
        // [GIẢI THÍCH] reasonCode = mã lý do chọn trong danh sách cố định (bắt buộc); note = ghi chú thêm (được mã hoá trước khi lưu).
        StaffCancelRequest request = new StaffCancelRequest(sessionId, req.getParameter("reasonCode"),
                req.getParameter("note"));
        String suffix = adminEmbed ? "embed=admin" : "";
        try {
            if (adminAccess) {
                components.therapist().cancelForAdmin(actorId, request);
            } else {
                // [GIẢI THÍCH] Therapist: chỉ buổi của mình (M3-003), buổi chưa kết thúc (M3-022). Admin dùng cancelForAdmin ở nhánh trên.
                components.therapist().cancelByTherapist(actorId, request);
            }
            SpaServletSupport.flashSuccess(req, SpaI18n.t("flash.staffCancelled", sessionId));
        } catch (BusinessException e) {
            SpaServletSupport.flashError(req, e.getCode());
            // Còn ở trang chi tiết để sửa lại lựa chọn
            resp.sendRedirect(req.getContextPath() + "/spa/therapist/session?id=" + sessionId
                    + (adminEmbed ? "&" + suffix : ""));
            return;
        }
        // Buổi đã huỷ không còn ở trang chi tiết → về lịch trong ngày
        // [GIẢI THÍCH] Huỷ xong buổi không còn hiện ở trang chi tiết nữa -> về lịch trong ngày.
        resp.sendRedirect(req.getContextPath() + "/spa/therapist/schedule" + (adminEmbed ? "?" + suffix : ""));
    }
}
