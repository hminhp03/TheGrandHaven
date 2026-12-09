package com.grandhaven.dto.response;

import com.grandhaven.model.Amenity;
import com.grandhaven.model.VillaCategory;
import com.grandhaven.model.VillaCategoryBookingInfo;
import com.grandhaven.util.TextLines;

import java.math.BigDecimal;
import java.util.List;

/**
 * Một loại villa cùng các mức giá (Bed and Breakfast và retreat) khách có thể đặt cho kỳ lưu trú đã chọn.
 * Tất cả giá hiển thị đã bao gồm thuế và phí dịch vụ.
 *
 * <p>Layer: DTO Response
 * <p>Module: 2
 * <p>UC: UC07
 * <p>BR: Data BR #8
 *
 * @author TheGrandHaven Team
 */
public class RoomOptionResponse {
    private final int villaCategoryId;
    private final String categoryName;
    private final String description;
    private final int maxOccupancy;
    private final int bedroomCount;
    private final int areaSqm;
    private final String viewType;
    private final List<Amenity> amenityTags;
    private final BigDecimal nightlyRate;
    private final BigDecimal baseNetPrice;
    private final int availableCount;
    private final List<RateOptionResponse> rates;
    private final List<RateOptionResponse> extendRates;
    private final VillaCategoryBookingInfo bookingInfo;
    private final List<String> images;

    public RoomOptionResponse(VillaCategory category, List<Amenity> amenityTags,
                              int availableCount, List<RateOptionResponse> rates,
                              List<RateOptionResponse> extendRates,
                              VillaCategoryBookingInfo bookingInfo, List<String> images) {
        this.villaCategoryId = category.getVillaCategoryId();
        this.categoryName = category.getCategoryName();
        this.description = category.getDescription();
        this.maxOccupancy = category.getMaxOccupancy();
        this.bedroomCount = category.getBedroomCount();
        this.areaSqm = category.getAreaSqm();
        this.viewType = category.getViewType();
        this.amenityTags = amenityTags;
        this.nightlyRate = category.getGrossPricePerNight();
        this.baseNetPrice = category.getBasePricePerNight();
        this.availableCount = availableCount;
        this.rates = rates;
        this.extendRates = extendRates;
        this.bookingInfo = bookingInfo;
        this.images = images;
    }

    public int getVillaCategoryId() { return villaCategoryId; }
    public String getCategoryName() { return categoryName; }
    public int getBedroomCount() { return bedroomCount; }
    public int getAreaSqm() { return areaSqm; }
    public String getViewType() { return viewType; }
    /** Nhãn tiện nghi của loại villa, phân biệt Included và Optional để lọc. */
    public List<Amenity> getAmenityTags() { return amenityTags; }
    public int getMaxOccupancy() { return maxOccupancy; }
    /** Giá Bed and Breakfast mỗi villa mỗi đêm, chưa gồm thuế/phí; dùng làm giá khởi điểm của chi tiết villa. */
    public BigDecimal getBaseNetPrice() { return baseNetPrice; }
    /** Giá mỗi đêm đã gồm thuế và phí dịch vụ. */
    public BigDecimal getNightlyRate() { return nightlyRate; }
    public int getAvailableCount() { return availableCount; }
    /** Rate đặt được ngay với khoảng ngày đã chọn. */
    public List<RateOptionResponse> getRates() { return rates; }
    /** Gói cần ở lâu hơn: gợi ý "extend your stay". */
    public List<RateOptionResponse> getExtendRates() { return extendRates; }
    public VillaCategoryBookingInfo getBookingInfo() { return bookingInfo; }
    /** Ảnh đại diện và ảnh nổi bật hiển thị trong băng chuyền thẻ villa. */
    public List<String> getImages() { return images; }

    /** Mô tả phòng: ưu tiên nội dung dành cho booking, nếu thiếu thì dùng mô tả tổng quan villa. */
    public List<String> getDescriptionLines() {
        List<String> lines = bookingInfo == null ? List.of() : TextLines.split(bookingInfo.getDescription());
        return lines.isEmpty() ? TextLines.split(description) : lines;
    }

    /** Danh sách tiện nghi của villa. */
    public List<String> getFeatureLines() {
        return bookingInfo == null ? List.of() : TextLines.split(bookingInfo.getFacilities());
    }

    /** Mô tả loại giường dùng ở phần chi tiết phòng. */
    public List<String> getBeddingLines() {
        return bookingInfo == null ? List.of() : TextLines.split(bookingInfo.getBedding());
    }

    /** Quy định trẻ em và giường phụ dưới mục sức chứa tối đa. */
    public List<String> getOccupancyPoints() {
        return bookingInfo == null ? List.of() : TextLines.split(bookingInfo.getOccupancyNotes());
    }

    /** Tóm tắt bố trí giường/phòng ngủ hiển thị dưới tên loại villa. */
    public String getBedSummary() {
        if (bookingInfo != null && bookingInfo.getBedSummary() != null && !bookingInfo.getBedSummary().isBlank()) {
            return bookingInfo.getBedSummary();
        }
        return bedroomCount + (bedroomCount == 1 ? " bedroom" : " bedrooms");
    }

    /** Tổng giá thấp nhất của các lựa chọn đã gồm thuế/phí; null nếu không có mức giá phù hợp. */
    public BigDecimal getStartingFrom() {
        return rates.stream().map(RateOptionResponse::getTotal).min(BigDecimal::compareTo).orElse(null);
    }
}
