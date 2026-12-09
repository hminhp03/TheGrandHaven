package com.grandhaven.constant;

import java.util.Locale;

/**
 * SlotStatus — trạng thái một khung giờ trên lưới đặt lịch (Q13): còn chỗ / còn 1 chỗ / hết chỗ / trùng lịch.
 *
 * <p>"Số chỗ" của một khung = min(số therapist rảnh, số phòng đúng hạng mục còn trống); mỗi phòng 1 chỗ (I4).
 * Chỉ {@link #AVAILABLE} và {@link #LAST_ONE} chọn được. Trạng thái chỉ để HIỂN THỊ — khi đặt, hệ thống vẫn khoá và
 * kiểm tra lại (BR-01, ADR-M3-001).
 *
 * <p>Layer:   Constant
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC12, UC11, UC15
 * <p>BR:      BR-01 (số chỗ tính từ cặp therapist + phòng cùng rảnh)
 * <p>Actor:   Guest, Receptionist
 *
 * <p>ADR: ADR-M3-002 · Spec: Q13
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaSlotFinder → SlotDto.status → [SlotStatus] → SlotItemDto → spa-time-slot.jsp / reception-spa.jsp
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public enum SlotStatus {
    /** Còn từ 2 chỗ trở lên. */
    AVAILABLE,
    /** Còn đúng 1 chỗ. */
    LAST_ONE,
    /** Trong giờ có ca nhưng không còn cặp therapist + phòng nào (kể cả do khoảng nghỉ Q12). */
    FULL,
    /** Người nhận đã có buổi chồng lấn khung này (I5). */
    YOUR_BOOKING;

    /**
     * Khung có chọn được không.
     *
     * @return {@code true} với {@link #AVAILABLE} và {@link #LAST_ONE}
     */
    public boolean isBookable() {
        return this == AVAILABLE || this == LAST_ONE;
    }

    /**
     * Tên lớp CSS dạng kebab-case (Coding Convention §12.2), vd {@code last-one}.
     *
     * @return tên viết thường, gạch ngang thay gạch dưới
     */
    public String getCssName() {
        return name().toLowerCase(Locale.ROOT).replace('_', '-');
    }

    /**
     * Trạng thái của một khung còn đặt được theo số chỗ.
     *
     * @param capacity số chỗ còn lại (≥ 1)
     * @return {@link #LAST_ONE} khi còn đúng 1 chỗ, ngược lại {@link #AVAILABLE}
     */
    public static SlotStatus ofCapacity(int capacity) {
        return capacity <= 1 ? LAST_ONE : AVAILABLE;
    }
}
