package com.grandhaven.util;

/**
 * ============================================================================
 * ĐỐI TƯỢNG MÔ TẢ NĂNG LỰC HỆ THỐNG VÀ PHẠM VI XỬ LÝ (UTILITY DTO)
 * ============================================================================
 * Layer   : Utility DTO
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC26–UC30
 * BR      : BR-08, Data BR #11
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Lưu trữ thông số năng lực hệ thống sau khi thăm dò schema cơ sở dữ liệu.
 * - Khẳng định rõ ràng phạm vi nghiệp vụ: Housekeeping chỉ dọn phòng Villa nghỉ dưỡng, không dọn phòng trị liệu Spa.
 * ============================================================================
 */
public final class HousekeepingCapabilities {
    private final boolean ancillaryEnabled;
    private final boolean spaRoomsEnabled;
    private final boolean maintenanceColumnsEnabled;

    public HousekeepingCapabilities(
            boolean ancillaryEnabled,
            boolean spaRoomsEnabled,
            boolean maintenanceColumnsEnabled) {
        this.ancillaryEnabled = ancillaryEnabled;
        this.spaRoomsEnabled = false; // Module 6 handles villa cleaning only
        this.maintenanceColumnsEnabled = maintenanceColumnsEnabled;
    }

    public boolean isAncillaryEnabled() {
        return ancillaryEnabled;
    }

    public boolean isSpaRoomsEnabled() {
        return false;
    }

    public boolean isMaintenanceColumnsEnabled() {
        return maintenanceColumnsEnabled;
    }
}
