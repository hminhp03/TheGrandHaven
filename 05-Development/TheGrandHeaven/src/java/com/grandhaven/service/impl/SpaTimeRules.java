package com.grandhaven.service.impl;

import com.grandhaven.spa.support.BusinessException;
import com.grandhaven.util.SpaSchedulingPolicy;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * SpaTimeRules — kiểm tra giờ đặt trước khi khoá (M3-010, M3-002). Việc "nằm trọn trong một ca" kiểm tra lại dưới
 * khoá bằng Q-SHIFT-COVER.
 *
 * <p>Layer:   Utility (nội bộ Service)
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11 (gồm AF11-2 đổi lịch), UC15
 * <p>BR:      Không có
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>Spec: TS §10 (M3-010), Q11
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaSessionServiceImpl / ReceptionSpaServiceImpl → [SpaTimeRules].validate() → (rồi mới) SpaBookingEngine
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
final class SpaTimeRules {

    private SpaTimeRules() {
    }

    /**
     * Kiểm tra giờ bắt đầu của một buổi trước khi vào transaction khoá (Q11: trong giờ mở cửa, đúng lưới bước).
     *
     * @param policy          cấu hình lịch spa
     * @param start           giờ bắt đầu khách / lễ tân chọn
     * @param durationMinutes thời lượng dịch vụ
     * @param checkIn         ngày check-in của kỳ lưu trú
     * @param checkOut        ngày cuối cùng được đặt của kỳ lưu trú (ngày trước ngày check-out, ActiveStay.lastSpaDay)
     * @param now             thời điểm hiện tại
     * @throws BusinessException M3-010 khi trước {@code now + lead}, lệch lưới bước, ngoài giờ mở cửa hoặc qua ngày;
     *                           M3-002 khi ngày nằm ngoài kỳ lưu trú
     */
    // [GIẢI THÍCH] NÓI GỌN: kiểm nhanh giờ đặt TRƯỚC khi vào transaction (rẻ, không cần khoá): đủ xa hiện tại 60 phút, nằm gọn trong giờ
    // mở cửa cùng ngày, đúng lưới 30 phút, trong kỳ lưu trú. Chặn cả trường hợp người dùng tự sửa giá trị form gửi giờ lạ.
    static void validate(SpaSchedulingPolicy policy, LocalDateTime start, int durationMinutes, LocalDate checkIn,
            LocalDate checkOut, LocalDateTime now) {
        // [GIẢI THÍCH] Giờ kết thúc = giờ bắt đầu + thời lượng dịch vụ (vd 60 phút). Mọi luật bên dưới so cả bắt đầu lẫn kết thúc.
        LocalDateTime end = start.plusMinutes(durationMinutes);
        // [GIẢI THÍCH] Luật 1 — đặt trước tối thiểu 60 phút: giờ bắt đầu phải từ (bây giờ + 60 phút) trở đi, không thì M3-010.
        if (start.isBefore(now.plusMinutes(policy.minLeadMinutes()))) {
            throw new BusinessException("M3-010");
        }
        LocalTime openTime = policy.openTime();
        LocalTime closeTime = policy.closeTime();
        LocalDate day = start.toLocalDate();
        // Q11: buổi nằm trong giờ mở cửa của cùng một ngày, giờ bắt đầu tròn phút
        // [GIẢI THÍCH] Luật 2 — trong giờ mở cửa: không qua ngày hôm sau, bắt đầu >= 09:00, kết thúc <= 22:00, giây = 0.
        if (!end.toLocalDate().equals(day) || start.toLocalTime().isBefore(openTime)
                || end.toLocalTime().isAfter(closeTime) || start.getSecond() != 0 || start.getNano() != 0) {
            throw new BusinessException("M3-010");
        }
        // [GIẢI THÍCH] Luật 3 — đúng lưới slot: số phút tính từ giờ mở cửa phải chia hết cho bước (30 phút).
        // Ví dụ 09:00 mở cửa: 10:30 hợp lệ (90 % 30 = 0), 10:20 không hợp lệ -> chặn người sửa form gửi giờ lẻ.
        long minutesFromOpen = Duration.between(day.atTime(openTime), start).toMinutes();
        if (minutesFromOpen % policy.slotStepMinutes() != 0) {
            throw new BusinessException("M3-010");
        }
        // UC11: chỉ đặt trong kỳ lưu trú (từ ngày check-in tới ngày trước ngày check-out)
        // [GIẢI THÍCH] Luật 4 — trong kỳ lưu trú: từ ngày check-in tới ngày TRƯỚC ngày check-out (checkOut ở đây = lastSpaDay), không thì M3-002.
        if (day.isBefore(checkIn) || day.isAfter(checkOut)) {
            throw new BusinessException("M3-002");
        }
    }
}
