package com.grandhaven.dto.response;

import java.util.List;

/**
 * MealSummary — Tổng hợp 1 bữa cho bếp: số suất, số đơn theo trạng thái, số suất theo món.
 *
 * <p>Layer:   DTO (response)
 * <p>Module:  4 — Dietary F&amp;B Management
 * <p>UC:      UC17 bước 1, 3
 * <p>BR:      Không có
 * <p>Actor:   Chef
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 */
public class MealSummary {

    /** Số suất của 1 món trong bữa. */
    public static class DishCount {
        private final String itemName;
        private final int quantity;

        public DishCount(String itemName, int quantity) {
            this.itemName = itemName;
            this.quantity = quantity;
        }

        public String getItemName() { return itemName; }
        public int getQuantity() { return quantity; }
    }

    private final String label;
    private final int covers;
    private final int ordered;
    private final int preparing;
    private final int ready;
    private final int delivered;
    private final List<DishCount> dishes;

    public MealSummary(String label, int covers, int ordered, int preparing, int ready, int delivered,
                       List<DishCount> dishes) {
        this.label = label;
        this.covers = covers;
        this.ordered = ordered;
        this.preparing = preparing;
        this.ready = ready;
        this.delivered = delivered;
        this.dishes = List.copyOf(dishes);
    }

    public String getLabel() { return label; }
    public int getCovers() { return covers; }
    public int getOrdered() { return ordered; }
    public int getPreparing() { return preparing; }
    public int getReady() { return ready; }
    public int getDelivered() { return delivered; }
    public List<DishCount> getDishes() { return dishes; }
}
