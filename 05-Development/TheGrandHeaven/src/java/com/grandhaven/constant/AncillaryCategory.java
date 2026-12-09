package com.grandhaven.constant;

/**
 * Non-priced minibar and amenity categories.
 * Layer: Constant
 * Module: 6
 * UC: UC28
 * BR: BR-02, BR-07, BR-10
 * @author The Grand Haven Team
 */
public enum AncillaryCategory {
    MINIBAR("MINIBAR"),
    AMENITY("AMENITY");

    private final String dbValue;

    AncillaryCategory(String dbValue) {
        this.dbValue = dbValue;
    }

    public String toDbValue() {
        return dbValue;
    }

    public static AncillaryCategory fromDbValue(String value) {
        for (AncillaryCategory category : values()) {
            if (category.dbValue.equals(value)) {
                return category;
            }
        }
        throw new IllegalArgumentException("Unknown ancillary category: " + value);
    }
}
