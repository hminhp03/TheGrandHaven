// Khai báo package để NetBeans xác định lớp này thuộc tầng nào.
package com.grandhaven.spa.support.dao;

// Nạp kiểu Connection để dùng trong lớp này.
import java.sql.Connection;
// Nạp kiểu SQLException để dùng trong lớp này.
import java.sql.SQLException;

/**
 * FolioDao — folio của phòng (TS §8.2, ADR-M3-006).
 *
 * <p>Bản TẠM của Module 3 — Module 5 sở hữu (DEP-M3-9).
 *
 * <p>Layer:   DAO
 * <p>Module:  3 — Spa & Therapy Scheduling (hạ tầng tạm thay Module 1, xoá khi merge)
 * <p>UC:      UC11, UC15
 * <p>BR:      BR-07
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaBookingEngine.postCharge() / cancel() → [FolioDao].findOpenByRoomBookingForUpdate() → DB (folio)
 *   ReceptionSpaServiceImpl.getStayPage() → [FolioDao].findOpenByRoomBooking() → DB (folio)
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public interface FolioDao {

    /**
     * Q-FOLIO: khoá UPDLOCK folio {@code Open} của phòng trong transaction đang chạy (BR-07).
     *
     * @param conn          connection của transaction gọi tới
     * @param roomBookingId mã {@code room_booking} cần ghi phí
     * @return {@code folio_id} của folio {@code Open}, hoặc {@code null} nếu phòng không có folio Open
     * @throws SQLException khi lỗi truy vấn database
     */
    Integer findOpenByRoomBookingForUpdate(Connection conn, int roomBookingId) throws SQLException;

    /**
     * Như {@link #findOpenByRoomBookingForUpdate} nhưng không khoá — chỉ để hiển thị trang lễ tân.
     *
     * @param roomBookingId mã {@code room_booking}
     * @return {@code folio_id} của folio {@code Open}, hoặc {@code null} nếu không có
     * @throws SQLException khi lỗi truy vấn database
     */
    Integer findOpenByRoomBooking(int roomBookingId) throws SQLException;
}
