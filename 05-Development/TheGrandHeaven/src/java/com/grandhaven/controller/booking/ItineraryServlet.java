package com.grandhaven.controller.booking;

import com.grandhaven.controller.spa.SpaComponents;
import com.grandhaven.controller.spa.SpaFlash;
import com.grandhaven.controller.spa.SpaLocaleFilter;
import com.grandhaven.dto.response.ItineraryDayDto;
import com.grandhaven.dto.response.ItineraryItemDto;
import com.grandhaven.dto.response.ItineraryResponse;
import com.grandhaven.dto.response.SpaSessionResponse;
import com.grandhaven.service.ItineraryService;
import com.grandhaven.service.impl.ItineraryServiceImpl;
import com.grandhaven.spa.support.SpaCsrf;
import com.grandhaven.util.SpaI18n;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * UC10 — Hiển thị lịch trình của một kỳ lưu trú qua {@code GET /itinerary[?bookingId=n | ?stay=roomBookingId]}.
 *
 * <p>Gộp buổi spa, bữa ăn và các mốc lưu trú của booking đã chọn vào một DTO lịch trình.
 * Trang dùng chung lựa chọn ngôn ngữ của website; dữ liệu spa được cung cấp bởi Module 3.
 *
 * <p>Layer: Controller
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú (dữ liệu spa do Module 3 cung cấp)
 * <p>UC: UC10, UC11
 * <p>BR: Không có
 *
 * @author TheGrandHaven Team
 */
// [GIẢI THÍCH] S7 Itinerary (của module Booking, Spa dùng chung): trang khách được redirect về sau khi đặt / huỷ / đổi giờ (PRG).
// Hiện các buổi spa của phòng, nút Reschedule / Cancel (khi còn > 24h) và số lượt tự huỷ còn lại (M3-025).
@WebServlet("/itinerary")
public class ItineraryServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(ItineraryServlet.class.getName());
    private ItineraryService itineraryService;

    @Override
    public void init() {
        itineraryService = new ItineraryServiceImpl(SpaComponents.get(getServletContext()).guest());
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // Không tiết lộ lịch trình trước khi có phiên đăng nhập; quyền sở hữu booking được xác minh trong Service.
        // [GIẢI THÍCH] getSession(false): chỉ lấy session có sẵn, không tạo mới. Không có accountId trong session -> chưa đăng nhập -> login.
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("accountId") == null) {
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return;
        }
        int accountId = (int) session.getAttribute("accountId");
        String siteLang = SpaI18n.normalize(String.valueOf(request.getAttribute("lang")));
        SpaI18n.set(siteLang == null ? SpaI18n.EN : siteLang);
        // Từ trang này sang các màn đặt / đổi giờ của Module 3 vẫn giữ đúng ngôn ngữ đang chọn trên site.
        session.setAttribute(SpaLocaleFilter.SESSION_KEY, SpaI18n.lang());
        try {
            Integer bookingId = parseId(request.getParameter("bookingId"));
            if (bookingId == null) {
                Integer stayId = parseId(request.getParameter("stay"));
                bookingId = stayId == null ? null : itineraryService.bookingOfStay(stayId);
            }
            // [GIẢI THÍCH] Service kiểm booking có thuộc tài khoản này không, rồi gom lịch theo từng ngày: buổi spa, bữa ăn...
            ItineraryResponse itinerary = itineraryService.getItinerary(accountId, bookingId);
            request.setAttribute("itinerary", itinerary);
            spaCancelHints(request, itinerary);
            // [GIẢI THÍCH] Lấy thông báo một-lần (flash) do servlet Spa cất trước khi redirect về đây, vd "Đã đặt ..." / "Đã huỷ ...".
            SpaFlash.consume(request);
            // [GIẢI THÍCH] Tạo token CSRF cho các form POST trên trang này (nút Cancel buổi spa).
            SpaCsrf.ensure(session);
            request.setAttribute("L", SpaI18n.messages());
            request.setAttribute("spaLang", SpaI18n.lang());
            // [GIẢI THÍCH] forward sang itinerary.jsp; nút Reschedule là link GET /spa/schedule/slots?...&excludeSessionId=<id>,
            // nút Cancel là form POST /spa/schedule/cancel. Hai nút chỉ hiện khi buổi còn > 24 giờ.
            request.getRequestDispatcher("/views/booking/itinerary.jsp").forward(request, response);
        } catch (SQLException exception) {
            throw new ServletException("Itinerary is unavailable.", exception);
        } finally {
            SpaI18n.clear();
        }
    }

    /**
     * RR-LH-1 (Module 3): lấy số lượt hủy spa còn lại để giao diện cảnh báo khách trước khi hủy.
     * Đây chỉ là thông tin phụ trợ; lỗi tải gợi ý không ngăn việc hiển thị lịch trình chính.
     */
    private void spaCancelHints(HttpServletRequest request, ItineraryResponse itinerary) {
        if (itinerary == null || itinerary.getDays() == null) {
            return;
        }
        Set<Integer> rooms = new LinkedHashSet<>();
        for (ItineraryDayDto day : itinerary.getDays()) {
            for (ItineraryItemDto item : day.getItems()) {
                SpaSessionResponse spa = item.getSpaSession();
                if (spa != null && spa.isCancellable()) {
                    rooms.add(spa.getRoomBookingId());
                }
            }
        }
        if (rooms.isEmpty()) {
            return;
        }
        try {
            SpaComponents components = SpaComponents.get(getServletContext());
            // [GIẢI THÍCH] Số lượt khách còn được tự huỷ hôm nay = max(2, 1 x số người) trừ đi số lần đã huỷ (M3-025).
            request.setAttribute("spaCancelsLeft", components.guest().guestCancelsLeftToday(rooms));
            request.setAttribute("spaCancelPerPerson", components.policy().maxCancelsPerPersonPerDay());
            request.setAttribute("spaCancelMinPerRoom", components.policy().minCancelsPerRoomPerDay());
        } catch (RuntimeException e) {
            LOGGER.log(Level.WARNING, "Could not load spa cancellation hints", e);
        }
    }

    /** Đọc ID tùy chọn trên query string; giá trị không đúng định dạng được xem như không truyền. */
    private static Integer parseId(String value) {
        if (value == null || !value.matches("\\d{1,9}")) return null;
        return Integer.valueOf(value);
    }
}
