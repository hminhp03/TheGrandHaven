package com.grandhaven.dto.response;

import java.math.BigDecimal;

/**
 * Minibar and amenity confirmation line including unit price and calculated subtotal.
 * Layer: DTO
 * Module: 6
 * UC: UC28
 * BR: BR-02, BR-07, BR-10
 * @author The Grand Haven Team
 */
public final class RecordedLineView {
    private final String itemName;
    private final String category;
    private final int quantity;
    private final BigDecimal unitPrice;
    private final BigDecimal subtotal;

    public RecordedLineView(String itemName, String category, int quantity) {
        this(itemName, category, quantity, BigDecimal.ZERO, BigDecimal.ZERO);
    }

    public RecordedLineView(String itemName, String category, int quantity,
            BigDecimal unitPrice, BigDecimal subtotal) {
        this.itemName = itemName;
        this.category = category;
        this.quantity = quantity;
        this.unitPrice = unitPrice != null ? unitPrice : BigDecimal.ZERO;
        this.subtotal = subtotal != null ? subtotal : BigDecimal.ZERO;
    }

    public String getItemName() { return itemName; }
    public String getCategory() { return category; }
    public int getQuantity() { return quantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public BigDecimal getSubtotal() { return subtotal; }
}
