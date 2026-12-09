package com.grandhaven.housekeeping;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grandhaven.constant.CleaningPriority;
import com.grandhaven.constant.CleaningTaskStatus;
import com.grandhaven.constant.CleaningTaskType;
import com.grandhaven.constant.DashboardLane;
import com.grandhaven.constant.FrontDeskStatus;
import com.grandhaven.constant.HousekeepingStatus;
import com.grandhaven.dto.response.DashboardItem;
import com.grandhaven.dto.response.DashboardResponse;
import com.grandhaven.dto.response.SpaCleaningRow;
import com.grandhaven.dto.response.VillaCleaningRow;
import com.grandhaven.service.impl.CleaningPriorityCalculator;
import com.grandhaven.util.HousekeepingPolicy;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for UC26 cleaning priority calculation and dispatch rules.
 * Layer: Test
 * Module: 6
 * UC: UC26
 * BR: BR-08, BR-09
 * @author The Grand Haven Team
 * @since v1.0
 */
public class CleaningPriorityCalculatorTest {

    private HousekeepingPolicy policy;

    @BeforeEach
    void setUp() {
        policy = HousekeepingPolicy.defaults();
    }

    // BR-08: Ưu tiên phòng có khách đến trong ngày (Arrival Today) xếp trước phòng trả không có khách mới
    @Test
    @DisplayName("TC-M6-001: Arrival today villa has HIGH priority and QUEUE lane when dirty")
    void testArrivalTodayHighPriority() {
        VillaCleaningRow row = new VillaCleaningRow();
        row.setVillaId(101);
        row.setVillaNumber("Villa V-101");
        row.setHousekeepingStatus(HousekeepingStatus.DIRTY);
        row.setFrontDeskStatus(FrontDeskStatus.VACANT);
        row.setArrivalToday(true);

        DashboardItem item = CleaningPriorityCalculator.classify(row, 10, policy);

        assertNotNull(item);
        assertEquals(DashboardLane.QUEUE, item.getLane());
        assertEquals(CleaningPriority.HIGH, item.getPriority());
        assertTrue(item.isClaimable());
        assertEquals(CleaningTaskType.DEPARTURE_CLEAN, item.getTaskType());
        assertEquals(45, item.getEstimateMinutes());
    }

    // BR-08: Phòng trả không có khách đến ngay được xếp mức MEDIUM
    @Test
    @DisplayName("TC-M6-002: Dirty villa without arrival today receives MEDIUM priority")
    void testDirtyVillaWithoutArrivalTodayMediumPriority() {
        VillaCleaningRow row = new VillaCleaningRow();
        row.setVillaId(102);
        row.setVillaNumber("Villa V-102");
        row.setHousekeepingStatus(HousekeepingStatus.DIRTY);
        row.setFrontDeskStatus(FrontDeskStatus.VACANT);
        row.setArrivalToday(false);

        DashboardItem item = CleaningPriorityCalculator.classify(row, 10, policy);

        assertNotNull(item);
        assertEquals(DashboardLane.QUEUE, item.getLane());
        assertEquals(CleaningPriority.MEDIUM, item.getPriority());
        assertTrue(item.isClaimable());
    }

    // BR-08: Phòng đang lưu trú (OCCUPIED) nhận loại STAYOVER_SERVICE và độ ưu tiên LOW
    @Test
    @DisplayName("TC-M6-003: Occupied villa gets STAYOVER_SERVICE and LOW priority")
    void testOccupiedVillaStayoverLowPriority() {
        VillaCleaningRow row = new VillaCleaningRow();
        row.setVillaId(103);
        row.setVillaNumber("Villa V-103");
        row.setHousekeepingStatus(HousekeepingStatus.DIRTY);
        row.setFrontDeskStatus(FrontDeskStatus.OCCUPIED);
        row.setArrivalToday(false);

        DashboardItem item = CleaningPriorityCalculator.classify(row, 10, policy);

        assertNotNull(item);
        assertEquals(DashboardLane.QUEUE, item.getLane());
        assertEquals(CleaningPriority.LOW, item.getPriority());
        assertEquals(CleaningTaskType.STAYOVER_SERVICE, item.getTaskType());
        assertEquals(20, item.getEstimateMinutes());
    }

    // BR-08: Tác vụ đang được nhân viên nhận (IN_PROGRESS) được đưa vào lane MY_TASKS của chính nhân viên đó
    @Test
    @DisplayName("TC-M6-004: In-progress task claimed by current user belongs to MY_TASKS lane")
    void testMyTasksLane() {
        VillaCleaningRow row = new VillaCleaningRow();
        row.setVillaId(104);
        row.setVillaNumber("Villa V-104");
        row.setTaskStatus(CleaningTaskStatus.IN_PROGRESS);
        row.setAssignedAccountId(42);
        row.setStoredPriority(CleaningPriority.HIGH);

        DashboardItem item = CleaningPriorityCalculator.classify(row, 42, policy);

        assertNotNull(item);
        assertEquals(DashboardLane.MY_TASKS, item.getLane());
        assertEquals(CleaningPriority.HIGH, item.getPriority());
        assertFalse(item.isClaimable());
    }

