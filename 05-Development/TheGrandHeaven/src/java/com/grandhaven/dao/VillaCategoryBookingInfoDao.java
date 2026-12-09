package com.grandhaven.dao;

import com.grandhaven.model.VillaCategoryBookingInfo;

import java.sql.SQLException;
import java.util.Map;

/**
 * DAO truy vấn nội dung "Chi tiết phòng" của mỗi loại villa trong luồng booking.
 *
 * <p>Layer: DAO
 * <p>Module: 2
 * <p>UC: UC07
 * <p>BR: Không có
 * @author TheGrandHaven Team
 */
public interface VillaCategoryBookingInfoDao {

    /** Lấy thông tin booking của mọi loại villa, ánh xạ theo villa_category_id. */
    Map<Integer, VillaCategoryBookingInfo> findAll() throws SQLException;
}
