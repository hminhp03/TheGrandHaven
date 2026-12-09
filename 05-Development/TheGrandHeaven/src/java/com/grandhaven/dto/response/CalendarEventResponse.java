package com.grandhaven.dto.response;

import com.grandhaven.constant.ArrivalReadiness;

/**
 * Một sự kiện check-in hoặc check-out trong ngày trên lịch lễ tân.
 *
 * <p>Layer: DTO Response
 * <p>Module: 2
 * <p>UC: UC08
 * <p>BR: BR-03
 *
 * @author Phan Hải Minh
 */
public class CalendarEventResponse {
    public static final String ARRIVAL = "ARRIVAL";
    public static final String DEPARTURE = "DEPARTURE";

    private String type;
    private int bookingId;
    private String bookingCode;
    private String guestName;
    private String categoryName;
    private String villaNumber;
    private String status;
    private int nights;
    private int guestCount;
    private ArrivalReadiness readiness;

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public boolean isArrival() { return ARRIVAL.equals(type); }
    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }
    public String getBookingCode() { return bookingCode; }
    public void setBookingCode(String bookingCode) { this.bookingCode = bookingCode; }
    public String getGuestName() { return guestName; }
    public void setGuestName(String guestName) { this.guestName = guestName; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public String getVillaNumber() { return villaNumber; }
    public void setVillaNumber(String villaNumber) { this.villaNumber = villaNumber; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public int getNights() { return nights; }
    public void setNights(int nights) { this.nights = nights; }
    public int getGuestCount() { return guestCount; }
    public void setGuestCount(int guestCount) { this.guestCount = guestCount; }
    public ArrivalReadiness getReadiness() { return readiness; }
    public void setReadiness(ArrivalReadiness readiness) { this.readiness = readiness; }
}
