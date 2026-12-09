package com.grandhaven.spa.support.dao;

import com.grandhaven.model.TreatmentRoom;
import java.sql.SQLException;
import java.util.List;

/**
 * TreatmentRoomDao — master data {@code treatment_room} (TS §8.2, ADR-M3-004).
 *
 * <p>Bản TẠM của Module 3 — Module 1 sở hữu.
 *
 * <p>Layer:   DAO
 * <p>Module:  3 — Spa & Therapy Scheduling (hạ tầng tạm thay Module 1, xoá khi merge)
 * <p>UC:      UC11, UC12
 * <p>BR:      Không có
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaAvailabilityServiceImpl / SpaBookingEngine → [TreatmentRoomDao].findSuitableByCategory()
 *       → DB (treatment_room)
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public interface TreatmentRoomDao {

    /**
     * Q-ROOMS: phòng trị liệu phù hợp loại dịch vụ ({@code UPPER(room_type) = UPPER(category)}), khác
     * {@code Maintenance}, sắp theo id tăng dần (UC12, ADR-M3-004).
     *
     * @param category loại dịch vụ spa ({@code spa_service.category})
     * @return danh sách phòng phù hợp; rỗng nếu không có
     * @throws SQLException khi lỗi truy vấn database
     */
    List<TreatmentRoom> findSuitableByCategory(String category) throws SQLException;
}
