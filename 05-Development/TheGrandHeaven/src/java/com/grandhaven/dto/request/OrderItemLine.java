package com.grandhaven.dto.request;

/**
 * OrderItemLine — Một dòng món khách chọn: mã món và số suất.
 *
 * <p>Layer:   DTO (request)
 * <p>Module:  4 — Dietary F&amp;B Management
 * <p>UC:      UC16, UC19
 * <p>BR:      Không có
 * <p>Actor:   Guest
 *
 * <p>KHÔNG có giá: giá luôn đọc lại từ DB (ADR-M4-004).
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 */
public class OrderItemLine {

    private final int menuItemId;
    private final int quantity;

    public OrderItemLine(int menuItemId, int quantity) {
        this.menuItemId = menuItemId;
        this.quantity = quantity;
    }

    public int getMenuItemId() { return menuItemId; }
    public int getQuantity() { return quantity; }
}
