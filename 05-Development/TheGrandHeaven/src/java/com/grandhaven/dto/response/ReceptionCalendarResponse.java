package com.grandhaven.dto.response;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Lịch của dashboard lễ tân theo tháng hoặc tuần, kèm danh sách sự kiện của ngày đang chọn.
 *
 * <p>Layer: DTO Response
 * <p>Module: 2
 * <p>UC: UC08
 * <p>BR: BR-03
 *
 * @author Phan Hải Minh
 */
public class ReceptionCalendarResponse {
    private String view = "month";
    private LocalDate anchor;
    private String title;
    private LocalDate previous;
    private LocalDate next;
    private LocalDate selectedDay;
    private List<List<CalendarDayResponse>> weeks = new ArrayList<>();
    private List<ArrivalRowResponse> selectedArrivals = new ArrayList<>();
    private List<ArrivalRowResponse> selectedDepartures = new ArrayList<>();
    private List<ArrivalRowResponse> selectedStaying = new ArrayList<>();

    public String getView() { return view; }
    public void setView(String view) { this.view = view; }
    public boolean isWeek() { return "week".equals(view); }
    public LocalDate getAnchor() { return anchor; }
    public void setAnchor(LocalDate anchor) { this.anchor = anchor; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public LocalDate getPrevious() { return previous; }
    public void setPrevious(LocalDate previous) { this.previous = previous; }
    public LocalDate getNext() { return next; }
    public void setNext(LocalDate next) { this.next = next; }
    public LocalDate getSelectedDay() { return selectedDay; }
    public void setSelectedDay(LocalDate selectedDay) { this.selectedDay = selectedDay; }
    public List<List<CalendarDayResponse>> getWeeks() { return weeks; }
    public void setWeeks(List<List<CalendarDayResponse>> weeks) { this.weeks = weeks; }
    public List<ArrivalRowResponse> getSelectedArrivals() { return selectedArrivals; }
    public void setSelectedArrivals(List<ArrivalRowResponse> selectedArrivals) { this.selectedArrivals = selectedArrivals; }
    public List<ArrivalRowResponse> getSelectedDepartures() { return selectedDepartures; }
    public void setSelectedDepartures(List<ArrivalRowResponse> selectedDepartures) { this.selectedDepartures = selectedDepartures; }
    public List<ArrivalRowResponse> getSelectedStaying() { return selectedStaying; }
    public void setSelectedStaying(List<ArrivalRowResponse> selectedStaying) { this.selectedStaying = selectedStaying; }

    /** Ngày được chọn theo định dạng đầy đủ, ví dụ "Thursday 22 October 2026". */
    public String getSelectedLabel() {
        return selectedDay == null ? "" : selectedDay.format(java.time.format.DateTimeFormatter
                .ofPattern("EEEE d MMMM yyyy", java.util.Locale.ENGLISH));
    }
}
