package com.grandhaven.dto.request;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * SlotQuery — truy vấn UC12 do Service tạo (không bao giờ lấy từ form).
 *
 * <p>Layer:   DTO
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC12 (AF11-1)
 * <p>BR:      Không có
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>Spec: TS §8.3
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaSessionServiceImpl / ReceptionSpaServiceImpl → [SlotQuery] → SpaAvailabilityServiceImpl.findAvailableSlots()
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public record SlotQuery(int spaServiceId, LocalDate date, int recipientGuestProfileId, Integer preferredTherapistId,
        Integer excludeSessionId, LocalDateTime now, int roomBookingId, int partnerRecipientId,
        Integer excludePartnerSessionId) {

    /**
     * Buổi một người.
     *
     * @param roomBookingId phòng villa ({@code 0} nếu không biết)
     */
    public SlotQuery(int spaServiceId, LocalDate date, int recipientGuestProfileId, Integer preferredTherapistId,
            Integer excludeSessionId, LocalDateTime now, int roomBookingId) {
        this(spaServiceId, date, recipientGuestProfileId, preferredTherapistId, excludeSessionId, now, roomBookingId,
                0, null);
    }

    /**
     * Liệu trình đôi (Q14): tìm giờ cho CẢ CẶP.
     *
     * @param partnerRecipientId      người thứ hai của cặp (khoá RecipientKey)
     * @param excludePartnerSessionId buổi cũ của người thứ hai khi đổi lịch cả cặp; {@code null} khi đặt mới
     * @return truy vấn mới, các trường khác giữ nguyên
     */
    public SlotQuery forCouple(int partnerRecipientId, Integer excludePartnerSessionId) {
        return new SlotQuery(spaServiceId, date, recipientGuestProfileId, preferredTherapistId, excludeSessionId, now,
                roomBookingId, partnerRecipientId, excludePartnerSessionId);
    }

    /** Không biết phòng villa ({@code 0}) → không được vào chung phòng đôi với buổi nào. */
    public SlotQuery(int spaServiceId, LocalDate date, int recipientGuestProfileId, Integer preferredTherapistId,
            Integer excludeSessionId, LocalDateTime now) {
        this(spaServiceId, date, recipientGuestProfileId, preferredTherapistId, excludeSessionId, now, 0);
    }

    /**
     * Cùng truy vấn cho ngày khác (AF11-1).
     *
     * @param otherDate ngày cần tìm
     * @return truy vấn mới, các trường khác giữ nguyên
     */
    public SlotQuery withDate(LocalDate otherDate) {
        return new SlotQuery(spaServiceId, otherDate, recipientGuestProfileId, preferredTherapistId, excludeSessionId,
                now, roomBookingId, partnerRecipientId, excludePartnerSessionId);
    }
}
