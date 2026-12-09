package com.grandhaven.dto.response;

import java.time.LocalDate;

/**
 * Result of an idempotent housekeeping night audit.
 * Layer: DTO
 * Module: 6
 * UC: Data BR #12
 * BR: Data BR #12
 * @author The Grand Haven Team
 */
public final class NightAuditResult {
    private final LocalDate businessDate;
    private final boolean skipped;
    private final int villasMarked;
    private final int locksApplied;
    private final int pendingTasksCreated;

    public NightAuditResult(LocalDate businessDate, boolean skipped,
            int villasMarked, int locksApplied) {
        this(businessDate, skipped, villasMarked, locksApplied, 0);
    }

    public NightAuditResult(LocalDate businessDate, boolean skipped,
            int villasMarked, int locksApplied, int pendingTasksCreated) {
        this.businessDate = businessDate;
        this.skipped = skipped;
        this.villasMarked = villasMarked;
        this.locksApplied = locksApplied;
        this.pendingTasksCreated = pendingTasksCreated;
    }

    public LocalDate getBusinessDate() { return businessDate; }
    public boolean isSkipped() { return skipped; }
    public int getVillasMarked() { return villasMarked; }
    public int getLocksApplied() { return locksApplied; }
    public int getPendingTasksCreated() { return pendingTasksCreated; }
}
