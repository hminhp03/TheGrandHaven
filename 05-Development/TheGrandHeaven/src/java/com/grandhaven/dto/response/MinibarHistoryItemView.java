package com.grandhaven.dto.response;

/**
 * ============================================================================
 * DTO CHI TIẾT TỪNG VẬT PHẨM TIÊU DÙNG MINIBAR (DATA TRANSFER OBJECT)
 * ============================================================================
 * Layer   : DTO Response
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC29 (Ghi nhận đồ Minibar)
 * BR      : BR-07 (Đơn giá, số lượng và thành tiền)
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Chứa tên vật phẩm (Bia, nước ngọt, snack), số lượng tiêu thụ, đơn giá niêm yết và tổng tiền tính vào Folio.
 * ============================================================================
 */
public final class MinibarHistoryItemView {
    private final String itemCode;
    private final String itemName;
    private final String category;
    private final int quantity;

    public MinibarHistoryItemView(String itemCode, String itemName, String category, int quantity) {
        this.itemCode = itemCode;
        this.itemName = itemName;
        this.category = category;
        this.quantity = quantity;
    }

    public String getItemCode() { return itemCode; }
    public String getItemName() { return itemName; }
    public String getCategory() { return category; }
    public int getQuantity() { return quantity; }
}
