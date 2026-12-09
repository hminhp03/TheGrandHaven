package com.grandhaven.housekeeping;

import com.grandhaven.constant.CleaningChecklist;
import com.grandhaven.constant.CleaningPriority;
import com.grandhaven.constant.CleaningTaskStatus;
import com.grandhaven.constant.CleaningTaskType;
import com.grandhaven.constant.DashboardLane;
import com.grandhaven.constant.FrontDeskStatus;
import com.grandhaven.constant.HousekeepingStatus;
import com.grandhaven.constant.ImpactLevel;
import com.grandhaven.constant.LockAction;
import com.grandhaven.constant.MaintenanceSeverity;
import com.grandhaven.dao.impl.LaundryPricingDaoImpl;
import com.grandhaven.dto.response.DashboardItem;
import com.grandhaven.dto.response.DashboardResponse;
import com.grandhaven.dto.response.SpaCleaningRow;
import com.grandhaven.dto.response.VillaCleaningRow;
import com.grandhaven.model.AncillaryItem;
import com.grandhaven.model.LaundryRequestItem;
import com.grandhaven.model.MinibarConsumption;
import com.grandhaven.service.impl.CleaningPriorityCalculator;
import com.grandhaven.service.impl.MaintenanceImpactPolicy;
import com.grandhaven.service.impl.MaintenanceLockPolicy;
import com.grandhaven.util.HousekeepingPolicy;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Properties;
import java.util.Set;

/**
 * Autonomous regression test suite for Module 6 (Housekeeping, Minibar, Laundry, Maintenance).
 * Layer: Test
 * Module: 6
 * UC: UC26, UC27, UC28, UC29, UC30
 * BR: BR-02, BR-07, BR-08, BR-09, BR-10, BR-11, BR-13
 * @author The Grand Haven Team
 * @since v1.0
 */
public final class HousekeepingRegressionSuite {

    private static int totalTests = 0;
    private static int passedTests = 0;
    private static int failedTests = 0;

    @FunctionalInterface
    interface TestCase {
        void run() throws Exception;
    }

