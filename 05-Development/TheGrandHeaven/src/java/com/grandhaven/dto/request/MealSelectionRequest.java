package com.grandhaven.dto.request;

import com.grandhaven.constant.MealTime;
import java.time.LocalDate;
import java.util.List;

/**
 * MealSelectionRequest — Lựa chọn món của 1 bữa (UC16).
 *
 * <p>Layer:   DTO (request)
 * <p>Module:  4 — Dietary F&amp;B Management
 * <p>UC:      UC16, AF16-1
 * <p>BR:      Không có
 * <p>Actor:   Guest
 *
 * <p>Danh sách {@code items} rỗng nghĩa là khách bỏ hết món của bữa → huỷ đơn (nếu còn trước cutoff).
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 */
public class MealSelectionRequest {

    private final LocalDate date;
    private final MealTime mealTime;
    private final List<OrderItemLine> items;
    private final String specialInstructions;

    public MealSelectionRequest(LocalDate date, MealTime mealTime, List<OrderItemLine> items,
                                String specialInstructions) {
        this.date = date;
        this.mealTime = mealTime;
        this.items = items == null ? List.of() : List.copyOf(items);
        this.specialInstructions = specialInstructions;
    }

    public LocalDate getDate() { return date; }
    public MealTime getMealTime() { return mealTime; }
    public List<OrderItemLine> getItems() { return items; }
    public String getSpecialInstructions() { return specialInstructions; }
}
