package com.grandhaven.constant;

/**
 * ============================================================================
 * LOẠI HÌNH DỊCH VỤ GIẶT ỦI (DOMAIN SERVICE TYPE ENUM)
 * ============================================================================
 * Layer   : Constant / Domain Enum
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC28 (Dịch vụ Giặt ủi)
 * BR      : BR-07 (Hạch toán đơn giá dịch vụ)
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Phân loại dịch vụ giặt: LAUNDRY (Giặt nước tiêu chuẩn), DRY_CLEAN (Giặt khô cao cấp), PRESSING_ONLY (Chỉ là/ủi phẳng).
 * - Mỗi loại hình dịch vụ áp dụng hệ số đơn giá khác nhau theo quy định tài chính của resort.
 * ============================================================================
 */
public enum LaundryServiceType {
    WASH_AND_FOLD("Wash & Fold"),
    DRY_CLEANING("Dry Cleaning"),
    EXPRESS_ECO_STEAM("Express Eco-Steam");

    private final String dbValue;

    LaundryServiceType(String dbValue) {
        this.dbValue = dbValue;
    }

    public String toDbValue() {
        return dbValue;
    }

    public static LaundryServiceType fromDbValue(String value) {
        for (LaundryServiceType type : values()) {
            if (type.dbValue.equals(value)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown laundry service type: " + value);
    }
}
