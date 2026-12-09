package com.grandhaven.model;

import java.math.BigDecimal;

/**
 * Thực thể ánh xạ bảng [villa_category], mô tả một loại villa được giới thiệu và bán đặt chỗ.
 *
 * Layer: Model
 * Module: 1, 2
 * UC: UC04, UC06, UC07
 * BR: Không có
 * @author Student 2
 */
public class VillaCategory {
    // PK sản phẩm villa; các ảnh, tiện nghi, mức giá gói và suất tồn kho đều tham chiếu khóa này.
    private int villaCategoryId;
    // Nội dung biên tập của catalog được ánh xạ từ các cột mô tả trong villa_category.
    private String categoryName;
    private String tagline;
    private int displayOrder;
    private String imagePath;
    private String description;
    private String viewType;
    private String bedConfiguration;
    // Thông số vật lý dùng để lọc và kiểm tra BR sức chứa trước khi đặt.
    private int bedroomCount;
    private Integer bathroomCount;
    private int areaSqm;
    private int maxOccupancy;
    // Giá gốc một đêm trước thuế/phí; giá khách nhìn thấy được PricingPolicy tính ở Service.
    private BigDecimal basePricePerNight;
    private String roomFeatures;
    private String perksBenefits;
    private String keyFacts;
    private boolean isActive;

    public VillaCategory() {
    }

    public int getVillaCategoryId() { return villaCategoryId; }
    public void setVillaCategoryId(int villaCategoryId) { this.villaCategoryId = villaCategoryId; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getTagline() { return tagline; }
    public void setTagline(String tagline) { this.tagline = tagline; }

    public int getDisplayOrder() { return displayOrder; }
    public void setDisplayOrder(int displayOrder) { this.displayOrder = displayOrder; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }


    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getViewType() { return viewType; }
    public void setViewType(String viewType) { this.viewType = viewType; }

    public String getBedConfiguration() { return bedConfiguration; }
    public void setBedConfiguration(String bedConfiguration) { this.bedConfiguration = bedConfiguration; }

    public int getBedroomCount() { return bedroomCount; }
    public void setBedroomCount(int bedroomCount) { this.bedroomCount = bedroomCount; }

    public Integer getBathroomCount() { return bathroomCount; }
    public void setBathroomCount(Integer bathroomCount) { this.bathroomCount = bathroomCount; }

    public int getAreaSqm() { return areaSqm; }
    public void setAreaSqm(int areaSqm) { this.areaSqm = areaSqm; }

    public int getMaxOccupancy() { return maxOccupancy; }
    public void setMaxOccupancy(int maxOccupancy) { this.maxOccupancy = maxOccupancy; }

    public BigDecimal getBasePricePerNight() { return basePricePerNight; }
    public void setBasePricePerNight(BigDecimal basePricePerNight) { this.basePricePerNight = basePricePerNight; }

    public String getRoomFeatures() { return roomFeatures; }
    public void setRoomFeatures(String roomFeatures) { this.roomFeatures = roomFeatures; }

    public String getPerksBenefits() { return perksBenefits; }
    public void setPerksBenefits(String perksBenefits) { this.perksBenefits = perksBenefits; }

    /** Tóm tắt một dòng dưới tên villa, gồm view, giường, diện tích và sức chứa. */
    public String getKeyFacts() { return keyFacts; }
    public void setKeyFacts(String keyFacts) { this.keyFacts = keyFacts; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean isActive) { this.isActive = isActive; }

    /** Giá mỗi đêm hiển thị cho khách, gồm giá gốc, thuế và phí dịch vụ; Service tính chứ không lưu ở bảng. */
    private BigDecimal grossPricePerNight;

    public BigDecimal getGrossPricePerNight() { return grossPricePerNight; }
    public void setGrossPricePerNight(BigDecimal grossPricePerNight) { this.grossPricePerNight = grossPricePerNight; }
}
