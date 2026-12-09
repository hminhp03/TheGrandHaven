package com.grandhaven.dto.response;

/**
 * StaySessionRow — một dòng Q-STAY-SESSIONS / Q-STAY-STARTED (trang lễ tân, không có notes).
 *
 * <p>{@code status} và {@code outcome} chỉ có ở Q-STAY-STARTED (buổi đã bắt đầu của phòng — gói A); Q-STAY-SESSIONS
 * (buổi sắp tới) luôn là {@code Scheduled}, chưa có người đóng.
 *
 * <p>Layer:   DTO
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC15
 * <p>BR:      BR-03 (không chọn cột notes cho lễ tân)
 * <p>Actor:   Receptionist
 *
 * <p>Spec: TS §8.3
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   DB (spa_session) → SpaSessionDaoImpl.findUpcomingByRoomBooking() / findStartedByRoomBooking() → [StaySessionRow]
 *     → SpaMapper.toStay()
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public record StaySessionRow(int sessionId, java.time.LocalDateTime startTime, java.time.LocalDateTime endTime, boolean extra, String paymentMode, java.math.BigDecimal chargeAmount, String serviceName, String roomName, String guestName, String therapistName, SpaBookedBy bookedBy, String status, SpaOutcome outcome, int therapistAccountId) {

    /** Chưa đọc mã therapist ({@code 0}). */
    public StaySessionRow(int sessionId, java.time.LocalDateTime startTime, java.time.LocalDateTime endTime, boolean extra, String paymentMode, java.math.BigDecimal chargeAmount, String serviceName, String roomName, String guestName, String therapistName, SpaBookedBy bookedBy, String status, SpaOutcome outcome) {
        this(sessionId, startTime, endTime, extra, paymentMode, chargeAmount, serviceName, roomName, guestName,
                therapistName, bookedBy, status, outcome, 0);
    }

    /** Người đặt lịch / người đóng luôn khác {@code null}; thiếu trạng thái → {@code Scheduled}. */
    public StaySessionRow {
        bookedBy = bookedBy == null ? SpaBookedBy.unknown() : bookedBy;
        outcome = outcome == null ? SpaOutcome.none() : outcome;
        status = status == null ? "Scheduled" : status;
    }

    /** Buổi sắp tới (Scheduled, chưa có người đóng). */
    public StaySessionRow(int sessionId, java.time.LocalDateTime startTime, java.time.LocalDateTime endTime, boolean extra, String paymentMode, java.math.BigDecimal chargeAmount, String serviceName, String roomName, String guestName, String therapistName, SpaBookedBy bookedBy) {
        this(sessionId, startTime, endTime, extra, paymentMode, chargeAmount, serviceName, roomName, guestName,
                therapistName, bookedBy, null, null);
    }

    /** Chưa đọc người đặt lịch (Q25) — {@link SpaBookedBy#unknown()}. */
    public StaySessionRow(int sessionId, java.time.LocalDateTime startTime, java.time.LocalDateTime endTime, boolean extra, String paymentMode, java.math.BigDecimal chargeAmount, String serviceName, String roomName, String guestName, String therapistName) {
        this(sessionId, startTime, endTime, extra, paymentMode, chargeAmount, serviceName, roomName, guestName,
                therapistName, SpaBookedBy.unknown());
    }
}
