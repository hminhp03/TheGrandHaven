package com.grandhaven.dao.impl;

import com.grandhaven.dao.AmenityDao;
import com.grandhaven.model.Amenity;
import com.grandhaven.util.DbContext;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Triển khai truy vấn tiện nghi và các loại villa có cung cấp tiện nghi đó.
 *
 * <p>Layer: DAO
 * <p>Module: 1, 2
 * <p>UC: UC04, UC06, UC07
 * <p>BR: Không có
 * @author TheGrandHaven Team
 */
public class AmenityDaoImpl implements AmenityDao {

    @Override
    public List<Amenity> findActiveWithUsage() throws SQLException {
        // Đếm số loại villa đang bán có từng tiện nghi để giao diện hiển thị bộ lọc phù hợp.
        String sql = """
            SELECT a.amenity_id, a.amenity_code, a.amenity_name, a.amenity_group,
                   a.display_order, a.is_active,
                   (SELECT COUNT(*) FROM villa_category_amenity vca
                    JOIN villa_category vc ON vc.villa_category_id = vca.villa_category_id
                    WHERE vca.amenity_id = a.amenity_id AND vc.is_active = 1) AS category_count
            FROM amenity a
            WHERE a.is_active = 1
            ORDER BY a.display_order, a.amenity_name
            """;
        List<Amenity> list = new ArrayList<>();
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Amenity amenity = map(rs);
                amenity.setCategoryCount(rs.getInt("category_count"));
                list.add(amenity);
            }
        }
        return list;
    }

    @Override
    public Map<Integer, List<Amenity>> findAllByCategory() throws SQLException {
        // Gom tiện nghi theo loại villa và giữ thông tin Included/Optional để dựng thẻ danh mục.
        String sql = """
            SELECT vca.villa_category_id, vca.inclusion,
                   a.amenity_id, a.amenity_code, a.amenity_name, a.amenity_group,
                   a.display_order, a.is_active
            FROM villa_category_amenity vca
            JOIN amenity a ON a.amenity_id = vca.amenity_id
            WHERE a.is_active = 1
            ORDER BY vca.villa_category_id, CASE vca.inclusion WHEN 'Included' THEN 0 ELSE 1 END,
                     a.display_order
            """;
        Map<Integer, List<Amenity>> result = new LinkedHashMap<>();
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Amenity amenity = map(rs);
                amenity.setInclusion(rs.getString("inclusion"));
                result.computeIfAbsent(rs.getInt("villa_category_id"), k -> new ArrayList<>()).add(amenity);
            }
        }
        return result;
    }

    private static Amenity map(ResultSet rs) throws SQLException {
        Amenity amenity = new Amenity();
        amenity.setAmenityId(rs.getInt("amenity_id"));
        amenity.setAmenityCode(rs.getString("amenity_code"));
        amenity.setAmenityName(rs.getString("amenity_name"));
        amenity.setAmenityGroup(rs.getString("amenity_group"));
        amenity.setDisplayOrder(rs.getInt("display_order"));
        amenity.setActive(rs.getBoolean("is_active"));
        return amenity;
    }
}
