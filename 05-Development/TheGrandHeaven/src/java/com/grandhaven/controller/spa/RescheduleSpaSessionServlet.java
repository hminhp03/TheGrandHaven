package com.grandhaven.controller.spa;

import com.grandhaven.dto.request.SpaRescheduleRequest;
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
 * RescheduleSpaSessionServlet — AF11-2: khách đổi giờ buổi của chính mình khi còn hơn 24 giờ (Q10).
 *
 * <p>Giữ dịch vụ, giá, dòng phí (L3); không kiểm tra lại hạn mức gói (L22).
 *
 * <p>Layer:   Controller
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11 (AF11-2), UC12
 * <p>BR:      BR-01
 * <p>Actor:   Guest
 *
 * <p>Spec: TS §9.1
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   Browser → [RescheduleSpaSessionServlet] → SpaSessionService.rescheduleSession()
 *           → SpaBookingEngine.lockAndValidate() / reschedule() → SpaSessionDao.updateSchedule() → DB (spa_session)
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
// [GIẢI THÍCH] Nút "Confirm new time" (S6 ở chế độ đổi giờ): POST. Service kiểm còn > 24h, khoá lại, cập nhật giờ trên
// CHÍNH buổi cũ (không tạo buổi mới). Lỗi M3-007 / M3-010 -> quay lại trang chọn giờ; lỗi khác -> về Itinerary.
@WebServlet("/spa/schedule/reschedule")
public class RescheduleSpaSessionServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    // [GIẢI THÍCH] NÓI GỌN: đổi giờ = SỬA chính buổi cũ (giữ nguyên mã buổi, giá, dòng phí), không xoá rồi tạo mới.
    // Service kiểm như lúc đặt (khoá, ca làm, trùng lịch) nhưng bỏ qua chính buổi cũ và không trừ thêm hạn mức gói;
    // phải còn hơn 24h. Giờ mới vừa bị chiếm / ngoài ca -> về lại trang chọn giờ; lỗi khác -> về Itinerary.
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        SpaComponents components = SpaComponents.get(getServletContext());
        int sessionId = SpaServletSupport.requiredInt(req, "sessionId");
        Integer stayId = SpaServletSupport.stayParam(req);
        String stayQuery = stayId == null ? "" : "&stay=" + stayId;
        try {
            // UC11 (AF11-2): đổi giờ; Service khoá lại therapist + phòng rồi kiểm tra chồng lấn (BR-01)
            // [GIẢI THÍCH] Gửi lên: sessionId (buổi cũ), giờ mới + therapist mới (từ radio "slot"). Service kiểm: còn Scheduled (M3-009),
            // còn > 24h (M3-008), giờ mới hợp lệ; khoá như lúc đặt rồi UPDATE giờ / therapist / phòng của CHÍNH buổi đó.
            SpaSessionResponse moved = components.guest().rescheduleSession(SpaServletSupport.guestProfileId(req),
                    SpaServletSupport.user(req).getAccountId(),
                    new SpaRescheduleRequest(sessionId, SpaServletSupport.startParam(req),
                            SpaServletSupport.therapistParam(req),
                            SpaServletSupport.partnerTherapistParam(req)));   // Q14: đổi cả cặp liệu trình đôi
            // Đổi giờ xong → về lịch trình của đúng gói, kèm giờ mới
            SpaServletSupport.flashSuccess(req, SpaI18n.t("flash.rescheduled", moved.getServiceName(),
                    moved.getDateLabel(), moved.getRangeLabel()));
            resp.sendRedirect(req.getContextPath() + SpaServletSupport.itineraryPath(moved.getRoomBookingId()));
        } catch (BusinessException e) {
            SpaServletSupport.flashError(req, e.getCode());
            // UC11: slot vừa được đặt (M3-007) / giờ không đặt được (M3-010) → về màn hình chọn giờ,
            // bỏ qua chính buổi đang đổi
            // [GIẢI THÍCH] Giờ mới vừa bị chiếm / ngoài ca -> về lại trang chọn giờ (vẫn ở chế độ đổi giờ nhờ excludeSessionId).
            if ("M3-007".equals(e.getCode()) || "M3-010".equals(e.getCode())) {
                resp.sendRedirect(req.getContextPath() + "/spa/schedule/slots?spaServiceId="
                        + SpaServletSupport.requiredInt(req, "spaServiceId") + "&mode="
                        + SpaServletSupport.enc(req.getParameter("mode") == null ? "INCLUDED" : req.getParameter("mode"))
                        + "&date=" + SpaServletSupport.enc(String.valueOf(req.getParameter("date")))
                        + "&excludeSessionId=" + sessionId + stayQuery);
            } else {
                resp.sendRedirect(req.getContextPath() + SpaServletSupport.itineraryPath(stayId));
            }
        }
    }
}
