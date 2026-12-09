package com.grandhaven.constant;

/**
 * Enum mapping cột folio.folio_status trong resort.sql.
 *
 * <p>Layer: Constant
 *
 * <p>Module: 5 — Consolidated Checkout &amp; Analytics
 *
 * <p>UC: UC21, UC22
 *
 * <p>BR: BR-02 (Consolidated Billing Constraint)
 *
 * @author Module 5 Team
 */
public enum FolioStatus {
  OPEN("Open"),
  FINALIZED("Finalized"),
  PAID("Paid");

  private final String dbValue;

  FolioStatus(String dbValue) {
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
   * Parse giá trị từ database sang enum.
   *
   * @param dbValue giá trị cột folio_status trong DB
   * @return FolioStatus tương ứng
   * @throws IllegalArgumentException nếu giá trị không hợp lệ
   */
  public static FolioStatus fromDbValue(String dbValue) {
    for (FolioStatus status : values()) {
      if (status.dbValue.equalsIgnoreCase(dbValue)) {
        return status;
      }
    }
    throw new IllegalArgumentException("FolioStatus không hợp lệ: " + dbValue);
  }
}
