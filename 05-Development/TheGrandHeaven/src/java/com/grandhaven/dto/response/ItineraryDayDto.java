package com.grandhaven.dto.response;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Một ngày trong lịch trình, chứa các mốc lưu trú và dịch vụ được nhóm theo ngày.
 *
 * <p>Layer: DTO Response
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú
 * <p>UC: UC10
 * <p>BR: Không có
 *
 * @author TheGrandHaven Team
 */
public class ItineraryDayDto {
    private LocalDate date;
    private String theme;
    private boolean arrival;   // true for the check-in day, so the page can pick its own wording per language
    private List<ItineraryItemDto> items = new ArrayList<>();
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public String getTheme() { return theme; }
    public void setTheme(String theme) { this.theme = theme; }
    public boolean isArrival() { return arrival; }
    public void setArrival(boolean arrival) { this.arrival = arrival; }
    public List<ItineraryItemDto> getItems() { return items; }
    public void setItems(List<ItineraryItemDto> items) { this.items = items; }
}
