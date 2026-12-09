package com.grandhaven.constant;

/**
 * Trạng thái suất ở, khớp ràng buộc CK_room_booking_status trong resort.sql.
 * 
 * Layer: Constant
 * Module: 2
 * UC: UC07, UC08, UC10
 * BR: Data BR #11
 * @author Phan Hải Minh
 */
public enum RoomBookingStatus {
    RESERVED("Reserved"),
    CHECKED_IN("Checked-In"),
    CHECKED_OUT("Checked-Out");

    private final String dbValue;

    RoomBookingStatus(String dbValue) {
        this.dbValue = dbValue;
    }

    public String toDbValue() {
        return dbValue;
    }

    public static RoomBookingStatus fromDbValue(String value) {
        if (value == null) return null;
        for (RoomBookingStatus status : values()) {
            if (status.dbValue.equalsIgnoreCase(value) || status.name().equalsIgnoreCase(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown RoomBookingStatus: " + value);
    }
}
