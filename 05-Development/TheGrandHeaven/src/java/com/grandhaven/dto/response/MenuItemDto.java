package com.grandhaven.dto.response;

import java.math.BigDecimal;

/**
 * MenuItemDto — Món hiển thị cho khách.
 *
 * <p>Layer:   DTO (response)
 * <p>Module:  4 — Dietary F&amp;B Management
 * <p>UC:      UC16, UC19
 * <p>BR:      Không có
 * <p>Actor:   Guest
 *
 * <p>Có sẵn nhãn đã định dạng ({@code priceLabel}, {@code tagCodes}, {@code containsLabel})
 * để JSP chỉ in ra. {@code containsLabel} là thành phần của MÓN (không phải dữ liệu khách).
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 */
public class MenuItemDto {

    private final int menuItemId;
    private final String itemName;
    private final String description;
    private final String category;
    private final BigDecimal price;
    private final String priceLabel;
    private final String tagCodes;
    private final String containsLabel;

    public MenuItemDto(int menuItemId, String itemName, String description, String category,
                       BigDecimal price, String priceLabel, String tagCodes, String containsLabel) {
        this.menuItemId = menuItemId;
        this.itemName = itemName;
        this.description = description;
        this.category = category;
        this.price = price;
        this.priceLabel = priceLabel;
        this.tagCodes = tagCodes;
        this.containsLabel = containsLabel;
    }

    public int getMenuItemId() { return menuItemId; }
    public String getItemName() { return itemName; }
    public String getDescription() { return description; }
    public String getCategory() { return category; }
    public BigDecimal getPrice() { return price; }
    public String getPriceLabel() { return priceLabel; }
    public String getTagCodes() { return tagCodes; }
    public String getContainsLabel() { return containsLabel; }
}
