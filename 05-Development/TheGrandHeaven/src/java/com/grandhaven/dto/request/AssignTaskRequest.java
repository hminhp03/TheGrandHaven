package com.grandhaven.dto.request;

/**
 * Request to assign or reassign a cleaning task to a housekeeper.
 * Layer: DTO
 * Module: 6
 * UC: UC26
 * BR: BR-03, BR-08
 * @author The Grand Haven Team
 * @since v1.0
 */
public final class AssignTaskRequest {
    private final int villaId;
    private final Integer treatmentRoomId;
    private final Integer taskId;
    private final int assigneeAccountId;
    private final String reason;

    public AssignTaskRequest(int villaId, Integer taskId, int assigneeAccountId, String reason) {
        if (villaId <= 0 && (taskId == null || taskId <= 0)) {
            throw new IllegalArgumentException("Villa ID or Task ID is required");
        }
        if (assigneeAccountId <= 0) {
            throw new IllegalArgumentException("Assignee account ID must be positive");
        }
        this.villaId = villaId;
        this.treatmentRoomId = null;
        this.taskId = taskId;
        this.assigneeAccountId = assigneeAccountId;
        this.reason = reason;
    }

    public AssignTaskRequest(Integer villaId, Integer treatmentRoomId, Integer taskId, int assigneeAccountId, String reason) {
        if ((villaId == null || villaId <= 0) && (treatmentRoomId == null || treatmentRoomId <= 0) && (taskId == null || taskId <= 0)) {
            throw new IllegalArgumentException("Villa ID, Treatment room ID, or Task ID is required");
        }
        if (assigneeAccountId <= 0) {
            throw new IllegalArgumentException("Assignee account ID must be positive");
        }
        this.villaId = villaId != null ? villaId : 0;
        this.treatmentRoomId = treatmentRoomId;
        this.taskId = taskId;
        this.assigneeAccountId = assigneeAccountId;
        this.reason = reason;
    }

    public int getVillaId() { return villaId; }
    public Integer getTreatmentRoomId() { return treatmentRoomId; }
    public boolean isSpaRoom() { return treatmentRoomId != null && treatmentRoomId > 0; }
    public Integer getTaskId() { return taskId; }
    public int getAssigneeAccountId() { return assigneeAccountId; }
    public String getReason() { return reason; }
}
