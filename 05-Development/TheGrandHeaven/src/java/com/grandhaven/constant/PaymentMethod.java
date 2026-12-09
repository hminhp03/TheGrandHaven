package com.grandhaven.constant;

/**
 * Phương thức thanh toán khớp với giá trị lưu trong bảng payment của resort.sql.
 * 
 * Layer: Constant
 * Module: 2, 5
 * UC: UC07, UC08, UC21
 * BR: Không có
 * @author Phan Hải Minh
 */
public enum PaymentMethod {
    CASH("Cash"),
    CREDIT_CARD("Credit Card"),
    VNPAY("VNPay"),
    BANK_TRANSFER("Bank Transfer");

    private final String dbValue;

    PaymentMethod(String dbValue) {
        this.dbValue = dbValue;
    }

    public String toDbValue() {
        return dbValue;
    }

    public static PaymentMethod fromDbValue(String value) {
        if (value == null) return null;
        for (PaymentMethod method : values()) {
            if (method.dbValue.equalsIgnoreCase(value) || method.name().equalsIgnoreCase(value)) {
                return method;
            }
        }
        throw new IllegalArgumentException("Unknown PaymentMethod: " + value);
    }
}
