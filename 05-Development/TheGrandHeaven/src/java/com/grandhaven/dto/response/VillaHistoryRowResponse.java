package com.grandhaven.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Một lượt lưu trú hiện tại hoặc trước đây tại villa vật lý (UC09, bước 2: lịch sử booking).
 *
 * <p>Layer: DTO Response
 * <p>Module: 2
 * <p>UC: UC09
 * <p>BR: BR-03
 *
 * @author Phan Hải Minh
 */
public class VillaHistoryRowResponse {
    private int bookingId;
    private String bookingCode;
    private String guestName;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private LocalDateTime checkedInAt;
    private LocalDateTime checkedOutAt;
    private String status;

    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }
    public String getBookingCode() { return bookingCode; }
    public void setBookingCode(String bookingCode) { this.bookingCode = bookingCode; }
    public String getGuestName() { return guestName; }
    public void setGuestName(String guestName) { this.guestName = guestName; }
    public LocalDate getCheckIn() { return checkIn; }
    public void setCheckIn(LocalDate checkIn) { this.checkIn = checkIn; }
    public LocalDate getCheckOut() { return checkOut; }
    public void setCheckOut(LocalDate checkOut) { this.checkOut = checkOut; }
    public LocalDateTime getCheckedInAt() { return checkedInAt; }
    public void setCheckedInAt(LocalDateTime checkedInAt) { this.checkedInAt = checkedInAt; }
    public LocalDateTime getCheckedOutAt() { return checkedOutAt; }
    public void setCheckedOutAt(LocalDateTime checkedOutAt) { this.checkedOutAt = checkedOutAt; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
