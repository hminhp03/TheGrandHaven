package com.grandhaven.dao.impl;

import com.grandhaven.constant.ImpactLevel;
import com.grandhaven.constant.MaintenanceSeverity;
import com.grandhaven.constant.MaintenanceStatus;
import com.grandhaven.dao.MaintenanceReportDao;
import com.grandhaven.model.MaintenanceReport;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * ============================================================================
 * LỚP THỰC THI TRUY XUẤT DỮ LIỆU BẢO TRÌ SỰ CỐ (DAO IMPLEMENTATION)
 * ============================================================================
 * Layer   : DAO Implementation (Data Access Object)
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC27, UC29 (Báo cáo sự cố thiết bị và hàng đợi bảo trì)
 * BR      : BR-09 (Tự động khóa phòng theo mức độ nghiêm trọng), Data BR #9, #14
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Trực tiếp tương tác với hệ quản trị CSDL SQL Server qua JDBC.
 * - Áp dụng triệt để 100% PreparedStatement với tham số (?) để chống tấn công SQL Injection.
 * - KHÔNG chứa logic nghiệp vụ hay tính toán tiền bạc (tuân thủ nguyên tắc Single Responsibility).
 * - Sử dụng Connection được truyền từ Tầng Service để tham gia vào chu trình Transaction chung.
 * - Thực hiện ánh xạ dữ liệu hai chiều giữa ResultSet (SQL) và Model Entity (Java).
 * ============================================================================
 */
public class MaintenanceReportDaoImpl implements MaintenanceReportDao {

