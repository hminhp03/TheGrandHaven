package com.grandhaven.constant;

/**
 * Trạng thái booking, khớp ràng buộc CK_booking_status trong resort.sql.
 * 
 * Layer: Constant
 * Module: 2
 * UC: UC07, UC08, UC10
 * BR: Data BR #8
 * @author Phan Hải Minh
 */
public enum BookingStatus {
    PENDING("Pending"),
    CONFIRMED("Confirmed"),
    CHECKED_IN("Checked-In"),
    CHECKED_OUT("Checked-Out"),
    CANCELLED("Cancelled"),
    /** Booking Confirmed nhưng khách không đến, được lễ tân xác nhận theo UC08. */
    NO_SHOW("No-Show");

    private final String dbValue;

    BookingStatus(String dbValue) {
        this.dbValue = dbValue;
    }

    /** Trả về đúng chuỗi trạng thái được lưu trong resort.sql. */
    public String toDbValue() {
        return dbValue;
    }

    /** Ánh xạ chuỗi từ DB hoặc tên enum sang trạng thái; ném lỗi nếu giá trị không được hỗ trợ. */
    public static BookingStatus fromDbValue(String value) {
        if (value == null) return null;
        for (BookingStatus status : values()) {
            if (status.dbValue.equalsIgnoreCase(value) || status.name().equalsIgnoreCase(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown BookingStatus: " + value);
    }

    /** Kiểm tra trạng thái tiếp theo có hợp lệ theo luồng vòng đời booking hay không. */
    public boolean canTransitionTo(BookingStatus next) {
        if (next == null) return false;
        return switch (this) {
            case PENDING -> next == CONFIRMED || next == CANCELLED;
            case CONFIRMED -> next == CHECKED_IN || next == CANCELLED || next == NO_SHOW;
            case CHECKED_IN -> next == CHECKED_OUT;
            case CHECKED_OUT, CANCELLED, NO_SHOW -> false;
        };
    }
}
