package com.grandhaven.dto.response;

import com.grandhaven.constant.PaymentMode;
import com.grandhaven.constant.SpaSessionStatus;
import com.grandhaven.util.SpaFormat;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * SpaSessionResponse — một buổi spa theo góc nhìn khách / lễ tân. KHÔNG có {@code notes}.
 *
 * <p>{@code reschedulable} / {@code cancellable} = {@code Scheduled} và còn hơn 24 giờ (Q10).
 *
 * <p>Layer:   DTO
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11 (AF11-2), UC15
 * <p>BR:      Không có
 * <p>Actor:   Guest, Receptionist
 *
 * <p>Spec: TS §8.3
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaSessionServiceImpl / ReceptionSpaServiceImpl → SpaMapper.toResponse() → [SpaSessionResponse]
 *     → spa-booking.jsp / spa-booking-confirmation.jsp / reception-spa.jsp
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public final class SpaSessionResponse {

    private final int sessionId;
    private final int spaServiceId;
    private final String serviceName;
    private final LocalDateTime startTime;
    private final LocalDateTime endTime;
    private final String therapistName;
    private final String roomName;
    private final String status;
    private final boolean extra;
    private final PaymentMode paymentMode;
    private final BigDecimal chargeAmount;
    private final boolean reschedulable;
    private final boolean cancellable;
    private final int roomBookingId;
    private final int recipientGuestProfileId;
    private final String recipientName;
    private final SpaBookedBy bookedBy;
    /** Gói B: ai đã huỷ buổi + lý do (lịch trình hiện câu trung tính cho buổi bị phía spa huỷ). */
    private SpaCancelInfo cancel = SpaCancelInfo.none();

    public SpaSessionResponse(int sessionId, int spaServiceId, String serviceName, LocalDateTime startTime,
            LocalDateTime endTime, String therapistName, String roomName, String status, boolean extra,
            PaymentMode paymentMode, BigDecimal chargeAmount, boolean reschedulable, boolean cancellable) {
        this(sessionId, spaServiceId, serviceName, startTime, endTime, therapistName, roomName, status, extra,
                paymentMode, chargeAmount, reschedulable, cancellable, 0);
    }

    /** Kèm phòng ({@code room_booking}) của buổi — để các nút Đổi / Huỷ / quay lại giữ đúng phòng đã chọn. */
    public SpaSessionResponse(int sessionId, int spaServiceId, String serviceName, LocalDateTime startTime,
            LocalDateTime endTime, String therapistName, String roomName, String status, boolean extra,
            PaymentMode paymentMode, BigDecimal chargeAmount, boolean reschedulable, boolean cancellable,
            int roomBookingId) {
        this(sessionId, spaServiceId, serviceName, startTime, endTime, therapistName, roomName, status, extra,
                paymentMode, chargeAmount, reschedulable, cancellable, roomBookingId, 0, null);
    }

    /**
     * Kèm người dùng liệu trình ({@code recipientGuestProfileId} + tên) — phòng nhiều người cần biết buổi này dành
     * cho ai; thành viên cùng phòng đều thấy, đổi và huỷ được buổi của nhau.
     */
    public SpaSessionResponse(int sessionId, int spaServiceId, String serviceName, LocalDateTime startTime,
            LocalDateTime endTime, String therapistName, String roomName, String status, boolean extra,
            PaymentMode paymentMode, BigDecimal chargeAmount, boolean reschedulable, boolean cancellable,
            int roomBookingId, int recipientGuestProfileId, String recipientName) {
        this(sessionId, spaServiceId, serviceName, startTime, endTime, therapistName, roomName, status, extra,
                paymentMode, chargeAmount, reschedulable, cancellable, roomBookingId, recipientGuestProfileId,
                recipientName, SpaBookedBy.unknown());
    }

    /** Kèm người đặt lịch (Q25) — dòng "Đặt bởi" trên lịch trình, trang đặt lịch và trang xác nhận. */
    public SpaSessionResponse(int sessionId, int spaServiceId, String serviceName, LocalDateTime startTime,
            LocalDateTime endTime, String therapistName, String roomName, String status, boolean extra,
            PaymentMode paymentMode, BigDecimal chargeAmount, boolean reschedulable, boolean cancellable,
            int roomBookingId, int recipientGuestProfileId, String recipientName, SpaBookedBy bookedBy) {
        this.sessionId = sessionId;
        this.spaServiceId = spaServiceId;
        this.serviceName = serviceName;
        this.startTime = startTime;
        this.endTime = endTime;
        this.therapistName = therapistName;
        this.roomName = roomName;
        this.status = status;
        this.extra = extra;
        this.paymentMode = paymentMode;
        this.chargeAmount = chargeAmount;
        this.reschedulable = reschedulable;
        this.cancellable = cancellable;
        this.roomBookingId = roomBookingId;
        this.recipientGuestProfileId = recipientGuestProfileId;
        this.recipientName = recipientName;
        this.bookedBy = bookedBy == null ? SpaBookedBy.unknown() : bookedBy;
    }

    public int getSessionId() { return sessionId; }
    public int getSpaServiceId() { return spaServiceId; }
    public String getServiceName() { return serviceName; }
    public LocalDateTime getStartTime() { return startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public String getTherapistName() { return therapistName; }
    public String getRoomName() { return roomName; }
    /** Giá trị DB: Scheduled / Completed / No-Show / Cancelled. */
    public String getStatus() { return status; }
    public boolean isExtra() { return extra; }
    public PaymentMode getPaymentMode() { return paymentMode; }
    public BigDecimal getChargeAmount() { return chargeAmount; }
    public boolean isReschedulable() { return reschedulable; }
    public boolean isCancellable() { return cancellable; }
    /** Phòng ({@code room_booking}) của buổi; {@code 0} nếu bản dựng không kèm phòng. */
    public int getRoomBookingId() { return roomBookingId; }
    /** Hồ sơ khách của người dùng liệu trình; {@code 0} nếu bản dựng không kèm người nhận. */
    public int getRecipientGuestProfileId() { return recipientGuestProfileId; }
    /** Tên người dùng liệu trình; {@code null} nếu không có. */
    public String getRecipientName() { return recipientName; }
    /** Người đặt lịch (Q25). */
    public SpaBookedBy getBookedBy() { return bookedBy; }

    /** Gói B: ai đã huỷ buổi + lý do; {@link SpaCancelInfo#none()} khi chưa huỷ / không rõ. */
    public SpaCancelInfo getCancel() { return cancel; }

    /**
     * Gắn thông tin huỷ (chỉ dùng khi dựng DTO trong Service / Mapper).
     *
     * @return chính đối tượng này
     */
    public SpaSessionResponse withCancel(SpaCancelInfo info) {
        this.cancel = info == null ? SpaCancelInfo.none() : info;
        return this;
    }

    /** Buổi đã bị phía spa huỷ (therapist / lễ tân / Admin) — lịch trình hiện lý do cho khách. */
    public boolean isCancelledBySpa() {
        return SpaSessionStatus.CANCELLED.toDbValue().equals(status) && cancel.isBySpa();
    }

    /** Ngày của buổi, nhãn dài theo ngôn ngữ đang chọn. */
    public String getDateLabel() { return SpaFormat.longDate(startTime.toLocalDate()); }
    /** Ngày của buổi dạng ISO, vd {@code 2026-10-21}. */
    public String getDateIso() { return startTime.toLocalDate().toString(); }
    /** "Th10" / "Oct" — ô ngày của danh sách lịch. */
    public String getMonthLabel() { return SpaFormat.monthShort(startTime.toLocalDate()); }
    /** Khoảng giờ, vd "10:00 – 11:00". */
    public String getRangeLabel() { return SpaFormat.range(startTime, endTime); }
    /** Thời lượng buổi (phút) tính từ giờ bắt đầu / kết thúc. */
    public int getDurationMinutes() { return (int) java.time.Duration.between(startTime, endTime).toMinutes(); }
    /** Thời lượng đã định dạng, vd "60 phút". */
    public String getDurationLabel() { return SpaFormat.duration(getDurationMinutes()); }
    /** Phí đã định dạng, vd "$85.00"; {@code chargeAmount} null → "". */
    public String getChargeLabel() { return SpaFormat.money(chargeAmount); }
    /** Nhãn cách thanh toán theo ngôn ngữ đang chọn; không có → "". */
    public String getPaymentModeLabel() { return paymentMode == null ? "" : paymentMode.getLabel(); }
    /** Nhãn trạng thái theo ngôn ngữ đang chọn. */
    public String getStatusLabel() { return SpaSessionStatus.fromDbValue(status).getLabel(); }
    /** Khoá CSS: scheduled / completed / no-show / cancelled. */
    public String getStatusKey() { return status.toLowerCase(); }
    /** Buổi đang ở trạng thái {@code Scheduled}. */
    public boolean isScheduled() { return SpaSessionStatus.SCHEDULED.toDbValue().equals(status); }
}
