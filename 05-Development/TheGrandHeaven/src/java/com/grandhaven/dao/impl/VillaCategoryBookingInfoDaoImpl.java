package com.grandhaven.dao.impl;

import com.grandhaven.dao.VillaCategoryBookingInfoDao;
import com.grandhaven.model.VillaCategoryBookingInfo;
import com.grandhaven.util.DbContext;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Truy vấn nội dung giới thiệu loại villa dùng trong bước xem chi tiết và đặt chỗ.
 *
 * <p>Layer: DAO
 * <p>Module: 2
 * <p>UC: UC07
 * <p>BR: Không có
 * @author TheGrandHaven Team
 */
public class VillaCategoryBookingInfoDaoImpl implements VillaCategoryBookingInfoDao {

    @Override
    public Map<Integer, VillaCategoryBookingInfo> findAll() throws SQLException {
        // Trả dữ liệu theo villa_category_id để giao diện lấy mô tả, giường, sức chứa và tiện nghi.
        String sql = """
            SELECT booking_info_id, villa_category_id, description, bed_summary, bedding, max_occupancy_text,
                   occupancy_notes, facilities, villa_benefits
            FROM villa_category_booking_info
            """;
        Map<Integer, VillaCategoryBookingInfo> infos = new LinkedHashMap<>();
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                VillaCategoryBookingInfo info = new VillaCategoryBookingInfo();
                info.setBookingInfoId(rs.getInt("booking_info_id"));
                info.setVillaCategoryId(rs.getInt("villa_category_id"));
                info.setDescription(rs.getString("description"));
                info.setBedSummary(rs.getString("bed_summary"));
                info.setBedding(rs.getString("bedding"));
                info.setMaxOccupancyText(rs.getString("max_occupancy_text"));
                info.setOccupancyNotes(rs.getString("occupancy_notes"));
                info.setFacilities(rs.getString("facilities"));
                info.setVillaBenefits(rs.getString("villa_benefits"));
                infos.put(info.getVillaCategoryId(), info);
            }
        }
        return infos;
    }
}
