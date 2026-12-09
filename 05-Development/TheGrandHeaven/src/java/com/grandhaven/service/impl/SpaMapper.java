package com.grandhaven.service.impl;

import com.grandhaven.constant.PaymentMode;
import com.grandhaven.constant.SpaSessionStatus;
import com.grandhaven.dto.response.GuestSessionRow;
import com.grandhaven.dto.response.OverdueSessionDto;
import com.grandhaven.dto.response.OverdueSessionRow;
import com.grandhaven.dto.response.PaidServiceDto;
import com.grandhaven.dto.response.SpaSessionResponse;
import com.grandhaven.dto.response.StaySessionDto;
import com.grandhaven.dto.response.StaySessionRow;
import com.grandhaven.dto.response.TherapistSessionResponse;
import com.grandhaven.dto.response.TherapistSessionRow;
import com.grandhaven.model.SpaService;
import com.grandhaven.util.SpaSchedulingPolicy;
import com.grandhaven.util.SpaDemoConfig;
import java.time.LocalDateTime;

/**
 * SpaMapper — chuyển read model sang DTO hiển thị. Không bao giờ chép {@code notes} ra DTO của khách / lễ tân.
 *
 * <p>Layer:   Utility (nội bộ Service)
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11–UC15
 * <p>BR:      BR-03 (không lộ ghi chú / dữ liệu sức khoẻ ra DTO của khách và lễ tân)
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaSessionDao (GuestSessionRow, TherapistSessionRow, StaySessionRow) → [SpaMapper] → *Response / *Dto → JSP
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
final class SpaMapper {

    private SpaMapper() {
    }

    /** UC11 — dòng buổi của khách; cờ đổi / huỷ chỉ bật khi còn Scheduled và còn hơn 24 giờ (Q10). */
    static SpaSessionResponse toResponse(GuestSessionRow row, SpaSchedulingPolicy policy, LocalDateTime now) {
        return toResponse(row, policy, now, null);
    }

    /** Như trên, kèm tên người dùng liệu trình (phòng nhiều người: mỗi buổi ghi rõ dành cho ai). */
    static SpaSessionResponse toResponse(GuestSessionRow row, SpaSchedulingPolicy policy, LocalDateTime now,
            String recipientName) {
        boolean isScheduled = SpaSessionStatus.SCHEDULED.toDbValue().equals(row.sessionStatus());
        // UC11: chỉ buổi còn Scheduled và còn trong hạn mới được đổi / huỷ (cờ dùng cho nút trên JSP)
        boolean isChangeable = isScheduled && policy.canChange(row.startTime(), now);
        return new SpaSessionResponse(row.sessionId(), row.spaServiceId(), row.serviceName(), row.startTime(),
                row.endTime(), row.therapistName(), row.roomName(), row.sessionStatus(), row.extra(),
                PaymentMode.parse(row.paymentMode()), row.chargeAmount(), isChangeable, isChangeable,
                row.roomBookingId(), row.recipientGuestProfileId(), recipientName, row.bookedBy())
                .withCancel(row.cancel());
    }

    /**
     * UC13 / UC14 — dòng lịch của therapist; therapist ghi "Khách không đến" khi còn Scheduled và đã tới giờ bắt đầu,
     * ghi "Hoàn thành" khi đã qua 50% thời lượng (Q30, cờ canComplete); lễ tân / Admin
     * (gói A) đóng khi còn Scheduled và đã qua giờ kết thúc. Kèm người đã đóng buổi.
     */
    static TherapistSessionResponse toTherapist(TherapistSessionRow row, LocalDateTime now) {
        boolean isScheduled = SpaSessionStatus.SCHEDULED.toDbValue().equals(row.sessionStatus());
        // UC13 / UC14: cờ đánh dấu chỉ bật khi buổi còn Scheduled; DTO không có notes (BR-03)
        return new TherapistSessionResponse(row.sessionId(), row.startTime(), row.endTime(), row.guestName(),
                row.therapistName(), row.serviceName(), row.roomName(), row.villaNumber(), row.sessionStatus(),
                isScheduled && SpaDemoConfig.canRecordOutcome(now, row.startTime()), row.bookedBy(),
                isScheduled && SpaDemoConfig.canStaffClose(now, row.startTime(), row.endTime()), row.outcome(),
                isScheduled && now.isBefore(row.endTime()),
                isScheduled && SpaDemoConfig.canComplete(now, row.startTime(), row.endTime()));
    }

    /** UC15 — dòng buổi sắp tới của kỳ lưu trú cho lễ tân (BR-03: không có ghi chú). */
    static StaySessionDto toStay(StaySessionRow row) {
        // BR-03: DTO của lễ tân không mang notes / dữ liệu sức khoẻ
        return new StaySessionDto(row.sessionId(), row.startTime(), row.endTime(), row.serviceName(), row.guestName(),
                row.therapistName(), row.roomName(), row.extra(), PaymentMode.parse(row.paymentMode()),
                row.chargeAmount(), row.bookedBy()).withTherapistAccountId(row.therapistAccountId());
    }

    /**
     * Gói A — buổi đã bắt đầu của phòng cho lễ tân: trạng thái, người đóng; còn Scheduled thì kèm lễ tân đóng được chưa
     * (đã qua giờ kết thúc). Không có tự đóng — buổi chưa đóng chặn check-out (BR-02).
     */
    static StaySessionDto toStarted(StaySessionRow row, LocalDateTime now) {
        boolean isScheduled = SpaSessionStatus.SCHEDULED.toDbValue().equals(row.status());
        // BR-02: buổi Scheduled đã qua giờ kết thúc phải được đóng, nếu không sẽ chặn check-out
        return new StaySessionDto(row.sessionId(), row.startTime(), row.endTime(), row.serviceName(), row.guestName(),
                row.therapistName(), row.roomName(), row.extra(), PaymentMode.parse(row.paymentMode()),
                row.chargeAmount(), row.bookedBy(), row.status(), row.outcome(),
                isScheduled && SpaDemoConfig.canStaffClose(now, row.startTime(), row.endTime()));
    }

    /** Gói A — dòng "buổi quá giờ chưa đóng" của lễ tân (nhắc đóng để không chặn check-out). */
    static OverdueSessionDto toOverdue(OverdueSessionRow row) {
        return new OverdueSessionDto(row.sessionId(), row.roomBookingId(), row.villaNumber(), row.startTime(),
                row.endTime(), row.guestName(), row.therapistName(), row.serviceName());
    }

    /** Dịch vụ cho danh mục công khai (không gắn cờ trong gói). */
    static PaidServiceDto toPaid(SpaService service) {
        return toPaid(service, false);
    }

    /**
     * Dịch vụ kèm giá và cờ trong gói (Q6).
     *
     * @param service           dịch vụ spa
     * @param includedAvailable dịch vụ còn đặt được trong gói của phòng (Q6)
     * @return DTO hiển thị dịch vụ
     */
    static PaidServiceDto toPaid(SpaService service, boolean includedAvailable) {
        return new PaidServiceDto(service.getSpaServiceId(), service.getServiceName(), service.getDurationMinutes(),
                service.getPrice(), service.getCategory(), service.getDescription(), service.getDescriptionEn(),
                includedAvailable, service.getImagePath());
    }
}
