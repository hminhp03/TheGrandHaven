package com.grandhaven.model;

import java.math.BigDecimal;

/**
 * Entity mapping table [spa_service] in resort.sql.
 * 
 * Layer: Model
 * Module: 1, 3 (Module 3 thêm descriptionEn và constructor 7 tham số, không đổi phần cũ)
 * UC: UC04, UC11
 * BR: Không có
 * @author TheGrandHaven Team
 */
public class SpaService {
    private int spaServiceId;
    private String serviceName;
    private String description;
    /** Mô tả tiếng Anh ({@code spa_service.description_en}); {@code null} → dùng bản tiếng Việt (Module 3). */
    private String descriptionEn;
    private int durationMinutes;
    private BigDecimal price;
    private String category;
    private String imagePath;
    private boolean active;

    public SpaService() {}

    public SpaService(int spaServiceId, String serviceName, String description, int durationMinutes,
            BigDecimal price, String category, boolean active) {
        this.spaServiceId = spaServiceId;
        this.serviceName = serviceName;
        this.description = description;
        this.durationMinutes = durationMinutes;
        this.price = price;
        this.category = category;
        this.active = active;
    }

    public int getSpaServiceId() { return spaServiceId; }
    public void setSpaServiceId(int spaServiceId) { this.spaServiceId = spaServiceId; }

    public String getServiceName() { return serviceName; }
    public void setServiceName(String serviceName) { this.serviceName = serviceName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getDescriptionEn() { return descriptionEn; }
    public void setDescriptionEn(String descriptionEn) { this.descriptionEn = descriptionEn; }

    public int getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(int durationMinutes) { this.durationMinutes = durationMinutes; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
