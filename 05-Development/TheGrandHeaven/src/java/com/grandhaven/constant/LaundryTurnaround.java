package com.grandhaven.constant;

/**
 * ============================================================================
 * THỜI GIAN TRẢ ĐỒ GIẶT ỦI (DOMAIN TURNAROUND ENUM)
 * ============================================================================
 * Layer   : Constant / Domain Enum
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC28 (Dịch vụ Giặt ủi)
 * BR      : BR-07 (Phụ phí dịch vụ hỏa tốc)
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Phân loại tốc độ phục vụ: STANDARD (Tiêu chuẩn trong 24h), EXPRESS (Hỏa tốc trong 4h).
 * - Áp dụng phụ phí dịch vụ khẩn cấp (Express Surcharge) vào hóa đơn tiền phòng.
 * ============================================================================
 */
public enum LaundryTurnaround {
    STANDARD("Standard"),
    EXPRESS("Express");

    private final String dbValue;

    LaundryTurnaround(String dbValue) {
        this.dbValue = dbValue;
    }

    public String toDbValue() {
        return dbValue;
    }

    public static LaundryTurnaround fromDbValue(String value) {
        for (LaundryTurnaround turnaround : values()) {
            if (turnaround.dbValue.equals(value)) {
                return turnaround;
            }
        }
        throw new IllegalArgumentException("Unknown laundry turnaround: " + value);
    }
}
