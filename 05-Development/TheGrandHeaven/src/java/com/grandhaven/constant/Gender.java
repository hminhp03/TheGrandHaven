package com.grandhaven.constant;

/**
 * Giới tính của khách được ghi trong tờ khai lưu trú.
 *
 * <p>Layer: Constant
 * <p>Module: 2
 * <p>UC: UC08
 * <p>BR: BR-06
 *
 * @author Phan Hải Minh
 */
public enum Gender {
    MALE("Male"),
    FEMALE("Female"),
    OTHER("Other");

    private final String dbValue;

    Gender(String dbValue) {
        this.dbValue = dbValue;
    }

    public String toDbValue() {
        return dbValue;
    }

    /** Nhận tên enum hoặc chuỗi đã lưu; trả null nếu trống và ném lỗi với giá trị không hợp lệ. */
    public static Gender fromDbValue(String value) {
        if (value == null || value.isBlank()) return null;
        for (Gender gender : values()) {
            if (gender.dbValue.equalsIgnoreCase(value.trim()) || gender.name().equalsIgnoreCase(value.trim())) {
                return gender;
            }
        }
        throw new IllegalArgumentException("Unknown Gender: " + value);
    }
}
