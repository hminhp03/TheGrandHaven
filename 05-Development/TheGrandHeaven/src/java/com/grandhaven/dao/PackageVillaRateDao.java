package com.grandhaven.dao;

import com.grandhaven.model.PackageVillaRate;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * DAO truy vấn mức giá của từng gói theo loại villa từ bảng {@code package_villa_rate}.
 *
 * <p>Layer: DAO
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú
 * <p>UC: UC06, UC07
 * <p>BR: ADR-M2-004
 * @author TheGrandHaven Team
 */
public interface PackageVillaRateDao {

    /** Lấy mọi mức giá theo ánh xạ package_id → villa_category_id → mức giá. */
    Map<Integer, Map<Integer, PackageVillaRate>> findAll() throws SQLException;

    /** Lấy tên loại villa mà từng gói được bán, ánh xạ theo package_id. */
    Map<Integer, List<String>> findVillaNames() throws SQLException;

    /** Lấy các mức giá của một gói, sắp xếp theo loại villa. */
    List<PackageVillaRate> findByPackage(int packageId) throws SQLException;
}
