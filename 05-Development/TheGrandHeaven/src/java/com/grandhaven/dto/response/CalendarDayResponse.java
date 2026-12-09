package com.grandhaven.dto.response;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Một ngày trên lịch lễ tân, gồm số khách đến/đi/đang ở và danh sách booking liên quan.
 *
 * <p>Layer: DTO Response
 * <p>Module: 2
 * <p>UC: UC08
 * <p>BR: BR-03
 *
 * @author Phan Hải Minh
 */
public class CalendarDayResponse {
    private LocalDate date;
    private boolean inMonth = true;
    private boolean today;
    private boolean selected;
    private int arrivals;
    private int departures;
    private int staying;
    private int percent;
    private List<CalendarEventResponse> events = new ArrayList<>();

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    /** Số ngày trong tháng hiển thị ở ô lịch. */
    public int getDay() { return date.getDayOfMonth(); }
    /** Nhãn thứ trong tuần, ví dụ Mon hoặc Tue, cho phần đầu lịch tuần. */
    public String getWeekday() {
        return date.getDayOfWeek().getDisplayName(java.time.format.TextStyle.SHORT, java.util.Locale.ENGLISH);
    }
    public boolean isInMonth() { return inMonth; }
    public void setInMonth(boolean inMonth) { this.inMonth = inMonth; }
    public boolean isToday() { return today; }
    public void setToday(boolean today) { this.today = today; }
    public boolean isSelected() { return selected; }
    public void setSelected(boolean selected) { this.selected = selected; }
    public int getArrivals() { return arrivals; }
    public void setArrivals(int arrivals) { this.arrivals = arrivals; }
    public int getDepartures() { return departures; }
    public void setDepartures(int departures) { this.departures = departures; }
    /** Số villa đang có khách lưu trú trong đêm đó. */
    public int getStaying() { return staying; }
    public void setStaying(int staying) { this.staying = staying; }
    /** Tỷ lệ phần trăm villa đang vận hành có khách trong đêm đó. */
    public int getPercent() { return percent; }
    public void setPercent(int percent) { this.percent = percent; }
    public List<CalendarEventResponse> getEvents() { return events; }
    public void setEvents(List<CalendarEventResponse> events) { this.events = events; }
}
