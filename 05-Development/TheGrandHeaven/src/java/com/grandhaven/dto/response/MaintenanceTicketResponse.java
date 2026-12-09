package com.grandhaven.dto.response;

import com.grandhaven.constant.ImpactLevel;
import com.grandhaven.constant.MaintenanceSeverity;
import com.grandhaven.constant.MaintenanceStatus;
import java.time.LocalDateTime;

/**
 * ============================================================================
 * DTO CHI TIẾT PHIẾU BẢO TRÌ SỰ CỐ (DATA TRANSFER OBJECT)
 * ============================================================================
 * Layer   : DTO Response
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC30 (Bảo trì cơ sở vật chất)
 * BR      : BR-10 (Theo dõi tiến độ sửa chữa thiết bị)
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Hiển thị chi tiết sự cố: Mã phiếu, phòng bị ảnh hưởng, mô tả hỏng hóc, mức độ nghiêm trọng, ảnh minh chứng.
 * ============================================================================
 */
public final class MaintenanceTicketResponse {
    private int reportId;
    private int villaId;
    private String villaNumber;
    private String equipmentName;
    private String description;
    private MaintenanceSeverity severity;
    private ImpactLevel impact;
    private MaintenanceStatus status;
    private LocalDateTime reportedAt;
    private LocalDateTime resolvedAt;
    private String reporterName;
    private String resolverName;
    private String resolutionNote;
    private String lockOutcome;
    private boolean arrivalAffected;
    private boolean guestInVilla;

    public int getReportId() { return reportId; }
    public void setReportId(int value) { reportId = value; }
    public int getVillaId() { return villaId; }
    public void setVillaId(int value) { villaId = value; }
    public String getVillaNumber() { return villaNumber; }
    public void setVillaNumber(String value) { villaNumber = value; }
    public String getEquipmentName() { return equipmentName; }
    public void setEquipmentName(String value) { equipmentName = value; }
    public String getDescription() { return description; }
    public void setDescription(String value) { description = value; }
    public MaintenanceSeverity getSeverity() { return severity; }
    public void setSeverity(MaintenanceSeverity value) { severity = value; }
    public ImpactLevel getImpact() { return impact; }
    public void setImpact(ImpactLevel value) { impact = value; }
    public MaintenanceStatus getStatus() { return status; }
    public void setStatus(MaintenanceStatus value) { status = value; }
    public LocalDateTime getReportedAt() { return reportedAt; }
    public void setReportedAt(LocalDateTime value) { reportedAt = value; }
    public LocalDateTime getResolvedAt() { return resolvedAt; }
    public void setResolvedAt(LocalDateTime value) { resolvedAt = value; }
    public String getReporterName() { return reporterName; }
    public void setReporterName(String value) { reporterName = value; }
    public String getResolverName() { return resolverName; }
    public void setResolverName(String value) { resolverName = value; }
    public String getResolutionNote() { return resolutionNote; }
    public void setResolutionNote(String value) { resolutionNote = value; }
    public String getLockOutcome() { return lockOutcome; }
    public void setLockOutcome(String value) { lockOutcome = value; }
    public boolean isArrivalAffected() { return arrivalAffected; }
    public void setArrivalAffected(boolean value) { arrivalAffected = value; }
    public boolean isGuestInVilla() { return guestInVilla; }
    public void setGuestInVilla(boolean value) { guestInVilla = value; }

    public String getFormattedResolvedAt() {
        if (resolvedAt == null) return "-";
        return resolvedAt.format(java.time.format.DateTimeFormatter.ofPattern("HH:mm - dd/MM/yyyy"));
    }

    public String getFormattedReportedAt() {
        if (reportedAt == null) return "-";
        return reportedAt.format(java.time.format.DateTimeFormatter.ofPattern("HH:mm - dd/MM/yyyy"));
    }
}
