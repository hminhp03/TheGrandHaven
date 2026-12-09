package com.grandhaven.dto.request;

import java.time.LocalDate;
import java.util.List;

/**
 * DaySelectionRequest — Toàn bộ lựa chọn của 1 ngày, gửi bằng nút "Confirm daily selections"
 * trên màn hình Figma 24.
 *
 * <p>Layer:   DTO (request)
 * <p>Module:  4 — Dietary F&amp;B Management
 * <p>UC:      UC16
 * <p>BR:      Không có
 * <p>Actor:   Guest
 *
 * <p>Chỉ chứa các bữa còn mở; bữa đã qua cutoff được JSP hiển thị chỉ đọc và không gửi lên.
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 */
public class DaySelectionRequest {

    private final LocalDate date;
    private final List<MealSelectionRequest> meals;

    public DaySelectionRequest(LocalDate date, List<MealSelectionRequest> meals) {
        this.date = date;
        this.meals = meals == null ? List.of() : List.copyOf(meals);
    }

    public LocalDate getDate() { return date; }
    public List<MealSelectionRequest> getMeals() { return meals; }
}
