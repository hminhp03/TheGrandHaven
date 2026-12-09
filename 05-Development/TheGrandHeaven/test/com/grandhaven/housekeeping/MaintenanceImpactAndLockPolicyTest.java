package com.grandhaven.housekeeping;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.grandhaven.constant.FrontDeskStatus;
import com.grandhaven.constant.ImpactLevel;
import com.grandhaven.constant.LockAction;
import com.grandhaven.constant.MaintenanceSeverity;
import com.grandhaven.service.impl.MaintenanceImpactPolicy;
import com.grandhaven.service.impl.MaintenanceLockPolicy;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for UC29 maintenance severity impact mapping and room locking state engine.
 * Layer: Test
 * Module: 6
 * UC: UC29
 * BR: BR-08, BR-09, Data BR #14
 * @author The Grand Haven Team
 * @since v1.0
 */
public class MaintenanceImpactAndLockPolicyTest {

    // BR-09: Phân loại mức độ nghiêm trọng thành tác động tồn kho (CRITICAL/MAJOR -> OOO, MINOR -> OOS)
    @Test
    @DisplayName("TC-M6-015: Severity to inventory impact mapping")
    void testSeverityToImpactMapping() {
        assertEquals(ImpactLevel.OOO, MaintenanceImpactPolicy.impactOf(MaintenanceSeverity.CRITICAL));
        assertEquals(ImpactLevel.OOO, MaintenanceImpactPolicy.impactOf(MaintenanceSeverity.MAJOR));
        assertEquals(ImpactLevel.OOS, MaintenanceImpactPolicy.impactOf(MaintenanceSeverity.MINOR));
        assertThrows(IllegalArgumentException.class, () -> MaintenanceImpactPolicy.impactOf(null));
    }

    // BR-09: Khi phòng đang có khách ở (OCCUPIED) hoặc sắp trả (DEPARTURE), hoãn khóa tự động
    @Test
    @DisplayName("TC-M6-016: Occupied or checked-in villa defers automated room lock")
    void testOccupiedVillaDefersLock() {
        LockAction actionOccupied = MaintenanceLockPolicy.decide(
                FrontDeskStatus.OCCUPIED,
                ImpactLevel.OOO,
                true,
                MaintenanceLockPolicy.Mode.REPORT_OR_SWEEP);
        assertEquals(LockAction.DEFER_GUEST_IN_VILLA, actionOccupied);

        LockAction actionDeparture = MaintenanceLockPolicy.decide(
                FrontDeskStatus.DEPARTURE,
                ImpactLevel.OOO,
                false,
                MaintenanceLockPolicy.Mode.REPORT_OR_SWEEP);
        assertEquals(LockAction.DEFER_GUEST_IN_VILLA, actionDeparture);
    }

    // BR-09: Khóa phòng trống hoặc sắp đến thành OOO khi có sự cố OOO
    @Test
    @DisplayName("TC-M6-017: Vacant or Expected Arrival villa locks to OOO on critical incident")
    void testLockVacantToOoo() {
        LockAction action = MaintenanceLockPolicy.decide(
                FrontDeskStatus.VACANT,
                ImpactLevel.OOO,
                false,
                MaintenanceLockPolicy.Mode.REPORT_OR_SWEEP);
        assertEquals(LockAction.LOCK_OOO, action);
        assertEquals(FrontDeskStatus.OUT_OF_ORDER, MaintenanceLockPolicy.targetOf(action, false));
    }

    // BR-09: Khóa phòng trống thành OOS khi có sự cố MINOR
    @Test
    @DisplayName("TC-M6-018: Vacant villa locks to OOS on minor incident")
    void testLockVacantToOos() {
        LockAction action = MaintenanceLockPolicy.decide(
                FrontDeskStatus.EXPECTED_ARRIVAL,
                ImpactLevel.OOS,
                false,
                MaintenanceLockPolicy.Mode.REPORT_OR_SWEEP);
        assertEquals(LockAction.LOCK_OOS, action);
        assertEquals(FrontDeskStatus.OUT_OF_SERVICE, MaintenanceLockPolicy.targetOf(action, true));
    }

    // BR-09: Leo thang từ OOS lên OOO khi phát hiện thêm sự cố nghiêm trọng
    @Test
    @DisplayName("TC-M6-019: Escalates from OOS to OOO when OOO impact reported")
    void testEscalateOosToOoo() {
        LockAction action = MaintenanceLockPolicy.decide(
                FrontDeskStatus.OUT_OF_SERVICE,
                ImpactLevel.OOO,
                false,
                MaintenanceLockPolicy.Mode.REPORT_OR_SWEEP);
        assertEquals(LockAction.ESCALATE_TO_OOO, action);
        assertEquals(FrontDeskStatus.OUT_OF_ORDER, MaintenanceLockPolicy.targetOf(action, false));
    }

    // BR-09: Hạ cấp từ OOO xuống OOS khi sự cố nghiêm trọng đã xử lý xong nhưng vẫn còn sự cố nhẹ
    @Test
    @DisplayName("TC-M6-020: Downgrades from OOO to OOS when remaining impact is OOS upon resolve")
    void testDowngradeOooToOosOnResolve() {
        LockAction action = MaintenanceLockPolicy.decide(
                FrontDeskStatus.OUT_OF_ORDER,
                ImpactLevel.OOS,
                false,
                MaintenanceLockPolicy.Mode.RESOLVE);
        assertEquals(LockAction.DOWNGRADE_TO_OOS, action);
        assertEquals(FrontDeskStatus.OUT_OF_SERVICE, MaintenanceLockPolicy.targetOf(action, false));
    }

    // BR-09: Mở khóa hoàn toàn khi tất cả sự cố được giải quyết
    @Test
    @DisplayName("TC-M6-021: Resolving all issues unlocks villa to EXPECTED_ARRIVAL or VACANT")
    void testUnlockOnAllResolved() {
        LockAction actionWithArrival = MaintenanceLockPolicy.decide(
                FrontDeskStatus.OUT_OF_ORDER,
                ImpactLevel.NONE,
                false,
                MaintenanceLockPolicy.Mode.RESOLVE);
        assertEquals(LockAction.UNLOCK, actionWithArrival);
        assertEquals(FrontDeskStatus.EXPECTED_ARRIVAL, MaintenanceLockPolicy.targetOf(actionWithArrival, true));
        assertEquals(FrontDeskStatus.VACANT, MaintenanceLockPolicy.targetOf(actionWithArrival, false));
    }

    @Test
    @DisplayName("TC-M6-022: No change when no impact and not resolving locked room")
    void testNoChange() {
        LockAction action = MaintenanceLockPolicy.decide(
                FrontDeskStatus.VACANT,
                ImpactLevel.NONE,
                false,
                MaintenanceLockPolicy.Mode.REPORT_OR_SWEEP);
        assertEquals(LockAction.NO_CHANGE, action);
        assertNull(MaintenanceLockPolicy.targetOf(action, false));
    }
}

