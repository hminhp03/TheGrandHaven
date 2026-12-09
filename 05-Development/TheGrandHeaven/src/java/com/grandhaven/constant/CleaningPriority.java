package com.grandhaven.constant;

/**
 * ============================================================================
 * MỨC ĐỘ ƯU TIÊN DỌN DẸP BUỒNG PHÒNG (DOMAIN PRIORITY ENUM)
 * ============================================================================
 * Layer   : Constant / Domain Enum
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC26 (Dashboard Kanban điều phối buồng phòng)
 * BR      : BR-08 (Phân loại thứ tự dọn phòng ưu tiên theo lịch khách đến hôm nay)
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Phân định các mức ưu tiên: HIGH (Khách sắp đến nhận phòng), NORMAL (Khách đang lưu trú), LOW (Phòng trống).
 * - Làm cơ sở cho thuật toán sắp xếp CleaningPriorityCalculator tự động đẩy công việc lên đầu hàng đợi.
 * ============================================================================
 */
public enum CleaningPriority {
    HIGH("High", 0),
    MEDIUM("Medium", 1),
    LOW("Low", 2);

    private final String dbValue;
    private final int rank;

    CleaningPriority(String dbValue, int rank) {
        this.dbValue = dbValue;
        this.rank = rank;
    }

    public String toDbValue() {
        return dbValue;
    }

    public int rank() {
        return rank;
    }

    public static CleaningPriority fromDbValue(String value) {
        for (CleaningPriority priority : values()) {
            if (priority.dbValue.equals(value)) {
                return priority;
            }
        }
        throw new IllegalArgumentException("Unknown cleaning priority: " + value);
    }
}