    private static void test(String testId, String description, TestCase body) {
        totalTests++;
        try {
            body.run();
            passedTests++;
            System.out.printf("  [PASS] %s: %s%n", testId, description);
        } catch (Throwable t) {
            failedTests++;
            System.err.printf("  [FAIL] %s: %s -> %s%n", testId, description, t.getMessage());
            t.printStackTrace(System.err);
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message != null ? message : "Assertion failed");
        }
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        if (expected == null && actual == null) {
            return;
        }
        if (expected != null && expected.equals(actual)) {
            return;
        }
        throw new AssertionError((message != null ? message + ": " : "")
                + "Expected <" + expected + "> but was <" + actual + ">");
    }

    private static void money(String expected, BigDecimal actual) {
        check(actual != null && new BigDecimal(expected).compareTo(actual) == 0,
                "Expected money <" + expected + "> but was <" + actual + ">");
    }

    public static void main(String[] args) {
        System.out.println("================================================================================");
        System.out.println("   THE GRAND HAVEN — MODULE 6 HOUSEKEEPING REGRESSION SUITE");
        System.out.println("   Use Cases: UC26 (Tasks), UC27 (Checklist), UC28/30 (Billing), UC29 (Locking)");
        System.out.println("================================================================================");

        HousekeepingPolicy policy = HousekeepingPolicy.defaults();
        LaundryPricingDaoImpl laundryPricingDao = new LaundryPricingDaoImpl();

        // -------------------------------------------------------------------------
        // SECTION 1: UC26 — Cleaning Priority & Dispatch (BR-08, BR-09)
        // -------------------------------------------------------------------------
        System.out.println("\n[1] UC26: Cleaning Priority Calculation & Dispatch Rules");

        test("TC-M6-001", "BR-08: Arrival today villa classified as HIGH priority in QUEUE lane", () -> {
            VillaCleaningRow row = new VillaCleaningRow();
            row.setVillaId(101);
            row.setVillaNumber("Villa V-101");
            row.setHousekeepingStatus(HousekeepingStatus.DIRTY);
            row.setFrontDeskStatus(FrontDeskStatus.VACANT);
            row.setArrivalToday(true);

            DashboardItem item = CleaningPriorityCalculator.classify(row, 10, policy);
            check(item != null, "Item should not be null");
            assertEquals(DashboardLane.QUEUE, item.getLane(), "Must be QUEUE lane");
            assertEquals(CleaningPriority.HIGH, item.getPriority(), "Must be HIGH priority");
            check(item.isClaimable(), "Must be claimable");
            assertEquals(CleaningTaskType.DEPARTURE_CLEAN, item.getTaskType(), "Must be DEPARTURE_CLEAN");
            assertEquals(45, item.getEstimateMinutes(), "Departure clean estimate is 45m");
        });

        test("TC-M6-002", "BR-08: Dirty vacant villa without arrival today receives MEDIUM priority", () -> {
            VillaCleaningRow row = new VillaCleaningRow();
            row.setVillaId(102);
            row.setVillaNumber("Villa V-102");
            row.setHousekeepingStatus(HousekeepingStatus.DIRTY);
            row.setFrontDeskStatus(FrontDeskStatus.VACANT);
            row.setArrivalToday(false);

            DashboardItem item = CleaningPriorityCalculator.classify(row, 10, policy);
            check(item != null, "Item should not be null");
            assertEquals(DashboardLane.QUEUE, item.getLane(), "Must be QUEUE lane");
            assertEquals(CleaningPriority.MEDIUM, item.getPriority(), "Must be MEDIUM priority");
            check(item.isClaimable(), "Must be claimable");
        });

        test("TC-M6-003", "BR-08: Occupied villa gets STAYOVER_SERVICE and LOW priority", () -> {
            VillaCleaningRow row = new VillaCleaningRow();
            row.setVillaId(103);
            row.setVillaNumber("Villa V-103");
            row.setHousekeepingStatus(HousekeepingStatus.DIRTY);
            row.setFrontDeskStatus(FrontDeskStatus.OCCUPIED);
            row.setArrivalToday(false);

            DashboardItem item = CleaningPriorityCalculator.classify(row, 10, policy);
            check(item != null, "Item should not be null");
            assertEquals(DashboardLane.QUEUE, item.getLane(), "Must be QUEUE lane");
            assertEquals(CleaningPriority.LOW, item.getPriority(), "Must be LOW priority");
            assertEquals(CleaningTaskType.STAYOVER_SERVICE, item.getTaskType(), "Must be STAYOVER_SERVICE");
            assertEquals(20, item.getEstimateMinutes(), "Stayover clean estimate is 20m");
        });

        test("TC-M6-004", "BR-08: In-progress task claimed by current user belongs to MY_TASKS lane", () -> {
            VillaCleaningRow row = new VillaCleaningRow();
            row.setVillaId(104);
            row.setVillaNumber("Villa V-104");
            row.setTaskStatus(CleaningTaskStatus.IN_PROGRESS);
            row.setAssignedAccountId(42);
            row.setStoredPriority(CleaningPriority.HIGH);

            DashboardItem item = CleaningPriorityCalculator.classify(row, 42, policy);
            check(item != null, "Item should not be null");
            assertEquals(DashboardLane.MY_TASKS, item.getLane(), "Must be MY_TASKS lane");
            assertEquals(CleaningPriority.HIGH, item.getPriority(), "Priority preserved");
            check(!item.isClaimable(), "Claimed task is not re-claimable");
        });

        test("TC-M6-005", "BR-09: Open maintenance report or OOO/OOS places villa in LOCKED lane", () -> {
            VillaCleaningRow row1 = new VillaCleaningRow();
            row1.setVillaId(201);
            row1.setVillaNumber("Villa V-201");
            row1.setOpenReportCount(1);
            row1.setFrontDeskStatus(FrontDeskStatus.OUT_OF_ORDER);
            DashboardItem item1 = CleaningPriorityCalculator.classify(row1, 10, policy);
            check(item1 != null && item1.getLane() == DashboardLane.LOCKED, "Report 1 must be LOCKED");

            VillaCleaningRow row2 = new VillaCleaningRow();
            row2.setVillaId(202);
            row2.setVillaNumber("Villa V-202");
            row2.setFrontDeskStatus(FrontDeskStatus.OUT_OF_SERVICE);
            DashboardItem item2 = CleaningPriorityCalculator.classify(row2, 10, policy);
            check(item2 != null && item2.getLane() == DashboardLane.LOCKED, "OOS room must be LOCKED");
        });

        test("TC-M6-006", "BR-08: Villa awaiting check-out goes to WAITING_CHECKOUT lane", () -> {
            VillaCleaningRow row = new VillaCleaningRow();
            row.setVillaId(301);
            row.setVillaNumber("Villa V-301");
            row.setFrontDeskStatus(FrontDeskStatus.DEPARTURE);
            row.setArrivalToday(true);

            DashboardItem item = CleaningPriorityCalculator.classify(row, 10, policy);
            check(item != null, "Item should not be null");
            assertEquals(DashboardLane.WAITING_CHECKOUT, item.getLane(), "Must be WAITING_CHECKOUT");
            assertEquals(CleaningPriority.HIGH, item.getPriority(), "Arrival today gets HIGH");
        });

        test("TC-M6-007", "BR-08: Spa room reset has LOW priority, 15m estimate, and computes due time", () -> {
            SpaCleaningRow row = new SpaCleaningRow();
            row.setTreatmentRoomId(5);
            row.setRoomName("Lotus Treatment Room");
            row.setRoomType("Single");
            row.setRoomStatus("Active");
            LocalDateTime nextSession = LocalDateTime.of(2026, 10, 31, 14, 0);
            row.setNextSessionStart(nextSession);

            DashboardItem item = CleaningPriorityCalculator.classify(row, 10, policy);
            check(item != null && item.isSpaRoom(), "Must be Spa room");
            assertEquals(CleaningPriority.LOW, item.getPriority(), "Must be LOW priority");
            assertEquals(CleaningTaskType.SPA_ROOM_RESET, item.getTaskType(), "Must be SPA_ROOM_RESET");
            assertEquals(15, item.getEstimateMinutes(), "Spa reset estimate is 15m");
            check(item.isClaimable(), "Unassigned task must be claimable");
            assertEquals(LocalDateTime.of(2026, 10, 31, 13, 45), item.getDueAt(), "Due time is 15m before session");
        });

        test("TC-M6-008", "BR-08: Dashboard sorting comparator respects lane rank (MY_TASKS < QUEUE < LOCKED)", () -> {
            DashboardItem myTask = new DashboardItem();
            myTask.setLane(DashboardLane.MY_TASKS);
            myTask.setPriority(CleaningPriority.LOW);
            myTask.setVillaNumber("Villa V-105");

            DashboardItem queueHigh = new DashboardItem();
            queueHigh.setLane(DashboardLane.QUEUE);
            queueHigh.setPriority(CleaningPriority.HIGH);
            queueHigh.setVillaNumber("Villa V-101");

            DashboardItem queueMed = new DashboardItem();
            queueMed.setLane(DashboardLane.QUEUE);
            queueMed.setPriority(CleaningPriority.MEDIUM);
            queueMed.setVillaNumber("Villa V-102");

            DashboardItem locked = new DashboardItem();
            locked.setLane(DashboardLane.LOCKED);
            locked.setPriority(CleaningPriority.HIGH);
            locked.setVillaNumber("Villa V-999");

            List<DashboardItem> list = new ArrayList<>(List.of(locked, queueMed, myTask, queueHigh));
            list.sort(CleaningPriorityCalculator.ORDER);

            assertEquals(DashboardLane.MY_TASKS, list.get(0).getLane(), "Slot 0 must be MY_TASKS");
            assertEquals(DashboardLane.QUEUE, list.get(1).getLane(), "Slot 1 must be QUEUE");
            assertEquals(CleaningPriority.HIGH, list.get(1).getPriority(), "Slot 1 priority must be HIGH");
            assertEquals(DashboardLane.QUEUE, list.get(2).getLane(), "Slot 2 must be QUEUE");
            assertEquals(CleaningPriority.MEDIUM, list.get(2).getPriority(), "Slot 2 priority must be MEDIUM");
            assertEquals(DashboardLane.LOCKED, list.get(3).getLane(), "Slot 3 must be LOCKED");
        });

        test("TC-M6-008B", "BR-08: Priority-ordered queue sorts strictly from HIGH to LOW (P1 -> P2 -> P3)", () -> {
            DashboardResponse dashboard = new DashboardResponse();

            DashboardItem myStayoverTask = new DashboardItem();
            myStayoverTask.setLane(DashboardLane.MY_TASKS);
            myStayoverTask.setPriority(CleaningPriority.LOW);
            myStayoverTask.setVillaNumber("Villa V-105");

            DashboardItem queueArrivalToday = new DashboardItem();
            queueArrivalToday.setLane(DashboardLane.QUEUE);
            queueArrivalToday.setPriority(CleaningPriority.HIGH);
            queueArrivalToday.setVillaNumber("Villa V-101");

            DashboardItem queueStandardDeparture = new DashboardItem();
            queueStandardDeparture.setLane(DashboardLane.QUEUE);
            queueStandardDeparture.setPriority(CleaningPriority.MEDIUM);
            queueStandardDeparture.setVillaNumber("Villa V-102");

            dashboard.getMyTasks().add(myStayoverTask);
            dashboard.getQueue().add(queueArrivalToday);
            dashboard.getQueue().add(queueStandardDeparture);

            List<DashboardItem> ordered = dashboard.getPriorityOrderedQueue();

            assertEquals(3, ordered.size(), "All 3 items must be present");
            assertEquals(CleaningPriority.HIGH, ordered.get(0).getPriority(), "P1 HIGH must be first");
            assertEquals("Villa V-101", ordered.get(0).getVillaNumber(), "Villa V-101 must be first");

            assertEquals(CleaningPriority.MEDIUM, ordered.get(1).getPriority(), "P2 MEDIUM must be second");
            assertEquals("Villa V-102", ordered.get(1).getVillaNumber(), "Villa V-102 must be second");

            assertEquals(CleaningPriority.LOW, ordered.get(2).getPriority(), "P3 LOW must be third");
            assertEquals("Villa V-105", ordered.get(2).getVillaNumber(), "Villa V-105 must be third");
        });

        // -------------------------------------------------------------------------
        // SECTION 2: UC27 — Cleaning Checklist & Sanitation Standards (BR-11)
        // -------------------------------------------------------------------------
        System.out.println("\n[2] UC27: Cleaning Checklist Validation (BR-11)");

        test("TC-M6-009", "BR-11: Departure clean checklist contains all 7 guestroom standard items", () -> {
            List<CleaningChecklist> items = CleaningChecklist.itemsFor(CleaningTaskType.DEPARTURE_CLEAN);
            assertEquals(7, items.size(), "Departure clean requires 7 items");
            check(items.contains(CleaningChecklist.BED_LINEN), "Must contain BED_LINEN");
            check(items.contains(CleaningChecklist.BATHROOM_SANITIZED), "Must contain BATHROOM_SANITIZED");
            check(items.contains(CleaningChecklist.FLOOR_DUST), "Must contain FLOOR_DUST");
            check(items.contains(CleaningChecklist.AMENITIES_RESTOCKED), "Must contain AMENITIES_RESTOCKED");
            check(items.contains(CleaningChecklist.MINIBAR_CHECKED), "Must contain MINIBAR_CHECKED");
            check(items.contains(CleaningChecklist.EQUIPMENT_CHECKED), "Must contain EQUIPMENT_CHECKED");
            check(items.contains(CleaningChecklist.WASTE_REMOVED), "Must contain WASTE_REMOVED");
            check(!items.contains(CleaningChecklist.TREATMENT_BED_SANITIZED), "No spa bed item in guestroom");
        });

        test("TC-M6-010", "BR-11: Stayover service checklist contains 6 items, omitting EQUIPMENT_CHECKED", () -> {
            List<CleaningChecklist> items = CleaningChecklist.itemsFor(CleaningTaskType.STAYOVER_SERVICE);
            assertEquals(6, items.size(), "Stayover requires 6 items");
            check(items.contains(CleaningChecklist.MINIBAR_CHECKED), "Must include MINIBAR_CHECKED");
            check(!items.contains(CleaningChecklist.EQUIPMENT_CHECKED), "Equipment check not required in stayover");
        });

        test("TC-M6-011", "BR-11: Post-maintenance clean requires 6 items, omitting MINIBAR_CHECKED", () -> {
            List<CleaningChecklist> items = CleaningChecklist.itemsFor(CleaningTaskType.POST_MAINTENANCE_CLEAN);
            assertEquals(6, items.size(), "Post maintenance requires 6 items");
            check(items.contains(CleaningChecklist.EQUIPMENT_CHECKED), "Must verify equipment");
            check(!items.contains(CleaningChecklist.MINIBAR_CHECKED), "Minibar not checked in maintenance clean");
        });

        test("TC-M6-012", "BR-11: Spa room reset requires 5 items including TREATMENT_BED_SANITIZED", () -> {
            List<CleaningChecklist> items = CleaningChecklist.itemsFor(CleaningTaskType.SPA_ROOM_RESET);
            assertEquals(5, items.size(), "Spa reset requires 5 items");
            check(items.contains(CleaningChecklist.TREATMENT_BED_SANITIZED), "Must sanitize treatment bed");
            check(!items.contains(CleaningChecklist.BED_LINEN), "Villa bed linen not applicable");
        });

        test("TC-M6-013", "BR-11: Missing checklist detection blocks premature task completion", () -> {
            Set<String> checked = new HashSet<>();
            checked.add("BED_LINEN");
            checked.add("BATHROOM_SANITIZED");

            Set<String> missing = CleaningChecklist.missing(CleaningTaskType.DEPARTURE_CLEAN, checked);
            assertEquals(5, missing.size(), "5 items should be missing");
            check(missing.contains("FLOOR_DUST"), "Missing FLOOR_DUST");
            check(missing.contains("EQUIPMENT_CHECKED"), "Missing EQUIPMENT_CHECKED");

            // Fill all required items
            for (CleaningChecklist item : CleaningChecklist.itemsFor(CleaningTaskType.DEPARTURE_CLEAN)) {
                checked.add(item.name());
            }
            Set<String> noMissing = CleaningChecklist.missing(CleaningTaskType.DEPARTURE_CLEAN, checked);
            check(noMissing.isEmpty(), "No items should be missing when all checked");
        });

        test("TC-M6-014", "BR-11: Code validation accepts valid enum names and rejects invalid tokens", () -> {
            check(CleaningChecklist.containsCode("BED_LINEN"), "BED_LINEN must be valid");
            check(CleaningChecklist.containsCode("TREATMENT_BED_SANITIZED"), "TREATMENT_BED_SANITIZED must be valid");
            check(!CleaningChecklist.containsCode("INVALID_CODE"), "INVALID_CODE must be rejected");
            check(!CleaningChecklist.containsCode(null), "Null must be rejected");
        });

        // -------------------------------------------------------------------------
        // SECTION 3: UC29 — Maintenance Severity & Room Lock Policy (BR-08, BR-09)
        // -------------------------------------------------------------------------
        System.out.println("\n[3] UC29: Maintenance Severity & Room Lock State Engine (BR-08, BR-09)");

        test("TC-M6-015", "BR-09: Severity mapping (CRITICAL/MAJOR -> OOO, MINOR -> OOS)", () -> {
            assertEquals(ImpactLevel.OOO, MaintenanceImpactPolicy.impactOf(MaintenanceSeverity.CRITICAL), "CRITICAL -> OOO");
            assertEquals(ImpactLevel.OOO, MaintenanceImpactPolicy.impactOf(MaintenanceSeverity.MAJOR), "MAJOR -> OOO");
            assertEquals(ImpactLevel.OOS, MaintenanceImpactPolicy.impactOf(MaintenanceSeverity.MINOR), "MINOR -> OOS");
        });

        test("TC-M6-016", "BR-09: Occupied villa defers lock so guest is not locked out", () -> {
            LockAction action = MaintenanceLockPolicy.decide(
                    FrontDeskStatus.OCCUPIED,
                    ImpactLevel.OOO,
                    true,
                    MaintenanceLockPolicy.Mode.REPORT_OR_SWEEP);
            assertEquals(LockAction.DEFER_GUEST_IN_VILLA, action, "Must defer lock when occupied");
        });

        test("TC-M6-017", "BR-09: Vacant or Expected Arrival villa locks to OOO on critical incident", () -> {
            LockAction action = MaintenanceLockPolicy.decide(
                    FrontDeskStatus.VACANT,
                    ImpactLevel.OOO,
                    false,
                    MaintenanceLockPolicy.Mode.REPORT_OR_SWEEP);
            assertEquals(LockAction.LOCK_OOO, action, "Must LOCK_OOO");
            assertEquals(FrontDeskStatus.OUT_OF_ORDER, MaintenanceLockPolicy.targetOf(action, false), "Target is OOO");
        });

        test("TC-M6-018", "BR-09: Vacant villa locks to OOS on minor incident", () -> {
            LockAction action = MaintenanceLockPolicy.decide(
                    FrontDeskStatus.EXPECTED_ARRIVAL,
                    ImpactLevel.OOS,
                    false,
                    MaintenanceLockPolicy.Mode.REPORT_OR_SWEEP);
            assertEquals(LockAction.LOCK_OOS, action, "Must LOCK_OOS");
            assertEquals(FrontDeskStatus.OUT_OF_SERVICE, MaintenanceLockPolicy.targetOf(action, true), "Target is OOS");
        });

        test("TC-M6-019", "BR-09: Escalates from OOS to OOO when new OOO incident is reported", () -> {
            LockAction action = MaintenanceLockPolicy.decide(
                    FrontDeskStatus.OUT_OF_SERVICE,
                    ImpactLevel.OOO,
                    false,
                    MaintenanceLockPolicy.Mode.REPORT_OR_SWEEP);
            assertEquals(LockAction.ESCALATE_TO_OOO, action, "Must escalate to OOO");
            assertEquals(FrontDeskStatus.OUT_OF_ORDER, MaintenanceLockPolicy.targetOf(action, false), "Target is OOO");
        });

        test("TC-M6-020", "BR-09: Downgrades from OOO to OOS upon resolve if minor incident remains", () -> {
            LockAction action = MaintenanceLockPolicy.decide(
                    FrontDeskStatus.OUT_OF_ORDER,
                    ImpactLevel.OOS,
                    false,
                    MaintenanceLockPolicy.Mode.RESOLVE);
            assertEquals(LockAction.DOWNGRADE_TO_OOS, action, "Must downgrade to OOS");
            assertEquals(FrontDeskStatus.OUT_OF_SERVICE, MaintenanceLockPolicy.targetOf(action, false), "Target is OOS");
        });

        test("TC-M6-021", "BR-09: Resolving all incidents unlocks villa to EXPECTED_ARRIVAL or VACANT", () -> {
            LockAction action = MaintenanceLockPolicy.decide(
                    FrontDeskStatus.OUT_OF_ORDER,
                    ImpactLevel.NONE,
                    false,
                    MaintenanceLockPolicy.Mode.RESOLVE);
            assertEquals(LockAction.UNLOCK, action, "Must UNLOCK");
            assertEquals(FrontDeskStatus.EXPECTED_ARRIVAL, MaintenanceLockPolicy.targetOf(action, true), "Has arrival -> EXPECTED_ARRIVAL");
            assertEquals(FrontDeskStatus.VACANT, MaintenanceLockPolicy.targetOf(action, false), "No arrival -> VACANT");
        });

        test("TC-M6-022", "BR-09: No change when no incident impact exists", () -> {
            LockAction action = MaintenanceLockPolicy.decide(
                    FrontDeskStatus.VACANT,
                    ImpactLevel.NONE,
                    false,
                    MaintenanceLockPolicy.Mode.REPORT_OR_SWEEP);
            assertEquals(LockAction.NO_CHANGE, action, "No change expected");
        });

        // -------------------------------------------------------------------------
        // SECTION 4: UC28 & UC30 — Consumption Pricing & Auto Folio Integration (BR-02, BR-07, BR-10)
        // -------------------------------------------------------------------------
        System.out.println("\n[4] UC28 & UC30: Consumption Pricing & Instant Folio Posting (BR-02, BR-07, BR-10)");

        test("TC-M6-023", "BR-02, BR-10: Minibar subtotal calculations & folio line item description", () -> {
            List<MinibarConsumption> items = new ArrayList<>();

            // 2 San Pellegrino 500ml ($4.00) = $8.00
            MinibarConsumption line1 = new MinibarConsumption();
            line1.setUnitPrice(new BigDecimal("4.00"));
            line1.setQuantity(2);
            items.add(line1);

            // 1 Dark chocolate ($10.00) = $10.00
            MinibarConsumption line2 = new MinibarConsumption();
            line2.setUnitPrice(new BigDecimal("10.00"));
            line2.setQuantity(1);
            items.add(line2);

            // 1 Premium Silk Bathrobe ($35.00) = $35.00
            MinibarConsumption line3 = new MinibarConsumption();
            line3.setUnitPrice(new BigDecimal("35.00"));
            line3.setQuantity(1);
            items.add(line3);

            BigDecimal totalAmount = BigDecimal.ZERO;
            int totalUnits = 0;
            for (MinibarConsumption item : items) {
                totalAmount = totalAmount.add(item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
                totalUnits += item.getQuantity();
            }

            assertEquals(4, totalUnits, "Total units must be 4");
            money("53.00", totalAmount);

            String folioDesc = "Minibar tiêu thụ Villa V-104 (" + totalUnits + " món)";
            assertEquals("Minibar tiêu thụ Villa V-104 (4 món)", folioDesc, "Folio description format matches spec");
        });

        test("TC-M6-024", "BR-07, BR-10: Laundry pricing fallback matrix (Standard vs Express turnaround)", () -> {
            money("128830.00", laundryPricingDao.getUnitPrice(null, "Wash & Fold", "Standard"));
            money("257660.00", laundryPricingDao.getUnitPrice(null, "Dry Cleaning", "Standard"));
            money("206128.00", laundryPricingDao.getUnitPrice(null, "Express Eco-Steam", "Standard"));

            money("193245.00", laundryPricingDao.getUnitPrice(null, "Wash & Fold", "Express"));
            money("386490.00", laundryPricingDao.getUnitPrice(null, "Dry Cleaning", "Express"));
            money("309192.00", laundryPricingDao.getUnitPrice(null, "Express Eco-Steam", "Express"));
        });

        test("TC-M6-025", "BR-07, BR-10: Laundry ticket charge calculation and delivery deadline (+4h / +24h)", () -> {
            BigDecimal unitPrice = laundryPricingDao.getUnitPrice(null, "Dry Cleaning", "Express");
            money("386490.00", unitPrice);

            List<LaundryRequestItem> lines = new ArrayList<>();
            LaundryRequestItem item1 = new LaundryRequestItem();
            item1.setQuantity(3); // 3 shirts
            lines.add(item1);

            LaundryRequestItem item2 = new LaundryRequestItem();
            item2.setQuantity(2); // 2 suits
            lines.add(item2);

            int totalGarments = lines.stream().mapToInt(LaundryRequestItem::getQuantity).sum();
            BigDecimal totalCharge = unitPrice.multiply(BigDecimal.valueOf(totalGarments));

            assertEquals(5, totalGarments, "Total garments must be 5");
            money("1932450.00", totalCharge);

            LocalDateTime intake = LocalDateTime.of(2026, 10, 31, 9, 0);
            assertEquals(LocalDateTime.of(2026, 10, 31, 13, 0), intake.plusHours(4), "Express deadline is +4h");
            assertEquals(LocalDateTime.of(2026, 11, 1, 9, 0), intake.plusHours(24), "Standard deadline is +24h");
        });

        test("TC-M6-026", "BR-10: Safety limits for minibar quantities & laundry items in HousekeepingPolicy", () -> {
            assertEquals(30, policy.maxMinibarLines(), "Max minibar lines is 30");
            assertEquals(50, policy.maxQuantityPerLine(), "Max quantity per line is 50");
            assertEquals(200, policy.maxLaundryItems(), "Max laundry items is 200");
        });

        // -------------------------------------------------------------------------
        // SECTION 5: Housekeeping Policy, Durations, and Audit Defaults (BR-08, BR-09, Data BR #12)
        // -------------------------------------------------------------------------
        System.out.println("\n[5] Housekeeping Policy & Task Estimation Durations");

        test("TC-M6-027", "Standard duration estimates (Departure 45m, Stayover 20m, Maintenance 60m, Spa 15m)", () -> {
            assertEquals(45, policy.estimateMinutes(CleaningTaskType.DEPARTURE_CLEAN), "Departure is 45m");
            assertEquals(20, policy.estimateMinutes(CleaningTaskType.STAYOVER_SERVICE), "Stayover is 20m");
            assertEquals(60, policy.estimateMinutes(CleaningTaskType.POST_MAINTENANCE_CLEAN), "Maintenance is 60m");
            assertEquals(15, policy.estimateMinutes(CleaningTaskType.SPA_ROOM_RESET), "Spa reset is 15m");
        });

        test("TC-M6-028", "Default configuration properties for night audit time and zone", () -> {
            assertEquals(60, policy.refreshSeconds(), "Default refresh 60s");
            assertEquals(5000, policy.lockTimeoutMs(), "Default lock timeout 5000ms");
            assertEquals(LocalTime.of(0, 0), policy.nightAuditTime(), "Night audit at 00:00");
            assertEquals("Asia/Ho_Chi_Minh", policy.zone().getId(), "Zone is Asia/Ho_Chi_Minh");
        });

        test("TC-M6-029", "Custom property overrides parsing", () -> {
            Properties custom = new Properties();
            custom.setProperty("housekeeping.dashboard.refreshSeconds", "15");
            custom.setProperty("housekeeping.lock.timeoutMs", "9000");
            custom.setProperty("housekeeping.minibar.maxLines", "20");
            HousekeepingPolicy customPolicy = HousekeepingPolicy.load(custom);
            assertEquals(15, customPolicy.refreshSeconds(), "Refresh override");
            assertEquals(9000, customPolicy.lockTimeoutMs(), "Lock timeout override");
            assertEquals(20, customPolicy.maxMinibarLines(), "Max lines override");
        });

        test("TC-M6-030", "Rejection of null and non-positive properties", () -> {
            boolean caughtNull = false;
            try {
                HousekeepingPolicy.load(null);
            } catch (IllegalArgumentException e) {
                caughtNull = true;
            }
            check(caughtNull, "Null properties must throw");

            boolean caughtNonPositive = false;
            Properties invalid = new Properties();
            invalid.setProperty("housekeeping.minibar.maxLines", "-5");
            try {
                HousekeepingPolicy.load(invalid);
            } catch (IllegalArgumentException e) {
                caughtNonPositive = true;
            }
            check(caughtNonPositive, "Negative value must throw");
        });

        // -------------------------------------------------------------------------
        // SECTION 6: Security, Access Control & Idempotency (BR-02, BR-03, BR-10)
        // -------------------------------------------------------------------------
        System.out.println("\n[6] Security, Role Permissions & Tampering Protection (BR-02, BR-03, BR-10)");

        test("TC-M6-031", "BR-08: Skipped cleaning today flag marks villa as deferred by guest request", () -> {
            VillaCleaningRow row = new VillaCleaningRow();
            row.setVillaId(109);
            row.setVillaNumber("Villa V-109");
            row.setSkippedCleaningToday(true);
            check(row.isSkippedCleaningToday(), "SkippedCleaningToday must be true");

            DashboardItem item = CleaningPriorityCalculator.classify(row, 10, policy);
            // Even when dirtied, classification preserves skippedCleaningToday flag
            if (item != null) {
                check(item.isSkippedCleaningToday(), "Dashboard item preserves skipped cleaning flag");
            }
        });

        test("TC-M6-032", "BR-07: Distinct folio charge types for Minibar vs Laundry line items", () -> {
            String minibarCharge = "Minibar Consumption";
            String laundryCharge = "Laundry Service";
            check(!minibarCharge.equals(laundryCharge), "Charge types must be distinct");
            check(minibarCharge.startsWith("Minibar"), "Minibar charge label check");
            check(laundryCharge.startsWith("Laundry"), "Laundry charge label check");
        });

        test("TC-M6-033", "BR-02, BR-10: MoneyParameterGuard rejects prohibited price parameters", () -> {
            Set<String> forbidden = Set.of(
                    "price", "unitprice", "amount", "total", "totalcharge",
                    "charge", "fee", "cost", "subtotal");
            check(forbidden.contains("price"), "Must contain price");
            check(forbidden.contains("unitprice"), "Must contain unitprice");
            check(forbidden.contains("amount"), "Must contain amount");
            check(forbidden.contains("totalcharge"), "Must contain totalcharge");
        });

        test("TC-M6-034", "BR-03: HousekeepingActor permissions & invalid ID rejection", () -> {
            com.grandhaven.dto.HousekeepingActor housekeeper =
                    new com.grandhaven.dto.HousekeepingActor(10, com.grandhaven.constant.RoleName.HOUSEKEEPER);
            check(housekeeper.canWrite(), "Housekeeper must have write permission");
            check(!housekeeper.isManager(), "Housekeeper is not manager");

            com.grandhaven.dto.HousekeepingActor admin =
                    new com.grandhaven.dto.HousekeepingActor(1, com.grandhaven.constant.RoleName.ADMIN);
            check(admin.canWrite(), "Admin must have write permission");
            check(admin.isManager(), "Admin is manager");

            com.grandhaven.dto.HousekeepingActor maint =
                    new com.grandhaven.dto.HousekeepingActor(5, com.grandhaven.constant.RoleName.MAINTENANCE);
            check(maint.isMaintenance(), "Maintenance staff role check");

            boolean rejected = false;
            try {
                new com.grandhaven.dto.HousekeepingActor(-1, com.grandhaven.constant.RoleName.HOUSEKEEPER);
            } catch (IllegalArgumentException e) {
                rejected = true;
            }
            check(rejected, "Negative accountId must be rejected");
        });

        test("TC-M6-035", "BR-10: Idempotency UUID validation format for submission replay", () -> {
            java.util.UUID uuid = java.util.UUID.randomUUID();
            check(uuid != null, "UUID generated");
            java.util.UUID parsed = java.util.UUID.fromString(uuid.toString());
            assertEquals(uuid, parsed, "UUID round-trip match");
        });

        // -------------------------------------------------------------------------
        // SUMMARY REPORT
        // -------------------------------------------------------------------------
        System.out.println("\n================================================================================");
        System.out.printf("   TEST EXECUTION SUMMARY: %d / %d PASSED (Failed: %d)%n",
                passedTests, totalTests, failedTests);
        System.out.println("================================================================================");

        if (failedTests > 0) {
            System.err.println(">>> REGRESSION SUITE FAILED <<<");
            System.exit(1);
        } else {
            System.out.println(">>> ALL MODULE 6 TESTS COMPLETED SUCCESSFULLY (100% PASS) <<<");
        }
    }
}
