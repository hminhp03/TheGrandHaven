package com.grandhaven.constant;

/**
 * ============================================================================
 * LOẠI HÌNH CÔNG VIỆC DỌN DẸP (DOMAIN TASK TYPE ENUM)
 * ============================================================================
 * Layer   : Constant / Domain Enum
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC26, UC27
 * BR      : BR-08, BR-11
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Phân loại hình thức dọn dẹp: CHECKOUT (Khách trả phòng), STAYOVER (Khách đang ở), TOUCH_UP (Kiểm tra nhẹ).
 * - Quyết định bộ Checklist tiêu chuẩn tương ứng cần được nhân viên hoàn thành đầy đủ.
 * ============================================================================
 */
public enum CleaningTaskType {
    DEPARTURE_CLEAN("Departure Clean"),
    STAYOVER_SERVICE("Stayover Service"),
    POST_MAINTENANCE_CLEAN("Post-Maintenance Clean"),
    SPA_ROOM_RESET("Spa Room Reset");

    private final String dbValue;

    CleaningTaskType(String dbValue) {
        this.dbValue = dbValue;
    }

    public String toDbValue() {
        return dbValue;
    }

    public static CleaningTaskType fromDbValue(String value) {
        if (value == null || value.trim().isEmpty()) {
            return STAYOVER_SERVICE;
        }
        for (CleaningTaskType type : values()) {
            if (type.dbValue.equalsIgnoreCase(value.trim()) || type.name().equalsIgnoreCase(value.trim())) {
                return type;
            }
        }
        return STAYOVER_SERVICE;
    }
}
