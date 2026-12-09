package com.grandhaven.model;

/**
 * Thực thể ánh xạ bảng [amenity]; {@code inclusion} được bổ sung khi đọc qua [villa_category_amenity],
 * còn {@code categoryCount} được tính khi danh mục tiện nghi dùng làm lựa chọn bộ lọc.
 *
 * <p>Layer: Model
 * <p>Module: 1, 2
 * <p>UC: UC04, UC06
 * <p>BR: Không có
 * @author TheGrandHaven Team
 */
public class Amenity {
    private int amenityId;
    private String amenityCode;
    private String amenityName;
    private String amenityGroup;
    private int displayOrder;
    private boolean active = true;
    private String inclusion;
    private int categoryCount;

    public Amenity() {}

    public int getAmenityId() { return amenityId; }
    public void setAmenityId(int amenityId) { this.amenityId = amenityId; }

    public String getAmenityCode() { return amenityCode; }
    public void setAmenityCode(String amenityCode) { this.amenityCode = amenityCode; }

    public String getAmenityName() { return amenityName; }
    public void setAmenityName(String amenityName) { this.amenityName = amenityName; }

    public String getAmenityGroup() { return amenityGroup; }
    public void setAmenityGroup(String amenityGroup) { this.amenityGroup = amenityGroup; }

    public int getDisplayOrder() { return displayOrder; }
    public void setDisplayOrder(int displayOrder) { this.displayOrder = displayOrder; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public String getInclusion() { return inclusion; }
    public void setInclusion(String inclusion) { this.inclusion = inclusion; }

    public int getCategoryCount() { return categoryCount; }
    public void setCategoryCount(int categoryCount) { this.categoryCount = categoryCount; }
}
