package com.grandhaven.dto.response;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grandhaven.constant.SlotEmptyReason;
import com.grandhaven.constant.SlotStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** TC-UNIT-025 — gộp lưới giờ thành ô hiển thị và chia nhóm Sáng / Chiều / Tối theo ca (Q13). */
class SlotSearchResponseTest {

    private static final LocalDate DAY = LocalDate.of(2026, 10, 21);
    private static final LocalDateTime OPEN = DAY.atTime(9, 0);

    /** Khung thứ {@code index} trên lưới 15 phút tính từ 09:00, dịch vụ 60 phút. */
    private static SlotDto bookable(int index) {
        LocalDateTime start = OPEN.plusMinutes(15L * index);
        return SlotDto.bookable(index, start, start.plusMinutes(60), 21, "Maya", 2, 2);
    }

    private static SlotDto off(int index, SlotStatus status) {
        LocalDateTime start = OPEN.plusMinutes(15L * index);
        return SlotDto.unavailable(index, start, start.plusMinutes(60), status, 0, 0);
    }

    @Test
    @DisplayName("TC-UNIT-025 Khung hết chỗ liền nhau gộp thành dải; khác trạng thái hoặc đứt quãng thì tách")
    void groupsConsecutiveUnavailable() {
        List<SlotDto> entries = List.of(bookable(0), off(1, SlotStatus.FULL), off(2, SlotStatus.FULL),
                off(3, SlotStatus.FULL), bookable(4), off(5, SlotStatus.FULL), off(7, SlotStatus.FULL),
                off(8, SlotStatus.YOUR_BOOKING));
        List<SlotDto> slots = List.of(entries.get(0), entries.get(4));
        SlotSearchResponse response = new SlotSearchResponse(DAY, slots, entries, SlotEmptyReason.NONE, List.of());
        List<SlotItemDto> items = response.getMorningItems();
        assertEquals(6, items.size());
        assertTrue(items.get(0).isBookable());
        assertEquals("09:00", items.get(0).getTimeLabel());
        assertFalse(items.get(1).isBookable());
        assertEquals(3, items.get(1).getSlotCount());
        assertEquals("09:15–09:45", items.get(1).getTimeLabel());
        assertEquals("slots.status.FULL", items.get(1).getStatusKey());
        assertEquals("10:15", items.get(3).getTimeLabel());     // khung 5 đứng riêng
        assertEquals("10:45", items.get(4).getTimeLabel());     // khung 7 không liền khung 5 → tách
        assertEquals(SlotStatus.YOUR_BOOKING, items.get(5).getStatus());
        assertEquals(2, response.getMorningSlots().size());
        assertEquals("your-booking", items.get(5).getStatus().getCssName());
    }

    @Test
    @DisplayName("TC-UNIT-025 Nhóm theo ca: trước 13:00 là Sáng, 13:00–16:59 là Chiều, từ 17:00 là Tối")
    void periodsFollowShifts() {
        SlotDto morning = bookable(15);      // 12:45
        SlotDto afternoon = bookable(16);    // 13:00
        SlotDto evening = bookable(32);      // 17:00
        SlotSearchResponse response = new SlotSearchResponse(DAY, List.of(morning, afternoon, evening),
                SlotEmptyReason.NONE, List.of());
        assertEquals(List.of(morning), response.getMorningSlots());
        assertEquals(List.of(afternoon), response.getAfternoonSlots());
        assertEquals(List.of(evening), response.getEveningSlots());
        assertEquals(1, response.getAfternoonItems().size());
    }

    @Test
    @DisplayName("TC-UNIT-025 Khung chọn được không thể tạo bằng unavailable(); số chỗ 1 → LAST_ONE")
    void slotFactories() {
        SlotDto lastOne = SlotDto.bookable(0, OPEN, OPEN.plusMinutes(60), 22, "Sofia", 3, 1);
        assertEquals(SlotStatus.LAST_ONE, lastOne.getStatus());
        assertEquals(1, lastOne.getCapacity());
        try {
            SlotDto.unavailable(0, OPEN, OPEN.plusMinutes(60), SlotStatus.AVAILABLE, 1, 1);
            throw new AssertionError("expected IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("AVAILABLE"));
        }
    }
}
