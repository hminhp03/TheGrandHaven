package com.grandhaven.model;

import java.math.BigDecimal;

/**
 * ExtraFbOrderItem — Entity ánh xạ 1:1 bảng {@code extra_fb_order_item}.
 *
 * <p>Layer:   Model
 * <p>Module:  4 — Dietary F&amp;B Management
 * <p>UC:      UC19
 * <p>BR:      Không có
 * <p>Actor:   Guest
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 */
public class ExtraFbOrderItem {

    private int extraFbItemId;            // ← extra_fb_item_id (PK)
    private int extraFbOrderId;           // ← extra_fb_order_id (FK)
    private int menuItemId;               // ← menu_item_id (FK)
    private int quantity;                 // ← quantity INT NOT NULL (> 0)
    private BigDecimal itemPriceAtOrder;  // ← item_price_at_order DECIMAL(18,2) — ADR-M4-004

    public ExtraFbOrderItem() {}

    public ExtraFbOrderItem(int menuItemId, int quantity, BigDecimal itemPriceAtOrder) {
        this.menuItemId = menuItemId;
        this.quantity = quantity;
        this.itemPriceAtOrder = itemPriceAtOrder;
    }

    public int getExtraFbItemId() { return extraFbItemId; }
    public void setExtraFbItemId(int extraFbItemId) { this.extraFbItemId = extraFbItemId; }

    public int getExtraFbOrderId() { return extraFbOrderId; }
    public void setExtraFbOrderId(int extraFbOrderId) { this.extraFbOrderId = extraFbOrderId; }

    public int getMenuItemId() { return menuItemId; }
    public void setMenuItemId(int menuItemId) { this.menuItemId = menuItemId; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public BigDecimal getItemPriceAtOrder() { return itemPriceAtOrder; }
    public void setItemPriceAtOrder(BigDecimal itemPriceAtOrder) { this.itemPriceAtOrder = itemPriceAtOrder; }
}
