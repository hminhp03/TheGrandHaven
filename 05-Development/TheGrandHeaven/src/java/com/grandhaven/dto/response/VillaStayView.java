package com.grandhaven.dto.response;

import java.time.LocalDate;

/**
 * Active stay context with no guest identity or sensitive information.
 * Layer: DTO
 * Module: 6
 * UC: UC28, UC30
 * BR: BR-02, BR-07, BR-10
 * @author The Grand Haven Team
 */
public final class VillaStayView {
    private final int roomBookingId;
    private final int villaId;
    private final String villaNumber;
    private final LocalDate checkInDate;
    private final LocalDate checkOutDate;
    private final String frontDeskStatus;
    private final String housekeepingStatus;

    public VillaStayView(int roomBookingId, int villaId, String villaNumber,
            LocalDate checkInDate, LocalDate checkOutDate) {
        this(roomBookingId, villaId, villaNumber, checkInDate, checkOutDate, "Occupied", "Clean");
    }

    public VillaStayView(int roomBookingId, int villaId, String villaNumber,
            LocalDate checkInDate, LocalDate checkOutDate,
            String frontDeskStatus, String housekeepingStatus) {
        this.roomBookingId = roomBookingId;
        this.villaId = villaId;
        this.villaNumber = villaNumber;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.frontDeskStatus = frontDeskStatus != null ? frontDeskStatus : "Occupied";
        this.housekeepingStatus = housekeepingStatus != null ? housekeepingStatus : "Clean";
    }

    public int getRoomBookingId() { return roomBookingId; }
    public int getVillaId() { return villaId; }
    public String getVillaNumber() { return villaNumber; }
    public LocalDate getCheckInDate() { return checkInDate; }
    public LocalDate getCheckOutDate() { return checkOutDate; }
    public String getFrontDeskStatus() { return frontDeskStatus; }
    public String getHousekeepingStatus() { return housekeepingStatus; }
}
