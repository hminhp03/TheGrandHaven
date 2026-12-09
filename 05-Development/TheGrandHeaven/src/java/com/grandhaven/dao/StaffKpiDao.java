package com.grandhaven.dao;

import java.sql.SQLException;

/**
 * DAO Interface cho các số liệu tổng quan theo vai trò nhân viên (đếm trên nhiều bảng, chỉ đọc).
 *
 * <p>Layer:   DAO
 * <p>Module:  1 — Authentication & Master Data
 * <p>UC:      UC03
 * <p>BR:      BR-03
 *
 * @author TheGrandHaven Team
 */
public interface StaffKpiDao {

    /**
     * UC03 — Số liệu cho vai trò Receptionist.
     *
     * @param month {@code true} đếm theo tháng hiện tại, {@code false} đếm theo hôm nay
     * @return {@code {checkIns, checkOuts, occupiedVillas, cleanVillas}}
     * @throws SQLException nếu lỗi database
     */
    long[] countReceptionKpis(boolean month) throws SQLException;

    /**
     * UC03 — Số liệu cho vai trò Housekeeper.
     *
     * @param month {@code true} đếm theo tháng hiện tại, {@code false} đếm theo hôm nay
     * @return {@code {cleanedTasks, dirtyVillas, laundryRequests, maintenanceReports}}
     * @throws SQLException nếu lỗi database
     */
    long[] countHousekeepingKpis(boolean month) throws SQLException;

    /**
     * UC03 — Số liệu cho vai trò Spa Therapist.
     *
     * @param month {@code true} đếm theo tháng hiện tại, {@code false} đếm theo hôm nay
     * @return {@code {completedSessions, scheduledSessions, noShowSessions}}
     * @throws SQLException nếu lỗi database
     */
    long[] countSpaKpis(boolean month) throws SQLException;
}
