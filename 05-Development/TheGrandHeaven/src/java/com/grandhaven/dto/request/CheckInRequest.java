package com.grandhaven.dto.request;

/**
 * Gói dữ liệu đầu vào để lễ tân chọn villa và thực hiện check-in cho một suất lưu trú.
 * 
 * Layer: DTO Request
 * Module: 2
 * UC: UC08
 * BR: Data BR #11
 * @author Phan Hải Minh
 */
public class CheckInRequest {
    private int bookingId;
    private int villaId;

    public CheckInRequest() {}

    public CheckInRequest(int bookingId, int villaId) {
        this.bookingId = bookingId;
        this.villaId = villaId;
    }

    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }

    public int getVillaId() { return villaId; }
    public void setVillaId(int villaId) { this.villaId = villaId; }
}
