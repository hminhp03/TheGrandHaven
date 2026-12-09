package com.grandhaven.service.impl;

import com.grandhaven.model.HealthProfile;
import com.grandhaven.model.MenuItem;
import java.math.BigDecimal;
import java.util.List;

/**
 * Factory dữ liệu SYNTHETIC — đồng bộ với FX-001, FX-002 trong GRANDHAVEN-M4-TDD-002.
 * Mỗi lần gọi trả object MỚI (chống AP-AI-002 Green-from-Birth do dùng chung state).
 * {@code public} để test ở package {@code util} và {@code service.impl} cùng dùng.
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 */
public final class M4Fixtures {

    private M4Fixtures() {}

    /** Tạo 1 món ăn MỚI theo đúng cột {@code menu_item}. */
    public static MenuItem item(int id, String name, String mealType, String price,
                         String allergens, String tags, boolean available) {
        MenuItem menuItem = new MenuItem();
        menuItem.setMenuItemId(id);
        menuItem.setItemName(name);
        menuItem.setMealType(mealType);
        menuItem.setPrice(new BigDecimal(price));
        menuItem.setAllergens(allergens);
        menuItem.setDietaryTags(tags);
        menuItem.setAvailable(available);
        return menuItem;
    }

    /** FX-001 — chỉ bữa trưa. Món 16 hết hàng. */
    public static List<MenuItem> lunchMenu() {
        return List.of(
                item(11, "Pad Thai", "Lunch", "14.00", "Peanut, Egg", "", true),
                item(12, "Charred Pumpkin Bowl", "Lunch", "16.00", "Tree Nut",
                        "Vegan, Vegetarian", true),
                item(13, "Garden Salad", "Lunch", "12.00", "",
                        "Vegan, Vegetarian, Gluten-Free", true),
                item(14, "Reef Fish", "Lunch", "22.00", "Fish", "", true),
                item(15, "Prawn Curry", "Lunch", "20.00", "Shellfish", "", true),
                item(16, "Tofu Stir-fry", "Lunch", "15.00", "Soy", "Vegan, Vegetarian", false));
    }

    /** Tạo 1 bản ghi hồ sơ MỚI, đã đồng ý và chưa xoá. */
    public static HealthProfile hp(String category, String name) {
        HealthProfile healthProfile = new HealthProfile();
        healthProfile.setDataCategory(category);
        healthProfile.setConditionName(name);
        healthProfile.setConsentGiven(true);
        healthProfile.setDeleted(false);
        return healthProfile;
    }

    /** G-101 — DAO Q-OWN đã lọc PHYSICAL_CONDITION. */
    public static List<HealthProfile> profileG101() {
        return List.of(hp("FOOD_ALLERGY", "Shellfish"), hp("DIETARY_PREFERENCE", "Vegetarian"));
    }

    /** G-102 — chỉ bản ghi hợp lệ (Sesame chưa đồng ý và Egg đã xoá được DAO loại). */
    public static List<HealthProfile> profileG102() {
        return List.of(hp("FOOD_ALLERGY", "Peanut"));
    }
}
