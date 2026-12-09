package com.grandhaven.controller.spa;

import com.grandhaven.dto.response.SpaSessionResponse;
import com.grandhaven.spa.support.BusinessException;
import com.grandhaven.util.SpaI18n;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * CancelSpaSessionServlet — khách huỷ buổi của chính mình khi còn hơn 24 giờ (AF11-2, Q10, L21).
 *
 * <p>Buổi trả phí → Service ghi dòng phí âm vào folio của phòng (BR-07).
 *
 * <p>Layer:   Controller
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11 (AF11-2)
 * <p>BR:      BR-07
 * <p>Actor:   Guest
 *
 * <p>Spec: TS §9.1
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   Browser → [CancelSpaSessionServlet] → SpaSessionService.cancelSession() → SpaBookingEngine.cancel()
 *           → SpaSessionDao.cancelScheduled() + FolioLineItemDao.insertCharge() → DB (spa_session, folio_line_item)
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
// [GIẢI THÍCH] Nút "Cancel" ở Itinerary (S7): form POST. Servlet này CHỈ có doPost -> gõ URL trên thanh địa chỉ (GET) bị 405,
// không ai huỷ được chỉ bằng một đường link. Kiểm 24 giờ (M3-008) và hạn mức tự huỷ (M3-025) nằm trong Service.
@WebServlet("/spa/schedule/cancel")
public class CancelSpaSessionServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    // [GIẢI THÍCH] NÓI GỌN: khách huỷ buổi. Chỉ có doPost nên phải bấm nút trong form (có _csrf), không huỷ được bằng link.
    // Service kiểm lần lượt: buổi thuộc phòng mình (M3-003), còn Scheduled (M3-009), còn hơn 24h (M3-008), phòng còn lượt
    // tự huỷ hôm nay (M3-025). Đủ thì đổi sang Cancelled; buổi trả phí thêm dòng phí âm. Thành công hay lỗi đều về Itinerary.
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        SpaComponents components = SpaComponents.get(getServletContext());
        // [GIẢI THÍCH] sessionId lấy từ ô ẩn trong form của nút Cancel. Server KHÔNG tin là buổi của mình: Service kiểm lại (M3-003).
        int sessionId = SpaServletSupport.requiredInt(req, "sessionId");
        Integer stayId = SpaServletSupport.stayParam(req);
        try {
            // UC11 (AF11-2): huỷ buổi của phòng (người nhận hoặc thành viên cùng phòng); Service kiểm tra quyền và hạn 24 giờ (Q10)
            // [GIẢI THÍCH] Service mở transaction: khoá phòng -> khoá buổi -> kiểm còn Scheduled (M3-009), còn > 24h (M3-008),
            // còn lượt tự huỷ (M3-025) -> UPDATE sang Cancelled -> buổi trả phí thì ghi dòng phí âm -> ghi audit.
            SpaSessionResponse cancelled = components.guest().cancelSession(SpaServletSupport.guestProfileId(req),
                    SpaServletSupport.user(req).getAccountId(), sessionId);
            // Quay về lịch trình của đúng gói có buổi vừa huỷ (lấy từ buổi, không từ form), kèm thông báo một lần
            // [GIẢI THÍCH] Huỷ xong: flash + redirect về Itinerary (PRG). Buổi trả phí được ghi thêm dòng phí âm (trong Service).
            SpaServletSupport.flashSuccess(req, SpaI18n.t("flash.cancelled", sessionId));
            resp.sendRedirect(req.getContextPath() + SpaServletSupport.itineraryPath(cancelled.getRoomBookingId()));
        } catch (BusinessException e) {
            // UC11: lỗi nghiệp vụ → thông báo một lần rồi quay về lịch trình (PRG)
            SpaServletSupport.flashError(req, e.getCode());
            // [GIẢI THÍCH] Lỗi: thông báo lỗi một lần (flashError) rồi vẫn redirect về Itinerary — không có trang lỗi riêng.
            resp.sendRedirect(req.getContextPath() + SpaServletSupport.itineraryPath(stayId));
        }
    }
}
