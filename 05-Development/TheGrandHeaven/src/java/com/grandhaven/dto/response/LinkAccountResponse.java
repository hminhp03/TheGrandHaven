package com.grandhaven.dto.response;

import java.time.LocalDate;

/**
 * Result DTO after successfully linking an account to a room booking by booking code.
 * 
 * Layer: DTO Response
 * Module: 2
 * UC: BF-NEW (AD 2.8)
 * BR: L20
 * @author Phan Hải Minh
 */
public class LinkAccountResponse {
    private String villaNumber;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private String bookerName;

    public LinkAccountResponse() {}

    public LinkAccountResponse(String villaNumber, LocalDate checkIn, LocalDate checkOut, String bookerName) {
        this.villaNumber = villaNumber;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.bookerName = bookerName;
    }

    public String getVillaNumber() { return villaNumber; }
    public void setVillaNumber(String villaNumber) { this.villaNumber = villaNumber; }

    public LocalDate getCheckIn() { return checkIn; }
    public void setCheckIn(LocalDate checkIn) { this.checkIn = checkIn; }

    public LocalDate getCheckOut() { return checkOut; }
    public void setCheckOut(LocalDate checkOut) { this.checkOut = checkOut; }

    public String getBookerName() { return bookerName; }
    public void setBookerName(String bookerName) { this.bookerName = bookerName; }
}
