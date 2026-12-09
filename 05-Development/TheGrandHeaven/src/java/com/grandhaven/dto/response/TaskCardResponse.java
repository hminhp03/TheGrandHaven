package com.grandhaven.dto.response;

import com.grandhaven.constant.CleaningPriority;
import com.grandhaven.constant.CleaningTaskStatus;
import com.grandhaven.constant.CleaningTaskType;
import java.time.LocalDateTime;

/**
 * ============================================================================
 * DTO THẺ NHIỆM VỤ DỌN PHÒNG TRÊN BẢNG KANBAN (DATA TRANSFER OBJECT)
 * ============================================================================
 * Layer   : DTO Response
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC26, UC27
 * BR      : BR-08 (Trực quan hóa thẻ công việc Kanban)
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Chứa các thông số cô đọng: taskId, villaNumber, taskType, priority, cleaningStatus, assigneeName.
 * ============================================================================
 */
public final class TaskCardResponse {
    private int taskId;
    private Integer villaId;
    private String villaNumber;
    private CleaningTaskType taskType;
    private CleaningPriority priority;
    private CleaningTaskStatus status;
    private LocalDateTime assignedAt;
    private String assigneeName;

    public int getTaskId() { return taskId; }
    public void setTaskId(int value) { taskId = value; }
    public Integer getVillaId() { return villaId; }
    public void setVillaId(Integer value) { villaId = value; }
    public String getVillaNumber() { return villaNumber; }
    public void setVillaNumber(String value) { villaNumber = value; }
    public CleaningTaskType getTaskType() { return taskType; }
    public void setTaskType(CleaningTaskType value) { taskType = value; }
    public CleaningPriority getPriority() { return priority; }
    public void setPriority(CleaningPriority value) { priority = value; }
    public CleaningTaskStatus getStatus() { return status; }
    public void setStatus(CleaningTaskStatus value) { status = value; }
    public LocalDateTime getAssignedAt() { return assignedAt; }
    public void setAssignedAt(LocalDateTime value) { assignedAt = value; }
    public String getAssigneeName() { return assigneeName; }
    public void setAssigneeName(String value) { assigneeName = value; }
}
