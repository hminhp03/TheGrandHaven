package com.grandhaven.spa.support.dao;

import com.grandhaven.model.SpaService;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * SpaServiceDao — master data {@code spa_service} (TS §8.2).
 *
 * <p>Bản TẠM của Module 3 — Module 1 sở hữu.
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
 *       → [SpaServiceDao].findActiveById() / findAllActive() → DB (spa_service)
 *   SpaBookingEngine.cancel() → [SpaServiceDao].findById() → DB (spa_service)
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public interface SpaServiceDao {

    /**
     * Dịch vụ đang bán (giá + thời lượng hiện tại) trên connection của transaction đang chạy (UC11, UC15).
     *
     * @param conn         connection của transaction gọi tới
     * @param spaServiceId mã dịch vụ spa
     * @return dịch vụ, hoặc {@code null} nếu không có hoặc {@code is_active = 0}
     * @throws SQLException khi lỗi truy vấn database
     */
    SpaService findActiveById(Connection conn, int spaServiceId) throws SQLException;

    /**
     * Như {@link #findActiveById(Connection, int)}, tự mở connection (UC11, UC12).
     *
     * @param spaServiceId mã dịch vụ spa
     * @return dịch vụ, hoặc {@code null} nếu không có hoặc {@code is_active = 0}
     * @throws SQLException khi lỗi truy vấn database
     */
    SpaService findActiveById(int spaServiceId) throws SQLException;

    /**
     * Dịch vụ bất kể trạng thái bán — dùng lấy tên dịch vụ khi huỷ buổi cũ (AF11-2, UC15).
     *
     * @param conn         connection của transaction gọi tới
     * @param spaServiceId mã dịch vụ spa
     * @return dịch vụ, hoặc {@code null} nếu không tồn tại
     * @throws SQLException khi lỗi truy vấn database
     */
    SpaService findById(Connection conn, int spaServiceId) throws SQLException;

    /**
     * Toàn bộ dịch vụ đang bán, sắp theo loại rồi tên (catalog, UC11, UC15).
     *
     * @return danh sách dịch vụ đang bán; rỗng nếu không có
     * @throws SQLException khi lỗi truy vấn database
     */
    List<SpaService> findAllActive() throws SQLException;
}
