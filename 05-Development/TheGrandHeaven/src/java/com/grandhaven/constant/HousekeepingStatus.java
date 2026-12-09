package com.grandhaven.constant;

/**
 * Trạng thái buồng phòng (Housekeeping Status) ánh xạ ràng buộc CK_villa_housekeeping trong resort.sql.
 * 
 * <p>Layer: Constant / Domain Enum
 * <p>Module: 2, 6 — Quản lý check-in và buồng phòng/bảo trì
 * <p>UC: UC08, UC09, UC26, UC27
 * <p>BR: Data BR #11, #13 (Quy định 2 trạng thái riêng biệt front_desk_status và housekeeping_status)
 * 
 * <p>Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - CLEAN: Phòng đã được vệ sinh sạch sẽ đạt chuẩn 5 sao, sẵn sàng để Lễ tân Check-in giao khách.
 * - DIRTY: Phòng chưa dọn (khách vừa check-out hoặc phòng lưu trú hàng ngày cần dọn định kỳ).
 * 
 * @author Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * @since v1.0
 */
public enum HousekeepingStatus {
    CLEAN("Clean"),
    DIRTY("Dirty");

    private final String dbValue;

    HousekeepingStatus(String dbValue) {
        this.dbValue = dbValue;
    }

    /** Trả về chuỗi trạng thái dọn phòng dùng trong cột housekeeping_status. */
    public String toDbValue() {
        return dbValue;
    }

    /** Chuyển chuỗi DB hoặc tên enum thành trạng thái dọn phòng tương ứng. */
    public static HousekeepingStatus fromDbValue(String value) {
        if (value == null) return null;
        for (HousekeepingStatus status : values()) {
            if (status.dbValue.equalsIgnoreCase(value) || status.name().equalsIgnoreCase(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown HousekeepingStatus: " + value);
    }
}
