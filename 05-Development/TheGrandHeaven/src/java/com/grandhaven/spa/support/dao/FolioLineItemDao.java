// Khai báo package để NetBeans xác định lớp này thuộc tầng nào.
package com.grandhaven.spa.support.dao;

// Nạp kiểu BigDecimal để dùng trong lớp này.
import java.math.BigDecimal;
// Nạp kiểu Connection để dùng trong lớp này.
import java.sql.Connection;
// Nạp kiểu SQLException để dùng trong lớp này.
import java.sql.SQLException;
// Nạp kiểu LocalDateTime để dùng trong lớp này.
import java.time.LocalDateTime;

/**
 * FolioLineItemDao — dòng phí folio, method chung đề xuất cho Module 5 sở hữu (TS §8.2, Q-CHARGE).
 *
 * <p>Module 3 chỉ INSERT. Bản TẠM của Module 3.
 *
 * <p>Layer:   DAO
 * <p>Module:  3 — Spa & Therapy Scheduling (hạ tầng tạm thay Module 1, xoá khi merge)
 * <p>UC:      UC11, UC15
 * <p>BR:      BR-07
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaBookingEngine.postCharge() / cancel() → [FolioLineItemDao].insertCharge() → DB (folio_line_item)
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public interface FolioLineItemDao {

    /**
     * Q-CHARGE: ghi một dòng phí (hoặc dòng hoàn phí số âm) vào folio của phòng (BR-07).
     *
     * @param conn         connection của transaction gọi tới (cùng transaction với thay đổi buổi spa)
     * @param folioId      folio {@code Open} đã khoá bằng {@link FolioDao#findOpenByRoomBookingForUpdate}
     * @param chargeType   loại phí ghi vào {@code charge_type}
     * @param description  mô tả dòng phí
     * @param amount       số tiền (âm khi hoàn phí)
     * @param chargeDate   thời điểm ghi phí
     * @param sourceModule module phát sinh phí
     * @return {@code line_item_id} vừa tạo
     * @throws SQLException khi lỗi truy vấn database hoặc không nhận được khoá sinh tự động
     */
    // Khai báo biến insertCharge để giữ dữ liệu trung gian của bước này.
    int insertCharge(Connection conn, int folioId, String chargeType, String description, BigDecimal amount,
            // Khai báo biến chargeDate để giữ dữ liệu trung gian của bước này.
            LocalDateTime chargeDate, String sourceModule) throws SQLException;
}
