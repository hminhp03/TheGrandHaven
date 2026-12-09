package com.grandhaven.dao.impl;

import com.grandhaven.dao.VillaCategoryImageDao;
import com.grandhaven.model.VillaCategoryImage;
import com.grandhaven.util.DbContext;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Triển khai truy vấn ảnh nổi bật và ảnh thư viện theo loại villa.
 *
 * <p>Layer: DAO
 * <p>Module: 1, 2
 * <p>UC: UC04, UC06
 * <p>BR: Không có
 * @author TheGrandHaven Team
 */
public class VillaCategoryImageDaoImpl implements VillaCategoryImageDao {

    @Override
    public List<VillaCategoryImage> findByCategory(int villaCategoryId) throws SQLException {
        // Ảnh phụ thuộc villa_category_id; thứ tự role/sort_order bảo đảm highlight và gallery render ổn định.
        // Lấy ảnh theo thứ tự vai trò/sắp xếp để Controller dựng đúng băng chuyền và bộ sưu tập.
        String sql = """
            SELECT image_id, villa_category_id, image_path, image_role, sort_order
            FROM villa_category_image
            WHERE villa_category_id = ?
            ORDER BY image_role, sort_order
            """;
        List<VillaCategoryImage> images = new ArrayList<>();
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, villaCategoryId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    VillaCategoryImage image = new VillaCategoryImage();
                    image.setImageId(rs.getInt("image_id"));
                    image.setVillaCategoryId(rs.getInt("villa_category_id"));
                    image.setImagePath(rs.getString("image_path"));
                    image.setImageRole(rs.getString("image_role"));
                    image.setSortOrder(rs.getInt("sort_order"));
                    images.add(image);
                }
            }
        }
        return images;
    }
}
