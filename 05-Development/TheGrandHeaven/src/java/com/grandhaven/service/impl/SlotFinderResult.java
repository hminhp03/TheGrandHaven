package com.grandhaven.service.impl;

import com.grandhaven.constant.SlotEmptyReason;
import com.grandhaven.dto.response.SlotDto;
import java.util.List;

/**
 * SlotFinderResult — kết quả của {@link SpaSlotFinder}: các khung gợi ý, hoặc lý do rỗng (EF12-1..3), kèm toàn bộ
 * lưới hiển thị (gồm khung hết chỗ / trùng lịch — Q13).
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
 *   SpaSlotFinder.find() → [SlotFinderResult] → SpaAvailabilityServiceImpl → SlotSearchResponse
 * </pre>
 *
 * @param slots   các khung giờ chọn được (therapist đã chọn kèm theo)
 * @param reason  {@code NONE} khi có khung; ngược lại NO_THERAPIST / NO_ROOM / NO_PAIR
 * @param entries mọi khung hiển thị theo thứ tự giờ: khung chọn được + khung {@code FULL} / {@code YOUR_BOOKING}
 * @author Võ Quang Trường
 * @since v1.0
 */
public record SlotFinderResult(List<SlotDto> slots, SlotEmptyReason reason, List<SlotDto> entries) {

    /**
     * Số khung chọn được.
     *
     * @return {@code slots.size()}
     */
    public int bookableCount() {
        return slots.size();
    }

    /**
     * Số khung hiển thị trên lưới (trong giờ có ca, sau thời điểm đặt sớm nhất).
     *
     * @return {@code entries.size()}
     */
    public int shownCount() {
        return entries.size();
    }
}
