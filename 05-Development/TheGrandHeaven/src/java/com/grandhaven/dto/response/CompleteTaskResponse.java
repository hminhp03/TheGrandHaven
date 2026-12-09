package com.grandhaven.dto.response;

/**
 * Result of cleaning completion.
 * Layer: DTO
 * Module: 6
 * UC: UC27
 * BR: BR-11
 * @author The Grand Haven Team
 */
public final class CompleteTaskResponse {
    private final int taskId;
    private final String villaNumber;
    private final boolean readyForCheckIn;
    private final boolean alreadyClean;

    public CompleteTaskResponse(
            int taskId, String villaNumber, boolean readyForCheckIn, boolean alreadyClean) {
        this.taskId = taskId;
        this.villaNumber = villaNumber;
        this.readyForCheckIn = readyForCheckIn;
        this.alreadyClean = alreadyClean;
    }

    public int getTaskId() { return taskId; }
    public String getVillaNumber() { return villaNumber; }
    public boolean isReadyForCheckIn() { return readyForCheckIn; }
    public boolean isAlreadyClean() { return alreadyClean; }
}
