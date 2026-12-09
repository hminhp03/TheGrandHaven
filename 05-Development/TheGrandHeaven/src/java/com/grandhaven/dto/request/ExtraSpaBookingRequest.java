package com.grandhaven.dto.request;

import com.grandhaven.constant.PaymentMode;
import com.grandhaven.constant.SpaBookingMode;
import java.time.LocalDateTime;

/**
 * ExtraSpaBookingRequest — lễ tân đặt buổi cho người đang ở phòng (UC15): buổi trả phí, hoặc (gói C) buổi trong gói.
 *
 * <p>Lễ tân không nhập {@code notes}, không nhập giá. {@code mode} là loại buổi màn hình đã hiện cho lễ tân (trong gói
 * / trả phí); Service kiểm lại dưới khoá — hạn mức vừa hết thì báo lỗi chứ KHÔNG tự đổi sang tính phí.
 * {@code paymentMode} chỉ bắt buộc với buổi trả phí.
 *
 * <p>Layer:   DTO
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC15
 * <p>BR:      BR-01, BR-07
 * <p>Actor:   Receptionist
 *
 * <p>Spec: TS §8.3
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   reception-spa.jsp → ReceptionSpaServlet → [ExtraSpaBookingRequest] → ReceptionSpaServiceImpl.bookExtraSession()
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public record ExtraSpaBookingRequest(int roomBookingId, int recipientGuestProfileId, int spaServiceId,
        LocalDateTime startTime, int therapistAccountId, PaymentMode paymentMode, SpaBookingMode mode,
        int partnerGuestProfileId, int partnerTherapistAccountId) {

    /** Buổi một người (không phải liệu trình đôi). */
    public ExtraSpaBookingRequest(int roomBookingId, int recipientGuestProfileId, int spaServiceId,
            LocalDateTime startTime, int therapistAccountId, PaymentMode paymentMode, SpaBookingMode mode) {
        this(roomBookingId, recipientGuestProfileId, spaServiceId, startTime, therapistAccountId, paymentMode, mode,
                0, 0);
    }

    /** Buổi trả phí (trước gói C). */
    public ExtraSpaBookingRequest(int roomBookingId, int recipientGuestProfileId, int spaServiceId,
            LocalDateTime startTime, int therapistAccountId, PaymentMode paymentMode) {
        this(roomBookingId, recipientGuestProfileId, spaServiceId, startTime, therapistAccountId, paymentMode,
                SpaBookingMode.PAID);
    }

    /** Thiếu loại buổi → trả phí. */
    public ExtraSpaBookingRequest {
        mode = mode == null ? SpaBookingMode.PAID : mode;
    }

    /** Buổi trong gói (gói C). */
    public boolean isIncluded() {
        return mode == SpaBookingMode.INCLUDED;
    }
}
