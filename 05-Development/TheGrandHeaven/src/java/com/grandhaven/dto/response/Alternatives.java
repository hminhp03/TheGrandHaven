package com.grandhaven.dto.response;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Alternative date suggestions and alternative villa categories when inventory is full.
 * 
 * Layer: DTO Response
 * Module: 2
 * UC: UC07 (AF07-1)
 * BR: L9
 * @author Phan Hải Minh
 */
public class Alternatives {
    private List<LocalDate> dates = new ArrayList<>();
    private List<VillaTypeDto> categories = new ArrayList<>();

    public Alternatives() {}

    public Alternatives(List<LocalDate> dates, List<VillaTypeDto> categories) {
        this.dates = dates != null ? dates : new ArrayList<>();
        this.categories = categories != null ? categories : new ArrayList<>();
    }

    public List<LocalDate> getDates() { return dates; }
    public void setDates(List<LocalDate> dates) { this.dates = dates; }

    public List<VillaTypeDto> getCategories() { return categories; }
    public void setCategories(List<VillaTypeDto> categories) { this.categories = categories; }
}
