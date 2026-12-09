package com.grandhaven.constant;

/**
 * HealthDataCategory — Loại dữ liệu sức khoẻ trong bảng {@code health_profile}.
 *
 * <p>Layer:   Constant
 * <p>Module:  4 — Dietary F&amp;B Management (dùng chung với Module 1, Module 3)
 * <p>UC:      UC16, UC17, UC20
 * <p>BR:      BR-03 (Data Minimization / RBAC)
 * <p>Actor:   Guest, Chef, Therapist
 *
 * <p>Giá trị DB: cột {@code health_profile.data_category} — CHECK chỉ nhận 3 giá trị dưới đây.
 * <p>BR-03: Bếp chỉ được thấy {@link #FOOD_ALLERGY} và {@link #DIETARY_PREFERENCE}.
 * {@link #PHYSICAL_CONDITION} chỉ dành cho Therapist (Module 3) — Module 4 không bao giờ đọc.
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   health_profile.data_category → HealthDataCategory.fromDbValue()
 *     → MenuSafetyUtil.DietProfile.of()
 * </pre>
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 */
public enum HealthDataCategory {
    FOOD_ALLERGY("FOOD_ALLERGY"),
    PHYSICAL_CONDITION("PHYSICAL_CONDITION"),
    DIETARY_PREFERENCE("DIETARY_PREFERENCE");

    private final String dbValue;

    HealthDataCategory(String dbValue) {
        this.dbValue = dbValue;
    }

    public String toDbValue() {
        return dbValue;
    }

    public static HealthDataCategory fromDbValue(String value) {
        if (value != null) {
            String trimmed = value.trim();
            for (HealthDataCategory category : values()) {
                if (category.dbValue.equalsIgnoreCase(trimmed)) {
                    return category;
                }
            }
        }
        throw new IllegalArgumentException(
                "data_category không hợp lệ: " + value
                + ". Giá trị cho phép: FOOD_ALLERGY, PHYSICAL_CONDITION, DIETARY_PREFERENCE");
    }
}