    /**
     * Đếm tổng số lượng sự cố chưa giải quyết (status <> 'Resolved') của một căn villa cụ thể.
     * Dùng để kiểm tra xem villa còn hỏng hóc nào khác không trước khi quyết định mở khóa phòng.
     */
    @Override
    public int countOpenByVilla(Connection connection, int villaId) throws SQLException {
        // Truy vấn đếm số lượng bản ghi chưa giải quyết
        String sql = "SELECT COUNT(*) FROM maintenance_report WHERE villa_id = ? "
                + "AND status <> N'Resolved'";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, villaId);
            try (ResultSet result = statement.executeQuery()) {
                result.next();
                return result.getInt(1);
            }
        }
    }

    /**
     * Lấy mã sự cố đầu tiên (nhỏ nhất) còn đang mở của căn phòng để phục vụ liên kết hiển thị.
     */
    @Override
    public Integer firstOpenReportId(Connection connection, int villaId) throws SQLException {
        String sql = "SELECT MIN(report_id) FROM maintenance_report "
                + "WHERE villa_id = ? AND status <> N'Resolved'";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, villaId);
            try (ResultSet result = statement.executeQuery()) {
                result.next();
                int id = result.getInt(1);
                return result.wasNull() ? null : id;
            }
        }
    }

    /**
     * BR-09: Tìm mức độ tác động khóa phòng cao nhất trong tất cả các sự cố đang mở của căn villa:
     * - OOO (Out of Order - rank 2): Mức cao nhất, phòng bị hư hại nặng không thể ở.
     * - OOS (Out of Service - rank 1): Mức trung bình, tạm dừng chức năng.
     * - Khác (rank 0): Không cần khóa phòng.
     */
    @Override
    public ImpactLevel maxOpenImpact(Connection connection, int villaId) throws SQLException {
        String sql = "SELECT MAX(CASE impact_level WHEN N'OOO' THEN 2 "
                + "WHEN N'OOS' THEN 1 ELSE 0 END) FROM maintenance_report "
                + "WHERE villa_id = ? AND status <> N'Resolved'";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, villaId);
            try (ResultSet result = statement.executeQuery()) {
                result.next();
                int rank = result.getInt(1);
                return result.wasNull() ? null : ImpactLevel.fromRank(rank);
            }
        }
    }

    /**
     * Kiểm tra xem căn phòng hiện tại có khách đang lưu trú thực tế hay không (trạng thái Checked-In).
     * Phục vụ quy tắc: Nếu khách đang ở trong phòng thì hoãn việc tự động đổi trạng thái phòng tại Lễ tân.
     */
    @Override
    public boolean hasCheckedInStay(Connection connection, int villaId) throws SQLException {
        String sql = "SELECT CASE WHEN EXISTS (SELECT 1 FROM room_booking "
                + "WHERE villa_id = ? AND status = N'Checked-In') THEN 1 ELSE 0 END";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, villaId);
            try (ResultSet result = statement.executeQuery()) {
                result.next();
                return result.getBoolean(1);
            }
        }
    }

    /**
     * Thêm mới một phiếu báo cáo sự cố bảo trì vào bảng maintenance_report.
     * Sử dụng Statement.RETURN_GENERATED_KEYS để lấy lại mã report_id tự tăng do SQL Server sinh ra.
     */
    @Override
    public int insert(
            Connection connection, int villaId, int accountId, String equipmentName,
            String description, MaintenanceSeverity severity, ImpactLevel impact,
            LocalDateTime reportedAt, boolean equipmentColumnAvailable) throws SQLException {
        String sql;
        // Kiểm tra tương thích schema: Hỗ trợ linh hoạt nếu CSDL có sẵn cột equipment_name riêng biệt
        if (equipmentColumnAvailable) {
            sql = "INSERT INTO maintenance_report "
                    + "(villa_id, reported_by_account_id, equipment_name, issue_description, severity, "
                    + "impact_level, reported_at, resolved_at, status) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, NULL, N'Reported')";
        } else {
            sql = "INSERT INTO maintenance_report "
                    + "(villa_id, reported_by_account_id, issue_description, severity, "
                    + "impact_level, reported_at, resolved_at, status) "
                    + "VALUES (?, ?, ?, ?, ?, ?, NULL, N'Reported')";
        }
        try (PreparedStatement statement = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, villaId);
            statement.setInt(2, accountId);
            if (equipmentColumnAvailable) {
                statement.setString(3, equipmentName);
                statement.setString(4, description);
                statement.setString(5, severity.toDbValue());
                statement.setString(6, impact.toDbValue());
                statement.setTimestamp(7, Timestamp.valueOf(reportedAt));
            } else {
                statement.setString(3, "[" + equipmentName + "] " + description);
                statement.setString(4, severity.toDbValue());
                statement.setString(5, impact.toDbValue());
                statement.setTimestamp(6, Timestamp.valueOf(reportedAt));
            }
            statement.executeUpdate();
            // Lấy lại khóa chính tự tăng (Identity) của bản ghi vừa chèn
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("Maintenance report insert returned no identity");
                }
                return keys.getInt(1);
            }
        }
    }

    /**
     * Tìm mã villa_id gắn liền với một mã phiếu reportId cụ thể
     */
    @Override
    public int findVillaId(int reportId) throws SQLException {
        String sql = "SELECT villa_id FROM maintenance_report WHERE report_id = ?";
        try (Connection connection = com.grandhaven.util.DbContext.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, reportId);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return 0;
                }
                return result.getInt("villa_id");
            }
        }
    }

    /**
     * Truy vấn thông tin chi tiết một phiếu bảo trì theo ID ở chế độ đọc thông thường
     */
    @Override
    public MaintenanceReport findById(int reportId, boolean maintenanceColumnsAvailable)
            throws SQLException {
        String sql = reportSelect(maintenanceColumnsAvailable, false)
                + " WHERE mr.report_id = ?";
        try (Connection connection = com.grandhaven.util.DbContext.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, reportId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? mapReport(result) : null;
            }
        }
    }

    /**
     * Truy vấn thông tin chi tiết phiếu bảo trì ở chế độ KHÓA CẬP NHẬT (Pessimistic Locking).
     * Dùng trong Transaction khi Kỹ thuật viên bắt đầu sửa hoặc nghiệm thu để tránh xung đột dữ liệu.
     */
    @Override
    public MaintenanceReport findByIdForUpdate(
            Connection connection, int reportId, boolean maintenanceColumnsAvailable)
            throws SQLException {
        String sql = reportSelect(maintenanceColumnsAvailable, true)
                + " WHERE mr.report_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, reportId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? mapReport(result) : null;
            }
        }
    }

    /**
     * Truy vấn danh sách hàng đợi các sự cố bảo trì:
     * - Sắp xếp ưu tiên: Sự cố khẩn cấp (Critical - 0) -> Sự cố nghiêm trọng (Major - 1) -> Sự cố nhẹ (Minor - 2).
     * - Sắp xếp thứ hai: Phiếu nào báo trước (reported_at cũ hơn) sẽ được ưu tiên sửa trước.
     * - Hỗ trợ lọc các phiếu đã giải quyết trong 7 ngày gần nhất.
     */
    @Override
    public List<MaintenanceReport> findQueue(
            boolean includeRecentResolved, LocalDateTime since,
            boolean maintenanceColumnsAvailable) throws SQLException {
        String sql = reportSelect(maintenanceColumnsAvailable, false)
                + " WHERE (mr.status <> N'Resolved' OR (? = 1 "
                + "AND (mr.reported_at >= ? OR mr.resolved_at >= ?))) "
                + "ORDER BY CASE mr.severity WHEN N'Critical' THEN 0 "
                + "WHEN N'Major' THEN 1 ELSE 2 END, mr.reported_at";
        try (Connection connection = com.grandhaven.util.DbContext.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBoolean(1, includeRecentResolved);
            statement.setTimestamp(2, Timestamp.valueOf(since));
            statement.setTimestamp(3, Timestamp.valueOf(since));
            try (ResultSet result = statement.executeQuery()) {
                List<MaintenanceReport> reports = new ArrayList<>();
                while (result.next()) {
                    reports.add(mapReport(result));
                }
                return reports;
            }
        }
    }

    private String reportSelect(boolean maintenanceColumnsAvailable, boolean lockReport) {
        String equipmentColumn = maintenanceColumnsAvailable
                ? "mr.equipment_name" : "CAST(NULL AS NVARCHAR(150)) AS equipment_name";
        String resolverIdColumn = maintenanceColumnsAvailable
                ? "mr.resolved_by_account_id" : "CAST(NULL AS INT) AS resolved_by_account_id";
        String resolutionNoteColumn = maintenanceColumnsAvailable
                ? "mr.resolution_note" : "CAST(NULL AS NVARCHAR(1000)) AS resolution_note";
        String resolverNameJoin = maintenanceColumnsAvailable
                ? "LEFT JOIN account res ON res.account_id = mr.resolved_by_account_id "
                : "LEFT JOIN account res ON 1 = 0 ";
        String hint = lockReport ? " WITH (UPDLOCK, HOLDLOCK, ROWLOCK)" : "";
        return "SELECT mr.report_id, mr.villa_id, v.villa_number, mr.reported_by_account_id, "
                + resolverIdColumn + ", " + equipmentColumn + ", mr.issue_description, "
                + resolutionNoteColumn + ", rep.full_name AS reporter_name, "
                + "res.full_name AS resolver_name, mr.severity, mr.impact_level, mr.status, "
                + "mr.reported_at, mr.resolved_at FROM maintenance_report mr" + hint + " "
                + "JOIN villa v ON v.villa_id = mr.villa_id "
                + "JOIN account rep ON rep.account_id = mr.reported_by_account_id "
                + resolverNameJoin;
    }

    private MaintenanceReport mapReport(ResultSet result) throws SQLException {
        MaintenanceReport report = new MaintenanceReport();
        report.setReportId(result.getInt("report_id"));
        report.setVillaId(result.getInt("villa_id"));
        report.setVillaNumber(result.getString("villa_number"));
        report.setReportedByAccountId(result.getInt("reported_by_account_id"));
        int resolverId = result.getInt("resolved_by_account_id");
        report.setResolvedByAccountId(result.wasNull() ? null : resolverId);
        report.setEquipmentName(result.getString("equipment_name"));
        report.setIssueDescription(result.getString("issue_description"));
        report.setResolutionNote(result.getString("resolution_note"));
        report.setReporterName(result.getString("reporter_name"));
        report.setResolverName(result.getString("resolver_name"));
        report.setSeverity(MaintenanceSeverity.fromDbValue(result.getString("severity")));
        report.setImpactLevel(ImpactLevel.fromDbValue(result.getString("impact_level")));
        report.setStatus(MaintenanceStatus.fromDbValue(result.getString("status")));
        report.setReportedAt(toLocalDateTime(result.getTimestamp("reported_at")));
        report.setResolvedAt(toLocalDateTime(result.getTimestamp("resolved_at")));
        return report;
    }

    private LocalDateTime toLocalDateTime(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toLocalDateTime();
    }

    @Override
    public int markInProgress(Connection connection, int reportId) throws SQLException {
        String sql = "UPDATE maintenance_report SET status = N'In Progress' "
                + "WHERE report_id = ? AND status = N'Reported'";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, reportId);
            return statement.executeUpdate();
        }
    }

    @Override
    public int resolve(
            Connection connection, int reportId, int accountId, String resolutionNote,
            LocalDateTime resolvedAt, boolean resolutionColumnsAvailable) throws SQLException {
        String sql = resolutionColumnsAvailable
                ? "UPDATE maintenance_report SET status = N'Resolved', resolved_at = ?, "
                        + "resolved_by_account_id = ?, resolution_note = ? "
                        + "WHERE report_id = ? AND status IN (N'Reported', N'In Progress')"
                : "UPDATE maintenance_report SET status = N'Resolved', resolved_at = ? "
                        + "WHERE report_id = ? AND status IN (N'Reported', N'In Progress')";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setTimestamp(1, Timestamp.valueOf(resolvedAt));
            if (resolutionColumnsAvailable) {
                statement.setInt(2, accountId);
                statement.setString(3, resolutionNote);
                statement.setInt(4, reportId);
            } else {
                statement.setInt(2, reportId);
            }
            return statement.executeUpdate();
        }
    }
}
