package com.grandhaven.dto.response;

import com.grandhaven.constant.CleaningTaskStatus;
import java.time.LocalDateTime;

/**
 * ============================================================================
 * DTO DÒNG TRẠNG THÁI VỆ SINH PHÒNG TRỊ LIỆU SPA (DATA TRANSFER OBJECT)
 * ============================================================================
 * Layer   : DTO Response
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC26 (Dashboard)
 * BR      : Data BR #11 (Phân định ranh giới: M6 không đảm nhận dọn phòng Spa)
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Đại diện cho phòng Spa trong kịch bản thăm dò cấu trúc dữ liệu, luôn được đánh dấu tắt (Disabled) trong phạm vi M6.
 * ============================================================================
 */
public final class SpaCleaningRow {
    private int treatmentRoomId;
    private String roomName;
    private String roomType;
    private String roomStatus;
    private LocalDateTime lastSessionEnd;
    private LocalDateTime nextSessionStart;
    private Integer taskId;
    private CleaningTaskStatus taskStatus;
    private Integer assignedAccountId;
    private String assigneeName;

    public int getTreatmentRoomId() { return treatmentRoomId; }
    public void setTreatmentRoomId(int value) { treatmentRoomId = value; }
    public String getRoomName() { return roomName; }
    public void setRoomName(String value) { roomName = value; }
    public String getRoomType() { return roomType; }
    public void setRoomType(String value) { roomType = value; }
    public String getRoomStatus() { return roomStatus; }
    public void setRoomStatus(String value) { roomStatus = value; }
    public LocalDateTime getLastSessionEnd() { return lastSessionEnd; }
    public void setLastSessionEnd(LocalDateTime value) { lastSessionEnd = value; }
    public LocalDateTime getNextSessionStart() { return nextSessionStart; }
    public void setNextSessionStart(LocalDateTime value) { nextSessionStart = value; }
    public Integer getTaskId() { return taskId; }
    public void setTaskId(Integer value) { taskId = value; }
    public CleaningTaskStatus getTaskStatus() { return taskStatus; }
    public void setTaskStatus(CleaningTaskStatus value) { taskStatus = value; }
    public Integer getAssignedAccountId() { return assignedAccountId; }
    public void setAssignedAccountId(Integer value) { assignedAccountId = value; }
    public String getAssigneeName() { return assigneeName; }
    public void setAssigneeName(String value) { assigneeName = value; }
}
