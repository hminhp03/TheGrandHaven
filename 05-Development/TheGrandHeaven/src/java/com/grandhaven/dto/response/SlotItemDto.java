package com.grandhaven.dto.response;

import com.grandhaven.constant.SlotStatus;
import com.grandhaven.util.SpaFormat;

/**
 * SlotItemDto — một ô trên lưới giờ: hoặc MỘT khung chọn được, hoặc MỘT dải các khung liền nhau cùng không chọn được
 * (vd "10:00–11:30 · Hết chỗ") để trang không quá dài (Q13).
 *
 * <p>Layer:   DTO
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC12, UC11, UC15
 * <p>BR:      Không có
 * <p>Actor:   Guest, Receptionist
 *
 * <p>Spec: Q13
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SlotSearchResponse.getMorningItems() / getAfternoonItems() / getEveningItems() → [SlotItemDto]
 *       → spa-time-slot.jsp / reception-spa.jsp
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public final class SlotItemDto {

    private final SlotDto first;
    private final SlotDto last;
    private final int slotCount;

    /**
     * Tạo một ô.
     *
     * @param first     khung đầu (với khung chọn được: chính khung đó)
     * @param last      khung cuối của dải (với khung chọn được: chính khung đó)
     * @param slotCount số khung trong dải (1 với khung chọn được)
     */
    public SlotItemDto(SlotDto first, SlotDto last, int slotCount) {
        this.first = first;
        this.last = last;
        this.slotCount = slotCount;
    }

    /** Khung chọn được của ô (chỉ dùng khi {@link #isBookable()}). */
    public SlotDto getSlot() { return first; }
    public SlotStatus getStatus() { return first.getStatus(); }
    public int getSlotCount() { return slotCount; }
    /** Ô chọn được (một khung {@code AVAILABLE} / {@code LAST_ONE}). */
    public boolean isBookable() { return first.isBookable(); }
    /** Khoá chuỗi i18n của trạng thái, vd {@code slots.status.FULL}. */
    public String getStatusKey() { return "slots.status." + first.getStatus().name(); }

    /** Giờ hiển thị: "10:00" (một khung) hoặc "10:00–11:30" (dải giờ bắt đầu). */
    public String getTimeLabel() {
        if (slotCount <= 1) {
            return SpaFormat.time(first.getStartTime());
        }
        return SpaFormat.time(first.getStartTime()) + "–" + SpaFormat.time(last.getStartTime());
    }
}
