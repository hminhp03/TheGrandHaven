package com.grandhaven.constant;

import java.math.BigDecimal;

/**
 * ============================================================================
 * DANH MỤC TRANG PHỤC VÀ ĐỒ GIẶT ỦI (DOMAIN GARMENT ENUM)
 * ============================================================================
 * Layer   : Constant / Domain Enum
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC28 (Dịch vụ Giặt ủi)
 * BR      : BR-07, Data BR #14
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Chuẩn hóa các danh mục đồ cần giặt: Áo sơ mi, quần tây, comple, váy dạ hội, đồ lót, khăn lông,...
 * - Khớp chính xác với cấu hình bảng định mức và đơn giá dịch vụ trong cơ sở dữ liệu.
 * ============================================================================
 */
public enum GarmentCategory {
    SHIRT_TOP("Shirt / Top", new BigDecimal("0.33")),
    TROUSERS_JEANS("Trousers / Jeans", new BigDecimal("0.43")),
    TROUSERS_SKIRT("Trousers / Skirt", new BigDecimal("0.43")),
    SHORTS_SKIRT("Shorts / Skirt", new BigDecimal("0.27")),
    SUIT_BLAZER("Suit / Blazer", new BigDecimal("0.80")),
    DRESS("Dress", new BigDecimal("0.60")),
    SILK_DELICATES("Silk & Delicates", new BigDecimal("0.83")),
    OUTERWEAR("Jacket / Outerwear", new BigDecimal("0.67")),
    SLEEPWEAR("Sleepwear", new BigDecimal("0.33")),
    SWIMWEAR("Swimwear", new BigDecimal("0.33")),
    UNDERWEAR_SOCKS("Underwear / Socks", new BigDecimal("0.17")),
    SPORTSWEAR("Activewear / Sportswear", new BigDecimal("0.33")),
    SCARF_TIE("Scarf & Tie", new BigDecimal("0.23")),
    TRADITIONAL_COSTUME("Traditional Costume", new BigDecimal("0.73")),
    BEDDING_LINEN("Bedding & Linen", new BigDecimal("0.50")),
    BABY_CHILD("Baby & Kids Wear", new BigDecimal("0.20")),
    OTHER("Other", new BigDecimal("0.33"));

    private final String label;
    private final BigDecimal priceMultiplier;

    GarmentCategory(String label, BigDecimal priceMultiplier) {
        this.label = label;
        this.priceMultiplier = priceMultiplier;
    }

    GarmentCategory(String label) {
        this(label, new BigDecimal("0.33"));
    }

    public String getLabel() {
        return label;
    }

    public BigDecimal getPriceMultiplier() {
        return priceMultiplier;
    }

    public String toDbValue() {
        return label;
    }

    public static GarmentCategory fromDbValue(String value) {
        if (value == null || value.trim().isEmpty()) {
            return OTHER;
        }
        String clean = value.trim();
        for (GarmentCategory category : values()) {
            if (category.label.equalsIgnoreCase(clean) || category.name().equalsIgnoreCase(clean)) {
                return category;
            }
        }
        return OTHER;
    }
}
