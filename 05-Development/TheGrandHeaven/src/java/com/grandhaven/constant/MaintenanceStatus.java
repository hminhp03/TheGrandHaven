package com.grandhaven.constant;

/**
 * ============================================================================
 * TRẠNG THÁI PHIẾU BÁO CÁO SỰ CỐ BẢO TRÌ (DOMAIN STATUS ENUM)
 * ============================================================================
 * Layer   : Constant / Domain Enum
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC30 (Bảo trì cơ sở vật chất)
 * BR      : BR-10 (Quy trình khắc phục sự cố và tạo việc dọn dẹp)
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Quản lý tiến độ sửa chữa: REPORTED (Mới báo cáo) -> IN_PROGRESS (Kỹ thuật viên đang xử lý) -> RESOLVED (Đã sửa xong).
 * - Khi chuyển sang RESOLVED, hệ thống tự động sinh nhiệm vụ dọn phòng buồng phòng (Cleaning Task).
 * ============================================================================
 */
public enum MaintenanceStatus {
    REPORTED("Reported"),
    IN_PROGRESS("In Progress"),
    RESOLVED("Resolved");

    private final String dbValue;

    MaintenanceStatus(String dbValue) {
        this.dbValue = dbValue;
    }

    public String toDbValue() {
        return dbValue;
    }

    public boolean isOpen() {
        return this != RESOLVED;
    }

    public static MaintenanceStatus fromDbValue(String value) {
        for (MaintenanceStatus status : values()) {
            if (status.dbValue.equals(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown maintenance status: " + value);
    }
}
