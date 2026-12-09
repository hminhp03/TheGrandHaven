package com.grandhaven.dto.response;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Prioritized work list for UC26.
 * Layer: DTO
 * Module: 6
 * UC: UC26
 * BR: BR-08
 * @author The Grand Haven Team
 */
public final class DashboardResponse {
    private List<DashboardItem> myTasks = new ArrayList<>();
    private List<DashboardItem> queue = new ArrayList<>();
    private List<DashboardItem> waitingCheckout = new ArrayList<>();
    private List<DashboardItem> locked = new ArrayList<>();
    private List<CompletedCleaningTaskView> completedToday = new ArrayList<>();
    private int hiddenHighCount;
    private boolean readOnly;
    private int refreshSeconds;
    private boolean spaRoomsEnabled;
    private boolean arrivalDataAvailable = true;
    private boolean noTasks;
    private int highPriorityCount;
    private int inProgressCount;
    private List<StaffAccountDto> availableHousekeepers = new ArrayList<>();

    public List<StaffAccountDto> getAvailableHousekeepers() { return availableHousekeepers; }
    public void setAvailableHousekeepers(List<StaffAccountDto> value) {
        availableHousekeepers = value != null ? value : new ArrayList<>();
    }

    public List<DashboardItem> getMyTasks() { return myTasks; }
    public void setMyTasks(List<DashboardItem> value) { myTasks = value; }
    public List<DashboardItem> getQueue() { return queue; }
    public void setQueue(List<DashboardItem> value) { queue = value; }
    public List<DashboardItem> getWaitingCheckout() { return waitingCheckout; }
    public void setWaitingCheckout(List<DashboardItem> value) { waitingCheckout = value; }
    public List<DashboardItem> getLocked() { return locked; }
    public void setLocked(List<DashboardItem> value) { locked = value; }
    public List<CompletedCleaningTaskView> getCompletedToday() { return completedToday; }
    public void setCompletedToday(List<CompletedCleaningTaskView> value) {
        completedToday = value;
    }
    public int getHiddenHighCount() { return hiddenHighCount; }
    public void setHiddenHighCount(int value) { hiddenHighCount = value; }
    public boolean isReadOnly() { return readOnly; }
    public void setReadOnly(boolean value) { readOnly = value; }
    public int getRefreshSeconds() { return refreshSeconds; }
    public void setRefreshSeconds(int value) { refreshSeconds = value; }
    public boolean isSpaRoomsEnabled() { return spaRoomsEnabled; }
    public void setSpaRoomsEnabled(boolean value) { spaRoomsEnabled = value; }
    public boolean isArrivalDataAvailable() { return arrivalDataAvailable; }
    public void setArrivalDataAvailable(boolean value) { arrivalDataAvailable = value; }
    public boolean isNoTasks() { return noTasks; }
    public void setNoTasks(boolean value) { noTasks = value; }
    public int getHighPriorityCount() { return highPriorityCount; }
    public void setHighPriorityCount(int value) { highPriorityCount = value; }
    public int getInProgressCount() { return inProgressCount; }
    public void setInProgressCount(int value) { inProgressCount = value; }

    public int getCompletedCount() {
        return completedToday != null ? completedToday.size() : 0;
    }

    public int getTotalTaskCount() {
        int count = 0;
        for (DashboardItem item : getAllItems()) {
            if (!"Clean".equalsIgnoreCase(item.getCleaningStatus())
                    && !"Completed".equalsIgnoreCase(item.getCleaningStatus())) {
                count++;
            }
        }
        return count;
    }

    public int getArrivalCleanCount() {
        int count = 0;
        for (DashboardItem item : getAllItems()) {
            if (item.isArrivalToday()) {
                count++;
            }
        }
        return count;
    }

    public int getArrivalReadyCount() {
        int count = 0;
        for (DashboardItem item : getAllItems()) {
            if (item.isArrivalToday() && "Clean".equalsIgnoreCase(item.getCleaningStatus())) {
                count++;
            }
        }
        return count;
    }

    public int getArrivalInProgressCount() {
        int count = 0;
        for (DashboardItem item : getAllItems()) {
            if (item.isArrivalToday() && "In Progress".equalsIgnoreCase(item.getCleaningStatus())) {
                count++;
            }
        }
        return count;
    }

    public int getOccupiedDirtyCount() {
        int count = 0;
        for (DashboardItem item : getAllItems()) {
            if (item.getTaskType() == com.grandhaven.constant.CleaningTaskType.STAYOVER_SERVICE
                    || "Dirty".equalsIgnoreCase(item.getCleaningStatus())) {
                count++;
            }
        }
        return count;
    }

    public int getDepartureCleanCount() {
        int count = 0;
        for (DashboardItem item : getAllItems()) {
            if (item.getTaskType() == com.grandhaven.constant.CleaningTaskType.DEPARTURE_CLEAN
                    && !"Clean".equalsIgnoreCase(item.getCleaningStatus())
                    && !"Completed".equalsIgnoreCase(item.getCleaningStatus())) {
                count++;
            }
        }
        return count;
    }

    public int getDepartureInProgressCount() {
        int count = 0;
        for (DashboardItem item : getAllItems()) {
            if (item.getTaskType() == com.grandhaven.constant.CleaningTaskType.DEPARTURE_CLEAN
                    && "In Progress".equalsIgnoreCase(item.getCleaningStatus())) {
                count++;
            }
        }
        return count;
    }

    public int getDeparturePendingCount() {
        int count = 0;
        for (DashboardItem item : getAllItems()) {
            if (item.getTaskType() == com.grandhaven.constant.CleaningTaskType.DEPARTURE_CLEAN
                    && !"In Progress".equalsIgnoreCase(item.getCleaningStatus())
                    && !"Clean".equalsIgnoreCase(item.getCleaningStatus())
                    && !"Completed".equalsIgnoreCase(item.getCleaningStatus())) {
                count++;
            }
        }
        return count;
    }

    public int getCompletionPercentage() {
        int total = completedToday.size() + getTotalTaskCount();
        if (total == 0) return 100;
        return (int) Math.round(((double) completedToday.size() / total) * 100);
    }

    /**
     * Returns actionable tasks (myTasks + queue) strictly ordered by priority:
     * High (P1) -> Medium (P2) -> Low (P3).
     * Tasks in MY_TASKS precede unclaimed queue tasks within the same priority level.
     */
    public List<DashboardItem> getPriorityOrderedQueue() {
        List<DashboardItem> list = new ArrayList<>();
        list.addAll(myTasks);
        list.addAll(queue);
        list.sort(Comparator
                .comparingInt((DashboardItem item) -> item.getPriority() == null ? 99 : item.getPriority().rank())
                .thenComparingInt(item -> item.getLane() == com.grandhaven.constant.DashboardLane.MY_TASKS ? 0 : 1)
                .thenComparing(DashboardItem::getSortName, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)));
        return list;
    }

    private List<DashboardItem> getAllItems() {
        List<DashboardItem> all = new ArrayList<>();
        all.addAll(myTasks);
        all.addAll(queue);
        all.addAll(waitingCheckout);
        all.addAll(locked);
        return all;
    }
}
