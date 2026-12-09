package com.grandhaven.dto.response;

import java.math.BigDecimal;

/**
 * Villa category option with availability count.
 * 
 * Layer: DTO Response
 * Module: 2
 * UC: UC06, UC07
 * BR: L9
 * @author Phan Hải Minh
 */
public class VillaTypeDto {
    private int villaCategoryId;
    private String categoryName;
    private String description;
    private int maxOccupancy;
    private BigDecimal nightlyRate;
    private int freeCount;

    public VillaTypeDto() {}

    public VillaTypeDto(int villaCategoryId, String categoryName, String description,
                        int maxOccupancy, BigDecimal nightlyRate, int freeCount) {
        this.villaCategoryId = villaCategoryId;
        this.categoryName = categoryName;
        this.description = description;
        this.maxOccupancy = maxOccupancy;
        this.nightlyRate = nightlyRate;
        this.freeCount = freeCount;
    }

    public int getVillaCategoryId() { return villaCategoryId; }
    public void setVillaCategoryId(int villaCategoryId) { this.villaCategoryId = villaCategoryId; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getMaxOccupancy() { return maxOccupancy; }
    public void setMaxOccupancy(int maxOccupancy) { this.maxOccupancy = maxOccupancy; }

    public BigDecimal getNightlyRate() { return nightlyRate; }
    public void setNightlyRate(BigDecimal nightlyRate) { this.nightlyRate = nightlyRate; }

    public int getFreeCount() { return freeCount; }
    public void setFreeCount(int freeCount) { this.freeCount = freeCount; }
}
