package com.grandhaven.model;

/**
 * Thực thể ánh xạ bảng [villa_category_booking_info], cung cấp nội dung "Chi tiết phòng" trong luồng đặt villa.
 *
 * <p>Layer: Model
 * <p>Module: 2
 * <p>UC: UC07
 * <p>BR: Không có
 * @author TheGrandHaven Team
 */
public class VillaCategoryBookingInfo {
    private int bookingInfoId;
    private int villaCategoryId;
    private String description;
    private String bedSummary;
    private String bedding;
    private String maxOccupancyText;
    private String occupancyNotes;
    private String facilities;
    private String villaBenefits;

    public VillaCategoryBookingInfo() {}

    public int getBookingInfoId() { return bookingInfoId; }
    public void setBookingInfoId(int bookingInfoId) { this.bookingInfoId = bookingInfoId; }

    public int getVillaCategoryId() { return villaCategoryId; }
    public void setVillaCategoryId(int villaCategoryId) { this.villaCategoryId = villaCategoryId; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    /** Dòng tóm tắt thứ ba dưới tên villa, ví dụ "1 giường King-size". */
    public String getBedSummary() { return bedSummary; }
    public void setBedSummary(String bedSummary) { this.bedSummary = bedSummary; }

    /** Mô tả giường ngủ, mỗi mục trên một dòng. */
    public String getBedding() { return bedding; }
    public void setBedding(String bedding) { this.bedding = bedding; }

    public String getMaxOccupancyText() { return maxOccupancyText; }
    public void setMaxOccupancyText(String maxOccupancyText) { this.maxOccupancyText = maxOccupancyText; }

    /** Quy định trẻ em và giường phụ, mỗi mục trên một dòng. */
    public String getOccupancyNotes() { return occupancyNotes; }
    public void setOccupancyNotes(String occupancyNotes) { this.occupancyNotes = occupancyNotes; }

    /** Tiện nghi trong phòng, mỗi mục trên một dòng. */
    public String getFacilities() { return facilities; }
    public void setFacilities(String facilities) { this.facilities = facilities; }

    /** Quyền lợi gắn với loại villa và áp dụng cho mọi gói, mỗi mục trên một dòng. */
    public String getVillaBenefits() { return villaBenefits; }
    public void setVillaBenefits(String villaBenefits) { this.villaBenefits = villaBenefits; }
}
