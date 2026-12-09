package com.grandhaven.util;

import jakarta.servlet.ServletContext;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.function.Function;

/**
 * SpaSchedulingPolicy — tham số vận hành của Module 3, đọc từ {@code context-param} trong {@code web.xml}
 * (TS §11.1).
 *
 * <p>Thiếu tham số → giá trị mặc định; giá trị không hợp lệ → {@link IllegalStateException} ngay khi khởi động.
 *
 * <p>Nguồn giá trị mặc định (TS ADR-M3-002): giờ mở cửa 08:00–22:00 và hạn 24 giờ — quyết định nhóm Q11, Q10;
 * bước 30′, đặt trước 60′, gợi ý 3 ngày — quy ước kỹ thuật của Module 3.
 *
 * <p>Layer:   Utility
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11–UC15 (AF11-1, AF11-2)
 * <p>BR:      Không có
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>Spec: TS §11.1, Q10, Q11, Q12
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   web.xml (context-param) → SpaComponents → SpaSchedulingPolicy.fromServletContext() → [SpaSchedulingPolicy]
 *     → SpaServiceFactory → SpaAvailabilityServiceImpl / SpaBookingEngine / SpaTimeRules / SpaMapper
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
// [GIẢI THÍCH] Gom MỌI con số của luật đặt lịch vào một chỗ (giờ mở cửa, bước slot, hạn 24h, 3 buổi / ngày...).
// Giá trị đọc từ context-param trong web.xml; thiếu thì dùng mặc định. Đổi luật = đổi cấu hình, không sửa code.
public final class SpaSchedulingPolicy {

    private final LocalTime openTime;
    private final LocalTime closeTime;
    private final int slotStepMinutes;
    private final int minLeadMinutes;
    private final int changeMinHours;
    private final int suggestDays;
    private final int lockTimeoutMs;
    private final int notesMaxLength;
    private final int cancelReasonMaxLength;
    /** Khoảng nghỉ tối thiểu của một therapist giữa hai buổi liền nhau (phút). */
    private final int therapistBreakMinutes;
    /** Số buổi tối đa khách tự đặt cho một người trong một ngày; 0 = không giới hạn. */
    private final int maxSessionsPerDay;
    /** Số lần khách tự huỷ trong ngày được cấp cho mỗi người của phòng; 0 = không giới hạn. */
    private final int maxCancelsPerPersonPerDay;
    /** Số lần khách tự huỷ tối thiểu của một phòng trong ngày (phòng ít người vẫn có mức này). */
    private final int minCancelsPerRoomPerDay;

    /**
     * Tạo bộ tham số (thường gọi qua {@link #fromParams}).
     *
     * @param openTime              giờ mở cửa (spa.openTime)
     * @param closeTime             giờ đóng cửa (spa.closeTime), phải sau {@code openTime}
     * @param slotStepMinutes       bước giữa hai slot (phút)
     * @param minLeadMinutes        phải đặt trước tối thiểu (phút)
     * @param changeMinHours        hạn đổi / huỷ trước giờ bắt đầu (giờ, Q10)
     * @param suggestDays           số ngày gợi ý khi không có slot (AF11-1)
     * @param lockTimeoutMs         thời gian chờ khoá (ms)
     * @param notesMaxLength        độ dài tối đa ghi chú của khách
     * @param cancelReasonMaxLength độ dài tối đa lý do huỷ của lễ tân
     * @param therapistBreakMinutes phút nghỉ tối thiểu giữa hai buổi của cùng therapist
     * @throws IllegalStateException khi giờ mở cửa / đóng cửa thiếu hoặc không hợp lệ
     */
    public SpaSchedulingPolicy(LocalTime openTime, LocalTime closeTime, int slotStepMinutes, int minLeadMinutes,
            int changeMinHours, int suggestDays, int lockTimeoutMs, int notesMaxLength, int cancelReasonMaxLength,
            int therapistBreakMinutes) {
        this(openTime, closeTime, slotStepMinutes, minLeadMinutes, changeMinHours, suggestDays, lockTimeoutMs,
                notesMaxLength, cancelReasonMaxLength, therapistBreakMinutes,
                DEFAULT_MAX_SESSIONS_PER_DAY, DEFAULT_MAX_CANCELS_PER_PERSON, DEFAULT_MIN_CANCELS_PER_ROOM);
    }

    /** Mặc định giới hạn khách tự đặt: 3 buổi / người / ngày. */
    public static final int DEFAULT_MAX_SESSIONS_PER_DAY = 3;
    /** Mặc định giới hạn khách tự huỷ: 1 lần / người của phòng / ngày. */
    public static final int DEFAULT_MAX_CANCELS_PER_PERSON = 1;
    /** Mặc định mức tối thiểu khách tự huỷ của một phòng: 2 lần / ngày. */
    public static final int DEFAULT_MIN_CANCELS_PER_ROOM = 2;

    /**
     * Tạo bộ tham số đầy đủ, gồm hai giới hạn chống lạm dụng của khách (chỉ áp cho khách tự thao tác).
     *
     * @param maxSessionsPerDay         số buổi tối đa / người / ngày khách tự đặt (0 = không giới hạn)
     * @param maxCancelsPerPersonPerDay số lần khách tự huỷ / người của phòng / ngày (0 = không giới hạn)
     * @param minCancelsPerRoomPerDay   số lần khách tự huỷ tối thiểu của một phòng / ngày
     */
    public SpaSchedulingPolicy(LocalTime openTime, LocalTime closeTime, int slotStepMinutes, int minLeadMinutes,
            int changeMinHours, int suggestDays, int lockTimeoutMs, int notesMaxLength, int cancelReasonMaxLength,
            int therapistBreakMinutes, int maxSessionsPerDay, int maxCancelsPerPersonPerDay,
            int minCancelsPerRoomPerDay) {
        // [GIẢI THÍCH] Kiểm cấu hình ngay lúc khởi động: giờ mở phải trước giờ đóng, sai thì app báo lỗi luôn chứ không chạy sai.
        if (openTime == null || closeTime == null || !openTime.isBefore(closeTime)) {
            throw new IllegalStateException("spa.openTime must be before spa.closeTime");
        }
        this.openTime = openTime;
        this.closeTime = closeTime;
        this.slotStepMinutes = slotStepMinutes;
        this.minLeadMinutes = minLeadMinutes;
        this.changeMinHours = changeMinHours;
        this.suggestDays = suggestDays;
        this.lockTimeoutMs = lockTimeoutMs;
        this.notesMaxLength = notesMaxLength;
        this.cancelReasonMaxLength = cancelReasonMaxLength;
        this.therapistBreakMinutes = therapistBreakMinutes;
        this.maxSessionsPerDay = maxSessionsPerDay;
        this.maxCancelsPerPersonPerDay = maxCancelsPerPersonPerDay;
        this.minCancelsPerRoomPerDay = minCancelsPerRoomPerDay;
    }

    /**
     * Bộ tham số mặc định. FX-007: 08:00 / 22:00 / 30 / 60 / 24 / 3 / 5000 / 500 / 200 / nghỉ giữa buổi 15.
     *
     * @return policy với toàn bộ giá trị mặc định
     */
    public static SpaSchedulingPolicy defaults() {
        return fromParams(paramName -> null);
    }

    /**
     * Đọc tham số từ {@code context-param} của ứng dụng.
     *
     * @param servletContext context của ứng dụng web
     * @return policy đã kiểm tra hợp lệ
     * @throws IllegalStateException khi có tham số không hợp lệ
     */
    public static SpaSchedulingPolicy fromServletContext(ServletContext servletContext) {
        return fromParams(servletContext::getInitParameter);
    }

    /**
     * Đọc theo hàm tra tham số (dùng cho test và cho {@link #fromServletContext}).
     *
     * @param params hàm trả giá trị theo tên tham số; {@code null} / rỗng → giá trị mặc định
     * @return policy đã kiểm tra hợp lệ
     * @throws IllegalStateException khi có tham số không hợp lệ
     */
    public static SpaSchedulingPolicy fromParams(Function<String, String> params) {
        return new SpaSchedulingPolicy(
                // [GIẢI THÍCH] Mỗi dòng: tên tham số cấu hình + giá trị mặc định. Dự án cấu hình openTime = 09:00 (mặc định trong code là 08:00).
                time(params, "spa.openTime", "08:00"),
                time(params, "spa.closeTime", "22:00"),
                positive(params, "spa.slot.stepMinutes", 30),
                nonNegative(params, "spa.minLeadMinutes", 60),
                nonNegative(params, "spa.change.minHours", 24),
                nonNegative(params, "spa.suggest.days", 3),
                positive(params, "spa.lock.timeoutMs", 5000),
                positive(params, "spa.notes.maxLength", 500),
                positive(params, "spa.cancel.reasonMaxLength", 200),
                nonNegative(params, "spa.therapist.breakMinutes", 15),
                nonNegative(params, "spa.guest.maxSessionsPerDay", DEFAULT_MAX_SESSIONS_PER_DAY),
                nonNegative(params, "spa.guest.maxCancelsPerPersonPerDay", DEFAULT_MAX_CANCELS_PER_PERSON),
                nonNegative(params, "spa.guest.minCancelsPerRoomPerDay", DEFAULT_MIN_CANCELS_PER_ROOM));
    }

    /**
     * Số lần khách được tự huỷ trong một ngày cho một phòng: {@code max(tối thiểu, mỗi người × số người)}.
     *
     * @param guestCount số người của phòng (room_booking.guest_count)
     * @return hạn mức; {@link Integer#MAX_VALUE} khi tắt giới hạn (mỗi người = 0)
     */
    // [GIẢI THÍCH] Lượt tự huỷ / phòng / ngày = max(tối thiểu 2, 1 x số người). Ví dụ phòng 2 người -> 2 lượt, phòng 4 người -> 4 lượt.
    // maxCancelsPerPersonPerDay = 0 nghĩa là tắt giới hạn -> trả MAX_VALUE.
    public int guestCancelQuota(int guestCount) {
        if (maxCancelsPerPersonPerDay == 0) {
            return Integer.MAX_VALUE;
        }
        return Math.max(minCancelsPerRoomPerDay, maxCancelsPerPersonPerDay * Math.max(1, guestCount));
    }

    /**
     * Q10: khách được đổi / huỷ khi thời điểm hiện tại còn TRƯỚC mốc {@code start − 24h}.
     * Còn đúng 24 giờ (chạm mốc) hoặc ít hơn → đã chốt.
     *
     * @param start giờ bắt đầu của buổi
     * @param now   thời điểm hiện tại
     * @return {@code true} nếu còn được đổi / huỷ
     */
    // [GIẢI THÍCH] Luật 24 giờ: được đổi / huỷ khi BÂY GIỜ còn trước (giờ bắt đầu - 24h). Ví dụ buổi 28/11 18:00 -> hạn là 27/11 18:00;
    // đúng 27/11 18:00 là đã khoá (isBefore là "trước", không gồm bằng).
    // [GIẢI THÍCH] NÓI GỌN: một dòng code quyết định luật 24h cho mọi nơi (nút trên Itinerary, Service đổi giờ, engine huỷ),
    // nên đổi hạn chỉ cần sửa cấu hình spa.change.minHours.
    public boolean canChange(LocalDateTime start, LocalDateTime now) {
        return now.isBefore(start.minusHours(changeMinHours));
    }

    /** Giờ mở cửa của spa (spa.openTime). */
    public LocalTime openTime() { return openTime; }
    /** Giờ đóng cửa của spa (spa.closeTime). */
    public LocalTime closeTime() { return closeTime; }
    /** Bước giữa hai slot liên tiếp, phút (spa.slot.stepMinutes). */
    public int slotStepMinutes() { return slotStepMinutes; }
    /** Thời gian đặt trước tối thiểu, phút (spa.minLeadMinutes). */
    public int minLeadMinutes() { return minLeadMinutes; }
    /** Hạn đổi / huỷ trước giờ bắt đầu, giờ (spa.change.minHours — Q10). */
    public int changeMinHours() { return changeMinHours; }
    /** Số ngày gợi ý khi không có slot (spa.suggest.days — AF11-1). */
    public int suggestDays() { return suggestDays; }
    /** Thời gian chờ khoá tài nguyên, ms (spa.lock.timeoutMs). */
    public int lockTimeoutMs() { return lockTimeoutMs; }
    /** Độ dài tối đa ghi chú của khách (spa.notes.maxLength). */
    public int notesMaxLength() { return notesMaxLength; }
    /** Độ dài tối đa lý do huỷ của lễ tân (spa.cancel.reasonMaxLength). */
    public int cancelReasonMaxLength() { return cancelReasonMaxLength; }
    /** Phút nghỉ tối thiểu giữa hai buổi liền nhau của cùng therapist (spa.therapist.breakMinutes). */
    public int therapistBreakMinutes() { return therapistBreakMinutes; }
    /** Số buổi tối đa / người / ngày khách tự đặt; 0 = không giới hạn (spa.guest.maxSessionsPerDay). */
    public int maxSessionsPerDay() { return maxSessionsPerDay; }
    /** Số lần khách tự huỷ / người của phòng / ngày (spa.guest.maxCancelsPerPersonPerDay). */
    public int maxCancelsPerPersonPerDay() { return maxCancelsPerPersonPerDay; }
    /** Số lần khách tự huỷ tối thiểu của một phòng / ngày (spa.guest.minCancelsPerRoomPerDay). */
    public int minCancelsPerRoomPerDay() { return minCancelsPerRoomPerDay; }

    // [GIẢI THÍCH] 3 hàm đọc cấu hình: time (giờ HH:mm), positive (số > 0), nonNegative (số >= 0). Sai định dạng -> báo lỗi khởi động.
    private static LocalTime time(Function<String, String> params, String name, String defaultValue) {
        String value = params.apply(name);
        String raw = (value == null || value.isBlank()) ? defaultValue : value.trim();
        try {
            return LocalTime.parse(raw);
        } catch (DateTimeParseException e) {
            throw new IllegalStateException("Invalid value for " + name + ": " + raw);
        }
    }

    private static int positive(Function<String, String> params, String name, int defaultValue) {
        int value = integer(params, name, defaultValue);
        if (value <= 0) {
            throw new IllegalStateException("Invalid value for " + name + ": must be > 0");
        }
        return value;
    }

    private static int nonNegative(Function<String, String> params, String name, int defaultValue) {
        int value = integer(params, name, defaultValue);
        if (value < 0) {
            throw new IllegalStateException("Invalid value for " + name + ": must be >= 0");
        }
        return value;
    }

    private static int integer(Function<String, String> params, String name, int defaultValue) {
        String value = params.apply(name);
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            throw new IllegalStateException("Invalid value for " + name + ": " + value);
        }
    }
}
