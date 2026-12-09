package com.grandhaven.model;

/**
 * Thực thể ánh xạ bảng [package_spa_inclusion] trong resort.sql, liên kết gói nghỉ dưỡng với quyền lợi spa.
 * 
 * Layer: Model
 * Module: 2
 * UC: UC06
 * BR: Không có
 * @author Phan Hải Minh
 */
public class PackageSpaInclusion {
    private int packageSpaId;
    private int packageId;
    private int spaServiceId;
    private int quantity;

    public PackageSpaInclusion() {}

    public int getPackageSpaId() { return packageSpaId; }
    public void setPackageSpaId(int packageSpaId) { this.packageSpaId = packageSpaId; }

    public int getPackageId() { return packageId; }
    public void setPackageId(int packageId) { this.packageId = packageId; }

    public int getSpaServiceId() { return spaServiceId; }
    public void setSpaServiceId(int spaServiceId) { this.spaServiceId = spaServiceId; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
}
