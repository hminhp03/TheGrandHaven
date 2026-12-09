package com.grandhaven.constant;

/**
 * Trạng thái lễ tân của villa vật lý, khớp ràng buộc CK_villa_front_status trong resort.sql.
 * 
 * Layer: Constant
 * Module: 2
 * UC: UC08, UC09
 * BR: Data BR #11, #14, #15, #16
 * @author Phan Hải Minh
 */
public enum FrontDeskStatus {
    VACANT("Vacant"),
    OCCUPIED("Occupied"),
    DEPARTURE("Departure"),
    EXPECTED_ARRIVAL("Expected Arrival"),
    OUT_OF_ORDER("Out of Order"),
    OUT_OF_SERVICE("Out of Service");

    private final String dbValue;

    FrontDeskStatus(String dbValue) {
        this.dbValue = dbValue;
    }

    /** Trả về chuỗi trạng thái front desk đúng với giá trị trong cơ sở dữ liệu. */
    public String toDbValue() {
        return dbValue;
    }

    /** Chuyển chuỗi DB hoặc tên enum thành trạng thái; ném lỗi nếu trạng thái không được định nghĩa. */
    public static FrontDeskStatus fromDbValue(String value) {
        if (value == null) return null;
        for (FrontDeskStatus status : values()) {
            if (status.dbValue.equalsIgnoreCase(value) || status.name().equalsIgnoreCase(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown FrontDeskStatus: " + value);
    }
}
