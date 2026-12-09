package com.grandhaven.spa.support.dao;

import com.grandhaven.dto.response.SpaInclusion;
import java.sql.SQLException;
import java.util.List;

/**
 * RetreatPackageDao — gói nghỉ dưỡng và {@code package_spa_inclusion} (TS §8.2).
 *
 * <p>Bản TẠM của Module 3 — Module 1 sở hữu.
 *
 * <p>Layer:   DAO
 * <p>Module:  3 — Spa & Therapy Scheduling (hạ tầng tạm thay Module 1, xoá khi merge)
 * <p>UC:      UC11, UC15
 * <p>BR:      Không có
 * <p>Actor:   Guest, Receptionist
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaSessionServiceImpl / ReceptionSpaServiceImpl / SpaBookingEngine
 *       → [RetreatPackageDao].findIncludedSpaSessions() / findSpaInclusions()
 *       → DB (retreat_package, package_spa_inclusion, spa_service)
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public interface RetreatPackageDao {


    /**
     * Q-PKG: tổng số buổi spa đã bao gồm trong gói nghỉ dưỡng (UC11).
     *
     * @param packageId mã gói nghỉ dưỡng của đặt phòng
     * @return {@code included_spa_sessions}, hoặc {@code 0} nếu không tìm thấy gói
     * @throws SQLException khi lỗi truy vấn database
     */
    int findIncludedSpaSessions(int packageId) throws SQLException;

    /**
     * Q-INCL: danh sách dịch vụ spa đang bán được bao gồm trong gói, kèm số lượng (UC11).
     *
     * @param packageId mã gói nghỉ dưỡng của đặt phòng
     * @return danh sách dịch vụ trong gói, sắp theo tên dịch vụ; rỗng nếu không có
     * @throws SQLException khi lỗi truy vấn database
     */
    List<SpaInclusion> findSpaInclusions(int packageId) throws SQLException;

    /**
     * Tên gói nghỉ dưỡng — hiện trên thẻ chọn phòng để khách phân biệt các đặt phòng (UC11).
     *
     * <p>Mặc định {@code null} để bản giả trong test cũ vẫn chạy; bản thật ghi đè.
     *
     * @param packageId mã gói nghỉ dưỡng của đặt phòng
     * @return {@code package_name}, hoặc {@code null} nếu không tìm thấy
     * @throws SQLException khi lỗi truy vấn database
     */
    default String findPackageName(int packageId) throws SQLException {
        return null;
    }
}
