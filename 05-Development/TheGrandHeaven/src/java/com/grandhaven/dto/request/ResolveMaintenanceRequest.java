package com.grandhaven.dto.request;

/**
 * ============================================================================
 * DTO YÊU CẦU XÁC NHẬN SỬA XONG SỰ CỐ BẢO TRÌ (DATA TRANSFER OBJECT)
 * ============================================================================
 * Layer   : DTO Request
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC30 (Giải quyết sự cố bảo trì)
 * BR      : BR-10 (Tự động mở khóa phòng và kích hoạt ca dọn dẹp)
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Đóng gói thông tin kết quả sửa chữa: reportId, giải pháp khắc phục (resolutionNote), chi phí linh kiện phát sinh (nếu có).
 * ============================================================================
 */
public final class ResolveMaintenanceRequest {
    private final int reportId;
    private final String resolutionNote;

    public ResolveMaintenanceRequest(int reportId, String resolutionNote) {
        this.reportId = reportId;
        this.resolutionNote = resolutionNote;
    }

    public int getReportId() { return reportId; }
    public String getResolutionNote() { return resolutionNote; }
}
