package com.grandhaven.dto.response;

/**
 * KitchenDietFlag — Một cờ dị ứng / chế độ ăn của đơn, KHÔNG có tên khách, KHÔNG có ghi chú y tế.
 *
 * <p>Layer:   DTO (response)
 * <p>Module:  4 — Dietary F&amp;B Management
 * <p>UC:      UC17, UC20
 * <p>BR:      BR-03, BR-04, BR-05
 * <p>Actor:   Chef
 *
 * <p>Chỉ sinh từ câu SQL Q-KITCHEN có đủ 3 mệnh đề của ADR-M4-001.
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 */
public class KitchenDietFlag {

    private final String category;
    private final String conditionName;
    private final String severity;

    public KitchenDietFlag(String category, String conditionName, String severity) {
        this.category = category;
        this.conditionName = conditionName;
        this.severity = severity;
    }

    public boolean isFoodAllergy() { return "FOOD_ALLERGY".equals(category); }

    /** {@code "Shellfish allergy: severe"} hoặc {@code "Vegetarian"}. */
    public String getLabel() {
        if (isFoodAllergy()) {
            String base = conditionName + " allergy";
            return (severity == null || severity.isBlank()) ? base : base + ": " + severity.toLowerCase();
        }
        return conditionName;
    }

    public String getCategory() { return category; }
    public String getConditionName() { return conditionName; }
    public String getSeverity() { return severity; }
}
