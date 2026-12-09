package com.grandhaven.spa.support.dao;

import com.grandhaven.model.TreatmentRoom;
import com.grandhaven.util.DbContext;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * TreatmentRoomDaoImpl — bản TẠM của {@code TreatmentRoomDao} (Module 1), câu Q-ROOMS — ADR-M3-004.
 *
 * <p>Layer:   DAO
 * <p>Module:  3 — Spa & Therapy Scheduling (hạ tầng tạm thay Module 1, xoá khi merge)
 * <p>UC:      UC11, UC12
 * <p>BR:      Không có
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaAvailabilityServiceImpl / SpaBookingEngine → [TreatmentRoomDaoImpl] → DB (treatment_room)
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public class TreatmentRoomDaoImpl implements TreatmentRoomDao {

    private static final String SQL_ROOMS =
            "SELECT treatment_room_id, room_name, room_type, status, capacity "
            + "FROM treatment_room "
            + "WHERE UPPER(room_type) = UPPER(?) AND status <> N'Maintenance' "
            + "ORDER BY treatment_room_id";

    @Override
    public List<TreatmentRoom> findSuitableByCategory(String category) throws SQLException {
        List<TreatmentRoom> out = new ArrayList<>();
        // UC12: chỉ phòng đúng loại dịch vụ và không ở trạng thái Maintenance (ADR-M3-004)
        try (Connection conn = DbContext.getConnection(); PreparedStatement ps = conn.prepareStatement(SQL_ROOMS)) {
            ps.setString(1, category);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(new TreatmentRoom(rs.getInt("treatment_room_id"), rs.getString("room_name"),
                            rs.getString("room_type"), rs.getString("status"), rs.getInt("capacity")));
                }
            }
        }
        return out;
    }
}
