package com.grandhaven.constant;

/**
 * Trạng thái của một lần thanh toán được lưu trong {@code booking_payment.payment_status}.
 *
 * <p>Layer: Constant
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú
 * <p>UC: UC07
 * <p>BR: Không có
 *
 * @author TheGrandHaven Team
 */
public enum PaymentStatus {
    PENDING("Pending"),
    COMPLETED("Completed"),
    PENDING_RECONCILIATION("Pending Reconciliation"),
    FAILED("Failed");

    private final String dbValue;

    PaymentStatus(String dbValue) {
        this.dbValue = dbValue;
    }

    /** Giá trị trạng thái được lưu trong cơ sở dữ liệu. */
    public String toDbValue() {
        return dbValue;
    }

    /** Bí danh tương thích với tầng lưu thanh toán của Module 5. */
    public String getDbValue() {
        return dbValue;
    }

    /** Chuyển trạng thái đã lưu trong bảng thanh toán sang giá trị enum tương ứng. */
    public static PaymentStatus fromDbValue(String value) {
        if (value != null) {
            for (PaymentStatus status : values()) {
                if (status.dbValue.equalsIgnoreCase(value) || status.name().equalsIgnoreCase(value)) {
                    return status;
                }
            }
        }
        throw new IllegalArgumentException("PaymentStatus không hợp lệ: " + value);
    }
}
