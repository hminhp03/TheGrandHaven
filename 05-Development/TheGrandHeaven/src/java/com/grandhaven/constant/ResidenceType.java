package com.grandhaven.constant;

/**
 * Loại địa chỉ khách Việt Nam khai báo theo cổng lưu trú: "Thường trú / Tạm trú / Địa chỉ khác".
 *
 * <p>Layer: Constant
 * <p>Module: 2
 * <p>UC: UC08
 * <p>BR: BR-06
 *
 * @author Phan Hải Minh
 */
public enum ResidenceType {
    PERMANENT("Permanent", "Permanent residence"),
    TEMPORARY("Temporary", "Temporary residence"),
    OTHER("Other", "Other address");

    private final String dbValue;
    private final String label;

    ResidenceType(String dbValue, String label) {
        this.dbValue = dbValue;
        this.label = label;
    }

    /** Giá trị lưu trong {@code residence_declaration.residence_type}. */
    public String toDbValue() {
        return dbValue;
    }

    /** Nhãn tiếng Anh của lựa chọn trên form; từ điển Reception sẽ dịch khi hiển thị. */
    public String getLabel() {
        return label;
    }

    public static ResidenceType fromDbValue(String value) {
        if (value == null) {
            return null;
        }
        for (ResidenceType type : values()) {
            if (type.dbValue.equalsIgnoreCase(value) || type.name().equalsIgnoreCase(value)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown ResidenceType: " + value);
    }
}
