package com.grandhaven.model;

import java.math.BigDecimal;

/**
 * MealOrderItem — Entity ánh xạ 1:1 bảng {@code meal_order_item}.
 *
 * <p>Layer:   Model
 * <p>Module:  4 — Dietary F&amp;B Management
 * <p>UC:      UC16, UC17
 * <p>BR:      Không có
 * <p>Actor:   Guest, Chef
 *
 * <p>{@code itemPriceAtOrder} lấy từ {@code menu_item.price} lúc đặt (ADR-M4-004), không từ request.
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 */
public class MealOrderItem {

    private int orderItemId;              // ← order_item_id (PK)
    private int mealOrderId;              // ← meal_order_id (FK → daily_meal_order)
    private int menuItemId;               // ← menu_item_id (FK → menu_item)
    private int quantity;                 // ← quantity INT NOT NULL (> 0)
    private BigDecimal itemPriceAtOrder;  // ← item_price_at_order DECIMAL(18,2) NOT NULL

    public MealOrderItem() {}

    public MealOrderItem(int menuItemId, int quantity, BigDecimal itemPriceAtOrder) {
        this.menuItemId = menuItemId;
        this.quantity = quantity;
        this.itemPriceAtOrder = itemPriceAtOrder;
    }

    public int getOrderItemId() { return orderItemId; }
    public void setOrderItemId(int orderItemId) { this.orderItemId = orderItemId; }

    public int getMealOrderId() { return mealOrderId; }
    public void setMealOrderId(int mealOrderId) { this.mealOrderId = mealOrderId; }

    public int getMenuItemId() { return menuItemId; }
    public void setMenuItemId(int menuItemId) { this.menuItemId = menuItemId; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public BigDecimal getItemPriceAtOrder() { return itemPriceAtOrder; }
    public void setItemPriceAtOrder(BigDecimal itemPriceAtOrder) { this.itemPriceAtOrder = itemPriceAtOrder; }
}
