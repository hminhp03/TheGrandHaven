package com.grandhaven.dto.response;

import java.util.ArrayList;
import java.util.List;

/**
 * Dữ liệu lịch trình của khách gồm các kỳ lưu trú có thể chọn và các dịch vụ được xếp theo ngày.
 *
 * <p>Layer: DTO Response
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú
 * <p>UC: UC10
 * <p>BR: Không có
 *
 * @author TheGrandHaven Team
 */
public class ItineraryResponse {
    private MyBookingCardDto booking;
    private List<MyBookingCardDto> choices = new ArrayList<>();
    private Integer roomBookingId;   // the room the guest is checked in to for this stay; null before check-in
    private List<ItineraryDayDto> days = new ArrayList<>();
    public MyBookingCardDto getBooking() { return booking; }
    public void setBooking(MyBookingCardDto booking) { this.booking = booking; }
    /** Các kỳ lưu trú khách được xem lịch trình; kỳ đang ở đứng trước kỳ sắp tới, có bộ chọn nếu có nhiều kỳ. */
    public List<MyBookingCardDto> getChoices() { return choices; }
    public void setChoices(List<MyBookingCardDto> choices) { this.choices = choices; }
    public Integer getRoomBookingId() { return roomBookingId; }
    public void setRoomBookingId(Integer roomBookingId) { this.roomBookingId = roomBookingId; }
    public List<ItineraryDayDto> getDays() { return days; }
    public void setDays(List<ItineraryDayDto> days) { this.days = days; }
}
