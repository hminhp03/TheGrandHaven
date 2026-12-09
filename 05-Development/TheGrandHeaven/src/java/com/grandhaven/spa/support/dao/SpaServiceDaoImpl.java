package com.grandhaven.spa.support.dao;

import com.grandhaven.model.SpaService;
import com.grandhaven.util.DbContext;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * SpaServiceDaoImpl — bản TẠM của {@code SpaServiceDao} (Module 1, master data).
 *
 * <p>Layer:   DAO
 * <p>Module:  3 — Spa & Therapy Scheduling (hạ tầng tạm thay Module 1, xoá khi merge)
 * <p>UC:      UC11, UC12, UC15 (và catalog dịch vụ công khai — không gắn UC)
 * <p>BR:      Không có
 * <p>Actor:   Guest, Receptionist
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaSessionServiceImpl / ReceptionSpaServiceImpl / SpaAvailabilityServiceImpl / SpaCatalogServiceImpl
 *       / SpaBookingEngine → [SpaServiceDaoImpl] → DB (spa_service)
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public class SpaServiceDaoImpl implements SpaServiceDao {

    private static final String COLUMNS =
            "SELECT spa_service_id, service_name, description, description_en, duration_minutes, price, category, image_path, is_active "
            + "FROM spa_service ";

    @Override
    public SpaService findActiveById(Connection conn, int spaServiceId) throws SQLException {
        // UC11: chỉ dịch vụ đang bán — giá và thời lượng đọc tại thời điểm đặt
        try (PreparedStatement ps = conn.prepareStatement(COLUMNS.replace("FROM spa_service ", "FROM spa_service WITH (HOLDLOCK) ")
                + "WHERE spa_service_id = ? AND is_active = 1")) {
            ps.setInt(1, spaServiceId);
            return one(ps);
        }
    }

    @Override
    public SpaService findActiveById(int spaServiceId) throws SQLException {
        try (Connection conn = DbContext.getConnection()) {
            return findActiveById(conn, spaServiceId);
        }
    }

    @Override
    public SpaService findById(Connection conn, int spaServiceId) throws SQLException {
        // AF11-2: không lọc is_active — buổi cũ vẫn cần tên dịch vụ khi huỷ dù dịch vụ đã ngừng bán
        try (PreparedStatement ps = conn.prepareStatement(COLUMNS + "WHERE spa_service_id = ?")) {
            ps.setInt(1, spaServiceId);
            return one(ps);
        }
    }

    @Override
    public List<SpaService> findAllActive() throws SQLException {
        List<SpaService> out = new ArrayList<>();
        try (Connection conn = DbContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(
                        COLUMNS + "WHERE is_active = 1 ORDER BY category, service_name");
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                out.add(map(rs));
            }
        }
        return out;
    }

    private static SpaService one(PreparedStatement ps) throws SQLException {
        try (ResultSet rs = ps.executeQuery()) {
            return rs.next() ? map(rs) : null;
        }
    }

    private static SpaService map(ResultSet rs) throws SQLException {
        SpaService service = new SpaService(rs.getInt("spa_service_id"), rs.getString("service_name"),
                rs.getString("description"), rs.getInt("duration_minutes"), rs.getBigDecimal("price"),
                rs.getString("category"), rs.getBoolean("is_active"));
        service.setDescriptionEn(rs.getString("description_en"));
        service.setImagePath(rs.getString("image_path"));
        return service;
    }
}
