package com.grandhaven.dao.impl;

import com.grandhaven.dao.HousekeepingSchemaDao;
import com.grandhaven.util.DbContext;
import com.grandhaven.util.HousekeepingCapabilities;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * ============================================================================
 * LỚP KIỂM TRA TƯƠNG THÍCH SCHEMA VÀ TÍNH NĂNG CƠ SỞ DỮ LIỆU (DAO IMPLEMENTATION)
 * ============================================================================
 * Layer   : DAO Implementation (Data Access Object)
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC26, UC28, UC29, UC30
 * Bảng DB : INFORMATION_SCHEMA.COLUMNS, sys.tables
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Thăm dò (probe) các cột và bảng mở rộng trong CSDL resort.sql để kích hoạt tính năng động:
 *   Kiểm tra sự tồn tại của các bảng ancillary_item, minibar_consumption, laundry_request...
 *   giúp mã nguồn hoạt động an toàn kể cả khi database ở các phiên bản migration khác nhau.
 * ============================================================================
 */
public class HousekeepingSchemaDaoImpl implements HousekeepingSchemaDao {
    @Override
    public HousekeepingCapabilities probe() throws SQLException {
        try (Connection connection = DbContext.getConnection()) {
            boolean ancillary = hasTable(connection, "ancillary_item")
                    && hasColumn(connection, "minibar_consumption", "billing_status")
                    && hasTable(connection, "laundry_request_item")
                    && hasColumn(connection, "laundry_request", "submission_id");
            boolean spa = hasTable(connection, "treatment_room")
                    && hasTable(connection, "spa_session")
                    && hasColumn(connection, "treatment_room", "treatment_room_id")
                    && hasColumn(connection, "treatment_room", "room_name")
                    && hasColumn(connection, "treatment_room", "room_type")
                    && hasColumn(connection, "treatment_room", "status")
                    && hasColumn(connection, "spa_session", "treatment_room_id")
                    && hasColumn(connection, "spa_session", "start_time")
                    && hasColumn(connection, "spa_session", "end_time")
                    && hasColumn(connection, "spa_session", "session_status")
                    && hasColumn(connection, "cleaning_task", "treatment_room_id")
                    && hasColumn(connection, "cleaning_task", "completed_at")
                    && hasIndex(connection, "UX_cleaning_open_room");
            boolean maintenance = hasColumn(connection, "maintenance_report", "equipment_name")
                    && hasColumn(connection, "maintenance_report", "resolved_by_account_id")
                    && hasColumn(connection, "maintenance_report", "resolution_note");
            return new HousekeepingCapabilities(ancillary, spa, maintenance);
        }
    }

    private boolean hasTable(Connection connection, String tableName) throws SQLException {
        String sql = "SELECT CASE WHEN EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.TABLES "
                + "WHERE TABLE_SCHEMA = N'dbo' AND TABLE_NAME = ?) THEN 1 ELSE 0 END";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, tableName);
            try (ResultSet result = statement.executeQuery()) {
                result.next();
                return result.getBoolean(1);
            }
        }
    }

    private boolean hasColumn(Connection connection, String tableName, String columnName)
            throws SQLException {
        String sql = "SELECT CASE WHEN EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS "
                + "WHERE TABLE_SCHEMA = N'dbo' AND TABLE_NAME = ? AND COLUMN_NAME = ?) "
                + "THEN 1 ELSE 0 END";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, tableName);
            statement.setString(2, columnName);
            try (ResultSet result = statement.executeQuery()) {
                result.next();
                return result.getBoolean(1);
            }
        }
    }

    private boolean hasIndex(Connection connection, String indexName) throws SQLException {
        String sql = "SELECT CASE WHEN EXISTS (SELECT 1 FROM sys.indexes "
                + "WHERE object_id = OBJECT_ID(N'dbo.cleaning_task') AND name = ?) "
                + "THEN 1 ELSE 0 END";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, indexName);
            try (ResultSet result = statement.executeQuery()) {
                result.next();
                return result.getBoolean(1);
            }
        }
    }
}
