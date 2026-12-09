package com.grandhaven.dto.response;

/**
 * OccupiedInterval — phiên đang chiếm chỗ (Scheduled) trong ngày, kết quả Q-BLOCKING.
 *
 * <p>Layer:   DTO
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC12
 * <p>BR:      BR-01 (khoảng bận của therapist, phòng và người nhận); kèm phòng đặt + dịch vụ để phòng đôi dùng chung
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>Spec: TS §8.3
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   DB (spa_session) → SpaSessionDaoImpl.findOccupyingByDate() → [OccupiedInterval] → SlotFinderInput → SpaSlotFinder
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public record OccupiedInterval(int sessionId, int recipientGuestProfileId, int therapistAccountId,
        int treatmentRoomId, java.time.LocalDateTime start, java.time.LocalDateTime end, int roomBookingId,
        int spaServiceId) {

    /** Không biết phòng đặt / dịch vụ của phiên ({@code 0}) → phiên này không bao giờ dùng chung phòng nhiều chỗ. */
    public OccupiedInterval(int sessionId, int recipientGuestProfileId, int therapistAccountId, int treatmentRoomId,
            java.time.LocalDateTime start, java.time.LocalDateTime end) {
        this(sessionId, recipientGuestProfileId, therapistAccountId, treatmentRoomId, start, end, 0, 0);
    }
}
