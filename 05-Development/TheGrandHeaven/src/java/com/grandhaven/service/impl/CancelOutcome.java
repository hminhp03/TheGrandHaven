package com.grandhaven.service.impl;

/**
 * CancelOutcome — kết quả huỷ buổi. {@code reversalLineItemId} chỉ có với buổi trả phí (dòng phí âm — ADR-M3-006).
 *
 * <p>Layer:   DTO (nội bộ Service)
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11 (AF11-2), UC15
 * <p>BR:      BR-07
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>Spec: TS §8.3
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaSessionServiceImpl / ReceptionSpaServiceImpl → SpaTransaction.execute() → SpaBookingEngine.cancel()
 *     → [CancelOutcome] (Service hiện chỉ cần buổi đã huỷ, không đọc thêm kết quả này)
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
record CancelOutcome(int sessionId, int roomBookingId, boolean extra, Integer reversalLineItemId) {
}
