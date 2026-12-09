package com.grandhaven.constant;

/**
 * ============================================================================
 * TRẠNG THÁI PHIẾU DỊCH VỤ GIẶT ỦI (DOMAIN STATUS ENUM)
 * ============================================================================
 * Layer   : Constant / Domain Enum
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC28 (Dịch vụ Giặt ủi)
 * BR      : BR-07 (Quy trình bàn giao dịch vụ)
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Quản lý trạng thái xử lý đơn giặt là: PROCESSING (Đang giặt xử lý) -> DELIVERED (Đã bàn giao sạch sẽ cho khách).
 * - Xác định trách nhiệm của nhân viên ở từng công đoạn tiếp nhận và hoàn tất.
 * ============================================================================
 */
public enum LaundryStatus {
    PROCESSING("Processing"),
    DELIVERED("Delivered");

    private final String dbValue;

    LaundryStatus(String dbValue) {
        this.dbValue = dbValue;
    }

    public String toDbValue() {
        return dbValue;
    }

    public static LaundryStatus fromDbValue(String value) {
        for (LaundryStatus status : values()) {
            if (status.dbValue.equals(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown laundry status: " + value);
    }
}
