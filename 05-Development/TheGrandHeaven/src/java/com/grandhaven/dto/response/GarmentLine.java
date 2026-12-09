package com.grandhaven.dto.response;

import com.grandhaven.constant.GarmentCategory;
import java.math.BigDecimal;

/**
 * Laundry ticket garment quantity line with individual unit tariff and subtotal.
 * Layer: DTO
 * Module: 6
 * UC: UC30
 * BR: BR-02, BR-07, BR-10
 * @author The Grand Haven Team
 */
public final class GarmentLine {
    private final GarmentCategory category;
    private final int quantity;
    private final BigDecimal unitPrice;
    private final BigDecimal subtotal;

    public GarmentLine(GarmentCategory category, int quantity) {
        this(category, quantity, null, null);
    }

    public GarmentLine(GarmentCategory category, int quantity, BigDecimal unitPrice, BigDecimal subtotal) {
        this.category = category;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.subtotal = subtotal;
    }

    public GarmentCategory getCategory() { return category; }
    public int getQuantity() { return quantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public BigDecimal getSubtotal() { return subtotal; }
}
