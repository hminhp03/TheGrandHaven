package com.grandhaven.dto.response;

/**
 * GuestSessionRow — một dòng Q-MY / Q-OWNER (read model của buổi spa theo góc nhìn khách).
 *
 * <p>Layer:   DTO
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11 (AF11-2), UC15
 * <p>BR:      BR-03 (chỉ trả buổi của chính người nhận)
 * <p>Actor:   Guest, Receptionist
 *
 * <p>Spec: TS §8.3
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaSessionDaoImpl.findUpcomingByRecipient() / findByIdForRecipient() / findRowById() → [GuestSessionRow]
 *     → SpaMapper.toResponse() → SpaSessionResponse → spa-booking.jsp
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public record GuestSessionRow(int sessionId, int roomBookingId, int recipientGuestProfileId, int spaServiceId, java.time.LocalDate sessionDate, java.time.LocalDateTime startTime, java.time.LocalDateTime endTime, String sessionStatus, boolean extra, String paymentMode, java.math.BigDecimal chargeAmount, String serviceName, String roomName, String therapistName, int therapistAccountId, int recipientDeclarationId, SpaBookedBy bookedBy, SpaCancelInfo cancel) {

    /** Người đặt lịch / người huỷ luôn khác {@code null} (giá trị "không rõ" khi không có dữ liệu). */
    public GuestSessionRow {
        bookedBy = bookedBy == null ? SpaBookedBy.unknown() : bookedBy;
        cancel = cancel == null ? SpaCancelInfo.none() : cancel;
    }

    /** Chưa đọc người huỷ (gói B) — {@link SpaCancelInfo#none()}. */
    public GuestSessionRow(int sessionId, int roomBookingId, int recipientGuestProfileId, int spaServiceId, java.time.LocalDate sessionDate, java.time.LocalDateTime startTime, java.time.LocalDateTime endTime, String sessionStatus, boolean extra, String paymentMode, java.math.BigDecimal chargeAmount, String serviceName, String roomName, String therapistName, int therapistAccountId, int recipientDeclarationId, SpaBookedBy bookedBy) {
        this(sessionId, roomBookingId, recipientGuestProfileId, spaServiceId, sessionDate, startTime, endTime,
                sessionStatus, extra, paymentMode, chargeAmount, serviceName, roomName, therapistName,
                therapistAccountId, recipientDeclarationId, bookedBy, SpaCancelInfo.none());
    }

    /** Chưa đọc người đặt lịch (Q25) — {@link SpaBookedBy#unknown()}. */
    public GuestSessionRow(int sessionId, int roomBookingId, int recipientGuestProfileId, int spaServiceId, java.time.LocalDate sessionDate, java.time.LocalDateTime startTime, java.time.LocalDateTime endTime, String sessionStatus, boolean extra, String paymentMode, java.math.BigDecimal chargeAmount, String serviceName, String roomName, String therapistName, int therapistAccountId, int recipientDeclarationId) {
        this(sessionId, roomBookingId, recipientGuestProfileId, spaServiceId, sessionDate, startTime, endTime,
                sessionStatus, extra, paymentMode, chargeAmount, serviceName, roomName, therapistName,
                therapistAccountId, recipientDeclarationId, SpaBookedBy.unknown());
    }

    /** Người nhận là tài khoản ({@code recipientDeclarationId = 0}). */
    public GuestSessionRow(int sessionId, int roomBookingId, int recipientGuestProfileId, int spaServiceId, java.time.LocalDate sessionDate, java.time.LocalDateTime startTime, java.time.LocalDateTime endTime, String sessionStatus, boolean extra, String paymentMode, java.math.BigDecimal chargeAmount, String serviceName, String roomName, String therapistName, int therapistAccountId) {
        this(sessionId, roomBookingId, recipientGuestProfileId, spaServiceId, sessionDate, startTime, endTime,
                sessionStatus, extra, paymentMode, chargeAmount, serviceName, roomName, therapistName,
                therapistAccountId, 0);
    }

    /** Khoá người dùng liệu trình của buổi này — xem {@link com.grandhaven.spa.support.RecipientKey}. */
    public int recipientKey() {
        return com.grandhaven.spa.support.RecipientKey.of(recipientGuestProfileId, recipientDeclarationId);
    }
}
