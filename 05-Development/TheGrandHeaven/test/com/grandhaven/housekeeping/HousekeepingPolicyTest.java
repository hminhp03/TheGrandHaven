package com.grandhaven.housekeeping;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grandhaven.constant.CleaningTaskType;
import com.grandhaven.util.HousekeepingPolicy;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Properties;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for HousekeepingPolicy defaults, task estimation durations, and property parsing.
 * Layer: Test
 * Module: 6
 * UC: UC26, UC28, UC30
 * BR: BR-08, BR-09, Data BR #12
 * @author The Grand Haven Team
 * @since v1.0
 */
public class HousekeepingPolicyTest {

    // BR-08: Thời lượng định mức dọn vệ sinh theo chuẩn nghiệp vụ resort
    @Test
    @DisplayName("TC-M6-027: Standard cleaning task duration estimates")
    void testStandardDurationEstimates() {
        HousekeepingPolicy policy = HousekeepingPolicy.defaults();
        assertEquals(45, policy.estimateMinutes(CleaningTaskType.DEPARTURE_CLEAN));
        assertEquals(20, policy.estimateMinutes(CleaningTaskType.STAYOVER_SERVICE));
        assertEquals(60, policy.estimateMinutes(CleaningTaskType.POST_MAINTENANCE_CLEAN));
        assertEquals(15, policy.estimateMinutes(CleaningTaskType.SPA_ROOM_RESET));
    }

    @Test
    @DisplayName("TC-M6-028: Default configuration properties")
    void testDefaultPolicyValues() {
        HousekeepingPolicy policy = HousekeepingPolicy.defaults();
        assertEquals(60, policy.refreshSeconds());
        assertEquals(5000, policy.lockTimeoutMs());
        assertEquals(5, policy.lockSweepMinutes());
        assertTrue(policy.jobEnabled());
        assertEquals(LocalTime.of(0, 0), policy.nightAuditTime());
        assertEquals(ZoneId.of("Asia/Ho_Chi_Minh"), policy.zone());
        assertEquals(30, policy.maxMinibarLines());
        assertEquals(50, policy.maxQuantityPerLine());
        assertEquals(200, policy.maxLaundryItems());
    }

    @Test
    @DisplayName("TC-M6-029: Custom property overrides and validation")
    void testCustomProperties() {
        Properties props = new Properties();
        props.setProperty("housekeeping.dashboard.refreshSeconds", "30");
        props.setProperty("housekeeping.lock.timeoutMs", "8000");
        props.setProperty("housekeeping.job.lockSweepMinutes", "10");
        props.setProperty("housekeeping.job.enabled", "false");
        props.setProperty("housekeeping.job.nightAuditTime", "02:30");
        props.setProperty("housekeeping.minibar.maxLines", "40");
        props.setProperty("housekeeping.minibar.maxQuantityPerLine", "25");
        props.setProperty("housekeeping.laundry.maxItems", "150");

        HousekeepingPolicy policy = HousekeepingPolicy.load(props);
        assertEquals(30, policy.refreshSeconds());
        assertEquals(8000, policy.lockTimeoutMs());
        assertEquals(10, policy.lockSweepMinutes());
        assertFalse(policy.jobEnabled());
        assertEquals(LocalTime.of(2, 30), policy.nightAuditTime());
        assertEquals(40, policy.maxMinibarLines());
        assertEquals(25, policy.maxQuantityPerLine());
        assertEquals(150, policy.maxLaundryItems());
    }

    @Test
    @DisplayName("TC-M6-030: Rejection of invalid property values")
    void testInvalidPropertiesThrow() {
        assertThrows(IllegalArgumentException.class, () -> HousekeepingPolicy.load(null));

        Properties invalidNumber = new Properties();
        invalidNumber.setProperty("housekeeping.dashboard.refreshSeconds", "abc");
        assertThrows(IllegalArgumentException.class, () -> HousekeepingPolicy.load(invalidNumber));

        Properties nonPositive = new Properties();
        nonPositive.setProperty("housekeeping.lock.timeoutMs", "-100");
        assertThrows(IllegalArgumentException.class, () -> HousekeepingPolicy.load(nonPositive));
    }
}

