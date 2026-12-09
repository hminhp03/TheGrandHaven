package com.grandhaven.dto.response;

import com.grandhaven.constant.SlotEmptyReason;
import com.grandhaven.util.SpaFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * SlotSearchResponse — kết quả tìm slot UC12.
 *
 * <p>{@code slots} = các khung CHỌN ĐƯỢC; {@code entries} = mọi khung hiển thị trên lưới, gồm cả khung hết chỗ / trùng
 * lịch (Q13), để JSP nhóm thành các ô {@link SlotItemDto}. Không còn khung chọn được → {@code emptyReason}
 * (EF12-1..3) + {@code suggestedDates} (AF11-1).
 *
 * <p>Layer:   DTO
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC12 (EF12-1, EF12-2, EF12-3, AF11-1), UC11, UC15
 * <p>BR:      Không có
 * <p>Actor:   Guest, Receptionist
 *
 * <p>Spec: TS §8.3, Q13
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaAvailabilityServiceImpl.findAvailableSlots() → [SlotSearchResponse]
 *     → SpaSessionServiceImpl / ReceptionSpaServiceImpl → spa-time-slot.jsp / reception-spa.jsp
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public final class SlotSearchResponse {

    private final LocalDate date;
    private final List<SlotDto> slots;
    private final List<SlotDto> entries;
    private final SlotEmptyReason emptyReason;
    private final List<LocalDate> suggestedDates;

    /**
     * Kết quả chỉ có khung chọn được (lưới hiển thị = chính các khung đó).
     *
     * @param date           ngày tìm
     * @param slots          các khung chọn được
     * @param emptyReason    lý do rỗng (EF12-1..3) hoặc {@code NONE}
     * @param suggestedDates ngày gợi ý khi rỗng (AF11-1)
     */
    public SlotSearchResponse(LocalDate date, List<SlotDto> slots, SlotEmptyReason emptyReason,
            List<LocalDate> suggestedDates) {
        this(date, slots, slots, emptyReason, suggestedDates);
    }

    /**
     * Kết quả đầy đủ cho lưới giờ (Q13).
     *
     * @param date           ngày tìm
     * @param slots          các khung chọn được
     * @param entries        mọi khung hiển thị theo thứ tự giờ (gồm cả khung hết chỗ / trùng lịch)
     * @param emptyReason    lý do rỗng (EF12-1..3) hoặc {@code NONE}
     * @param suggestedDates ngày gợi ý khi rỗng (AF11-1)
     */
    public SlotSearchResponse(LocalDate date, List<SlotDto> slots, List<SlotDto> entries,
            SlotEmptyReason emptyReason, List<LocalDate> suggestedDates) {
        this.date = date;
        this.slots = slots == null ? List.of() : List.copyOf(slots);
        this.entries = entries == null ? this.slots : List.copyOf(entries);
        this.emptyReason = emptyReason == null ? SlotEmptyReason.NONE : emptyReason;
        this.suggestedDates = suggestedDates == null ? List.of() : List.copyOf(suggestedDates);
    }

    public LocalDate getDate() { return date; }
    public List<SlotDto> getSlots() { return slots; }
    /** Mọi khung hiển thị trên lưới (gồm cả khung không chọn được). */
    public List<SlotDto> getEntries() { return entries; }
    public SlotEmptyReason getEmptyReason() { return emptyReason; }
    public List<LocalDate> getSuggestedDates() { return suggestedDates; }

    /** Không có slot nào ("empty" là từ khoá EL nên không đặt tên isEmpty). */
    public boolean isNoSlots() { return slots.isEmpty(); }
    /** Ngày đang tìm, nhãn dài theo ngôn ngữ đang chọn. */
    public String getDateLabel() { return SpaFormat.longDate(date); }

    /**
     * Các ngày gợi ý (AF11-1) dạng {@link DateOptionDto} để JSP hiển thị.
     *
     * @return danh sách mới, cùng thứ tự với {@code suggestedDates}
     */
    public List<DateOptionDto> getSuggestedDateOptions() {
        List<DateOptionDto> options = new ArrayList<>();
        for (LocalDate suggestedDate : suggestedDates) {
            options.add(new DateOptionDto(suggestedDate));
        }
        return options;
    }

    /** Slot buổi sáng chọn được (trước 13h). */
    public List<SlotDto> getMorningSlots() { return byPeriod("MORNING"); }
    /** Slot buổi chiều chọn được (13h–17h). */
    public List<SlotDto> getAfternoonSlots() { return byPeriod("AFTERNOON"); }
    /** Slot buổi tối chọn được (từ 17h). */
    public List<SlotDto> getEveningSlots() { return byPeriod("EVENING"); }

    /** Các ô của buổi sáng trên lưới (Q13). */
    public List<SlotItemDto> getMorningItems() { return itemsOf("MORNING"); }
    /** Các ô của buổi chiều trên lưới (Q13). */
    public List<SlotItemDto> getAfternoonItems() { return itemsOf("AFTERNOON"); }
    /** Các ô của buổi tối trên lưới (Q13). */
    public List<SlotItemDto> getEveningItems() { return itemsOf("EVENING"); }

    private List<SlotDto> byPeriod(String period) {
        List<SlotDto> matched = new ArrayList<>();
        for (SlotDto slot : slots) {
            if (period.equals(slot.getPeriod())) {
                matched.add(slot);
            }
        }
        return matched;
    }

    /**
     * Q13: nhóm lưới của một buổi thành ô. Khung chọn được → một ô riêng; các khung LIỀN NHAU (chỉ số lưới liên tiếp)
     * cùng không chọn được và cùng trạng thái → gộp thành một dải.
     */
    private List<SlotItemDto> itemsOf(String period) {
        List<SlotItemDto> items = new ArrayList<>();
        SlotDto runFirst = null;
        SlotDto runLast = null;
        int runCount = 0;
        for (SlotDto entry : entries) {
            if (!period.equals(entry.getPeriod())) {
                continue;
            }
            boolean continuesRun = runFirst != null && !entry.isBookable()
                    && entry.getStatus() == runFirst.getStatus()
                    && entry.getGridIndex() == runLast.getGridIndex() + 1;
            if (continuesRun) {
                runLast = entry;
                runCount++;
                continue;
            }
            if (runFirst != null) {
                items.add(new SlotItemDto(runFirst, runLast, runCount));
                runFirst = null;
            }
            if (entry.isBookable()) {
                items.add(new SlotItemDto(entry, entry, 1));
            } else {
                runFirst = entry;
                runLast = entry;
                runCount = 1;
            }
        }
        if (runFirst != null) {
            items.add(new SlotItemDto(runFirst, runLast, runCount));
        }
        return items;
    }
}
