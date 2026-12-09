package com.grandhaven.dao;

import com.grandhaven.dto.response.VillaCleaningRow;
import com.grandhaven.dto.response.SpaCleaningRow;
import com.grandhaven.dto.response.CompletedCleaningTaskView;
import com.grandhaven.constant.CleaningPriority;
import com.grandhaven.constant.CleaningTaskType;
import com.grandhaven.model.CleaningTask;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * ============================================================================
 * GIAO DIỆN TRUY XUẤT DỮ LIỆU CÔNG VIỆC DỌN PHÒNG (DATA ACCESS OBJECT)
 * ============================================================================
 * Layer   : DAO Interface
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC27 (Dọn phòng theo Checklist), UC26 (Dashboard phân bổ công việc)
 * BR      : BR-08 (Ưu tiên dọn theo lượt khách đến), BR-11 (Nghiệm thu theo checklist)
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Định nghĩa các thao tác lưu trữ và truy vấn bảng 'cleaning_task' và điều phối trạng thái Villa.
 * - Tuân thủ nguyên tắc 'Append-Only' (Không có thao tác DELETE vật lý), phục vụ kiểm toán hoạt động.
 * - Cung cấp cơ chế khóa hàng bi quan (SELECT ... FOR UPDATE / WITH UPDLOCK) ngăn chặn xung đột nhận việc.
 * ============================================================================
 */
public interface CleaningTaskDao {
    List<VillaCleaningRow> findDashboardVillas(
            LocalDate today, Integer categoryId, String zone) throws SQLException;
    List<VillaCleaningRow> findDashboardVillasWithoutArrivalData(
            LocalDate today, Integer categoryId, String zone) throws SQLException;
    List<SpaCleaningRow> findDashboardSpaRooms(
            LocalDateTime todayStart, LocalDateTime now, LocalDateTime tomorrowStart)
            throws SQLException;
    List<CompletedCleaningTaskView> findCompletedVillaTasks(
            LocalDateTime todayStart, LocalDateTime tomorrowStart) throws SQLException;
    List<CompletedCleaningTaskView> findCompletedSpaTasks(
            LocalDateTime todayStart, LocalDateTime tomorrowStart) throws SQLException;
    SpaCleaningRow findDashboardSpaRoom(Connection connection, int treatmentRoomId,
            LocalDateTime todayStart, LocalDateTime now, LocalDateTime tomorrowStart)
            throws SQLException;
    VillaCleaningRow findDashboardVilla(Connection connection, int villaId, LocalDate today)
            throws SQLException;
    CleaningTask findOpenByVillaForUpdate(Connection connection, int villaId) throws SQLException;
    CleaningTask findOpenByTreatmentRoomForUpdate(Connection connection, int treatmentRoomId)
            throws SQLException;
    String findTreatmentRoomNameForTask(Connection connection, int taskId) throws SQLException;
    CleaningTask findById(int taskId) throws SQLException;
    CleaningTask findByIdForUpdate(Connection connection, int taskId) throws SQLException;
    int insertInProgress(Connection connection, CleaningTask task) throws SQLException;
    int insertInProgressForRoom(Connection connection, int treatmentRoomId, int accountId,
            CleaningTaskType taskType, CleaningPriority priority, LocalDateTime assignedAt)
            throws SQLException;
    int claimPending(Connection connection, int taskId, int accountId,
            String priority, LocalDateTime assignedAt) throws SQLException;
    int complete(Connection connection, int taskId, int accountId,
            String notes, LocalDateTime completedAt) throws SQLException;
    int updateProgress(Connection connection, int taskId, int accountId,
            String notes) throws SQLException;
    int insertPendingIfAbsent(Connection connection, int villaId,
            String taskType, String priority) throws SQLException;
    /** Creates one pending task for each eligible dirty villa that has no open task. */
    int insertPendingForDirtyVillas(Connection connection, LocalDate businessDate)
            throws SQLException;
}
