package com.grandhaven.constant;

/**
 * Loại giấy tờ tùy thân dùng trong khai báo lưu trú và hồ sơ khách.
 * 
 * Layer: Constant
 * Module: 2
 * UC: UC08
 * BR: BR-06, Decree 356/2025
 * @author Phan Hải Minh
 */
public enum IdDocumentType {
    CCCD("CCCD"),
    PASSPORT("Passport"),
    /** Giấy khai sinh: chỉ dành cho khách Việt Nam dưới 14 tuổi chưa có CCCD (xem DeclarationRules). */
    BIRTH_CERTIFICATE("Birth Certificate");

    private final String dbValue;

    IdDocumentType(String dbValue) {
        this.dbValue = dbValue;
    }

    public String toDbValue() {
        return dbValue;
    }

    public static IdDocumentType fromDbValue(String value) {
        if (value == null) return null;
        for (IdDocumentType type : values()) {
            if (type.dbValue.equalsIgnoreCase(value) || type.name().equalsIgnoreCase(value)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown IdDocumentType: " + value);
    }
}
