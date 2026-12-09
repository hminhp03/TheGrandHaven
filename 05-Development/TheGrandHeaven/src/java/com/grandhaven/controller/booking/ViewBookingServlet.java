package com.grandhaven.controller.booking;

import com.grandhaven.exception.BusinessException;
import com.grandhaven.service.StayService;
import com.grandhaven.service.impl.StayServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * UC10 — Điều phối trang booking của khách và thao tác hủy booking.
 * {@code AuthFilter} kiểm tra vai trò Guest; Service chỉ trả về booking thuộc tài khoản đang đăng nhập.
 *
 * <p>Layer: Controller
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú
 * <p>UC: UC10
 * <p>BR: Không có
 * <p>Actor: Guest
 *
 * @author Phan Hải Minh
 */
@WebServlet(urlPatterns = {"/my-bookings", "/my-bookings/cancel"})
public class ViewBookingServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(ViewBookingServlet.class.getName());

    private final StayService stayService = new StayServiceImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // AuthFilter đã chặn vai trò không phù hợp; accountId được dùng để giới hạn dữ liệu trong Service/DAO.
        int accountId = (int) request.getSession(false).getAttribute("accountId");
        if ("/my-bookings/cancel".equals(request.getServletPath())) {
            response.sendRedirect(request.getContextPath() + "/my-bookings");
            return;
        }
        try {
            HttpSession session = request.getSession(false);
            if (session.getAttribute("flashMessage") != null) {
                request.setAttribute("flashKind", session.getAttribute("flashKind"));
                request.setAttribute("flashMessage", session.getAttribute("flashMessage"));
                session.removeAttribute("flashKind");
                session.removeAttribute("flashMessage");
            }
            request.setAttribute("bookings", stayService.getMyBookings(accountId));
            request.getRequestDispatcher("/views/booking/my-bookings.jsp").forward(request, response);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "UC10: bookings unavailable", e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Your bookings are unavailable.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Chỉ endpoint POST hủy booking được chấp nhận; mọi thay đổi trạng thái phải qua Service.
        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession(false);
        int accountId = (int) session.getAttribute("accountId");
        if (!"/my-bookings/cancel".equals(request.getServletPath())) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        try {
            String id = request.getParameter("bookingId");
            if (id == null || !id.matches("[1-9][0-9]*")) {
                throw new BusinessException("M2-010", "Booking not found.", 404);
            }
            stayService.cancelBooking(accountId, Integer.parseInt(id), request.getParameter("confirmEmail"),
                    "on".equals(request.getParameter("acknowledge")));
            flash(session, "ok", "Your booking was cancelled. As agreed, the amount paid is not refunded.");
        } catch (BusinessException e) {
            flash(session, "error", e.getMessage());
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "UC10: cancellation failed", e);
            flash(session, "error", "The booking could not be cancelled. Nothing was changed.");
        }
        response.sendRedirect(request.getContextPath() + "/my-bookings");
    }

    private static void flash(HttpSession session, String kind, String message) {
        session.setAttribute("flashKind", kind);
        session.setAttribute("flashMessage", message);
    }
}
