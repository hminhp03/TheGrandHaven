package com.grandhaven.controller.spa;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/**
 * SpaFlash — thông báo một lần của Module 3 (lưu trong session, hiện sau redirect, đọc xong là xoá).
 *
 * <p>Công khai để trang lịch trình (Module 2, {@code /itinerary}) cũng hiện được kết quả đặt / đổi giờ / huỷ buổi spa
 * mà các servlet của Module 3 vừa ghi.
 *
 * <p>Layer:   Controller
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11
 * <p>BR:      Không có
 * <p>Actor:   Guest
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   XxxSpaSessionServlet → SpaServletSupport.flashSuccess() → session → redirect
 *   ItineraryServlet / ScheduleSpaSessionServlet → [SpaFlash].consume() → request → JSP
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public final class SpaFlash {

    /** Tên request attribute / session attribute của thông báo thành công. */
    public static final String SUCCESS = "spaFlashSuccess";
    /** Tên request attribute / session attribute của thông báo lỗi. */
    public static final String ERROR = "spaFlashError";

    private SpaFlash() {
    }

    /**
     * Chuyển thông báo một lần từ session sang request (đọc xong là xoá).
     *
     * @param req request hiện tại
     */
    // [GIẢI THÍCH] NÓI GỌN: redirect tạo request MỚI nên request attribute cũ mất. Vì vậy servlet cất thông báo vào session trước khi redirect,
    // trang sau gọi consume() để chuyển sang request và xoá khỏi session -> thông báo hiện đúng một lần.
    public static void consume(HttpServletRequest req) {
        // [GIẢI THÍCH] Lấy thông báo từ session ra request rồi XOÁ khỏi session -> chỉ hiện đúng một lần; F5 không hiện lại.
        HttpSession session = req.getSession(false);
        if (session == null) {
            return;
        }
        for (String key : new String[] {SUCCESS, ERROR}) {
            Object value = session.getAttribute(key);
            if (value != null) {
                req.setAttribute(key, value);
                session.removeAttribute(key);
            }
        }
    }
}
