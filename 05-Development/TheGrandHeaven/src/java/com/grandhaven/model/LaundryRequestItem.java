package com.grandhaven.model;

import com.grandhaven.constant.GarmentCategory;

/**
 * ============================================================================
 * LỚP THỰC THỂ (ENTITY MODEL) - CHI TIẾT TỪNG MÓN ĐỒ TRONG PHIẾU GIẶT LÀ
 * ============================================================================
 * Layer   : Model (Entity) - Ánh xạ bảng CSDL
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC30 (Tiếp nhận đồ giặt là)
 * BR      : BR-02 (Biểu giá niêm yết DB), BR-10 (Chống sửa giá tiền)
 * Bảng DB : laundry_request_item
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Lưu trữ chi tiết từng loại quần áo (GarmentCategory) và số lượng tương ứng trong phiếu giặt.
 * ============================================================================
 */
public class LaundryRequestItem {
    private int laundryItemId;
    private int laundryId;
    private GarmentCategory garmentCategory;
    private int quantity;

    public int getLaundryItemId() { return laundryItemId; }
    public void setLaundryItemId(int value) { laundryItemId = value; }
    public int getLaundryId() { return laundryId; }
    public void setLaundryId(int value) { laundryId = value; }
    public GarmentCategory getGarmentCategory() { return garmentCategory; }
    public void setGarmentCategory(GarmentCategory value) { garmentCategory = value; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int value) { quantity = value; }
}
