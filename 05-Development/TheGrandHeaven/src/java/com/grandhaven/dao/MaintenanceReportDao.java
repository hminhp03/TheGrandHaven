package com.grandhaven.dao;

import com.grandhaven.constant.ImpactLevel;
import com.grandhaven.constant.MaintenanceSeverity;
import com.grandhaven.model.MaintenanceReport;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * ============================================================================
 * GIAO DIỆN QUẢN LÝ BÁO CÁO SỰ CỐ BẢO TRÌ (DATA ACCESS OBJECT)
 * ============================================================================
 * Layer   : DAO Interface
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC30 (Báo cáo và xử lý sự cố thiết bị)
 * BR      : BR-10 (Khoá phòng bảo trì & tự động tạo nhiệm vụ dọn phòng khi sửa xong)
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Quản lý phiếu sự cố kỹ thuật trong bảng 'maintenance_report'.
 * - Ghi nhận minh chứng hình ảnh (evidence_url), mức độ nghiêm trọng (Severity) và giải pháp khắc phục.
 * - Tác động trực tiếp đến trạng thái khóa phòng (FrontDeskStatus.OUT_OF_ORDER) trên hệ thống lễ tân.
 * ============================================================================
 */
public interface MaintenanceReportDao {
    int countOpenByVilla(Connection connection, int villaId) throws SQLException;
    Integer firstOpenReportId(Connection connection, int villaId) throws SQLException;
    ImpactLevel maxOpenImpact(Connection connection, int villaId) throws SQLException;
    boolean hasCheckedInStay(Connection connection, int villaId) throws SQLException;
    int insert(Connection connection, int villaId, int accountId, String equipmentName,
            String description, MaintenanceSeverity severity, ImpactLevel impact,
            LocalDateTime reportedAt, boolean equipmentColumnAvailable) throws SQLException;
    int findVillaId(int reportId) throws SQLException;
    MaintenanceReport findById(int reportId, boolean maintenanceColumnsAvailable) throws SQLException;
    MaintenanceReport findByIdForUpdate(
            Connection connection, int reportId, boolean maintenanceColumnsAvailable) throws SQLException;
    List<MaintenanceReport> findQueue(
            boolean includeRecentResolved, LocalDateTime since, boolean maintenanceColumnsAvailable)
            throws SQLException;
    int markInProgress(Connection connection, int reportId) throws SQLException;
    int resolve(Connection connection, int reportId, int accountId,
            String resolutionNote, LocalDateTime resolvedAt, boolean resolutionColumnsAvailable)
            throws SQLException;
}
