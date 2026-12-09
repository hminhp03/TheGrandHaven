package com.grandhaven.dto.response;

import com.grandhaven.constant.DayAvailability;
import com.grandhaven.util.SpaFormat;
import java.time.LocalDate;

/**
 * DateOptionDto — một ngày hiển thị trên màn hình (giá trị ISO + nhãn theo ngôn ngữ đang chọn), kèm mức còn chỗ
 * của ngày khi có (chấm màu trên ô chọn ngày — Q13).
 *
 * <p>Layer:   DTO
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11, UC12 (AF11-1), UC13
 * <p>BR:      Không có
 * <p>Actor:   Guest, Spa Therapist
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   ScheduleSpaSessionServlet / SlotSearchResponse → [DateOptionDto] → spa-time-slot.jsp
 *   TherapistScheduleServlet → [DateOptionDto] → therapist-schedule.jsp
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public final class DateOptionDto {

    private final LocalDate date;
    private final DayAvailability availability;

    /**
     * Ngày không kèm mức còn chỗ.
     *
     * @param date ngày
     */
    public DateOptionDto(LocalDate date) {
        this(date, null);
    }

    /**
     * Ngày kèm mức còn chỗ (Q13).
     *
     * @param date         ngày
     * @param availability mức còn chỗ, hoặc {@code null} khi không hiển thị
     */
    public DateOptionDto(LocalDate date, DayAvailability availability) {
        this.date = date;
        this.availability = availability;
    }

    /**
     * Bản sao kèm mức còn chỗ.
     *
     * @param level mức còn chỗ của ngày
     * @return DTO mới cùng ngày
     */
    public DateOptionDto withAvailability(DayAvailability level) {
        return new DateOptionDto(date, level);
    }

    public LocalDate getDate() { return date; }
    /** Mức còn chỗ của ngày ({@code null} khi không tính). */
    public DayAvailability getAvailability() { return availability; }
    /** Khoá chuỗi i18n của mức còn chỗ, vd {@code slots.day.FEW}; rỗng khi không tính. */
    public String getAvailabilityKey() { return availability == null ? "" : "slots.day." + availability.name(); }
    /** Giá trị ISO gửi lên form, vd {@code 2026-10-21}. */
    public String getIso() { return date.toString(); }
    /** Nhãn dài, vd "Thứ Tư, 21/10/2026". */
    public String getLabel() { return SpaFormat.longDate(date); }
    /** Thứ viết tắt, vd "T4" / "Wed". */
    public String getWeekday() { return SpaFormat.weekdayShort(date); }
    /** Ngày trong tháng (1–31). */
    public int getDay() { return date.getDayOfMonth(); }
    /** Tháng viết tắt, vd "Th10" / "Oct". */
    public String getMonthLabel() { return SpaFormat.monthShort(date); }
}
