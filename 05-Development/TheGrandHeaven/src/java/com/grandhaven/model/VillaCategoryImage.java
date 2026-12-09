package com.grandhaven.model;

/**
 * Thực thể ánh xạ bảng [villa_category_image], lưu một ảnh của loại villa
 * (vai trò Highlight hiển thị dưới thông tin chính, Gallery thuộc bộ sưu tập ảnh).
 *
 * <p>Layer: Model
 * <p>Module: 1, 2
 * <p>UC: UC04, UC06
 * <p>BR: Không có
 * @author TheGrandHaven Team
 */
public class VillaCategoryImage {
    private int imageId;
    private int villaCategoryId;
    private String imagePath;
    private String imageRole;
    private int sortOrder;

    public VillaCategoryImage() {}

    public int getImageId() { return imageId; }
    public void setImageId(int imageId) { this.imageId = imageId; }

    public int getVillaCategoryId() { return villaCategoryId; }
    public void setVillaCategoryId(int villaCategoryId) { this.villaCategoryId = villaCategoryId; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    public String getImageRole() { return imageRole; }
    public void setImageRole(String imageRole) { this.imageRole = imageRole; }

    public int getSortOrder() { return sortOrder; }
    public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }
}
