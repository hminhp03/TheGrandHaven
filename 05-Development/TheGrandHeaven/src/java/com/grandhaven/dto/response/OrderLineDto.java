package com.grandhaven.dto.response;

/**
 * OrderLineDto — Một dòng món trong đơn (khách hoặc bếp xem).
 *
 * <p>Layer:   DTO (response)
 * <p>Module:  4 — Dietary F&amp;B Management
 * <p>UC:      UC16, UC17, UC19
 * <p>BR:      Không có
 * <p>Actor:   Guest, Chef
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 */
public class OrderLineDto {

    private final String itemName;
    private final int quantity;
    private final String unitPriceLabel;
    private final String lineTotalLabel;
    private final String tagCodes;
    private final String containsLabel;

    public OrderLineDto(String itemName, int quantity, String unitPriceLabel, String lineTotalLabel,
                        String tagCodes, String containsLabel) {
        this.itemName = itemName;
        this.quantity = quantity;
        this.unitPriceLabel = unitPriceLabel;
        this.lineTotalLabel = lineTotalLabel;
        this.tagCodes = tagCodes;
        this.containsLabel = containsLabel;
    }

    public String getItemName() { return itemName; }
    public int getQuantity() { return quantity; }
    public String getUnitPriceLabel() { return unitPriceLabel; }
    public String getLineTotalLabel() { return lineTotalLabel; }
    public String getTagCodes() { return tagCodes; }
    public String getContainsLabel() { return containsLabel; }
}
