package com.grandhaven.dto.request;

import java.time.LocalDateTime;

/**
 * SpaRescheduleRequest — khách đổi lịch buổi đã đặt (AF11-2).
 *
 * <p>Không đổi dịch vụ, giữ giá và dòng phí (L3).
 *
 * <p>Layer:   DTO
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11 (AF11-2)
 * <p>BR:      BR-01
 * <p>Actor:   Guest
 *
 * <p>Spec: TS §8.3
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   spa-time-slot.jsp → RescheduleSpaSessionServlet → [SpaRescheduleRequest]
 *     → SpaSessionServiceImpl.rescheduleSession()
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public record SpaRescheduleRequest(int sessionId, LocalDateTime newStartTime, int therapistAccountId,
        int partnerTherapistAccountId) {

    /** Buổi một người: không có therapist thứ hai. */
    public SpaRescheduleRequest(int sessionId, LocalDateTime newStartTime, int therapistAccountId) {
        this(sessionId, newStartTime, therapistAccountId, 0);
    }
}
