package com.grandhaven.controller.booking;

import com.grandhaven.service.ReceptionDashboardService;
import com.grandhaven.service.impl.ReceptionDashboardServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * UC08/UC09 — Điều phối trang chính Reception, gồm chỉ số trong ngày, khách đến, cảnh báo villa và khoản phải thu.
 *
 * <p>Layer: Controller
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú
 * <p>UC: UC08, UC09
 * <p>BR: BR-03
 *
 * @author Phan Hải Minh
 */
@WebServlet("/reception/dashboard")
public class ReceptionDashboardServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(ReceptionDashboardServlet.class.getName());

    private final ReceptionDashboardService dashboardService = new ReceptionDashboardServiceImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Gộp dữ liệu dashboard và lịch tháng/tuần thành request attributes để JSP chỉ tập trung hiển thị.
        LocalDate today = LocalDate.now();
        try {
            HttpSession session = request.getSession(false);
            if (session != null && session.getAttribute("flashMessage") != null) {
                request.setAttribute("flashKind", session.getAttribute("flashKind"));
                request.setAttribute("flashMessage", session.getAttribute("flashMessage"));
                session.removeAttribute("flashKind");
                session.removeAttribute("flashMessage");
            }
            request.setAttribute("today", today);
            request.setAttribute("dashboard", dashboardService.getDashboard(today));
            String view = "week".equals(request.getParameter("view")) ? "week" : "month";
            LocalDate anchor = parseDate(request.getParameter("date"));
            LocalDate day = parseDate(request.getParameter("day"));
            String tab = request.getParameter("tab");
            request.setAttribute("calendar", dashboardService.getCalendar(view, anchor, day));
            request.setAttribute("tab", "departures".equals(tab) || "staying".equals(tab) ? tab : "arrivals");
            request.getRequestDispatcher("/views/reception/dashboard.jsp").forward(request, response);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "UC08: receptionist dashboard unavailable", e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Reception dashboard data is unavailable.");
        }
    }

    private static LocalDate parseDate(String value) {
        // Tham số ngày không hợp lệ được xem là không truyền để Service dùng ngày mặc định.
        try {
            return value == null || value.isBlank() ? null : LocalDate.parse(value.trim());
        } catch (java.time.format.DateTimeParseException e) {
            return null;
        }
    }
}
