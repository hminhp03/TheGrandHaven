package com.grandhaven.constant;

/**
 * MealTime — Bữa ăn trong ngày của đơn chọn món trước (UC16).
 *
 * <p>Layer:   Constant
 * <p>Module:  4 — Dietary F&amp;B Management
 * <p>UC:      UC16, UC17
 * <p>BR:      Không có
 * <p>Actor:   Guest, Chef
 *
 * <p>Giá trị DB: cột {@code daily_meal_order.meal_time} — CHECK chỉ nhận
 * {@code Breakfast | Lunch | Dinner}. Món gọi thêm (UC19) dùng
 * {@code menu_item.meal_type = 'A-la-carte'} nên KHÔNG nằm trong enum này.
 *
 * <p>Luôn dùng {@link #fromDbValue(String)}; không dùng {@code valueOf()} với chuỗi từ DB.
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   Form / DB ("Lunch") → MealTime.fromDbValue() → Service, KitchenCutoffUtil, MealPlanUtil
 *   DAO ghi daily_meal_order.meal_time ← MealTime.toDbValue()
 * </pre>
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 */
public enum MealTime {
    BREAKFAST("Breakfast"),
    LUNCH("Lunch"),
    DINNER("Dinner");

    private final String dbValue;

    MealTime(String dbValue) {
        this.dbValue = dbValue;
    }

    /** Giá trị ghi vào database — dùng khi {@code ps.setString(...)}. */
    public String toDbValue() {
        return dbValue;
    }

    /**
     * Chuyển chuỗi từ database hoặc form về enum, không phân biệt hoa thường.
     *
     * @param value chuỗi như {@code "Lunch"} hoặc {@code "lunch"}
     * @return enum tương ứng
     * @throws IllegalArgumentException nếu {@code value} null hoặc không hợp lệ
     */
    public static MealTime fromDbValue(String value) {
        if (value != null) {
            String trimmed = value.trim();
            for (MealTime mealTime : values()) {
                if (mealTime.dbValue.equalsIgnoreCase(trimmed)) {
                    return mealTime;
                }
            }
        }
        throw new IllegalArgumentException(
                "meal_time không hợp lệ: " + value
                + ". Giá trị cho phép: Breakfast, Lunch, Dinner");
    }
}
