package com.grandhaven.model;

import java.math.BigDecimal;

/**
 * MenuItem — Entity ánh xạ 1:1 bảng {@code menu_item} trong {@code resort.sql}.
 *
 * <p>Layer:   Model
 * <p>Module:  4 — Dietary F&amp;B Management
 * <p>UC:      UC16, UC19
 * <p>BR:      Không có
 * <p>Actor:   Guest, Chef
 *
 * <p>{@code allergens} và {@code dietary_tags} là chuỗi phân tách bằng dấu phẩy, nhập theo
 * danh mục chuẩn ADR-M4-007 (ví dụ {@code "Peanut, Egg"}, {@code "Vegan, Vegetarian"}).
 * {@code allergens} KHÔNG được gửi thô ra View — Service đổi sang {@code MenuItemDto}.
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   menu_item → MenuItemDao → MenuItem → MenuSafetyUtil → Service → MenuItemDto → JSP
 * </pre>
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 */
public class MenuItem {

    private int menuItemId;          // ← menu_item_id (PK)
    private String itemName;         // ← item_name NVARCHAR(150) NOT NULL
    private String description;      // ← description NVARCHAR(MAX) NULL
    private String category;         // ← category NVARCHAR(100) NOT NULL
    private String mealType;         // ← meal_type: Breakfast | Lunch | Dinner | A-la-carte
    private BigDecimal price;        // ← price DECIMAL(18,2) NOT NULL
    private String allergens;        // ← allergens NVARCHAR(MAX) NOT NULL — phân tách dấu phẩy
    private String dietaryTags;      // ← dietary_tags NVARCHAR(MAX) NULL — phân tách dấu phẩy
    private String imagePath;        // ← image_path NVARCHAR(260) NULL — public catalogue image
    private boolean isAvailable;     // ← is_available BIT NOT NULL DEFAULT 1

    public MenuItem() {}

    public int getMenuItemId() { return menuItemId; }
    public void setMenuItemId(int menuItemId) { this.menuItemId = menuItemId; }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getMealType() { return mealType; }
    public void setMealType(String mealType) { this.mealType = mealType; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public String getAllergens() { return allergens; }
    public void setAllergens(String allergens) { this.allergens = allergens; }

    public String getDietaryTags() { return dietaryTags; }
    public void setDietaryTags(String dietaryTags) { this.dietaryTags = dietaryTags; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    public boolean isAvailable() { return isAvailable; }
    public void setAvailable(boolean available) { this.isAvailable = available; }
}
