package com.grandhaven.service.impl;

import java.time.LocalDateTime;

/**
 * LockedSlot — khung giờ đã khoá xong: phòng được chọn dưới khoá (ADR-M3-001 bước 5).
 *
 * <p>Layer:   DTO (nội bộ Service)
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11, UC15
 * <p>BR:      BR-01
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaBookingEngine.lockAndValidate() → [LockedSlot] → SpaBookingEngine.insertSession() / reschedule()
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
record LockedSlot(int treatmentRoomId, LocalDateTime start, LocalDateTime end) {
}
