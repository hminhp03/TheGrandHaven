package com.grandhaven.model;

import java.math.BigDecimal;

/**
 * Thực thể ánh xạ bảng [package_villa_rate], lưu giá/quyền lợi của một gói theo từng loại villa.
 *
 * <p>Layer: Model
 * <p>Module: 2
 * <p>UC: UC06, UC07
 * <p>BR: ADR-M2-004
 * @author TheGrandHaven Team
 */
public class PackageVillaRate {
    private int packageId;
    private int villaCategoryId;
    private BigDecimal netPrice;
    private String occupancyText;
    private String rateHighlights;
    private String includedBenefits;
    private String privilegeSummary;
    private String rateIntro;

    public PackageVillaRate() {}

    public int getPackageId() { return packageId; }
    public void setPackageId(int packageId) { this.packageId = packageId; }

    public int getVillaCategoryId() { return villaCategoryId; }
    public void setVillaCategoryId(int villaCategoryId) { this.villaCategoryId = villaCategoryId; }

    /** Giá thuần chưa thuế/phí; null với gói cơ bản vì khi đó dùng giá gốc của villa. */
    public BigDecimal getNetPrice() { return netPrice; }
    public void setNetPrice(BigDecimal netPrice) { this.netPrice = netPrice; }

    public String getOccupancyText() { return occupancyText; }
    public void setOccupancyText(String occupancyText) { this.occupancyText = occupancyText; }

    public String getRateHighlights() { return rateHighlights; }
    public void setRateHighlights(String rateHighlights) { this.rateHighlights = rateHighlights; }

    public String getIncludedBenefits() { return includedBenefits; }
    public void setIncludedBenefits(String includedBenefits) { this.includedBenefits = includedBenefits; }

    public String getPrivilegeSummary() { return privilegeSummary; }
    public void setPrivilegeSummary(String privilegeSummary) { this.privilegeSummary = privilegeSummary; }
    /** Giới thiệu ngắn ở đầu chi tiết mức giá; null với giá Bed and Breakfast. */
    public String getRateIntro() { return rateIntro; }
    public void setRateIntro(String rateIntro) { this.rateIntro = rateIntro; }
}
