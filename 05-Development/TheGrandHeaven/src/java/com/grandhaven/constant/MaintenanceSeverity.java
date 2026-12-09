package com.grandhaven.constant;

/**
 * ============================================================================
 * MỨC ĐỘ NGHIÊM TRỌNG CỦA SỰ CỐ BẢO TRÌ (DOMAIN SEVERITY ENUM)
 * ============================================================================
 * Layer   : Constant / Domain Enum
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC30 (Bảo trì cơ sở vật chất)
 * BR      : BR-10 (Khoá phòng bảo trì)
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Phân cấp sự cố kỹ thuật: LOW (Hỏng nhẹ, không ảnh hưởng sinh hoạt), MEDIUM (Hỏng cục bộ), HIGH / CRITICAL (Sự cố nghiêm trọng).
 * - Sự cố mức HIGH/CRITICAL sẽ kích hoạt cơ chế khóa phòng tự động, chuyển trạng thái lễ tân sang OUT_OF_ORDER.
 * ============================================================================
 */
public enum MaintenanceSeverity {
    CRITICAL("Critical"),
    MAJOR("Major"),
    MINOR("Minor");

    private final String dbValue;

    MaintenanceSeverity(String dbValue) {
        this.dbValue = dbValue;
    }

    public String toDbValue() {
        return dbValue;
    }

    public static MaintenanceSeverity fromDbValue(String value) {
        for (MaintenanceSeverity severity : values()) {
            if (severity.dbValue.equals(value)) {
                return severity;
            }
        }
        throw new IllegalArgumentException("Unknown maintenance severity: " + value);
    }
}
