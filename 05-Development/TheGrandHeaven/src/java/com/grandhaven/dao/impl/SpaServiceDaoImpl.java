package com.grandhaven.dao.impl;

import com.grandhaven.dao.SpaServiceDao;
import com.grandhaven.model.SpaService;
import com.grandhaven.util.DbContext;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Implementation of SpaServiceDao.
 * 
 * Layer: DAO
 * Module: 1, 3
 * UC: UC04, UC11
 * BR: Không có
 * @author TheGrandHaven Team
 */
public class SpaServiceDaoImpl implements SpaServiceDao {

    private static final Logger LOGGER = Logger.getLogger(SpaServiceDaoImpl.class.getName());

    @Override
    // Đọc các bản ghi spa_service để Admin quản lý; chỉ trả danh mục dịch vụ.
    public List<SpaService> findAll() {
        List<SpaService> list = new ArrayList<>();
        String sql = "SELECT * FROM spa_service ORDER BY service_name ASC";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "UC04: could not load the spa services", e);
        }
        return list;
    }

    @Override
    public List<SpaService> getActiveServices() {
        List<SpaService> list = new ArrayList<>();
        String sql = "SELECT * FROM spa_service WHERE is_active = 1 ORDER BY service_name ASC";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "UC04: could not load the active spa services", e);
        }
        return list;
    }

    @Override
    public SpaService findById(int id) {
        String sql = "SELECT * FROM spa_service WHERE spa_service_id = ?";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "UC04: could not load the spa service", e);
        }
        return null;
    }

    @Override
    // Ghi dịch vụ mới vào spa_service; Service đã kiểm tra quy tắc nghiệp vụ trước khi gọi.
    public int insert(SpaService service) throws SQLException {
        String sql = "INSERT INTO spa_service (service_name, description, duration_minutes, price, category, image_path, is_active) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, service.getServiceName());
            ps.setString(2, service.getDescription());
            ps.setInt(3, service.getDurationMinutes());
            ps.setBigDecimal(4, service.getPrice());
            ps.setString(5, service.getCategory());
            ps.setString(6, service.getImagePath());
            ps.setBoolean(7, service.isActive());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return 0;
    }

    @Override
    // Cập nhật dịch vụ spa_service theo ID, không xóa lịch sử liên quan.
    public void update(SpaService service) throws SQLException {
        String sql = "UPDATE spa_service SET service_name = ?, description_en = CASE WHEN ISNULL(description, N'') = ISNULL(?, N'') THEN description_en ELSE NULL END, description = ?, duration_minutes = ?, " +
                     "price = ?, category = ?, image_path = ?, is_active = ? WHERE spa_service_id = ?";
        if (!service.isActive()) sql += " AND NOT EXISTS (SELECT 1 FROM spa_session ss WHERE ss.spa_service_id=spa_service.spa_service_id AND ss.session_status='Scheduled') AND NOT EXISTS (SELECT 1 FROM package_spa_inclusion psi JOIN booking b ON b.package_id=psi.package_id WHERE psi.spa_service_id=spa_service.spa_service_id AND b.booking_status IN ('Pending','Confirmed','Checked-In'))";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, service.getServiceName());
            ps.setString(2, service.getDescription());
            ps.setString(3, service.getDescription());
            ps.setInt(4, service.getDurationMinutes());
            ps.setBigDecimal(5, service.getPrice());
            ps.setString(6, service.getCategory());
            ps.setString(7, service.getImagePath());
            ps.setBoolean(8, service.isActive());
            ps.setInt(9, service.getSpaServiceId());
            if (ps.executeUpdate() == 0) throw new SQLException("This item has unfinished bookings or services and cannot be deactivated.");
        }
    }

    @Override
    public void toggleActive(int serviceId, boolean isActive) throws SQLException {
        String sql = "UPDATE spa_service SET is_active = ? WHERE spa_service_id = ?";
        if (!isActive) sql += " AND NOT EXISTS (SELECT 1 FROM spa_session ss WHERE ss.spa_service_id=spa_service.spa_service_id AND ss.session_status='Scheduled') AND NOT EXISTS (SELECT 1 FROM package_spa_inclusion psi JOIN booking b ON b.package_id=psi.package_id WHERE psi.spa_service_id=spa_service.spa_service_id AND b.booking_status IN ('Pending','Confirmed','Checked-In'))";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, isActive);
            ps.setInt(2, serviceId);
            if (ps.executeUpdate() == 0) throw new SQLException("This item has unfinished bookings or services and cannot be deactivated.");
        }
    }

    @Override
    // Đếm lịch trị liệu sắp tới để bảo vệ các lượt đã được đặt khi ngừng dịch vụ.
    public int countUpcomingSessions(int serviceId) throws SQLException {
        // ADR-M1-009 / Q-IMPACT-SPA: Check upcoming scheduled spa sessions
        String sql = "SELECT (SELECT COUNT(*) FROM spa_session WHERE spa_service_id = ? "
                + "AND session_status = 'Scheduled') + (SELECT COUNT(DISTINCT b.booking_id) "
                + "FROM booking b JOIN package_spa_inclusion psi ON psi.package_id=b.package_id "
                + "WHERE psi.spa_service_id = ? AND b.booking_status IN ('Pending','Confirmed','Checked-In'))";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, serviceId);
            ps.setInt(2, serviceId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    @Override
    public boolean existsByName(String name, int excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM spa_service WHERE service_name = ? AND spa_service_id <> ?";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name.trim());
            ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    private SpaService mapRow(ResultSet rs) throws SQLException {
        SpaService s = new SpaService();
        s.setSpaServiceId(rs.getInt("spa_service_id"));
        s.setServiceName(rs.getString("service_name"));
        s.setDescription(rs.getString("description"));
        s.setDurationMinutes(rs.getInt("duration_minutes"));
        s.setPrice(rs.getBigDecimal("price"));
        s.setCategory(rs.getString("category"));
        s.setImagePath(optionalString(rs, "image_path"));
        s.setActive(rs.getBoolean("is_active"));
        return s;
    }

    /**
     * Supports databases that have not yet run the additive UC04 image migration.
     * The existing spa services remain readable; image upload becomes available after migration.
     */
    private static String optionalString(ResultSet resultSet, String column) throws SQLException {
        ResultSetMetaData metadata = resultSet.getMetaData();
        for (int index = 1; index <= metadata.getColumnCount(); index++) {
            if (column.equalsIgnoreCase(metadata.getColumnLabel(index))
                    || column.equalsIgnoreCase(metadata.getColumnName(index))) {
                return resultSet.getString(column);
            }
        }
        return null;
    }
}
