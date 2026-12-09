package com.grandhaven.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * SpaSession — entity bảng {@code spa_session} (Module 3 sở hữu).
 *
 * <p>{@code notes} luôn là bản mã {@code "v1:..."} hoặc {@code null} (Data BR #5, ADR-M3-005).
 *
 * <p>Layer:   Model
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11–UC15
 * <p>BR:      BR-01 (bản ghi chiếm therapist + phòng), Data BR #5
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaSessionDaoImpl / SpaResourceLockDaoImpl ↔ [SpaSession] ↔ DB (spa_session)
 *   SpaBookingEngine / SpaSessionServiceImpl → [SpaSession] → SpaSessionDao.insert() / updateSchedule()
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public class SpaSession {

    private int sessionId;
    private int roomBookingId;
    private int recipientGuestProfileId;
    /** Khách chỉ có bản khai lưu trú (không tài khoản); {@code 0} = người nhận là tài khoản. */
    private int recipientDeclarationId;
    private int spaServiceId;
    private int therapistAccountId;
    private int treatmentRoomId;
    private LocalDate sessionDate;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String sessionStatus;
    private boolean extra;
    private String paymentMode;
    private BigDecimal chargeAmount;
    private String notes;
    private LocalDateTime completedAt;
    /** Người đặt lịch là người ở phòng có tài khoản ({@code 0} = không). */
    private int bookedByGuestProfileId;
    /** Người đặt lịch là khách đi cùng chỉ có tên trong bản khai lưu trú ({@code 0} = không). */
    private int bookedByDeclarationId;
    /** Tài khoản thực sự bấm đặt (khách hoặc lễ tân); {@code 0} = không rõ (buổi cũ). */
    private int bookedByAccountId;

    public int getSessionId() { return sessionId; }
    public void setSessionId(int sessionId) { this.sessionId = sessionId; }

    public int getRoomBookingId() { return roomBookingId; }
    public void setRoomBookingId(int roomBookingId) { this.roomBookingId = roomBookingId; }

    public int getRecipientGuestProfileId() { return recipientGuestProfileId; }
    public void setRecipientGuestProfileId(int recipientGuestProfileId) {
        this.recipientGuestProfileId = recipientGuestProfileId;
    }

    public int getRecipientDeclarationId() { return recipientDeclarationId; }
    public void setRecipientDeclarationId(int recipientDeclarationId) {
        this.recipientDeclarationId = recipientDeclarationId;
    }

    public int getSpaServiceId() { return spaServiceId; }
    public void setSpaServiceId(int spaServiceId) { this.spaServiceId = spaServiceId; }

    public int getTherapistAccountId() { return therapistAccountId; }
    public void setTherapistAccountId(int therapistAccountId) { this.therapistAccountId = therapistAccountId; }

    public int getTreatmentRoomId() { return treatmentRoomId; }
    public void setTreatmentRoomId(int treatmentRoomId) { this.treatmentRoomId = treatmentRoomId; }

    public LocalDate getSessionDate() { return sessionDate; }
    public void setSessionDate(LocalDate sessionDate) { this.sessionDate = sessionDate; }

    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }

    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }

    public String getSessionStatus() { return sessionStatus; }
    public void setSessionStatus(String sessionStatus) { this.sessionStatus = sessionStatus; }

    public boolean isExtra() { return extra; }
    public void setExtra(boolean extra) { this.extra = extra; }

    public String getPaymentMode() { return paymentMode; }
    public void setPaymentMode(String paymentMode) { this.paymentMode = paymentMode; }

    public BigDecimal getChargeAmount() { return chargeAmount; }
    public void setChargeAmount(BigDecimal chargeAmount) { this.chargeAmount = chargeAmount; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }

    public int getBookedByGuestProfileId() { return bookedByGuestProfileId; }
    public void setBookedByGuestProfileId(int bookedByGuestProfileId) {
        this.bookedByGuestProfileId = bookedByGuestProfileId;
    }

    public int getBookedByDeclarationId() { return bookedByDeclarationId; }
    public void setBookedByDeclarationId(int bookedByDeclarationId) {
        this.bookedByDeclarationId = bookedByDeclarationId;
    }

    public int getBookedByAccountId() { return bookedByAccountId; }
    public void setBookedByAccountId(int bookedByAccountId) { this.bookedByAccountId = bookedByAccountId; }

    // ----- Liệu trình đôi (SYNC [S23]): hai buổi của một lần đặt Couples Massage có chung couple_group_id -----
    /** {@code session_id} của buổi thứ nhất trong cặp; {@code 0} = buổi đơn (cột NULL). */
    private int coupleGroupId;

    public int getCoupleGroupId() { return coupleGroupId; }
    public void setCoupleGroupId(int coupleGroupId) { this.coupleGroupId = coupleGroupId; }

    // ----- Kết quả buổi (SYNC [S22]): ai đóng buổi Completed / No-Show, lúc nào, bằng cách nào -----
    /** Lúc ghi kết quả; {@code null} khi chưa đóng hoặc dòng cũ. */
    private LocalDateTime outcomeRecordedAt;
    /** Tài khoản đã đóng (therapist / lễ tân / Admin); {@code 0} = không có. */
    private int outcomeByAccountId;
    /** {@code THERAPIST} | {@code RECEPTION} | {@code ADMIN} | {@code SYSTEM}. */
    private String outcomeSource;
    /** Lý do khi Admin hiệu chỉnh kết quả đã đóng. */
    private String outcomeCorrectionReason;

    // ----- Huỷ buổi (SYNC [S22]) -----
    private LocalDateTime cancelledAt;
    /** {@code 0} = không có. */
    private int cancelledByAccountId;
    /** {@code GUEST} | {@code RECEPTION} | {@code THERAPIST} | {@code ADMIN}. */
    private String cancelledByRole;
    private String cancelReasonCode;
    private String cancelReasonText;
    /** Ghi chú riêng của therapist khi huỷ — đã MÃ HOÁ ('v1:'). */
    private String cancelNote;

    public LocalDateTime getOutcomeRecordedAt() { return outcomeRecordedAt; }
    public void setOutcomeRecordedAt(LocalDateTime outcomeRecordedAt) { this.outcomeRecordedAt = outcomeRecordedAt; }

    public int getOutcomeByAccountId() { return outcomeByAccountId; }
    public void setOutcomeByAccountId(int outcomeByAccountId) { this.outcomeByAccountId = outcomeByAccountId; }

    public String getOutcomeSource() { return outcomeSource; }
    public void setOutcomeSource(String outcomeSource) { this.outcomeSource = outcomeSource; }

    public String getOutcomeCorrectionReason() { return outcomeCorrectionReason; }
    public void setOutcomeCorrectionReason(String outcomeCorrectionReason) {
        this.outcomeCorrectionReason = outcomeCorrectionReason;
    }

    public LocalDateTime getCancelledAt() { return cancelledAt; }
    public void setCancelledAt(LocalDateTime cancelledAt) { this.cancelledAt = cancelledAt; }

    public int getCancelledByAccountId() { return cancelledByAccountId; }
    public void setCancelledByAccountId(int cancelledByAccountId) { this.cancelledByAccountId = cancelledByAccountId; }

    public String getCancelledByRole() { return cancelledByRole; }
    public void setCancelledByRole(String cancelledByRole) { this.cancelledByRole = cancelledByRole; }

    public String getCancelReasonCode() { return cancelReasonCode; }
    public void setCancelReasonCode(String cancelReasonCode) { this.cancelReasonCode = cancelReasonCode; }

    public String getCancelReasonText() { return cancelReasonText; }
    public void setCancelReasonText(String cancelReasonText) { this.cancelReasonText = cancelReasonText; }

    public String getCancelNote() { return cancelNote; }
    public void setCancelNote(String cancelNote) { this.cancelNote = cancelNote; }
}
