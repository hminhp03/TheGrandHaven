package com.grandhaven.dto.response;

import java.math.BigDecimal;

/**
 * DTO tóm tắt một gói nghỉ dưỡng để hiển thị dưới dạng thẻ.
 * 
 * Layer: DTO Response
 * Module: 2
 * UC: UC06
 * BR: Data BR #8
 * @author Phan Hải Minh
 */
public class PackageCardDto {
    private int packageId;
    private String packageName;
    private String goalCategory;
    private int durationDays;
    private BigDecimal pricePerGuest;
    private boolean availableNow;

    public PackageCardDto() {}

    public PackageCardDto(int packageId, String packageName, String goalCategory,
                          int durationDays, BigDecimal pricePerGuest, boolean availableNow) {
        this.packageId = packageId;
        this.packageName = packageName;
        this.goalCategory = goalCategory;
        this.durationDays = durationDays;
        this.pricePerGuest = pricePerGuest;
        this.availableNow = availableNow;
    }

    public int getPackageId() { return packageId; }
    public void setPackageId(int packageId) { this.packageId = packageId; }

    public String getPackageName() { return packageName; }
    public void setPackageName(String packageName) { this.packageName = packageName; }

    public String getGoalCategory() { return goalCategory; }
    public void setGoalCategory(String goalCategory) { this.goalCategory = goalCategory; }

    public int getDurationDays() { return durationDays; }
    public void setDurationDays(int durationDays) { this.durationDays = durationDays; }

    public BigDecimal getPricePerGuest() { return pricePerGuest; }
    public void setPricePerGuest(BigDecimal pricePerGuest) { this.pricePerGuest = pricePerGuest; }

    public boolean isAvailableNow() { return availableNow; }
    public void setAvailableNow(boolean availableNow) { this.availableNow = availableNow; }
}
