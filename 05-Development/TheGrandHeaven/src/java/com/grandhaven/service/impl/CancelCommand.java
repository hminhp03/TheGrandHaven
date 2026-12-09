package com.grandhaven.service.impl;

import java.time.LocalDateTime;

/**
 * CancelCommand — đầu vào của {@link SpaBookingEngine#cancel}. {@code guestProfileId} chỉ có khi khách huỷ;
 * {@code reason} chỉ có khi lễ tân huỷ (L21).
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
 *   SpaSessionServiceImpl / ReceptionSpaServiceImpl → [CancelCommand] → SpaBookingEngine.cancel()
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
record CancelCommand(int sessionId, Canceller by, Integer guestProfileId, int actorAccountId, String reasonCode,
        String reason, String noteEncrypted, LocalDateTime now, String correlationId) {

    /**
     * Như trước gói B: mã lý do mặc định theo người huỷ (khách → {@code GUEST_REQUEST}, lễ tân → {@code OTHER}).
     */
    CancelCommand(int sessionId, Canceller by, Integer guestProfileId, int actorAccountId, String reason,
            LocalDateTime now, String correlationId) {
        this(sessionId, by, guestProfileId, actorAccountId,
                by == Canceller.GUEST ? "GUEST_REQUEST" : "OTHER", reason, null, now, correlationId);
    }

    /**
     * Người huỷ (gói B):
     * <ul>
     *   <li>khách — còn hơn 24 giờ (Q10);</li>
     *   <li>lễ tân — trước giờ bắt đầu, lý do bắt buộc (L21);</li>
     *   <li>therapist — chỉ buổi của mình, đến hết giờ kết thúc (phát hiện chống chỉ định khi gặp khách);</li>
     *   <li>Admin — đến hết giờ kết thúc (sau đó dùng hiệu chỉnh kết quả của gói A).</li>
     * </ul>
     */
    enum Canceller {
        GUEST("GUEST"),
        RECEPTIONIST("RECEPTION"),
        THERAPIST("THERAPIST"),
        ADMIN("ADMIN");

        private final String dbRole;

        Canceller(String dbRole) {
            this.dbRole = dbRole;
        }

        /** Giá trị cột {@code spa_session.cancelled_by_role}. */
        String dbRole() {
            return dbRole;
        }
    }
}
