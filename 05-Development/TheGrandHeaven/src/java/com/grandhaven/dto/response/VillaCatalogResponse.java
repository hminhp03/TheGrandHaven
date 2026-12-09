package com.grandhaven.dto.response;

import com.grandhaven.model.Amenity;
import com.grandhaven.model.VillaCategory;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Kết quả tìm kiếm loại villa kèm dữ liệu cần thiết để dựng thanh bộ lọc.
 *
 * <p>Layer: DTO Response
 * <p>Module: 1, 2
 * <p>UC: UC04, UC06, UC07
 * <p>BR: Data BR #8
 * @author TheGrandHaven Team
 */
public class VillaCatalogResponse {
    private List<VillaCategory> categories = new ArrayList<>();
    private Map<Integer, List<Amenity>> amenitiesByCategory = new HashMap<>();
    private Map<Integer, Integer> villaCounts = new HashMap<>();
    /** Số villa còn cho kỳ lưu trú được yêu cầu; null nếu chưa nhập khoảng ngày. */
    private Map<Integer, Integer> availability;
    private int totalCategories;

    private List<Amenity> amenityOptions = new ArrayList<>();
    private BigDecimal lowestPrice;
    private BigDecimal highestPrice;
    private int maxGuests;
    private int maxBedrooms;

    public List<VillaCategory> getCategories() { return categories; }
    public void setCategories(List<VillaCategory> categories) { this.categories = categories; }

    public Map<Integer, List<Amenity>> getAmenitiesByCategory() { return amenitiesByCategory; }
    public void setAmenitiesByCategory(Map<Integer, List<Amenity>> amenitiesByCategory) {
        this.amenitiesByCategory = amenitiesByCategory;
    }

    public Map<Integer, Integer> getVillaCounts() { return villaCounts; }
    public void setVillaCounts(Map<Integer, Integer> villaCounts) { this.villaCounts = villaCounts; }

    public Map<Integer, Integer> getAvailability() { return availability; }
    public void setAvailability(Map<Integer, Integer> availability) { this.availability = availability; }

    public boolean isAvailabilityKnown() { return availability != null; }

    public int getTotalCategories() { return totalCategories; }
    public void setTotalCategories(int totalCategories) { this.totalCategories = totalCategories; }

    public List<Amenity> getAmenityOptions() { return amenityOptions; }
    public void setAmenityOptions(List<Amenity> amenityOptions) { this.amenityOptions = amenityOptions; }

    public BigDecimal getLowestPrice() { return lowestPrice; }
    public void setLowestPrice(BigDecimal lowestPrice) { this.lowestPrice = lowestPrice; }

    public BigDecimal getHighestPrice() { return highestPrice; }
    public void setHighestPrice(BigDecimal highestPrice) { this.highestPrice = highestPrice; }

    public int getMaxGuests() { return maxGuests; }
    public void setMaxGuests(int maxGuests) { this.maxGuests = maxGuests; }

    public int getMaxBedrooms() { return maxBedrooms; }
    public void setMaxBedrooms(int maxBedrooms) { this.maxBedrooms = maxBedrooms; }
}
