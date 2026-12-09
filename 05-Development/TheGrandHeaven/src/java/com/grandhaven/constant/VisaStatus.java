package com.grandhaven.constant;

/**
 * Tình trạng cư trú của khách nước ngoài: có visa (ghi số và ngày hết hạn) hoặc được miễn visa/đã cư trú.
 * Khách Việt Nam không có trạng thái visa.
 *
 * <p>Layer: Constant
 * <p>Module: 2
 * <p>UC: UC08
 * <p>BR: BR-06
 *
 * @author Phan Hải Minh
 */
public enum VisaStatus {
    VISA("Visa"),
    EXEMPT("Exempt");

    private final String dbValue;

    VisaStatus(String dbValue) {
        this.dbValue = dbValue;
    }

    public String toDbValue() {
        return dbValue;
    }

    /** Nhận tên enum hoặc chuỗi đã lưu; trả null nếu trống và ném lỗi với giá trị không hợp lệ. */
    public static VisaStatus fromDbValue(String value) {
        if (value == null || value.isBlank()) return null;
        for (VisaStatus status : values()) {
            if (status.dbValue.equalsIgnoreCase(value.trim()) || status.name().equalsIgnoreCase(value.trim())) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown VisaStatus: " + value);
    }
}
