package com.grandhaven.service.impl;

import com.grandhaven.dto.response.OccupiedInterval;
import com.grandhaven.dto.response.TherapistShift;
import com.grandhaven.model.TreatmentRoom;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * SlotFinderInput — đầu vào của {@link SpaSlotFinder}: dữ liệu thô của MỘT ngày đã đọc từ DB.
 *
 * <p>Layer:   DTO (nội bộ Service)
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC12
 * <p>BR:      BR-01
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>ADR: ADR-M3-002
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaAvailabilityServiceImpl → [SlotFinderInput] → SpaSlotFinder.find()
 * </pre>
 *
 * @param shifts               ca làm còn nhận khách (Q-SHIFT), cùng một ngày
 * @param rooms                phòng phù hợp dịch vụ, không Maintenance (Q-ROOMS)
 * @param occupied             phiên đang chiếm chỗ ({@code Scheduled}) trong ngày (Q-BLOCKING)
 * @param recipientId          người nhận — bỏ các khung người này đã có phiên (I5)
 * @param durationMinutes      thời lượng dịch vụ
 * @param stepMinutes          bước lưới giờ
 * @param openTime             giờ mở cửa spa (Q11)
 * @param closeTime            giờ đóng cửa spa (Q11)
 * @param earliestStart        {@code now + spa.minLeadMinutes}
 * @param preferredTherapistId therapist khách ưu tiên (có thể {@code null})
 * @param therapistBreakMinutes phút nghỉ tối thiểu của therapist giữa hai buổi liền nhau (Q12)
 * @param roomBookingId        phòng villa của người đặt ({@code 0} nếu không biết) — để vào chung phòng đôi
 * @param spaServiceId         dịch vụ đang tìm giờ ({@code 0} nếu không biết)
 * @param partnerRecipientId   liệu trình đôi (Q14): người thứ hai của cặp — khác {@code 0} thì mỗi khung cần HAI
 *                             therapist rảnh, cả hai người rảnh và một phòng đôi trống hẳn; {@code 0} = buổi một người
 * @author Võ Quang Trường
 * @since v1.0
 */
public record SlotFinderInput(List<TherapistShift> shifts, List<TreatmentRoom> rooms, List<OccupiedInterval> occupied,
        int recipientId, int durationMinutes, int stepMinutes, LocalTime openTime, LocalTime closeTime,
        LocalDateTime earliestStart, Integer preferredTherapistId, int therapistBreakMinutes, int roomBookingId,
        int spaServiceId, int partnerRecipientId) {

    /** Buổi một người (không phải cặp liệu trình đôi). */
    public SlotFinderInput(List<TherapistShift> shifts, List<TreatmentRoom> rooms, List<OccupiedInterval> occupied,
            int recipientId, int durationMinutes, int stepMinutes, LocalTime openTime, LocalTime closeTime,
            LocalDateTime earliestStart, Integer preferredTherapistId, int therapistBreakMinutes, int roomBookingId,
            int spaServiceId) {
        this(shifts, rooms, occupied, recipientId, durationMinutes, stepMinutes, openTime, closeTime, earliestStart,
                preferredTherapistId, therapistBreakMinutes, roomBookingId, spaServiceId, 0);
    }

    /** Có tìm cho một cặp liệu trình đôi không. */
    public boolean isCouple() {
        return partnerRecipientId != 0;
    }

    /** Không biết phòng villa / dịch vụ ({@code 0}) → mọi phòng chỉ nhận một buổi tại một thời điểm. */
    public SlotFinderInput(List<TherapistShift> shifts, List<TreatmentRoom> rooms, List<OccupiedInterval> occupied,
            int recipientId, int durationMinutes, int stepMinutes, LocalTime openTime, LocalTime closeTime,
            LocalDateTime earliestStart, Integer preferredTherapistId, int therapistBreakMinutes) {
        this(shifts, rooms, occupied, recipientId, durationMinutes, stepMinutes, openTime, closeTime, earliestStart,
                preferredTherapistId, therapistBreakMinutes, 0, 0);
    }
}
