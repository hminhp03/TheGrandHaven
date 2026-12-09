package com.grandhaven.util;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * SpaFormat — định dạng ngày giờ / tiền cho JSP (EL không định dạng được {@code java.time}).
 *
 * <p>Theo ngôn ngữ của request ({@link SpaI18n}): tiếng Việt "Thứ Tư, 21/10/2026", tiếng Anh
 * "Wednesday, 21 Oct 2026".
 *
 * <p>Layer:   Utility
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11–UC15
 * <p>BR:      Không có
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   JSP (EL) → getter nhãn của DTO (getDateLabel(), getRangeLabel()…) → [SpaFormat] → SpaI18n
 *   ScheduleSpaSessionServlet → [SpaFormat.deadline()] → spa-booking-confirmation.jsp
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public final class SpaFormat {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final String[] WEEKDAYS = {"Thứ Hai", "Thứ Ba", "Thứ Tư", "Thứ Năm", "Thứ Sáu", "Thứ Bảy", "Chủ Nhật"};
    private static final String[] WEEKDAYS_SHORT = {"T2", "T3", "T4", "T5", "T6", "T7", "CN"};
    private static final DateTimeFormatter LONG_DATE_EN = DateTimeFormatter.ofPattern("EEEE, d MMM yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter WEEKDAY_SHORT_EN = DateTimeFormatter.ofPattern("EEE", Locale.ENGLISH);
    private static final DateTimeFormatter MONTH_SHORT_EN = DateTimeFormatter.ofPattern("MMM", Locale.ENGLISH);

    private SpaFormat() {
    }

    /**
     * Giờ dạng {@code HH:mm}, vd "10:30".
     *
     * @param dateTime thời điểm cần định dạng
     * @return chuỗi giờ; {@code null} → ""
     */
    public static String time(LocalDateTime dateTime) {
        return dateTime == null ? "" : dateTime.format(TIME);
    }

    /**
     * Ngày dạng {@code dd/MM/yyyy}, vd "21/10/2026".
     *
     * @param day ngày cần định dạng
     * @return chuỗi ngày; {@code null} → ""
     */
    public static String date(LocalDate day) {
        return day == null ? "" : day.format(DATE);
    }

    /**
     * Phần ngày của một thời điểm, dạng {@code dd/MM/yyyy}.
     *
     * @param dateTime thời điểm cần định dạng
     * @return chuỗi ngày; {@code null} → ""
     */
    public static String date(LocalDateTime dateTime) {
        return dateTime == null ? "" : dateTime.format(DATE);
    }

    /**
     * Ngày dài kèm thứ: "Thứ Tư, 21/10/2026" / "Wednesday, 21 Oct 2026".
     *
     * @param day ngày cần định dạng
     * @return chuỗi theo ngôn ngữ đang chọn; {@code null} → ""
     */
    public static String longDate(LocalDate day) {
        if (day == null) {
            return "";
        }
        return SpaI18n.isEnglish() ? day.format(LONG_DATE_EN)
                : WEEKDAYS[day.getDayOfWeek().getValue() - 1] + ", " + day.format(DATE);
    }

    /**
     * Thứ viết tắt: "T4" / "Wed".
     *
     * @param day ngày cần định dạng
     * @return chuỗi theo ngôn ngữ đang chọn; {@code null} → ""
     */
    public static String weekdayShort(LocalDate day) {
        if (day == null) {
            return "";
        }
        return SpaI18n.isEnglish() ? day.format(WEEKDAY_SHORT_EN) : WEEKDAYS_SHORT[day.getDayOfWeek().getValue() - 1];
    }

    /**
     * Tháng viết tắt: "Th10" / "Oct".
     *
     * @param day ngày cần định dạng
     * @return chuỗi theo ngôn ngữ đang chọn; {@code null} → ""
     */
    public static String monthShort(LocalDate day) {
        if (day == null) {
            return "";
        }
        return SpaI18n.isEnglish() ? day.format(MONTH_SHORT_EN) : "Th" + day.getMonthValue();
    }

    /**
     * Hạn đổi / huỷ: "09:00 ngày 20/10/2026" / "09:00 on 20/10/2026".
     *
     * @param deadline mốc hạn chót
     * @return chuỗi theo khoá {@code format.deadline}; {@code null} → ""
     */
    public static String deadline(LocalDateTime deadline) {
        return deadline == null ? "" : SpaI18n.t("format.deadline", time(deadline), date(deadline));
    }

    /**
     * Khoảng giờ: "10:00 – 11:00".
     *
     * @param start giờ bắt đầu
     * @param end   giờ kết thúc
     * @return chuỗi khoảng giờ
     */
    public static String range(LocalDateTime start, LocalDateTime end) {
        return time(start) + " – " + time(end);
    }

    /**
     * Số tiền: "2,073,310 VNĐ" — VND là tiền tệ duy nhất, không có số lẻ.
     *
     * @param amount số tiền (có thể âm, vd dòng bù trừ)
     * @return chuỗi tiền VND nguyên; {@code null} → ""
     */
    public static String money(BigDecimal amount) {
        if (amount == null) {
            return "";
        }
        return MoneyUtil.format(amount);
    }

    /**
     * Thời lượng: "60 phút" / "1 giờ 30 phút" — "60 min" / "1 h 30 min".
     *
     * @param minutes số phút
     * @return chuỗi theo ngôn ngữ đang chọn
     */
    public static String duration(int minutes) {
        if (minutes < 60) {
            return SpaI18n.t("format.minutes", minutes);
        }
        int hours = minutes / 60;
        int remainingMinutes = minutes % 60;
        return remainingMinutes == 0 ? SpaI18n.t("format.hours", hours)
                : SpaI18n.t("format.hoursMinutes", hours, remainingMinutes);
    }
}
