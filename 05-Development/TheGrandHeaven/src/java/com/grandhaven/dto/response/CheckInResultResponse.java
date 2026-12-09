package com.grandhaven.dto.response;

import java.time.LocalDateTime;

/**
 * Kết quả trả về sau khi hoàn tất thủ tục check-in.
 * 
 * Layer: DTO Response
 * Module: 2
 * UC: UC08 (Steps 5-7)
 * BR: Data BR #11, L17
 * @author Phan Hải Minh
 */
public class CheckInResultResponse {
    private int bookingId;
    private String villaNumber;
    private LocalDateTime checkedInAt;
    private boolean welcomeEmailSent;

    public CheckInResultResponse() {}

    public CheckInResultResponse(int bookingId, String villaNumber, LocalDateTime checkedInAt, boolean welcomeEmailSent) {
        this.bookingId = bookingId;
        this.villaNumber = villaNumber;
        this.checkedInAt = checkedInAt;
        this.welcomeEmailSent = welcomeEmailSent;
    }

    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }

    public String getVillaNumber() { return villaNumber; }
    public void setVillaNumber(String villaNumber) { this.villaNumber = villaNumber; }

    public LocalDateTime getCheckedInAt() { return checkedInAt; }
    public void setCheckedInAt(LocalDateTime checkedInAt) { this.checkedInAt = checkedInAt; }

    public boolean isWelcomeEmailSent() { return welcomeEmailSent; }
    public void setWelcomeEmailSent(boolean welcomeEmailSent) { this.welcomeEmailSent = welcomeEmailSent; }
}
