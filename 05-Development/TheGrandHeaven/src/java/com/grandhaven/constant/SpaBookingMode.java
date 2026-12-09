package com.grandhaven.constant;

/**
 * SpaBookingMode — chế độ tìm slot / đặt buổi: buổi trong gói hoặc buổi trả phí (UC11 – mở rộng, Q6).
 *
 * <p>Layer:   Constant
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11, UC12
 * <p>BR:      Không có
 * <p>Actor:   Guest
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   spa-booking.jsp (tham số mode) → ScheduleSpaSessionServlet → [SpaBookingMode] → GuestSlotRequest
 *     → SpaSessionServiceImpl.findSlots()
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public enum SpaBookingMode {
    INCLUDED,
    PAID
}
