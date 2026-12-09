package com.grandhaven.spa.support.dao;

import com.grandhaven.dto.response.SpaInclusion;
import com.grandhaven.util.DbContext;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * RetreatPackageDaoImpl — bản TẠM của {@code RetreatPackageDao} (Module 1), câu Q-PKG, Q-INCL.
 *
 * <p>Layer:   DAO
 * <p>Module:  3 — Spa & Therapy Scheduling (hạ tầng tạm thay Module 1, xoá khi merge)
 * <p>UC:      UC11, UC15
 * <p>BR:      Không có
 * <p>Actor:   Guest, Receptionist
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaSessionServiceImpl / ReceptionSpaServiceImpl / SpaBookingEngine → [RetreatPackageDaoImpl]
 *       → DB (retreat_package, package_spa_inclusion, spa_service)
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public class RetreatPackageDaoImpl implements RetreatPackageDao {


    private static final String SQL_PKG = "SELECT included_spa_sessions FROM retreat_package WHERE package_id = ?";

    private static final String SQL_PKG_NAME = "SELECT package_name FROM retreat_package WHERE package_id = ?";

    private static final String SQL_INCL =
            "SELECT psi.spa_service_id, psi.quantity, psi.quantity_scope, psi.choice_group, psi.max_guests, ss.service_name, "
            + "ss.duration_minutes, ss.price, ss.category "
            + "FROM package_spa_inclusion psi "
            + "JOIN spa_service ss ON ss.spa_service_id = psi.spa_service_id "
            + "WHERE psi.package_id = ? AND ss.is_active = 1 "
            + "ORDER BY ss.service_name";

    @Override
    public int findIncludedSpaSessions(int packageId) throws SQLException {
        // UC11: hạn mức buổi spa đã bao gồm trong gói
        try (Connection conn = DbContext.getConnection(); PreparedStatement ps = conn.prepareStatement(SQL_PKG)) {
            ps.setInt(1, packageId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    @Override
    public String findPackageName(int packageId) throws SQLException {
        // UC11: tên gói hiện trên thẻ chọn phòng
        try (Connection conn = DbContext.getConnection(); PreparedStatement ps = conn.prepareStatement(SQL_PKG_NAME)) {
            ps.setInt(1, packageId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }

    @Override
    public List<SpaInclusion> findSpaInclusions(int packageId) throws SQLException {
        List<SpaInclusion> out = new ArrayList<>();
        // UC11: chỉ dịch vụ đang bán (is_active = 1) được tính vào gói
        try (Connection conn = DbContext.getConnection(); PreparedStatement ps = conn.prepareStatement(SQL_INCL)) {
            ps.setInt(1, packageId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(new SpaInclusion(rs.getInt("spa_service_id"), rs.getInt("quantity"),
                            rs.getString("service_name"), rs.getInt("duration_minutes"), rs.getBigDecimal("price"),
                            rs.getString("category"), rs.getString("quantity_scope"), rs.getString("choice_group"),
                            (Integer) rs.getObject("max_guests")));
                }
            }
        }
        return out;
    }
}
