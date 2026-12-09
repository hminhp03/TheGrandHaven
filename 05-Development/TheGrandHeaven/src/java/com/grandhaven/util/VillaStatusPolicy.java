package com.grandhaven.util;

import com.grandhaven.constant.FrontDeskStatus;
import com.grandhaven.constant.HousekeepingStatus;

import java.util.EnumSet;
import java.util.Set;

/**
 * Bảng chuyển tiếp trạng thái villa do Module 2 thực hiện (ADR-M2-006). Lớp thuần, không cần DB.
 *
 * <p>Layer: Utility
 * <p>Module: 2
 * <p>UC: UC08, UC09
 * <p>BR: BR-09, BR-11, Data BR #11, #14, #15, #16
 *
 * @author Phan Hải Minh
 */
public final class VillaStatusPolicy {

    private VillaStatusPolicy() {
    }

    /** Data BR #11: check-in cần villa Vacant / Expected Arrival và Clean. */
    // Đọc hiểu: Chỉ nhận khách khi villa Vacant hoặc Expected Arrival và đã được dọn sạch.
    public static boolean canCheckIn(FrontDeskStatus frontDesk, HousekeepingStatus hk) {
        if (frontDesk == null || hk == null) {
            return false;
        }
        boolean frontDeskEligible = frontDesk == FrontDeskStatus.VACANT
                || frontDesk == FrontDeskStatus.EXPECTED_ARRIVAL;
        return frontDeskEligible && hk == HousekeepingStatus.CLEAN;
    }

    /** UC09: lễ tân đổi housekeeping Clean ↔ Dirty bất cứ lúc nào (kể cả villa đang có khách: dọn phòng giữa kỳ). */
    public static boolean canReceptionistChangeHousekeeping(HousekeepingStatus from, HousekeepingStatus to) {
        return from != null && to != null && from != to;
    }

    /**
     * UC09: trạng thái front desk mà lễ tân được đặt cho villa đang ở {@code from}.
     * <ul>
     *   <li>Villa có khách đang check-in (EF09-1): chỉ Occupied ↔ Departure (khách ra hôm nay / gia hạn),
     *       mọi trạng thái khác thuộc về check-out (Module 5);</li>
     *   <li>Villa Out of Order / Out of Service còn maintenance_report chưa Resolved (BR-09): giữ nguyên
     *       cho tới khi báo cáo được xử lý;</li>
     *   <li>Còn lại (villa trống hoặc trạng thái tồn dư): Vacant, Out of Service, Out of Order.
     *       Occupied và Expected Arrival không đặt tay: chỉ check-in / job đêm mới tạo ra.</li>
     * </ul>
     *
     * @param guestInside     villa có booking Checked-In
     * @param openMaintenance còn maintenance_report chưa Resolved
     * @param checkOutDue     ngày check-out của khách đang ở là hôm nay hoặc đã qua
     */
    // Đọc hiểu: Tính trạng thái được phép đổi từ tình hình khách đang ở, bảo trì và ngày trả phòng.
    public static Set<FrontDeskStatus> receptionistTargets(FrontDeskStatus from, boolean guestInside,
                                                           boolean openMaintenance, boolean checkOutDue) {
        Set<FrontDeskStatus> targets = EnumSet.noneOf(FrontDeskStatus.class);
        if (from == null) {
            return targets;
        }
        if (guestInside) {
            if (from == FrontDeskStatus.OCCUPIED && checkOutDue) {
                targets.add(FrontDeskStatus.DEPARTURE);
            } else if (from == FrontDeskStatus.DEPARTURE) {
                targets.add(FrontDeskStatus.OCCUPIED);
            }
            return targets;
        }
        boolean maintenance = from == FrontDeskStatus.OUT_OF_ORDER || from == FrontDeskStatus.OUT_OF_SERVICE;
        if (maintenance && openMaintenance) {
            return targets;
        }
        for (FrontDeskStatus to : new FrontDeskStatus[]{FrontDeskStatus.VACANT, FrontDeskStatus.OUT_OF_SERVICE,
                FrontDeskStatus.OUT_OF_ORDER}) {
            if (to != from) {
                targets.add(to);
            }
        }
        return targets;
    }
}
