package com.grandhaven.dto.response;

import com.grandhaven.constant.PaymentMode;
import com.grandhaven.constant.SpaSessionStatus;
import com.grandhaven.util.SpaFormat;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * StaySessionDto — một buổi của phòng trên trang lễ tân. Không có {@code notes}.
 *
 * <p>Hai danh sách dùng lớp này: buổi {@code Scheduled} sắp tới, và buổi ĐÃ BẮT ĐẦU (gói A): đang diễn ra, đã qua giờ
 * mà chưa đóng (lễ tân đóng được — chưa đóng thì chặn check-out), hoặc đã đóng (kèm người đóng).
 *
 * <p>Layer:   DTO
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC14, UC15
 * <p>BR:      BR-02 (buổi chưa đóng chặn check-out), BR-03 (không đưa ghi chú / dữ liệu sức khoẻ cho lễ tân)
 * <p>Actor:   Receptionist
 *
 * <p>Spec: TS §8.3
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   ReceptionSpaServiceImpl.getStayPage() → SpaMapper.toStay() → [StaySessionDto] → ReceptionStayPageResponse
 *     → reception-spa.jsp
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public final class StaySessionDto {

    private final int sessionId;
    private final LocalDateTime startTime;
    private final LocalDateTime endTime;
    private final String serviceName;
    private final String guestName;
    private final String therapistName;
    private final String roomName;
    private final boolean extra;
    private final PaymentMode paymentMode;
    private final BigDecimal chargeAmount;
    private final SpaBookedBy bookedBy;
    private final String status;
    private final SpaOutcome outcome;
    /** Lễ tân đóng được ngay (Scheduled và đã qua giờ kết thúc). */
    private final boolean canClose;
    /** Gói B: therapist đổi được cho buổi sắp tới (trong ca, rảnh); rỗng khi không có ai / không áp dụng. */
    private java.util.List<TherapistChoiceDto> reassignOptions = java.util.List.of();

    public StaySessionDto(int sessionId, LocalDateTime startTime, LocalDateTime endTime, String serviceName,
            String guestName, String therapistName, String roomName, boolean extra, PaymentMode paymentMode,
            BigDecimal chargeAmount) {
        this(sessionId, startTime, endTime, serviceName, guestName, therapistName, roomName, extra, paymentMode,
                chargeAmount, SpaBookedBy.unknown());
    }

    /** Kèm người đặt lịch (Q25): khách trong phòng hoặc "Lễ tân &lt;tên&gt;". */
    public StaySessionDto(int sessionId, LocalDateTime startTime, LocalDateTime endTime, String serviceName,
            String guestName, String therapistName, String roomName, boolean extra, PaymentMode paymentMode,
            BigDecimal chargeAmount, SpaBookedBy bookedBy) {
        this(sessionId, startTime, endTime, serviceName, guestName, therapistName, roomName, extra, paymentMode,
                chargeAmount, bookedBy, SpaSessionStatus.SCHEDULED.toDbValue(), SpaOutcome.none(), false);
    }

    /** Buổi đã bắt đầu (gói A): trạng thái, người đóng, lễ tân đóng được chưa (từ giờ kết thúc). */
    public StaySessionDto(int sessionId, LocalDateTime startTime, LocalDateTime endTime, String serviceName,
            String guestName, String therapistName, String roomName, boolean extra, PaymentMode paymentMode,
            BigDecimal chargeAmount, SpaBookedBy bookedBy, String status, SpaOutcome outcome, boolean canClose) {
        this.sessionId = sessionId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.serviceName = serviceName;
        this.guestName = guestName;
        this.therapistName = therapistName;
        this.roomName = roomName;
        this.extra = extra;
        this.paymentMode = paymentMode;
        this.chargeAmount = chargeAmount;
        this.bookedBy = bookedBy == null ? SpaBookedBy.unknown() : bookedBy;
        this.status = status == null ? SpaSessionStatus.SCHEDULED.toDbValue() : status;
        this.outcome = outcome == null ? SpaOutcome.none() : outcome;
        this.canClose = canClose;
    }

    /** Người đặt lịch (Q25). */
    public SpaBookedBy getBookedBy() { return bookedBy; }

    public int getSessionId() { return sessionId; }
    public LocalDateTime getStartTime() { return startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public String getServiceName() { return serviceName; }
    public String getGuestName() { return guestName; }
    public String getTherapistName() { return therapistName; }
    public String getRoomName() { return roomName; }
    public boolean isExtra() { return extra; }
    public PaymentMode getPaymentMode() { return paymentMode; }
    public BigDecimal getChargeAmount() { return chargeAmount; }
    public String getStatus() { return status; }
    /** Người đã đóng buổi (gói A). */
    public SpaOutcome getOutcome() { return outcome; }
    /** Lễ tân đóng được ngay (Scheduled và đã qua giờ kết thúc). */
    public boolean isCanClose() { return canClose; }

    /** Gói B: mã therapist hiện tại của buổi ({@code 0} nếu không đọc). */
    private int therapistAccountId;

    public int getTherapistAccountId() { return therapistAccountId; }

    /**
     * Gắn mã therapist hiện tại (chỉ dùng khi dựng DTO trong Mapper).
     *
     * @return chính đối tượng này
     */
    public StaySessionDto withTherapistAccountId(int id) {
        this.therapistAccountId = id;
        return this;
    }

    /** Gói B: therapist đổi được cho buổi này (giữ nguyên giờ). */
    public java.util.List<TherapistChoiceDto> getReassignOptions() { return reassignOptions; }

    /**
     * Gắn danh sách therapist đổi được (chỉ dùng khi dựng DTO trong Service).
     *
     * @return chính đối tượng này
     */
    public StaySessionDto withReassignOptions(java.util.List<TherapistChoiceDto> options) {
        this.reassignOptions = options == null ? java.util.List.of() : java.util.List.copyOf(options);
        return this;
    }

    /** Còn {@code Scheduled} (chưa ai đóng). */
    public boolean isScheduled() { return SpaSessionStatus.SCHEDULED.toDbValue().equals(status); }
    /** Nhãn trạng thái theo ngôn ngữ đang chọn. */
    public String getStatusLabel() { return SpaSessionStatus.fromDbValue(status).getLabel(); }
    /** Khoá CSS của trạng thái, vd "completed", "no-show". */
    public String getStatusKey() { return status.toLowerCase(); }
    /** Giờ kết thúc, vd "11:00" — lễ tân / Admin đóng được buổi từ lúc này. */
    public String getEndLabel() { return SpaFormat.time(endTime); }

    /** Ngày của buổi, nhãn dài theo ngôn ngữ đang chọn. */
    public String getDateLabel() { return SpaFormat.longDate(startTime.toLocalDate()); }
    /** Khoảng giờ, vd "10:00 – 11:00". */
    public String getRangeLabel() { return SpaFormat.range(startTime, endTime); }
    /** Phí đã định dạng, vd "$85.00"; {@code chargeAmount} null → "". */
    public String getChargeLabel() { return SpaFormat.money(chargeAmount); }
    /** Nhãn cách thanh toán theo ngôn ngữ đang chọn; không có → "". */
    public String getPaymentModeLabel() { return paymentMode == null ? "" : paymentMode.getLabel(); }
}
