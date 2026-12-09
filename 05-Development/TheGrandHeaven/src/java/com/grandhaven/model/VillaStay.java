package com.grandhaven.model;

import com.grandhaven.constant.RoomBookingStatus;
import java.time.LocalDate;

/**
 * Active stay fields needed by housekeeping, including folio ID for auto-billing.
 * Layer: Model
 * Module: 6
 * UC: UC28, UC30
 * BR: BR-02, BR-07, BR-10
 * @author The Grand Haven Team
 */
public class VillaStay {
    private int roomBookingId;
    private int villaId;
    private String villaNumber;
    private RoomBookingStatus status;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private int folioId;
    private String folioStatus;
    private String frontDeskStatus;
    private String housekeepingStatus;

    public int getRoomBookingId() { return roomBookingId; }
    public void setRoomBookingId(int value) { roomBookingId = value; }
    public int getVillaId() { return villaId; }
    public void setVillaId(int value) { villaId = value; }
    public String getVillaNumber() { return villaNumber; }
    public void setVillaNumber(String value) { villaNumber = value; }
    public RoomBookingStatus getStatus() { return status; }
    public void setStatus(RoomBookingStatus value) { status = value; }
    public LocalDate getCheckInDate() { return checkInDate; }
    public void setCheckInDate(LocalDate value) { checkInDate = value; }
    public LocalDate getCheckOutDate() { return checkOutDate; }
    public void setCheckOutDate(LocalDate value) { checkOutDate = value; }
    public int getFolioId() { return folioId; }
    public void setFolioId(int value) { folioId = value; }
    public String getFolioStatus() { return folioStatus; }
    public void setFolioStatus(String value) { folioStatus = value; }
    public String getFrontDeskStatus() { return frontDeskStatus; }
    public void setFrontDeskStatus(String value) { frontDeskStatus = value; }
    public String getHousekeepingStatus() { return housekeepingStatus; }
    public void setHousekeepingStatus(String value) { housekeepingStatus = value; }
}
