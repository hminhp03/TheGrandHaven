package com.grandhaven.controller.spa;

import com.grandhaven.constant.SpaSessionStatus;
import com.grandhaven.dto.request.SessionStatusRequest;
import com.grandhaven.spa.support.BusinessException;
import com.grandhaven.util.SpaI18n;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * MarkSessionStatusServlet — UC14 + AF14-1: therapist đánh dấu Completed / No-Show (compare-and-set).
 *
 * <p>Layer:   Controller
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC14
 * <p>BR:      BR-03
 * <p>Actor:   Spa Therapist
 *
 * <p>Spec: TS §9.1
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   Browser → [MarkSessionStatusServlet] → TherapistSessionService.markSessionStatus()
 *           → SpaSessionDao.updateStatusByTherapist() + AuditLogDao.insert() → DB (spa_session, audit_log)
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
// [GIẢI THÍCH] Nút "Mark completed" / "Mark no-show" (S9): form POST gửi newStatus=COMPLETED hoặc NO_SHOW.
// Service kiểm: đã tới giờ bắt đầu (M3-009), Completed phải quá 50% thời lượng (M3-023); xong redirect lại trang chi tiết.
@WebServlet("/spa/therapist/session-status")
public class MarkSessionStatusServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    // [GIẢI THÍCH] NÓI GỌN: đóng buổi. Servlet chỉ chấp nhận 2 giá trị COMPLETED / NO_SHOW (khác thì null -> M3-001), rồi giao cho Service
    // theo vai trò (therapist hay Admin) để audit ghi đúng người. Service kiểm thời điểm: No-Show từ giờ bắt đầu, Completed
    // phải quá 50% thời lượng. Luôn redirect về trang chi tiết để hiện kết quả.
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        SpaComponents components = SpaComponents.get(getServletContext());
        int sessionId = SpaServletSupport.requiredInt(req, "sessionId");
        // UC14: chỉ nhận hai trạng thái đích; giá trị khác → null, Service trả M3-001
        SpaSessionStatus status = null;
        // [GIẢI THÍCH] Hai nút cùng một form: nút bấm gửi name="newStatus" value="COMPLETED" hoặc "NO_SHOW". Giá trị lạ -> null -> M3-001.
        String rawStatus = req.getParameter("newStatus");
        if ("COMPLETED".equals(rawStatus)) {
            status = SpaSessionStatus.COMPLETED;
        } else if ("NO_SHOW".equals(rawStatus)) {
            status = SpaSessionStatus.NO_SHOW;
        }
        try {
            boolean adminAccess = SpaServletSupport.user(req).isManager();
            // BR-03: phân tách thao tác của therapist và Admin để audit luôn ghi đúng người thực hiện.
            if (adminAccess) {
                components.therapist().markSessionStatusForAdmin(SpaServletSupport.user(req).getAccountId(),
                        new SessionStatusRequest(sessionId, status));
            } else {
                // [GIẢI THÍCH] Therapist: Service kiểm buổi của mình (M3-003), đã tới giờ bắt đầu (M3-009), Completed phải quá 50% (M3-023).
                components.therapist().markSessionStatus(SpaServletSupport.user(req).getAccountId(),
                        new SessionStatusRequest(sessionId, status));
            }
            SpaServletSupport.flashSuccess(req, status == SpaSessionStatus.COMPLETED
                    ? SpaI18n.t("flash.markedCompleted") : SpaI18n.t("flash.markedNoShow"));
        } catch (BusinessException e) {
            SpaServletSupport.flashError(req, e.getCode());
        }
        // [GIẢI THÍCH] Thành công hay lỗi đều redirect lại trang chi tiết (PRG); thông báo nằm trong flash.
        resp.sendRedirect(req.getContextPath() + "/spa/therapist/session?id=" + sessionId
                + ("admin".equals(req.getParameter("embed")) ? "&embed=admin" : ""));
    }
}
