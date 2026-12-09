package com.grandhaven.dto.request;

import com.grandhaven.constant.PaymentMode;
import java.time.LocalDateTime;

/**
 * PaidSpaBookingRequest — khách đặt buổi trả phí (UC11 – mở rộng).
 *
 * <p>Không có trường giá (ADR-M3-006). {@code roomBookingId} chỉ là lựa chọn của khách khi có nhiều phòng
 * Checked-In; Service luôn kiểm tra quyền (ADR-M3-007), {@code null} = tài khoản chỉ có một phòng.
 *
 * <p>Layer:   DTO
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11 (mở rộng — buổi trả phí)
 * <p>BR:      BR-01, BR-07
 * <p>Actor:   Guest
 *
 * <p>Spec: TS §8.3
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   spa-time-slot.jsp → ScheduleSpaSessionServlet → [PaidSpaBookingRequest] → SpaSessionServiceImpl.bookPaidSession()
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public record PaidSpaBookingRequest(int spaServiceId, LocalDateTime startTime, int therapistAccountId, String notes,
        PaymentMode paymentMode, Integer roomBookingId, Integer recipientGuestProfileId, Integer bookedByKey,
        Integer partnerGuestProfileId, int partnerTherapistAccountId) {

    /** Buổi một người (không phải liệu trình đôi). */
    public PaidSpaBookingRequest(int spaServiceId, LocalDateTime startTime, int therapistAccountId, String notes,
            PaymentMode paymentMode, Integer roomBookingId, Integer recipientGuestProfileId, Integer bookedByKey) {
        this(spaServiceId, startTime, therapistAccountId, notes, paymentMode, roomBookingId, recipientGuestProfileId,
                bookedByKey, null, 0);
    }

    /** Không chọn người đặt lịch (Q25): mặc định là chính khách đang đăng nhập (nếu họ ở trong phòng). */
    public PaidSpaBookingRequest(int spaServiceId, LocalDateTime startTime, int therapistAccountId, String notes,
            PaymentMode paymentMode, Integer roomBookingId, Integer recipientGuestProfileId) {
        this(spaServiceId, startTime, therapistAccountId, notes, paymentMode, roomBookingId, recipientGuestProfileId,
                null);
    }

    /** Không chọn phòng: tài khoản chỉ có một phòng Checked-In. */
    public PaidSpaBookingRequest(int spaServiceId, LocalDateTime startTime, int therapistAccountId, String notes,
            PaymentMode paymentMode) {
        this(spaServiceId, startTime, therapistAccountId, notes, paymentMode, null, null, null);
    }

    /** Có chọn phòng nhưng không chọn người dùng liệu trình: người nhận là chính khách đang đăng nhập. */
    public PaidSpaBookingRequest(int spaServiceId, LocalDateTime startTime, int therapistAccountId, String notes,
            PaymentMode paymentMode, Integer roomBookingId) {
        this(spaServiceId, startTime, therapistAccountId, notes, paymentMode, roomBookingId, null, null);
    }
}