    // BR-09: Phòng có sự cố kỹ thuật mở hoặc trạng thái OOO/OOS phải vào lane LOCKED
    @Test
    @DisplayName("TC-M6-005: Villa with open maintenance or OOO/OOS is assigned to LOCKED lane")
    void testLockedLaneOnMaintenanceOrOoo() {
        VillaCleaningRow row1 = new VillaCleaningRow();
        row1.setVillaId(201);
        row1.setVillaNumber("Villa V-201");
        row1.setOpenReportCount(1);
        row1.setFrontDeskStatus(FrontDeskStatus.OUT_OF_ORDER);

        DashboardItem item1 = CleaningPriorityCalculator.classify(row1, 10, policy);
        assertNotNull(item1);
        assertEquals(DashboardLane.LOCKED, item1.getLane());

        VillaCleaningRow row2 = new VillaCleaningRow();
        row2.setVillaId(202);
        row2.setVillaNumber("Villa V-202");
        row2.setOpenReportCount(0);
        row2.setFrontDeskStatus(FrontDeskStatus.OUT_OF_SERVICE);

        DashboardItem item2 = CleaningPriorityCalculator.classify(row2, 10, policy);
        assertNotNull(item2);
        assertEquals(DashboardLane.LOCKED, item2.getLane());
    }

    // BR-08: Phòng chờ khách trả (DEPARTURE) nằm ở WAITING_CHECKOUT lane
    @Test
    @DisplayName("TC-M6-006: Villa awaiting check-out goes to WAITING_CHECKOUT lane")
    void testWaitingCheckoutLane() {
        VillaCleaningRow row = new VillaCleaningRow();
        row.setVillaId(301);
        row.setVillaNumber("Villa V-301");
        row.setFrontDeskStatus(FrontDeskStatus.DEPARTURE);
        row.setArrivalToday(true);

        DashboardItem item = CleaningPriorityCalculator.classify(row, 10, policy);

        assertNotNull(item);
        assertEquals(DashboardLane.WAITING_CHECKOUT, item.getLane());
        assertEquals(CleaningPriority.HIGH, item.getPriority());
    }

    // BR-08: Dọn phòng Spa (SPA_ROOM_RESET) có ưu tiên LOW, định mức 15 phút, tính theo giờ phiên tiếp theo
    @Test
    @DisplayName("TC-M6-007: Spa room reset has LOW priority, 15m estimate and calculates due time")
    void testSpaRoomResetClassification() {
        SpaCleaningRow row = new SpaCleaningRow();
        row.setTreatmentRoomId(5);
        row.setRoomName("Lotus Treatment Room");
        row.setRoomType("Single");
        row.setRoomStatus("Active");
        LocalDateTime nextSession = LocalDateTime.of(2026, 10, 31, 14, 0);
        row.setNextSessionStart(nextSession);
        row.setTaskStatus(null);

        DashboardItem item = CleaningPriorityCalculator.classify(row, 10, policy);

        assertNotNull(item);
        assertTrue(item.isSpaRoom());
        assertEquals(DashboardLane.QUEUE, item.getLane());
        assertEquals(CleaningPriority.LOW, item.getPriority());
        assertEquals(CleaningTaskType.SPA_ROOM_RESET, item.getTaskType());
        assertEquals(15, item.getEstimateMinutes());
        assertTrue(item.isClaimable());
        assertEquals(LocalDateTime.of(2026, 10, 31, 13, 45), item.getDueAt());
    }

    // BR-08: Thứ tự sắp xếp Dashboard: MY_TASKS < QUEUE < WAITING_CHECKOUT < LOCKED
    @Test
    @DisplayName("TC-M6-008: Dashboard sorting comparator respects lane rank and priority")
    void testDashboardOrderComparator() {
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

        assertEquals(DashboardLane.MY_TASKS, list.get(0).getLane());
        assertEquals(DashboardLane.QUEUE, list.get(1).getLane());
        assertEquals(CleaningPriority.HIGH, list.get(1).getPriority());
        assertEquals(DashboardLane.QUEUE, list.get(2).getLane());
        assertEquals(CleaningPriority.MEDIUM, list.get(2).getPriority());
        assertEquals(DashboardLane.LOCKED, list.get(3).getLane());
    }
    // BR-08: Hàng đợi dọn phòng ưu tiên (Tasks screen) sắp xếp theo độ ưu tiên từ cao tới thấp (HIGH -> MEDIUM -> LOW)
    @Test
    @DisplayName("TC-M6-008B: Priority ordered queue sorts strictly HIGH to LOW regardless of lane")
    void testPriorityOrderedQueueSortsHighToLow() {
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

        assertEquals(3, ordered.size());
        assertEquals(CleaningPriority.HIGH, ordered.get(0).getPriority());
        assertEquals("Villa V-101", ordered.get(0).getVillaNumber());

        assertEquals(CleaningPriority.MEDIUM, ordered.get(1).getPriority());
        assertEquals("Villa V-102", ordered.get(1).getVillaNumber());

        assertEquals(CleaningPriority.LOW, ordered.get(2).getPriority());
        assertEquals("Villa V-105", ordered.get(2).getVillaNumber());
    }
}
