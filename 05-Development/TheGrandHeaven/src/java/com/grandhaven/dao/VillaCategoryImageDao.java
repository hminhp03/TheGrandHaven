package com.grandhaven.dao;

import com.grandhaven.model.VillaCategoryImage;

import java.sql.SQLException;
import java.util.List;

/**
 * DAO truy vấn ảnh chi tiết loại villa cho UC06.
 *
 * <p>Layer: DAO
 * <p>Module: 1, 2
 * <p>UC: UC04, UC06
 * <p>BR: Không có
 * @author TheGrandHaven Team
 */
public interface VillaCategoryImageDao {

    /** Lấy ảnh của một loại villa, sắp xếp theo vai trò rồi đến sort_order. */
    List<VillaCategoryImage> findByCategory(int villaCategoryId) throws SQLException;
}
