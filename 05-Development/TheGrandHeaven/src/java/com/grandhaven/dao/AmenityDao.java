package com.grandhaven.dao;

import com.grandhaven.model.Amenity;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * DAO truy vấn tiện nghi và tiện nghi theo loại villa để dựng danh mục/bộ lọc villa.
 *
 * <p>Layer: DAO
 * <p>Module: 1, 2
 * <p>UC: UC04, UC06, UC07
 * <p>BR: Không có
 * @author TheGrandHaven Team
 */
public interface AmenityDao {

    /** Lấy tiện nghi đang hoạt động cùng số loại villa đang bán có tiện nghi đó. */
    List<Amenity> findActiveWithUsage() throws SQLException;

    /** Lấy tiện nghi của từng loại villa kèm Included/Optional, ánh xạ theo villa_category_id. */
    Map<Integer, List<Amenity>> findAllByCategory() throws SQLException;
}
