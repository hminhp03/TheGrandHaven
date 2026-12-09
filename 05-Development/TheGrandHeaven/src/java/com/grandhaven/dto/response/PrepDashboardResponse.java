package com.grandhaven.dto.response;

import java.time.LocalDate;
import java.util.List;

/**
 * PrepDashboardResponse — Dữ liệu Meal Operations Dashboard của bếp (Figma 37).
 *
 * <p>Layer:   DTO (response)
 * <p>Module:  4 — Dietary F&amp;B Management
 * <p>UC:      UC17, UC20
 * <p>BR:      BR-03
 * <p>Actor:   Chef
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 */
public class PrepDashboardResponse {

    private final LocalDate date;
    private final String dateLabel;
    private final List<MealSummary> summaries;
    private final List<KitchenOrderCard> queue;
    private final int allergyFlagCount;

    public PrepDashboardResponse(LocalDate date, String dateLabel, List<MealSummary> summaries,
                                 List<KitchenOrderCard> queue, int allergyFlagCount) {
        this.date = date;
        this.dateLabel = dateLabel;
        this.summaries = List.copyOf(summaries);
        this.queue = List.copyOf(queue);
        this.allergyFlagCount = allergyFlagCount;
    }

    public LocalDate getDate() { return date; }
    public String getIsoDate() { return date.toString(); }
    public String getPrevDate() { return date.minusDays(1).toString(); }
    public String getNextDate() { return date.plusDays(1).toString(); }
    public String getDateLabel() { return dateLabel; }
    public List<MealSummary> getSummaries() { return summaries; }
    public List<KitchenOrderCard> getQueue() { return queue; }
    public int getAllergyFlagCount() { return allergyFlagCount; }
}
