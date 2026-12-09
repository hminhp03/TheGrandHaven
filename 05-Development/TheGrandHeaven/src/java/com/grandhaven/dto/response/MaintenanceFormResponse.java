package com.grandhaven.dto.response;

/**
 * ============================================================================
 * DTO DỮ LIỆU KHỞI TẠO BIỂU MẪU BÁO CÁO BẢO TRÌ (DATA TRANSFER OBJECT)
 * ============================================================================
 * Layer   : DTO Response
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC30 (Báo cáo sự cố bảo trì)
 * BR      : BR-10 (Danh sách các Villa khả dụng để báo hỏng)
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Chứa danh sách các Villa và các danh mục thiết bị để nhân viên lựa chọn khi lập báo cáo sự cố.
 * ============================================================================
 */
public final class MaintenanceFormResponse {
    private final int villaId;
    private final String villaNumber;
    private final String categoryName;
    private final String frontDeskStatus;
    private final int openReportCount;

    public MaintenanceFormResponse(
            int villaId, String villaNumber, String categoryName,
            String frontDeskStatus, int openReportCount) {
        this.villaId = villaId;
        this.villaNumber = villaNumber;
        this.categoryName = categoryName;
        this.frontDeskStatus = frontDeskStatus;
        this.openReportCount = openReportCount;
    }

    public int getVillaId() { return villaId; }
    public String getVillaNumber() { return villaNumber; }
    public String getCategoryName() { return categoryName; }
    public String getFrontDeskStatus() { return frontDeskStatus; }
    public int getOpenReportCount() { return openReportCount; }
}
