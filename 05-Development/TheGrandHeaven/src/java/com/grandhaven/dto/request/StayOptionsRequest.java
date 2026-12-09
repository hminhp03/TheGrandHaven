package com.grandhaven.dto.request;

import java.time.LocalDate;

/**
 * Gói dữ liệu truy vấn lựa chọn lưu trú và các loại villa còn chỗ.
 * 
 * Layer: DTO Request
 * Module: 2
 * UC: UC07
 * BR: L1, L6
 * @author Phan Hải Minh
 */
public class StayOptionsRequest {
    private int packageId;
    private LocalDate checkIn;
    private int guestCount = 1;

    public StayOptionsRequest() {}

    public StayOptionsRequest(int packageId, LocalDate checkIn, int guestCount) {
        this.packageId = packageId;
        this.checkIn = checkIn;
        this.guestCount = guestCount;
    }

    public int getPackageId() { return packageId; }
    public void setPackageId(int packageId) { this.packageId = packageId; }

    public LocalDate getCheckIn() { return checkIn; }
    public void setCheckIn(LocalDate checkIn) { this.checkIn = checkIn; }

    public int getGuestCount() { return guestCount; }
    public void setGuestCount(int guestCount) { this.guestCount = guestCount; }
}
