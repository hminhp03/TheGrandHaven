package com.grandhaven.controller.spa;

import com.grandhaven.dto.response.DateOptionDto;
import com.grandhaven.dto.response.TherapistSessionResponse;
import com.grandhaven.spa.support.BusinessException;
import com.grandhaven.spa.support.SpaCurrentUser;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

/**
 * TherapistScheduleServlet — UC13 bước 1: Therapist Dashboard, lịch trong ngày của chính therapist.
 *
 * <p>Danh sách lịch không có dữ liệu sức khoẻ (BR-03); ghi chú thể chất chỉ hiện ở Session Details.
 *
 * <p>Layer:   Controller
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC13
 * <p>BR:      BR-03
 * <p>Actor:   Spa Therapist
 *
 * <p>Spec: TS §9.1
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   Browser → [TherapistScheduleServlet] → TherapistSessionService.getDailySchedule()
 *           → SpaSessionDao.findDailyForTherapist() → DB (spa_session)
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
// [GIẢI THÍCH] S8 lịch trong ngày: Previous / Today / Next day đều là GET ?date=... (chỉ xem).
// Therapist chỉ thấy buổi của chính mình; Admin (Manager) xem toàn spa qua hàm ...ForAdmin.
@WebServlet("/spa/therapist/schedule")
public class TherapistScheduleServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    // [GIẢI THÍCH] NÓI GỌN: lịch làm việc theo ngày. Không có ?date thì lấy hôm nay. Therapist chỉ thấy buổi có tên mình; Admin thấy cả spa.
    // Servlet đếm sẵn số buổi còn Scheduled / đã đóng và tính ngày trước / sau cho 2 nút chuyển ngày. Chỉ xem -> GET.
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        SpaComponents components = SpaComponents.get(getServletContext());
        SpaServletSupport.consumeFlash(req);
        LocalDate today = LocalDate.now(components.clock());
        // [GIẢI THÍCH] Ngày xem lấy từ ?date=yyyy-MM-dd; không có -> hôm nay (đồng hồ hệ thống components.clock()).
        LocalDate date = SpaServletSupport.dateParam(req, "date");
        if (date == null) {
            date = today;
        }
        try {
            SpaCurrentUser user = SpaServletSupport.user(req);
            // [GIẢI THÍCH] isManager = vai trò Admin. Admin xem toàn spa; therapist chỉ xem buổi có therapist_account_id = chính mình.
            boolean adminAccess = user.isManager();
            // BR-03: Admin chỉ xem read model vận hành; Therapist chỉ xem lịch của chính mình.
            List<TherapistSessionResponse> sessions = adminAccess
                    ? components.therapist().getDailyScheduleForAdmin(user.getAccountId(), date)
                    : components.therapist().getDailySchedule(user.getAccountId(), date);
            // [GIẢI THÍCH] Đếm buổi còn Scheduled và đã đóng để hiện 2 con số tóm tắt trên đầu trang.
            long scheduledCount = sessions.stream().filter(TherapistSessionResponse::isScheduled).count();
            req.setAttribute("sessions", sessions);
            req.setAttribute("scheduledCount", scheduledCount);
            req.setAttribute("doneCount", sessions.size() - scheduledCount);
            req.setAttribute("adminAccess", adminAccess);
            req.setAttribute("adminEmbed", adminAccess && "admin".equals(req.getParameter("embed")));
        } catch (BusinessException e) {
            req.setAttribute("pageError", SpaMessages.message(e.getCode()));
        }
        req.setAttribute("day", new DateOptionDto(date));
        req.setAttribute("isToday", date.equals(today));
        // [GIẢI THÍCH] Ngày trước / sau cho 2 nút Previous / Next day (link GET ?date=...).
        req.setAttribute("prevDate", date.minusDays(1).toString());
        req.setAttribute("nextDate", date.plusDays(1).toString());
        req.setAttribute("todayIso", today.toString());
        req.getRequestDispatcher("/views/spa/therapist-schedule.jsp").forward(req, resp);
    }
}
