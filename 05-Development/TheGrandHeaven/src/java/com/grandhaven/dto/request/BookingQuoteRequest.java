package com.grandhaven.dto.request;

import java.time.LocalDate;

/**
 * Gói dữ liệu đầu vào để tính báo giá booking trước khi khởi tạo thanh toán.
 * 
 * Layer: DTO Request
 * Module: 2
 * UC: UC07
 * BR: ADR-M2-004
 * @author Phan Hải Minh
 */
public class BookingQuoteRequest {
    private int packageId;
    private LocalDate checkIn;
    private int guestCount = 1;
    private int villaCategoryId;
    private String promoCode;

    public BookingQuoteRequest() {}

    public BookingQuoteRequest(int packageId, LocalDate checkIn, int guestCount, int villaCategoryId, String promoCode) {
        this.packageId = packageId;
        this.checkIn = checkIn;
        this.guestCount = guestCount;
        this.villaCategoryId = villaCategoryId;
        this.promoCode = promoCode;
    }

    public int getPackageId() { return packageId; }
    public void setPackageId(int packageId) { this.packageId = packageId; }

    public LocalDate getCheckIn() { return checkIn; }
    public void setCheckIn(LocalDate checkIn) { this.checkIn = checkIn; }

    public int getGuestCount() { return guestCount; }
    public void setGuestCount(int guestCount) { this.guestCount = guestCount; }

    public int getVillaCategoryId() { return villaCategoryId; }
    public void setVillaCategoryId(int villaCategoryId) { this.villaCategoryId = villaCategoryId; }

    public String getPromoCode() { return promoCode; }
    public void setPromoCode(String promoCode) { this.promoCode = promoCode; }
}
