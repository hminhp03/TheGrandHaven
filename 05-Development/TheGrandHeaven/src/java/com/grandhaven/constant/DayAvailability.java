package com.grandhaven.constant;

import java.util.Locale;

/**
 * DayAvailability — mức còn chỗ của một ngày, hiện bằng chấm màu trên ô chọn ngày (Q13).
 *
 * <p>Layer:   Constant
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11, UC12
 * <p>BR:      Không có
 * <p>Actor:   Guest
 *
 * <p>Spec: Q13
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaAvailabilityServiceImpl.summarizeDays() → [DayAvailability] → DateOptionDto → spa-time-slot.jsp
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public enum DayAvailability {
    /** Còn từ 25% số khung trở lên đặt được. */
    MANY,
    /** Còn khung đặt được nhưng dưới 25%. */
    FEW,
    /** Không còn khung nào đặt được (hết chỗ, đã qua, ngoài kỳ lưu trú hoặc không có ca). */
    NONE;

    /** Ngưỡng "ít chỗ": số khung đặt được nhỏ hơn 1/4 số khung trong giờ có ca. */
    private static final int FEW_DIVISOR = 4;

    /**
     * Tên lớp CSS dạng kebab-case (Coding Convention §12.2), vd {@code few}.
     *
     * @return tên viết thường
     */
    public String getCssName() {
        return name().toLowerCase(Locale.ROOT);
    }

    /**
     * Xếp mức của một ngày.
     *
     * @param bookableSlots số khung còn đặt được ({@code AVAILABLE} + {@code LAST_ONE})
     * @param shownSlots    số khung hiển thị trong ngày (trong giờ có ca, sau thời điểm đặt sớm nhất)
     * @return {@link #NONE} khi không còn khung đặt được; {@link #FEW} khi dưới 25%; ngược lại {@link #MANY}
     */
    public static DayAvailability of(int bookableSlots, int shownSlots) {
        if (bookableSlots <= 0) {
            return NONE;
        }
        return bookableSlots * FEW_DIVISOR < shownSlots ? FEW : MANY;
    }
}
