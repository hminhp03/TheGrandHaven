package com.grandhaven.constant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** TC-UNIT-008 — máy trạng thái {@code spa_session.session_status} (TS §6.8). */
class SpaSessionStatusTest {

    @Test
    @DisplayName("TC-UNIT-008 Bảng chuyển tiếp đúng 4 cặp hợp lệ trên 16")
    void transitionTableIsExact() {
        Set<String> allowed = Set.of("SCHEDULED>SCHEDULED", "SCHEDULED>COMPLETED", "SCHEDULED>NO_SHOW",
                "SCHEDULED>CANCELLED");
        assertEquals(4, SpaSessionStatus.values().length);
        int trueCount = 0;
        for (SpaSessionStatus from : SpaSessionStatus.values()) {
            for (SpaSessionStatus to : SpaSessionStatus.values()) {
                boolean ok = from.canTransitionTo(to);
                assertEquals(allowed.contains(from + ">" + to), ok, from + ">" + to);   // Oracle: TS §6.8
                trueCount += ok ? 1 : 0;
            }
        }
        assertEquals(4, trueCount);
    }

    @Test
    @DisplayName("TC-UNIT-008 fromDbValue; Pending Payment đã bỏ (Q4); chỉ Scheduled chiếm chỗ")
    void dbValues() {
        assertEquals(SpaSessionStatus.NO_SHOW, SpaSessionStatus.fromDbValue("No-Show"));
        assertEquals(SpaSessionStatus.CANCELLED, SpaSessionStatus.fromDbValue("Cancelled"));
        assertThrows(IllegalArgumentException.class, () -> SpaSessionStatus.fromDbValue("Pending Payment"));
        assertThrows(IllegalArgumentException.class, () -> SpaSessionStatus.fromDbValue("bogus"));
        for (SpaSessionStatus s : SpaSessionStatus.values()) {
            assertEquals(s == SpaSessionStatus.SCHEDULED, s.occupiesSlot(), s.name());
        }
    }
}
