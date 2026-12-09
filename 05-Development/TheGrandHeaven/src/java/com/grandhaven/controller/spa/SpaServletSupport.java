package com.grandhaven.controller.spa;

import com.grandhaven.spa.support.SpaAuth;
import com.grandhaven.spa.support.SpaCurrentUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

/**
 * SpaServletSupport — tiện ích cho Servlet Module 3: đọc tham số an toàn, thông báo một lần sau redirect (PRG).
 *
 * <p>Servlet chỉ đọc tham số, gọi Service và chọn View — không có logic nghiệp vụ.
 *
 * <p>Layer:   Controller
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11–UC15
 * <p>BR:      Không có
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   XxxServlet → [SpaServletSupport].requiredInt() / startParam() / flashError() → XxxService
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
final class SpaServletSupport {

    static final String FLASH_SUCCESS = SpaFlash.SUCCESS;
    static final String FLASH_ERROR = SpaFlash.ERROR;

    private SpaServletSupport() {
    }

    /** Người dùng hiện tại do {@code SpaAccessFilter} đặt vào request. */
    static SpaCurrentUser user(HttpServletRequest req) {
        return (SpaCurrentUser) req.getAttribute(SpaAuth.REQUEST_USER);
    }

    /** {@code guestProfileId} của khách; Manager / tài khoản không có hồ sơ khách → 0 (Service trả M3-002). */
    static int guestProfileId(HttpServletRequest req) {
        Integer profileId = user(req).getGuestProfileId();
        return profileId == null ? 0 : profileId;
    }

    /** Số nguyên tuỳ chọn; thiếu / sai định dạng → {@code null}. */
    // [GIẢI THÍCH] Đọc tham số dạng số an toàn: thiếu / gõ chữ / sai định dạng -> null, không để NumberFormatException làm sập trang.
    static Integer intParam(HttpServletRequest req, String name) {
        String value = req.getParameter(name);
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Integer.valueOf(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * Phòng khách đã chọn ở màn chọn phòng (tham số {@code stay}); thiếu / sai → {@code null}. Chỉ là LỰA CHỌN của khách:
     * Service luôn kiểm tra khách là người đặt hoặc thành viên của phòng và phòng còn Checked-In (ADR-M3-007).
     */
    static Integer stayParam(HttpServletRequest req) {
        Integer stay = intParam(req, "stay");
        return stay == null || stay <= 0 ? null : stay;
    }

    /**
     * Người dùng liệu trình khách chọn ở bước "Ai sẽ dùng liệu trình?" (tham số {@code member} = hồ sơ khách); thiếu /
     * sai → {@code null} (= chính khách đang đăng nhập). Chỉ là LỰA CHỌN: Service kiểm tra người đó thuộc đúng phòng
     * đang đặt (M3-014).
     */
    static Integer memberParam(HttpServletRequest req) {
        Integer member = intParam(req, "member");
        // Khoá người dùng liệu trình: dương = tài khoản, âm = khách chỉ có bản khai lưu trú (RecipientKey); 0 = bỏ
        return member == null || member == 0 ? null : member;
    }

    /**
     * Địa chỉ trang chọn giờ của một dịch vụ (đã gồm context path), KHÔNG kèm người dùng liệu trình: trang tự chọn
     * mặc định là chính khách và khách đổi người ngay trên trang đó. {@code mode} chỉ nhận {@code PAID}, còn lại
     * coi là {@code INCLUDED}.
     */
    static String slotsUrl(HttpServletRequest req, Integer roomBookingId, int spaServiceId, String mode) {
        StringBuilder url = new StringBuilder(req.getContextPath()).append("/spa/schedule/slots?spaServiceId=")
                .append(spaServiceId).append("&mode=").append("PAID".equals(mode) ? "PAID" : "INCLUDED");
        if (roomBookingId != null && roomBookingId > 0) {
            url.append("&stay=").append(roomBookingId);
        }
        return url.toString();
    }

    /** Đường dẫn trang đặt lịch của một phòng (không kèm context path), vd {@code /spa/schedule?stay=12}. */
    static String bookingPath(Integer roomBookingId) {
        return roomBookingId == null || roomBookingId <= 0 ? "/spa/schedule" : "/spa/schedule?stay=" + roomBookingId;
    }

    /**
     * Đường dẫn lịch trình (Module 2) của gói chứa một phòng, không kèm context path, vd {@code /itinerary?stay=12}.
     * Lịch spa nằm ở đây; trang lịch trình tự đổi mã phòng ra gói và chỉ nhận phòng thuộc tài khoản.
     */
    static String itineraryPath(Integer roomBookingId) {
        return roomBookingId == null || roomBookingId <= 0 ? "/itinerary" : "/itinerary?stay=" + roomBookingId;
    }

    /**
     * Địa chỉ màn chọn phòng kèm nơi quay lại sau khi chọn (đã gồm context path).
     *
     * @param to   {@code schedule} (mặc định), {@code services}, {@code detail} hoặc {@code start}
     * @param id   mã dịch vụ khi {@code to} là {@code detail} / {@code start}; ngược lại bỏ qua
     */
    static String stayChoiceUrl(HttpServletRequest req, String to, Integer id) {
        StringBuilder url = new StringBuilder(req.getContextPath()).append("/spa/stays?to=").append(enc(to));
        if (id != null && id > 0) {
            url.append("&id=").append(id);
        }
        return url.toString();
    }

    /** Số nguyên bắt buộc; thiếu / sai → -1 (Service trả M3-001). */
    // [GIẢI THÍCH] Tham số bắt buộc: thiếu -> -1. Service thấy id <= 0 thì ném M3-001 (dữ liệu không hợp lệ).
    static int requiredInt(HttpServletRequest req, String name) {
        Integer value = intParam(req, name);
        return value == null ? -1 : value;
    }

    /** Ngày dạng ISO ({@code yyyy-MM-dd}); thiếu / sai → {@code null}. */
    static LocalDate dateParam(HttpServletRequest req, String name) {
        String value = req.getParameter(name);
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(value.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /** Ngày giờ dạng ISO ({@code yyyy-MM-ddTHH:mm}); thiếu / sai → {@code null}. */
    static LocalDateTime dateTimeParam(HttpServletRequest req, String name) {
        String value = req.getParameter(name);
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return LocalDateTime.parse(value.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /**
     * Giờ bắt đầu: tham số {@code startTime}, hoặc phần trước dấu "|" của {@code slot}
     * (mỗi nút slot gửi "2026-10-21T10:30|21" để form chạy được cả khi tắt JavaScript).
     */
    // [GIẢI THÍCH] Giờ bắt đầu lấy từ value của radio "slot", dạng "2026-11-28T18:00|30": phần trước dấu | là giờ, sau là therapist.
    static LocalDateTime startParam(HttpServletRequest req) {
        LocalDateTime startTime = dateTimeParam(req, "startTime");
        if (startTime != null) {
            return startTime;
        }
        String slot = req.getParameter("slot");
        if (slot == null || slot.indexOf('|') < 0) {
            return null;
        }
        try {
            return LocalDateTime.parse(slot.substring(0, slot.indexOf('|')).trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /**
     * Therapist: tham số {@code therapistAccountId}, hoặc phần thứ hai của {@code slot}
     * ({@code <giờ>|<therapist>} hoặc, liệu trình đôi, {@code <giờ>|<therapist>|<therapist 2>}); thiếu → -1.
     */
    static int therapistParam(HttpServletRequest req) {
        Integer therapistId = intParam(req, "therapistAccountId");
        if (therapistId != null) {
            return therapistId;
        }
        return slotPart(req, 1, -1);
    }

    /**
     * Q14 — therapist của người thứ hai (liệu trình đôi): tham số {@code partnerTherapistAccountId}, hoặc phần thứ ba
     * của {@code slot}; thiếu → 0 (buổi một người).
     */
    static int partnerTherapistParam(HttpServletRequest req) {
        Integer therapistId = intParam(req, "partnerTherapistAccountId");
        if (therapistId != null) {
            return therapistId;
        }
        return slotPart(req, 2, 0);
    }

    /** Q14 — người thứ hai của cặp liệu trình đôi (khoá RecipientKey, tham số {@code partner}); 0 / thiếu → null. */
    static Integer partnerParam(HttpServletRequest req) {
        Integer partner = intParam(req, "partner");
        return partner == null || partner == 0 ? null : partner;
    }

    /** Phần thứ {@code index} (đếm từ 0) của giá trị {@code slot} tách bằng "|"; thiếu / sai → {@code fallback}. */
    private static int slotPart(HttpServletRequest req, int index, int fallback) {
        String slot = req.getParameter("slot");
        if (slot == null) {
            return fallback;
        }
        // [GIẢI THÍCH] Tách chuỗi slot theo dấu | : parts[0] = giờ, parts[1] = therapist, parts[2] = therapist thứ hai (liệu trình đôi).
        String[] parts = slot.split("\\|");
        if (parts.length <= index) {
            return fallback;
        }
        try {
            return Integer.parseInt(parts[index].trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    /** Lưu thông báo thành công để hiện một lần sau redirect. */
    // [GIẢI THÍCH] Flash = lưu thông báo vào SESSION (không phải request) vì sau đó là redirect — request mới sẽ mất attribute cũ.
    static void flashSuccess(HttpServletRequest req, String message) {
        req.getSession().setAttribute(FLASH_SUCCESS, message);
    }

    /** Lưu lời nhắn của mã lỗi để hiện một lần sau redirect. */
    static void flashError(HttpServletRequest req, String code) {
        req.getSession().setAttribute(FLASH_ERROR, SpaMessages.message(code));
    }

    /** Chuyển thông báo một lần từ session sang request (đọc xong là xoá). */
    static void consumeFlash(HttpServletRequest req) {
        SpaFlash.consume(req);
    }

    /** Mã hoá URL (UTF-8) giá trị bất kỳ để ghép vào query string. */
    // [GIẢI THÍCH] URL-encode giá trị trước khi ghép vào link (khoảng trắng, dấu &, tiếng Việt...) để URL không bị vỡ.
    static String enc(Object value) {
        return URLEncoder.encode(String.valueOf(value), StandardCharsets.UTF_8);
    }
}
