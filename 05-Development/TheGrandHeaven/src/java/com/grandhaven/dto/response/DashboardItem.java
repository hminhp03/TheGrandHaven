package com.grandhaven.dto.response;

import com.grandhaven.constant.CleaningPriority;
import com.grandhaven.constant.CleaningTaskType;
import com.grandhaven.constant.DashboardLane;
import java.time.LocalDateTime;

/**
 * Renderable housekeeping dashboard card.
 * Layer: DTO
 * Module: 6
 * UC: UC26
 * BR: BR-08, BR-09
 * @author The Grand Haven Team
 */
public final class DashboardItem {
    private DashboardLane lane;
    private int villaId;
    private String villaNumber;
    private String categoryName;
    private String zone;
    private CleaningPriority priority;
    private CleaningTaskType taskType;
    private int estimateMinutes;
    private boolean claimable;
    private Integer taskId;
    private Integer assignedAccountId;
    private String assigneeName;
    private Integer openReportId;
    private boolean arrivalToday;
    private boolean openStayAvailable;
    private LocalDateTime lastCheckOutAt;
    private LocalDateTime arrivalEta;
    private LocalDateTime dueAt;
    private boolean spaRoom;
    private Integer treatmentRoomId;
    private String roomName;
    private String roomType;
    private String roomStatus;
    private String cleaningStatus;

    public DashboardLane getLane() { return lane; }
    public void setLane(DashboardLane value) { lane = value; }
    public int getVillaId() { return villaId; }
    public void setVillaId(int value) { villaId = value; }
    public String getVillaNumber() { return villaNumber; }
    public void setVillaNumber(String value) { villaNumber = value; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String value) { categoryName = value; }
    public String getZone() { return zone; }
    public void setZone(String value) { zone = value; }
    public CleaningPriority getPriority() { return priority; }
    public void setPriority(CleaningPriority value) { priority = value; }
    public CleaningTaskType getTaskType() { return taskType; }
    public void setTaskType(CleaningTaskType value) { taskType = value; }
    public int getEstimateMinutes() { return estimateMinutes; }
    public void setEstimateMinutes(int value) { estimateMinutes = value; }
    public boolean isClaimable() { return claimable; }
    public void setClaimable(boolean value) { claimable = value; }
    public Integer getTaskId() { return taskId; }
    public void setTaskId(Integer value) { taskId = value; }
    public Integer getAssignedAccountId() { return assignedAccountId; }
    public void setAssignedAccountId(Integer value) { assignedAccountId = value; }
    public boolean isAssigned() { return assignedAccountId != null && assignedAccountId > 0; }
    public String getAssigneeName() { return assigneeName; }
    public void setAssigneeName(String value) { assigneeName = value; }
    public Integer getOpenReportId() { return openReportId; }
    public void setOpenReportId(Integer value) { openReportId = value; }
    public boolean isArrivalToday() { return arrivalToday; }
    public void setArrivalToday(boolean value) { arrivalToday = value; }
    public boolean isOpenStayAvailable() { return openStayAvailable; }
    public void setOpenStayAvailable(boolean value) { openStayAvailable = value; }
    public LocalDateTime getLastCheckOutAt() { return lastCheckOutAt; }
    public void setLastCheckOutAt(LocalDateTime value) { lastCheckOutAt = value; }
    public LocalDateTime getArrivalEta() { return arrivalEta; }
    public void setArrivalEta(LocalDateTime value) { arrivalEta = value; }
    public LocalDateTime getDueAt() { return dueAt; }
    public void setDueAt(LocalDateTime value) { dueAt = value; }
    public boolean isSpaRoom() { return spaRoom; }
    public void setSpaRoom(boolean value) { spaRoom = value; }
    public Integer getTreatmentRoomId() { return treatmentRoomId; }
    public void setTreatmentRoomId(Integer value) { treatmentRoomId = value; }
    public String getRoomName() { return roomName; }
    public void setRoomName(String value) { roomName = value; }
    public String getRoomType() { return roomType; }
    public void setRoomType(String value) { roomType = value; }
    public String getRoomStatus() { return roomStatus; }
    public void setRoomStatus(String value) { roomStatus = value; }
    public String getCleaningStatus() { return cleaningStatus; }
    public void setCleaningStatus(String value) { cleaningStatus = value; }
    private boolean skippedCleaningToday;
    public boolean isSkippedCleaningToday() { return skippedCleaningToday; }
    public void setSkippedCleaningToday(boolean value) { skippedCleaningToday = value; }
    public String getSortName() { return spaRoom ? roomName : villaNumber; }
}
