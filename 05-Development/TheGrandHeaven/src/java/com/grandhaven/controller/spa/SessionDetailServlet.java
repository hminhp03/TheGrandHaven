package com.grandhaven.controller.spa;

import com.grandhaven.spa.support.BusinessException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * SessionDetailServlet — UC13 bước 2–5: Session Details của therapist.
 *
 * <p>Chỉ phiên của therapist, chỉ hôm nay; hồ sơ thể chất đã đồng ý của NGƯỜI NHẬN (BR-03). Mỗi lần mở có một dòng
 * audit READ.
 *
 * <p>Layer:   Controller
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC13
 * <p>BR:      BR-03, Data BR #5
 * <p>Actor:   Spa Therapist
 *
 * <p>Spec: TS §9.1
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   Browser → [SessionDetailServlet] → TherapistSessionService.getSessionDetail()
 *           → SpaSessionDao.findByIdAndTherapist() + HealthProfileDao.findPhysicalForTherapist()
 *           + AuditLogDao.insert() → DB (spa_session, health_profile, audit_log)
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
// [GIẢI THÍCH] S9 chi tiết buổi: GET ?id=... Service chỉ cho xem buổi của mình (M3-003), chỉ đọc hồ sơ THỂ CHẤT khách đã
// đồng ý chia sẻ, và ghi audit READ mỗi lần xem (BR-03).
@WebServlet("/spa/therapist/session")
public class SessionDetailServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    // [GIẢI THÍCH] NÓI GỌN: xem một buổi. Bảo mật nằm ở Service: therapist chỉ mở được buổi của mình (M3-003), chỉ thấy phần hồ sơ thể chất
    // mà khách đã đồng ý chia sẻ, và mỗi lần mở đều ghi audit "đã đọc". Lỗi -> trang lỗi chung với mã tương ứng.
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        SpaComponents components = SpaComponents.get(getServletContext());
        SpaServletSupport.consumeFlash(req);
        try {
            boolean adminAccess = SpaServletSupport.user(req).isManager();
            // [GIẢI THÍCH] id buổi lấy từ URL (?id=...). Therapist sửa id sang buổi người khác -> Service trả M3-003 -> trang lỗi.
            int sessionId = SpaServletSupport.requiredInt(req, "id");
            // BR-03: Admin dùng luồng quản trị được uỷ quyền; therapist thường vẫn chỉ xem phiên của chính mình.
            req.setAttribute("adminAccess", adminAccess);
            req.setAttribute("adminEmbed", adminAccess && "admin".equals(req.getParameter("embed")));
            req.setAttribute("detail", adminAccess
                    ? components.therapist().getSessionDetailForAdmin(SpaServletSupport.user(req).getAccountId(), sessionId)
                    : components.therapist().getSessionDetail(SpaServletSupport.user(req).getAccountId(), sessionId));
            req.getRequestDispatcher("/views/spa/session-detail.jsp").forward(req, resp);
        } catch (BusinessException e) {
            SpaMessages.forwardError(req, resp, SpaMessages.httpStatus(e.getCode()), e.getCode());
        }
    }
}
