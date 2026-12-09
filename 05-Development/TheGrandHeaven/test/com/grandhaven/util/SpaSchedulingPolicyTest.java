package com.grandhaven.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** TC-UNIT-009 — cấu hình và hạn 24 giờ (Q10: còn đúng 24 giờ là đã chốt). */
class SpaSchedulingPolicyTest {

    @Test
    @DisplayName("TC-UNIT-009 A: mặc định FX-007 khi thiếu tham số")
    void defaults() {
        SpaSchedulingPolicy p = SpaSchedulingPolicy.defaults();
        assertEquals(LocalTime.of(8, 0), p.openTime());
        assertEquals(LocalTime.of(22, 0), p.closeTime());
        assertEquals(30, p.slotStepMinutes());
        assertEquals(60, p.minLeadMinutes());
        assertEquals(24, p.changeMinHours());
        assertEquals(3, p.suggestDays());
        assertEquals(5000, p.lockTimeoutMs());
        assertEquals(500, p.notesMaxLength());
        assertEquals(200, p.cancelReasonMaxLength());
        assertEquals(15, p.therapistBreakMinutes());   // Q12
    }

    @Test
    @DisplayName("TC-UNIT-009 A: giá trị sai báo lỗi có tên tham số")
    void invalidValues() {
        assertEquals(15, SpaSchedulingPolicy.fromParams(Map.of("spa.slot.stepMinutes", "15")::get).slotStepMinutes());
        for (String bad : new String[] {"0", "-5", "abc"}) {
            IllegalStateException e = assertThrows(IllegalStateException.class,
                    () -> SpaSchedulingPolicy.fromParams(Map.of("spa.slot.stepMinutes", bad)::get));
            assertTrue(e.getMessage().contains("spa.slot.stepMinutes"), e.getMessage());
        }
        assertThrows(IllegalStateException.class, () -> SpaSchedulingPolicy.fromParams(
                Map.of("spa.openTime", "22:00", "spa.closeTime", "08:00")::get));
    }

    @Test
    @DisplayName("TC-UNIT-009 B: canChange — 24h01′ được, đúng 24h00′ và ít hơn là đã chốt")
    void canChangeOnlyWhenMoreThan24h() {
        SpaSchedulingPolicy p = SpaSchedulingPolicy.defaults();
        LocalDateTime start = LocalDateTime.parse("2026-10-22T10:00");
        String[][] rows = {{"2026-10-21T09:58", "true"}, {"2026-10-21T09:59", "true"}, {"2026-10-21T10:00", "false"},
            {"2026-10-21T10:01", "false"}, {"2026-10-22T10:30", "false"}};
        for (String[] r : rows) {
            assertEquals(Boolean.parseBoolean(r[1]), p.canChange(start, LocalDateTime.parse(r[0])), r[0]);   // Oracle: Q10
        }
    }
}
