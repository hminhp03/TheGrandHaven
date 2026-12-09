package com.grandhaven.dto.response;

/**
 * TherapistSessionRow — một dòng Q-DAILY / Q-DETAIL.
 *
 * <p>{@code notes} là bản mã (chỉ có ở Q-DETAIL). {@code outcome}: ai đã đóng buổi (gói A, SYNC [S22]).
 *
 * <p>Layer:   DTO
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC13, UC14
 * <p>BR:      BR-03 (lọc theo therapist_account_id), Data BR #5 (notes là bản mã)
 * <p>Actor:   Spa Therapist
 *
 * <p>Spec: TS §8.3
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   DB (spa_session) → SpaSessionDaoImpl.findDailyForTherapist() / findByIdAndTherapist() → [TherapistSessionRow]
 *     → TherapistSessionServiceImpl → SpaMapper.toTherapist()
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public record TherapistSessionRow(int sessionId, java.time.LocalDate sessionDate, java.time.LocalDateTime startTime, java.time.LocalDateTime endTime, String sessionStatus, boolean extra, String guestName, String therapistName, String serviceName, String roomName, String villaNumber, String notes, SpaBookedBy bookedBy, SpaOutcome outcome) {

    /** Người đặt lịch và người đóng luôn khác {@code null} (giá trị "không rõ" khi không có dữ liệu). */
    public TherapistSessionRow {
        bookedBy = bookedBy == null ? SpaBookedBy.unknown() : bookedBy;
        outcome = outcome == null ? SpaOutcome.none() : outcome;
    }

    /** Chưa đọc người đóng buổi — {@link SpaOutcome#none()}. */
    public TherapistSessionRow(int sessionId, java.time.LocalDate sessionDate, java.time.LocalDateTime startTime, java.time.LocalDateTime endTime, String sessionStatus, boolean extra, String guestName, String therapistName, String serviceName, String roomName, String villaNumber, String notes, SpaBookedBy bookedBy) {
        this(sessionId, sessionDate, startTime, endTime, sessionStatus, extra, guestName, therapistName, serviceName,
                roomName, villaNumber, notes, bookedBy, SpaOutcome.none());
    }

    /** Chưa đọc người đặt lịch (Q25) — {@link SpaBookedBy#unknown()}. */
    public TherapistSessionRow(int sessionId, java.time.LocalDate sessionDate, java.time.LocalDateTime startTime, java.time.LocalDateTime endTime, String sessionStatus, boolean extra, String guestName, String therapistName, String serviceName, String roomName, String villaNumber, String notes) {
        this(sessionId, sessionDate, startTime, endTime, sessionStatus, extra, guestName, therapistName, serviceName,
                roomName, villaNumber, notes, SpaBookedBy.unknown());
    }

    /** Cùng dòng với trạng thái và người đóng mới (sau khi đóng / hiệu chỉnh), bỏ ghi chú. */
    public TherapistSessionRow withOutcome(String newStatus, SpaOutcome newOutcome) {
        return new TherapistSessionRow(sessionId, sessionDate, startTime, endTime, newStatus, extra, guestName,
                therapistName, serviceName, roomName, villaNumber, null, bookedBy, newOutcome);
    }
}
