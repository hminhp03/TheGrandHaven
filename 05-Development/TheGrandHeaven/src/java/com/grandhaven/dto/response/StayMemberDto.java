package com.grandhaven.dto.response;

/**
 * Member linked to a room booking stay.
 * 
 * Layer: DTO Response
 * Module: 2, 3
 * UC: UC08, UC10, BF-NEW
 * BR: L20
 * @author Phan Hải Minh
 */
public class StayMemberDto {
    private int guestProfileId;
    private String fullName;
    private boolean booker;

    public StayMemberDto() {}

    public StayMemberDto(int guestProfileId, String fullName, boolean booker) {
        this.guestProfileId = guestProfileId;
        this.fullName = fullName;
        this.booker = booker;
    }

    public int getGuestProfileId() { return guestProfileId; }
    public void setGuestProfileId(int guestProfileId) { this.guestProfileId = guestProfileId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public boolean isBooker() { return booker; }
    public void setBooker(boolean booker) { this.booker = booker; }
}
