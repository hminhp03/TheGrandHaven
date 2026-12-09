package com.grandhaven.controller.booking;

import com.grandhaven.dto.request.BookingSearchRequest;
import com.grandhaven.dto.response.BookingListResponse;
import com.grandhaven.exception.BusinessException;
import com.grandhaven.service.ReceptionBookingService;
import com.grandhaven.service.impl.ReceptionBookingServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * UC08 — Cung cấp sổ booking cho lễ tân: danh sách có tìm kiếm/lọc và thông tin chi tiết booking được chọn.
 * {@code AuthFilter} kiểm tra vai trò Receptionist/Admin; Servlet chỉ điều phối request và view.
 *
 * <p>Layer: Controller
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú
 * <p>UC: UC08
 * <p>BR: BR-03
 * <p>Actor: Receptionist
 *
 * @author Phan Hải Minh
 */
@WebServlet({"/reception/bookings", "/reception/bookings/detail"})
public class ReceptionBookingServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(ReceptionBookingServlet.class.getName());
    private static final Set<String> STATUSES = Set.of("Pending", "Confirmed", "Checked-In", "Checked-Out", "Cancelled", "No-Show");

    private final ReceptionBookingService bookingService = new ReceptionBookingServiceImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("today", LocalDate.now());
            if ("/reception/bookings/detail".equals(request.getServletPath())) {
                // URL cũ được chuyển về workspace hiện tại, giữ ID để mở đúng booking ở khung chi tiết.
                response.sendRedirect(request.getContextPath() + "/reception/bookings?id="
                        + Integer.parseInt(request.getParameter("id")) + adminEmbedSuffix(request));
                return;
            }
            BookingSearchRequest search = new BookingSearchRequest();
            // Chuẩn hóa query trước khi gọi Service; DAO/Service dùng các tiêu chí này thay vì JSP lọc dữ liệu.
            search.setQuery(trimmed(request.getParameter("q")));
            String status = request.getParameter("status");
            search.setStatus(status != null && STATUSES.contains(status) ? status : null);
            String category = request.getParameter("categoryId");
            search.setCategoryId(category == null || category.isBlank() ? null : Integer.valueOf(category));
            search.setFrom(parseDate(request.getParameter("from")));
            search.setTo(parseDate(request.getParameter("to")));
            String page = request.getParameter("page");
            search.setPage(page == null || page.isBlank() ? 1 : Integer.parseInt(page));
            request.setAttribute("filter", search);
            BookingListResponse result = bookingService.search(search);
            // result đã chứa các hàng và bộ đếm trạng thái; JSP chỉ hiển thị trang hiện tại.
            request.setAttribute("result", result);
            // Ưu tiên hiển thị booking được yêu cầu; nếu không có thì mở booking đầu tiên trong kết quả tìm kiếm.
            String id = request.getParameter("id");
            Integer selected = id != null && id.matches("\\d{1,9}") ? Integer.valueOf(id)
                    : (result.getRows().isEmpty() ? null : result.getRows().get(0).getBookingId());
            if (selected != null) {
                request.setAttribute("selectedId", selected);
                request.setAttribute("booking", bookingService.getDetail(selected));
            }
            request.getRequestDispatcher("/views/reception/bookings.jsp").forward(request, response);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "UC08: booking register unavailable", e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Booking data is unavailable.");
        } catch (BusinessException e) {
            response.sendError(e.getHttpStatusCode(), e.getMessage());
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid request.");
        }
    }

    private static String trimmed(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    /** Giữ trang Reception bên trong iframe của Admin sau khi chuyển hướng theo mẫu PRG. */
    private static String adminEmbedSuffix(HttpServletRequest request) {
        return "admin".equals(request.getParameter("embed")) ? "&embed=admin" : "";
    }

    private static LocalDate parseDate(String value) {
        try {
            return value == null || value.isBlank() ? null : LocalDate.parse(value.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
