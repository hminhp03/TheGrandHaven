package com.grandhaven.dto.response;

import com.grandhaven.model.RetreatPackage;
import com.grandhaven.util.TextLines;

import java.math.BigDecimal;
import java.util.List;

/**
 * Nội dung trang chi tiết gói gồm thông tin gói, giá theo từng loại villa được bán kèm và các phần mô tả dạng danh sách.
 * Giá hiển thị đã bao gồm thuế và phí dịch vụ.
 *
 * <p>Layer: DTO Response
 * <p>Module: 2
 * <p>UC: UC06
 * <p>BR: Data BR #8
 * @author TheGrandHaven Team
 */
public class PackageDetailResponse {

    /** Một loại villa được bán kèm gói này. */
    public static class VillaRow {
        private final int villaCategoryId;
        private final String villaName;
        private final int areaSqm;
        private final String occupancyText;
        private final BigDecimal netPrice;
        private final BigDecimal grossPrice;
        private final BigDecimal baseGrossPrice;
        private final String privilegeSummary;
        private final List<String> villaBenefits;

        public VillaRow(int villaCategoryId, String villaName, int areaSqm, String occupancyText,
                        BigDecimal netPrice, BigDecimal grossPrice, BigDecimal baseGrossPrice, String privilegeSummary,
                        List<String> villaBenefits) {
            this.villaCategoryId = villaCategoryId;
            this.villaName = villaName;
            this.areaSqm = areaSqm;
            this.occupancyText = occupancyText;
            this.netPrice = netPrice;
            this.grossPrice = grossPrice;
            this.baseGrossPrice = baseGrossPrice;
            this.privilegeSummary = privilegeSummary;
            this.villaBenefits = villaBenefits;
        }

        public int getVillaCategoryId() { return villaCategoryId; }
        public String getVillaName() { return villaName; }
        public int getAreaSqm() { return areaSqm; }
        public String getOccupancyText() { return occupancyText; }
        /** Giá thuần gói trên loại villa này, tính theo đêm hoặc toàn kỳ, chưa gồm thuế/phí. */
        public BigDecimal getNetPrice() { return netPrice; }
        /** Giá gói trên loại villa này đã gồm thuế và phí dịch vụ. */
        public BigDecimal getGrossPrice() { return grossPrice; }
        /** Giá Bed and Breakfast cho cùng loại villa và số đêm, dùng để so sánh với gói tính theo kỳ. */
        public BigDecimal getBaseGrossPrice() { return baseGrossPrice; }
        public String getPrivilegeSummary() { return privilegeSummary; }
        public List<String> getVillaBenefits() { return villaBenefits; }
    }

    private final RetreatPackage pkg;
    private final List<VillaRow> villas;
    private final BigDecimal startingPrice;
    private final String taxLabel;
    private final String serviceChargeLabel;

    public PackageDetailResponse(RetreatPackage pkg, List<VillaRow> villas, BigDecimal startingPrice,
                                 String taxLabel, String serviceChargeLabel) {
        this.pkg = pkg;
        this.villas = villas;
        this.startingPrice = startingPrice;
        this.taxLabel = taxLabel;
        this.serviceChargeLabel = serviceChargeLabel;
    }

    private static final java.time.format.DateTimeFormatter PUBLISHED = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public RetreatPackage getPkg() { return pkg; }
    /** Giá thuần thấp nhất trong các loại villa, chưa gồm thuế và phí dịch vụ. */
    public BigDecimal getStartingNetPrice() {
        return villas.stream().map(VillaRow::getNetPrice).min(BigDecimal::compareTo).orElse(null);
    }
    public String getPublishedDateText() {
        return pkg.getPublishedDate() == null ? null : PUBLISHED.format(pkg.getPublishedDate());
    }
    public List<VillaRow> getVillas() { return villas; }
    /** Giá thấp nhất trong các loại villa đã gồm thuế và phí dịch vụ. */
    public BigDecimal getStartingPrice() { return startingPrice; }
    public String getTaxLabel() { return taxLabel; }
    public String getServiceChargeLabel() { return serviceChargeLabel; }

    public List<String> getNoteLines() { return TextLines.split(pkg.getStayNotes()); }
    public List<String> getIncludeLines() { return TextLines.split(pkg.getIncludes()); }
    public List<String> getServiceLines() { return TextLines.split(pkg.getScheduledServices()); }
    public List<String> getMealLines() { return TextLines.split(pkg.getDailyMeals()); }
    public List<String> getTermLines() { return TextLines.split(pkg.getTerms()); }
    /** Điểm nổi bật của loại villa được thiết kế dành riêng cho retreat ("Your Villa"). */
    public List<String> getYourVillaLines() { return TextLines.split(pkg.getYourVillaHighlights()); }
    public List<String> getDescriptionLines() { return TextLines.split(pkg.getDescription()); }
}
