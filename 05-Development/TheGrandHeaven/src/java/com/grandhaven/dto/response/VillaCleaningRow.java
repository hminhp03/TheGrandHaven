package com.grandhaven.dto.response;

import com.grandhaven.constant.CleaningPriority;
import com.grandhaven.constant.CleaningTaskStatus;
import com.grandhaven.constant.CleaningTaskType;
import com.grandhaven.constant.FrontDeskStatus;
import com.grandhaven.constant.HousekeepingStatus;
import java.time.LocalDateTime;

/**
 * ============================================================================
 * DTO DÒNG DỮ LIỆU VILLA TRÊN BẢNG ĐIỀU KHIỂN (DATA TRANSFER OBJECT)
 * ============================================================================
 * Layer   : DTO Response
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC26 (Dashboard Kanban Buồng phòng)
 * BR      : BR-08 (Kết hợp lịch lễ tân Front Desk và trạng thái buồng phòng)
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Chứa tổng hợp thông tin: villaId, villaNumber, zone, categoryName, frontDeskStatus, housekeepingStatus, arrivalInfo.
 * - Đầu vào chính để thuật toán CleaningPriorityCalculator phân loại độ ưu tiên và phân làn Kanban.
 * ============================================================================
 */
public final class VillaCleaningRow {
    private int villaId;
    private String villaNumber;
    private int villaCategoryId;
    private String categoryName;
    private String zone;
    private FrontDeskStatus frontDeskStatus;
    private HousekeepingStatus housekeepingStatus;
    private boolean arrivalToday;
    private boolean openStayAvailable;
    private LocalDateTime lastCheckOutAt;
    private Integer taskId;
    private CleaningTaskStatus taskStatus;
    private CleaningTaskType taskType;
    private CleaningPriority storedPriority;
    private Integer assignedAccountId;
    private String assigneeName;
    private Integer openReportId;
    private int openReportCount;

    public int getVillaId() { return villaId; }
    public void setVillaId(int value) { villaId = value; }
    public String getVillaNumber() { return villaNumber; }
    public void setVillaNumber(String value) { villaNumber = value; }
    public int getVillaCategoryId() { return villaCategoryId; }
    public void setVillaCategoryId(int value) { villaCategoryId = value; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String value) { categoryName = value; }
    public String getZone() { return zone; }
    public void setZone(String value) { zone = value; }
    public FrontDeskStatus getFrontDeskStatus() { return frontDeskStatus; }
    public void setFrontDeskStatus(FrontDeskStatus value) { frontDeskStatus = value; }
    public HousekeepingStatus getHousekeepingStatus() { return housekeepingStatus; }
    public void setHousekeepingStatus(HousekeepingStatus value) { housekeepingStatus = value; }
    public boolean isArrivalToday() { return arrivalToday; }
    public void setArrivalToday(boolean value) { arrivalToday = value; }
    public boolean isOpenStayAvailable() { return openStayAvailable; }
    public void setOpenStayAvailable(boolean value) { openStayAvailable = value; }
    public LocalDateTime getLastCheckOutAt() { return lastCheckOutAt; }
    public void setLastCheckOutAt(LocalDateTime value) { lastCheckOutAt = value; }
    public Integer getTaskId() { return taskId; }
    public void setTaskId(Integer value) { taskId = value; }
    public CleaningTaskStatus getTaskStatus() { return taskStatus; }
    public void setTaskStatus(CleaningTaskStatus value) { taskStatus = value; }
    public CleaningTaskType getTaskType() { return taskType; }
    public void setTaskType(CleaningTaskType value) { taskType = value; }
    public CleaningPriority getStoredPriority() { return storedPriority; }
    public void setStoredPriority(CleaningPriority value) { storedPriority = value; }
    public Integer getAssignedAccountId() { return assignedAccountId; }
    public void setAssignedAccountId(Integer value) { assignedAccountId = value; }
    public String getAssigneeName() { return assigneeName; }
    public void setAssigneeName(String value) { assigneeName = value; }
    public Integer getOpenReportId() { return openReportId; }
    public void setOpenReportId(Integer value) { openReportId = value; }
    public int getOpenReportCount() { return openReportCount; }
    public void setOpenReportCount(int value) { openReportCount = value; }
    private boolean skippedCleaningToday;
    public boolean isSkippedCleaningToday() { return skippedCleaningToday; }
    public void setSkippedCleaningToday(boolean value) { skippedCleaningToday = value; }
}
