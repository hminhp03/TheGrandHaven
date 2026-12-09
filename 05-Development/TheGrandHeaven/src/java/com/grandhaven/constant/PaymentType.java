package com.grandhaven.constant;

/**
 * Enum mapping cột payment.payment_type trong resort.sql.
 *
 * <p>Layer: Constant
 *
 * <p>Module: 5 — Consolidated Checkout &amp; Analytics
 *
 * <p>UC: UC22
 *
 * <p>BR: Không có
 *
 * @author Module 5 Team
 */
public enum PaymentType {
  DEPOSIT("Deposit"),
  FINAL_SETTLEMENT("Final Settlement"),
  POINT_OF_USE("Point of Use"),
  REFUND("Refund");

  private final String dbValue;

  PaymentType(String dbValue) {
    this.dbValue = dbValue;
  }

  /**
   * Returns db value.
   *
   * @return the requested value or operation result
   */
  public String getDbValue() {
    return dbValue;
  }

  /**
   * From db value.
   *
   * @param dbValue db value
   * @return the requested value or operation result
   */
  public static PaymentType fromDbValue(String dbValue) {
    for (PaymentType type : values()) {
      if (type.dbValue.equalsIgnoreCase(dbValue)) {
        return type;
      }
    }
    throw new IllegalArgumentException("PaymentType không hợp lệ: " + dbValue);
  }
}
