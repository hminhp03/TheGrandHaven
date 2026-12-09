package com.grandhaven.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** TC-UNIT-017 (Q30) — quy tắc "quá 50% thời lượng" của {@link SpaDemoConfig}. */
class SpaDemoConfigTest {

    private static final LocalDateTime START = LocalDateTime.parse("2026-10-21T10:00");
    private static final LocalDateTime END = LocalDateTime.parse("2026-10-21T11:00");

    @BeforeEach
    @AfterEach
    void noDemoMode() {
        System.clearProperty("gh.spa.demoMode");
    }

    @Test
    @DisplayName("Q30 isHalfElapsed: đúng 50% chưa đủ, sau 50% mới đủ; trước giờ bắt đầu luôn sai")
    void halfElapsedIsStrict() {
        assertFalse(SpaDemoConfig.isHalfElapsed(START.minusMinutes(1), START, END));
        assertFalse(SpaDemoConfig.isHalfElapsed(START, START, END));
        assertFalse(SpaDemoConfig.isHalfElapsed(START.plusMinutes(29), START, END));
        assertFalse(SpaDemoConfig.isHalfElapsed(START.plusMinutes(30), START, END));
        assertTrue(SpaDemoConfig.isHalfElapsed(START.plusMinutes(30).plusSeconds(1), START, END));
        assertTrue(SpaDemoConfig.isHalfElapsed(END, START, END));
    }

    @Test
    @DisplayName("Q30 isHalfElapsed: thời lượng lẻ (45 phút → mốc 22 phút 30 giây)")
    void oddDuration() {
        LocalDateTime end = START.plusMinutes(45);
        assertFalse(SpaDemoConfig.isHalfElapsed(START.plusMinutes(22), START, end));
        assertFalse(SpaDemoConfig.isHalfElapsed(START.plusMinutes(22).plusSeconds(30), START, end));
        assertTrue(SpaDemoConfig.isHalfElapsed(START.plusMinutes(22).plusSeconds(31), START, end));
        assertEquals(START.plusMinutes(22).plusSeconds(30), SpaDemoConfig.completeAfter(START, end));
    }

    @Test
    @DisplayName("Q30 canComplete: demo mode bỏ qua quy tắc trong cùng ngày, không mở ngày khác")
    void demoModeBypassesOnlyToday() {
        assertFalse(SpaDemoConfig.canComplete(START.plusMinutes(10), START, END));
        System.setProperty("gh.spa.demoMode", "true");
        assertTrue(SpaDemoConfig.canComplete(START.minusHours(1), START, END));
        assertTrue(SpaDemoConfig.canComplete(START.plusMinutes(10), START, END));
        assertFalse(SpaDemoConfig.canComplete(START.minusDays(1), START, END));
        System.setProperty("gh.spa.demoMode", "false");
        assertFalse(SpaDemoConfig.canComplete(START.plusMinutes(10), START, END));
    }

    @Test
    @DisplayName("Q30 canRecordOutcome (Khách không đến) vẫn từ giờ bắt đầu; canStaffClose vẫn từ giờ kết thúc")
    void otherRulesUnchanged() {
        assertFalse(SpaDemoConfig.canRecordOutcome(START.minusMinutes(1), START));
        assertTrue(SpaDemoConfig.canRecordOutcome(START, START));
        assertFalse(SpaDemoConfig.canStaffClose(END.minusMinutes(1), START, END));
        assertTrue(SpaDemoConfig.canStaffClose(END, START, END));
    }
}
