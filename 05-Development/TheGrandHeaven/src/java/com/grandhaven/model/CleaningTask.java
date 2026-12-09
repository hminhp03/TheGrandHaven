package com.grandhaven.model;

import com.grandhaven.constant.CleaningPriority;
import com.grandhaven.constant.CleaningTaskStatus;
import com.grandhaven.constant.CleaningTaskType;
import java.time.LocalDateTime;

/**
 * ============================================================================
 * LỚP THỰC THỂ (ENTITY MODEL) - TÁC VỤ DỌN PHÒNG BUỒNG PHÒNG
 * ============================================================================
 * Layer   : Model (Entity) - Ánh xạ bảng CSDL
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC26 (Điều phối tác vụ), UC27 (Thực hiện checklist và hoàn tất dọn phòng)
 * BR      : BR-08 (Checklist vệ sinh và cập nhật trạng thái Clean), BR-11 (Audit Log)
 * Bảng DB : cleaning_task
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Lưu trữ thông tin chu trình dọn dẹp một villa: mã phòng, nhân viên được phân công,
 *   loại dọn dẹp (CleaningTaskType), độ ưu tiên (CleaningPriority), trạng thái (CleaningTaskStatus)
 *   và mốc thời gian bắt đầu / hoàn thành thực tế.
 * ============================================================================
 */
public class CleaningTask {
    private int taskId;
    private int villaId;
    private Integer assignedAccountId;
    private CleaningTaskType taskType;
    private CleaningPriority priority;
    private CleaningTaskStatus status;
    private LocalDateTime assignedAt;
    private LocalDateTime completedAt;
    private String notes;
    private String assigneeName;

    public int getTaskId() { return taskId; }
    public void setTaskId(int value) { taskId = value; }
    public int getVillaId() { return villaId; }
    public void setVillaId(int value) { villaId = value; }
    public Integer getAssignedAccountId() { return assignedAccountId; }
    public void setAssignedAccountId(Integer value) { assignedAccountId = value; }
    public CleaningTaskType getTaskType() { return taskType; }
    public void setTaskType(CleaningTaskType value) { taskType = value; }
    public CleaningPriority getPriority() { return priority; }
    public void setPriority(CleaningPriority value) { priority = value; }
    public CleaningTaskStatus getStatus() { return status; }
    public void setStatus(CleaningTaskStatus value) { status = value; }
    public LocalDateTime getAssignedAt() { return assignedAt; }
    public void setAssignedAt(LocalDateTime value) { assignedAt = value; }
    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime value) { completedAt = value; }
    public String getNotes() { return notes; }
    public void setNotes(String value) { notes = value; }
    public String getAssigneeName() { return assigneeName; }
    public void setAssigneeName(String value) { assigneeName = value; }
}
