package com.grandhaven.dto.response;

import java.math.BigDecimal;

/**
 * Catalog row containing item metadata and unit price.
 * Layer: DTO
 * Module: 6
 * UC: UC28
 * BR: BR-02, BR-07, BR-10
 * @author The Grand Haven Team
 */
public final class AncillaryItemView {
    private final String itemCode;
    private final String itemName;
    private final String itemCategory;
    private final String unitLabel;
    private final Integer defaultParQty;
    private final BigDecimal unitPrice;

    public AncillaryItemView(String itemCode, String itemName, String itemCategory,
            String unitLabel, Integer defaultParQty, BigDecimal unitPrice) {
        this.itemCode = itemCode;
        this.itemName = itemName;
        this.itemCategory = itemCategory;
        this.unitLabel = unitLabel;
        this.defaultParQty = defaultParQty;
        this.unitPrice = unitPrice != null ? unitPrice : BigDecimal.ZERO;
    }

    public String getItemCode() { return itemCode; }
    public String getItemName() { return itemName; }
    public String getItemCategory() { return itemCategory; }
    public String getUnitLabel() { return unitLabel; }
    public Integer getDefaultParQty() { return defaultParQty; }
    public BigDecimal getUnitPrice() { return unitPrice; }
}
