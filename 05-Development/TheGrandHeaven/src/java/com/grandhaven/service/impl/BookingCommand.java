package com.grandhaven.service.impl;

import com.grandhaven.constant.PaymentMode;
import com.grandhaven.model.SpaService;
import java.time.LocalDateTime;

/**
 * BookingCommand — đầu vào của {@link SpaBookingEngine} cho đặt buổi / đổi lịch. Service tạo từ session + DB, không
 * từ form.
 *
 * <p>Layer:   DTO (nội bộ Service)
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11, UC15 (AF11-2 khi đổi lịch)
 * <p>BR:      BR-01, BR-07
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>Spec: TS §8.3
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaSessionServiceImpl / ReceptionSpaServiceImpl → [BookingCommand] → SpaBookingEngine (khoá, ghi phiên, ghi phí)
 * </pre>
 *
 * <p>{@code recipientGuestProfileId} là KHOÁ người dùng liệu trình ({@link com.grandhaven.spa.support.RecipientKey}):
 * dương = {@code guest_profile_id}, âm = {@code -declaration_id} của khách chỉ có bản khai lưu trú.
 *
 * <p>{@code bookedByKey} (Q25) là khoá NGƯỜI ĐẶT LỊCH cùng quy ước: một người đang ở chính phòng đó, Service đã kiểm
 * tra (M3-020); {@code 0} = không gắn người nào (lễ tân đặt, hoặc đổi lịch — người đặt không đổi).
 * {@code actorAccountId} là tài khoản thực sự bấm đặt.
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
record BookingCommand(Kind kind, int roomBookingId, int recipientGuestProfileId, int actorAccountId, int bookedByKey,
        SpaService service, LocalDateTime start, int therapistAccountId, Integer excludeSessionId,
        PaymentMode paymentMode, String notesEncrypted, LocalDateTime now, String correlationId) {

    /** Loại buổi: trong gói (trừ hạn mức phòng) hoặc trả phí (ghi dòng phí vào folio — BR-07). */
    enum Kind {
        INCLUDED,
        PAID
    }

    /** Giờ kết thúc = giờ bắt đầu + thời lượng dịch vụ. */
    LocalDateTime end() {
        return start.plusMinutes(service.getDurationMinutes());
    }
}
