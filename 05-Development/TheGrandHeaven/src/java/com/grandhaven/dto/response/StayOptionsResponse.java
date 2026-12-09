package com.grandhaven.dto.response;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Gói dữ liệu ngày lưu trú và các lựa chọn villa đang có chỗ.
 * 
 * Layer: DTO Response
 * Module: 2
 * UC: UC07 (Steps 1-3)
 * BR: L1, L6
 * @author Phan Hải Minh
 */
public class StayOptionsResponse {
    private LocalDate checkIn;
    private LocalDate checkOut;
    private int nights;
    private List<VillaTypeDto> categories = new ArrayList<>();
    private Alternatives alternatives;

    public StayOptionsResponse() {}

    public StayOptionsResponse(LocalDate checkIn, LocalDate checkOut, int nights,
                               List<VillaTypeDto> categories, Alternatives alternatives) {
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.nights = nights;
        this.categories = categories != null ? categories : new ArrayList<>();
        this.alternatives = alternatives;
    }

    public LocalDate getCheckIn() { return checkIn; }
    public void setCheckIn(LocalDate checkIn) { this.checkIn = checkIn; }

    public LocalDate getCheckOut() { return checkOut; }
    public void setCheckOut(LocalDate checkOut) { this.checkOut = checkOut; }

    public int getNights() { return nights; }
    public void setNights(int nights) { this.nights = nights; }

    public List<VillaTypeDto> getCategories() { return categories; }
    public void setCategories(List<VillaTypeDto> categories) { this.categories = categories; }

    public Alternatives getAlternatives() { return alternatives; }
    public void setAlternatives(Alternatives alternatives) { this.alternatives = alternatives; }
}
