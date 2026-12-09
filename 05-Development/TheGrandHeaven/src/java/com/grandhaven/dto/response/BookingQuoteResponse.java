package com.grandhaven.dto.response;

import java.time.LocalDate;

/**
 * Gói dữ liệu báo giá booking đã được tính toán.
 * 
 * Layer: DTO Response
 * Module: 2
 * UC: UC07 (Step 4)
 * BR: ADR-M2-004
 * @author Phan Hải Minh
 */
public class BookingQuoteResponse {
    private String packageName;
    private String categoryName;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private int nights;
    private int guestCount;
    private PriceQuote price;
    private String promoCode;

    public BookingQuoteResponse() {}

    public BookingQuoteResponse(String packageName, String categoryName, LocalDate checkIn,
                                LocalDate checkOut, int nights, int guestCount,
                                PriceQuote price, String promoCode) {
        this.packageName = packageName;
        this.categoryName = categoryName;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.nights = nights;
        this.guestCount = guestCount;
        this.price = price;
        this.promoCode = promoCode;
    }

    public String getPackageName() { return packageName; }
    public void setPackageName(String packageName) { this.packageName = packageName; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public LocalDate getCheckIn() { return checkIn; }
    public void setCheckIn(LocalDate checkIn) { this.checkIn = checkIn; }

    public LocalDate getCheckOut() { return checkOut; }
    public void setCheckOut(LocalDate checkOut) { this.checkOut = checkOut; }

    public int getNights() { return nights; }
    public void setNights(int nights) { this.nights = nights; }

    public int getGuestCount() { return guestCount; }
    public void setGuestCount(int guestCount) { this.guestCount = guestCount; }

    public PriceQuote getPrice() { return price; }
    public void setPrice(PriceQuote price) { this.price = price; }

    public String getPromoCode() { return promoCode; }
    public void setPromoCode(String promoCode) { this.promoCode = promoCode; }
}
