package com.grandhaven.model;

import com.grandhaven.constant.ImpactLevel;
import com.grandhaven.constant.MaintenanceSeverity;
import com.grandhaven.constant.MaintenanceStatus;
import java.time.LocalDateTime;

/**
 * ============================================================================
 * LỚP THỰC THỂ (ENTITY MODEL) - BÁO CÁO VÀ PHIẾU SỰ CỐ BẢO TRÌ VILLA
 * ============================================================================
 * Layer   : Model (Entity) - Ánh xạ bảng CSDL
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC29 (Báo cáo sự cố thiết bị và xử lý kỹ thuật)
 * BR      : BR-09 (Tự động khóa phòng OOO/OOS và tạo task dọn hậu bảo trì), Data BR #14
 * Bảng DB : maintenance_ticket / maintenance_report
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Lưu trữ toàn bộ vòng đời của một sự cố thiết bị tại resort: villa bị ảnh hưởng,
 *   vị trí hư hỏng, mức độ nghiêm trọng (Severity), loại tác động (ImpactLevel),
 *   ảnh chụp hiện trường (Evidence URL), nhân viên báo cáo và kỹ thuật viên tiếp nhận xử lý.
 * ============================================================================
 */
public class MaintenanceReport {
    private int reportId;
    private int villaId;
    private String villaNumber;
    private int reportedByAccountId;
    private Integer resolvedByAccountId;
    private String equipmentName;
    private String issueDescription;
    private String resolutionNote;
    private String reporterName;
    private String resolverName;
    private MaintenanceSeverity severity;
    private ImpactLevel impactLevel;
    private MaintenanceStatus status;
    private LocalDateTime reportedAt;
    private LocalDateTime resolvedAt;

    public int getReportId() { return reportId; }
    public void setReportId(int value) { reportId = value; }
    public int getVillaId() { return villaId; }
    public void setVillaId(int value) { villaId = value; }
    public String getVillaNumber() { return villaNumber; }
    public void setVillaNumber(String value) { villaNumber = value; }
    public int getReportedByAccountId() { return reportedByAccountId; }
    public void setReportedByAccountId(int value) { reportedByAccountId = value; }
    public Integer getResolvedByAccountId() { return resolvedByAccountId; }
    public void setResolvedByAccountId(Integer value) { resolvedByAccountId = value; }
    public String getEquipmentName() { return equipmentName; }
    public void setEquipmentName(String value) { equipmentName = value; }
    public String getIssueDescription() { return issueDescription; }
    public void setIssueDescription(String value) { issueDescription = value; }
    public String getResolutionNote() { return resolutionNote; }
    public void setResolutionNote(String value) { resolutionNote = value; }
    public String getReporterName() { return reporterName; }
    public void setReporterName(String value) { reporterName = value; }
    public String getResolverName() { return resolverName; }
    public void setResolverName(String value) { resolverName = value; }
    public MaintenanceSeverity getSeverity() { return severity; }
    public void setSeverity(MaintenanceSeverity value) { severity = value; }
    public ImpactLevel getImpactLevel() { return impactLevel; }
    public void setImpactLevel(ImpactLevel value) { impactLevel = value; }
    public MaintenanceStatus getStatus() { return status; }
    public void setStatus(MaintenanceStatus value) { status = value; }
    public LocalDateTime getReportedAt() { return reportedAt; }
    public void setReportedAt(LocalDateTime value) { reportedAt = value; }
    public LocalDateTime getResolvedAt() { return resolvedAt; }
    public void setResolvedAt(LocalDateTime value) { resolvedAt = value; }
}
