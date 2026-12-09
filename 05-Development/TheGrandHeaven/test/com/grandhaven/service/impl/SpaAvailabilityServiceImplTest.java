package com.grandhaven.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grandhaven.constant.DayAvailability;
import com.grandhaven.dto.request.SlotQuery;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** TC-UNIT-007 — gợi ý ngày khác (AF11-1); TC-UNIT-024 — mức còn chỗ theo ngày (Q13). Dữ liệu ca FX-004. */
class SpaAvailabilityServiceImplTest {

    private static List<LocalDate> suggest(FakeSpaDb db, String date) {
        SlotQuery q = new SlotQuery(11, LocalDate.parse(date), 1002, null, null, LocalDateTime.parse("2026-10-20T08:00"));
        return db.services(FakeSpaDb.clockBase()).availability().suggestNextDates(q, LocalDate.of(2026, 10, 24));
    }

    @Test
    @DisplayName("TC-UNIT-007 Gợi ý tối đa 3 ngày, bỏ ngày không có ca, không vượt check-out")
    void suggestsWithinStay() {
        FakeSpaDb db = FakeSpaDb.fixture();
        assertEquals(List.of(LocalDate.of(2026, 10, 22), LocalDate.of(2026, 10, 24)), suggest(db, "2026-10-21"));
        assertTrue(db.countCalls("findAvailableShiftsByDate") <= 3);
        assertTrue(db.calls.contains("findAvailableShiftsByDate:2026-10-22:Spa Therapist"));
        assertEquals(List.of(LocalDate.of(2026, 10, 24)), suggest(FakeSpaDb.fixture(), "2026-10-23"));
        assertEquals(List.of(), suggest(FakeSpaDb.fixture(), "2026-10-24"));
    }

    @Test
    @DisplayName("TC-UNIT-024 Q13: mức còn chỗ theo ngày — ngoài kỳ lưu trú / không có ca → NONE")
    void summarizesDays() {
        FakeSpaDb db = FakeSpaDb.fixture();
        SlotQuery q = new SlotQuery(11, LocalDate.of(2026, 10, 21), 1002, null, null,
                LocalDateTime.parse("2026-10-20T08:00"));
        List<LocalDate> dates = List.of(LocalDate.of(2026, 10, 19), LocalDate.of(2026, 10, 21),
                LocalDate.of(2026, 10, 23), LocalDate.of(2026, 10, 25));
        Map<LocalDate, DayAvailability> levels = db.services(FakeSpaDb.clockBase()).availability()
                .summarizeDays(q, dates, LocalDate.of(2026, 10, 20), LocalDate.of(2026, 10, 24));
        assertEquals(List.copyOf(dates), List.copyOf(levels.keySet()));
        assertEquals(DayAvailability.NONE, levels.get(LocalDate.of(2026, 10, 19)));   // trước nhận phòng
        assertEquals(DayAvailability.MANY, levels.get(LocalDate.of(2026, 10, 21)));   // còn nhiều khung
        assertEquals(DayAvailability.NONE, levels.get(LocalDate.of(2026, 10, 23)));   // không có ca
        assertEquals(DayAvailability.NONE, levels.get(LocalDate.of(2026, 10, 25)));   // sau trả phòng
    }

    @Test
    @DisplayName("TC-UNIT-024 Q13: ngưỡng mức ngày — 0 → NONE, dưới 25% → FEW, từ 25% → MANY")
    void dayAvailabilityThresholds() {
        assertEquals(DayAvailability.NONE, DayAvailability.of(0, 20));
        assertEquals(DayAvailability.FEW, DayAvailability.of(4, 20));
        assertEquals(DayAvailability.MANY, DayAvailability.of(5, 20));
        assertEquals(DayAvailability.MANY, DayAvailability.of(20, 20));
        assertEquals("few", DayAvailability.FEW.getCssName());
    }
}
