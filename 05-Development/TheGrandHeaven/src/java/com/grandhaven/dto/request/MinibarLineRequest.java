package com.grandhaven.dto.request;

/**
 * ============================================================================
 * DTO DÒNG CHI TIẾT TIÊU DÙNG ĐỒ MINIBAR (DATA TRANSFER OBJECT)
 * ============================================================================
 * Layer   : DTO Request
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC29 (Ghi nhận đồ Minibar)
 * BR      : BR-07, Data BR #14
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Chứa ID vật phẩm (itemId) và số lượng khách đã sử dụng (quantity).
 * ============================================================================
 */
public final class MinibarLineRequest {
    private final String itemCode;
    private final int quantity;

    public MinibarLineRequest(String itemCode, int quantity) {
        this.itemCode = itemCode;
        this.quantity = quantity;
    }

    public String getItemCode() { return itemCode; }
    public int getQuantity() { return quantity; }
}
