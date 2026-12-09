package com.grandhaven.constant;

/**
 * ============================================================================
 * TRẠNG THÁI CỦA CÔNG VIỆC DỌN PHÒNG (DOMAIN STATUS ENUM)
 * ============================================================================
 * Layer   : Constant / Domain Enum
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC26, UC27
 * BR      : BR-08, BR-11
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Định nghĩa vòng đời công việc dọn phòng: PENDING -> IN_PROGRESS -> COMPLETED (hoặc CANCELLED).
 * - Đảm bảo máy trạng thái (State Machine) chuyển tiếp hợp lệ, ngăn chặn thao tác nghiệm thu hai lần.
 * ============================================================================
 */
public enum CleaningTaskStatus {
    PENDING("Pending"),
    IN_PROGRESS("In Progress"),
    COMPLETED("Completed");

    private final String dbValue;

    CleaningTaskStatus(String dbValue) {
        this.dbValue = dbValue;
    }

    public String toDbValue() {
        return dbValue;
    }

    public String getDbValue() {
        return dbValue;
    }

    public boolean canTransitionTo(CleaningTaskStatus next) {
        return this == PENDING && next == IN_PROGRESS
                || this == IN_PROGRESS && next == COMPLETED;
    }

    public static CleaningTaskStatus fromDbValue(String value) {
        for (CleaningTaskStatus status : values()) {
            if (status.dbValue.equals(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown cleaning task status: " + value);
    }
}