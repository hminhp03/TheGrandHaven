package com.grandhaven.dto.request;

import com.grandhaven.constant.SpaBookingMode;
import java.time.LocalDate;

/**
 * GuestSlotRequest — khách tìm slot (UC11 bước 3–5).
 *
 * <p>{@code excludeSessionId} chỉ có khi đổi lịch (L22).

 * <p>{@code roomBookingId} chỉ là LỰA CHỌN của khách khi tài khoản có nhiều phòng Checked-In (màn chọn phòng); Service
 * luôn kiểm tra khách là người đặt hoặc thành viên của phòng đó — không bao giờ tin giá trị này (ADR-M3-007).
 * {@code null} = tài khoản chỉ có một phòng, Service tự lấy.
 *
 * <p>Layer:   DTO
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11, UC12, AF11-2
 * <p>BR:      Không có
 * <p>Actor:   Guest
 *
 * <p>Spec: TS §8.3
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   spa-booking.jsp → ScheduleSpaSessionServlet → [GuestSlotRequest] → SpaSessionServiceImpl.findSlots()
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public record GuestSlotRequest(int spaServiceId, LocalDate date, SpaBookingMode mode, Integer preferredTherapistId,
        Integer excludeSessionId, Integer roomBookingId, Integer recipientGuestProfileId,
        Integer partnerGuestProfileId) {

    /** Không có người thứ hai (buổi một người). */
    public GuestSlotRequest(int spaServiceId, LocalDate date, SpaBookingMode mode, Integer preferredTherapistId,
            Integer excludeSessionId, Integer roomBookingId, Integer recipientGuestProfileId) {
        this(spaServiceId, date, mode, preferredTherapistId, excludeSessionId, roomBookingId, recipientGuestProfileId,
                null);
    }

    /** Không chọn phòng: tài khoản chỉ có một phòng Checked-In. */
    public GuestSlotRequest(int spaServiceId, LocalDate date, SpaBookingMode mode, Integer preferredTherapistId,
            Integer excludeSessionId) {
        this(spaServiceId, date, mode, preferredTherapistId, excludeSessionId, null, null);
    }

    /** Có chọn phòng nhưng không chọn người dùng liệu trình: người nhận là chính khách đang đăng nhập. */
    public GuestSlotRequest(int spaServiceId, LocalDate date, SpaBookingMode mode, Integer preferredTherapistId,
            Integer excludeSessionId, Integer roomBookingId) {
        this(spaServiceId, date, mode, preferredTherapistId, excludeSessionId, roomBookingId, null);
    }
}
