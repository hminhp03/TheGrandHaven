package com.grandhaven.util;

import java.util.List;

/**
 * Danh mục lựa chọn hồ sơ sức khỏe: chế độ ăn, chất gây dị ứng, mức độ. Trùng với danh mục của màn hồ sơ sức khỏe
 * ({@code health-profile-edit.jsp}) để tên dị ứng khớp với dữ liệu bếp đã dùng.
 *
 * <p>Layer: Util
 * <p>Module: 1
 * <p>UC: UC02
 * <p>BR: BR-03
 *
 * @author TheGrandHaven Team
 */
public final class HealthOptions {

    public static final List<String> DIETS = List.of(
            "Alkaline Diet (No Acidic Food)", "Chicken-Free (no chicken stock)", "Diabetic Diet (Low Sugar)",
            "Gluten Free Diet", "Jain Vegetarian (Indian)", "Lacto-Ovo Vegetarian (Only Dairy Food & Plant Food)",
            "Low Calorie Diet", "Low Fat Diet", "Low Sodium Diet", "No Beef", "No Pork/Lard",
            "Ovo-Vegetarian (Only Eggs & Plant Food)", "Pescetarian", "Polyols (sugar-free)", "Salt-Free",
            "Spicy-Free", "Vegan (Only Plant Food and Products)", "Yeast-Free", "Atkins", "Dairy-Free", "Egg-Free",
            "Halal Diet", "Kosher Diet", "Lacto-Vegetarian (Only Dairy Food & Plant Food, but no Eggs)",
            "Low Carbohydrate Diet", "Low Protein Diet", "Meat Free", "No Pigeon", "No Uncooked Product", "Paleo",
            "Pollotarian Diet", "Pure Organic / All Natural", "Soy-Free", "The Ketogenic Diet",
            "Very Low Calorie Diet (800 calories per day)");

    public static final List<String> ALLERGENS = List.of(
            "Alcohol", "Asparagus", "Berries", "Cheese", "Eggs", "Gluten", "Lupin", "Molluscs (Mussel, Oyster)",
            "Mustard", "Peanuts", "Seafood", "Sesame", "Soy Products", "Strawberry", "Tomato", "Wheat",
            "All Dairy Products", "Beans", "Celery", "Crustaceans", "Fish", "Garlic", "Milk (Lactose Intolerant)",
            "MSG", "Onion", "Poultry", "Seeds", "Shellfish", "Starch (Rice)", "Sulphur Dioxide and Sulphites",
            "Tree Nuts (Walnuts, Pecans, Almonds)", "Yeast");

    /** Mức độ dị ứng, nhẹ đến nặng; "Moderate" là mặc định. */
    public static final List<String> SEVERITIES = List.of("Mild", "Moderate", "Severe", "Fatal");

    /** Mức độ của tình trạng thể chất (không có "Fatal"). */
    public static final List<String> PHYSICAL_SEVERITIES = List.of("Mild", "Moderate", "Severe");

    private HealthOptions() {
    }
}
