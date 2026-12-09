package com.grandhaven.dto.request;

import com.grandhaven.constant.GarmentCategory;

/**
 * ============================================================================
 * DTO DÒNG CHI TIẾT ĐỒ GIẶT ỦI ĐƯỢC YÊU CẦU (DATA TRANSFER OBJECT)
 * ============================================================================
 * Layer   : DTO Request
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC28 (Dịch vụ Giặt ủi)
 * BR      : BR-07, Data BR #14
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Đại diện cho 1 dòng vật phẩm: Mã loại trang phục (Garment Category) và số lượng (Quantity).
 * ============================================================================
 */
public final class LaundryLineRequest {
    private final GarmentCategory category;
    private final int quantity;

    public LaundryLineRequest(GarmentCategory category, int quantity) {
        this.category = category;
        this.quantity = quantity;
    }

    public GarmentCategory getCategory() { return category; }
    public int getQuantity() { return quantity; }
}
