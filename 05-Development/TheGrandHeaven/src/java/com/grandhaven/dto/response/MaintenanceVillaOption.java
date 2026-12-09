package com.grandhaven.dto.response;

/**
 * ============================================================================
 * DTO LỰA CHỌN PHÒNG VILLA TRONG BIỂU MẪU BẢO TRÌ (DATA TRANSFER OBJECT)
 * ============================================================================
 * Layer   : DTO Response
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC30 (Bảo trì cơ sở vật chất)
 * BR      : BR-10
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Đóng gói ID, số hiệu phòng và trạng thái hiện tại của Villa để đổ vào thẻ <select> trên giao diện web.
 * ============================================================================
 */
public final class MaintenanceVillaOption {
    private final int villaId;
    private final String villaNumber;
    private final String categoryName;
    private final String frontDeskStatus;
    private final String housekeepingStatus;

    public MaintenanceVillaOption(int villaId, String villaNumber, String categoryName,
            String frontDeskStatus, String housekeepingStatus) {
        this.villaId = villaId;
        this.villaNumber = villaNumber;
        this.categoryName = categoryName;
        this.frontDeskStatus = frontDeskStatus;
        this.housekeepingStatus = housekeepingStatus;
    }

    public int getVillaId() { return villaId; }
    public String getVillaNumber() { return villaNumber; }
    public String getCategoryName() { return categoryName; }
    public String getFrontDeskStatus() { return frontDeskStatus; }
    public String getHousekeepingStatus() { return housekeepingStatus; }
}
