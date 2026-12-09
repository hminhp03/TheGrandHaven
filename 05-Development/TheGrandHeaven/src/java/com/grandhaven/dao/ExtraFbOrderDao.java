package com.grandhaven.dao;

import com.grandhaven.dto.response.KitchenOrderRow;
import com.grandhaven.model.ExtraFbOrder;
import com.grandhaven.model.ExtraFbOrderItem;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * ExtraFbOrderDao — Bảng {@code extra_fb_order} + {@code extra_fb_order_item}. Module 4 sở hữu.
 *
 * <p>Layer:   DAO (interface)
 * <p>Module:  4 — Dietary F&amp;B Management
 * <p>UC:      UC19, UC17, UC18
 * <p>BR:      BR-03, BR-07
 * <p>Actor:   Guest, Chef
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 * @version 1.0
 */
public interface ExtraFbOrderDao {

    /** @return {@code extra_fb_order_id} vừa tạo */
    int insert(Connection conn, ExtraFbOrder order) throws SQLException;

    /**
     * UC19 — Ghi các món của đơn gọi thêm, cùng transaction với {@link #insert} (ADR-M4-002).
     *
     * @param conn           Connection của transaction do Service mở
     * @param extraFbOrderId đơn vừa tạo
     * @param items          món, số lượng và giá chốt lúc đặt (giá đọc từ DB, ADR-M4-004)
     * @throws SQLException nếu lỗi database
     */
    void insertItems(Connection conn, int extraFbOrderId, List<ExtraFbOrderItem> items) throws SQLException;

    /** Đơn chưa huỷ của tài khoản có ngày phục vụ = {@code date}. */
    List<ExtraFbOrder> findByGuestAndDate(int guestProfileId, LocalDate date) throws SQLException;

    /**
     * UC16, UC19 — Món của một đơn gọi thêm (để hiện trên màn Chọn món / Xác nhận).
     *
     * @param extraFbOrderId đơn gọi thêm
     * @return các dòng món, giữ giá lúc đặt
     * @throws SQLException nếu lỗi database
     */
    List<ExtraFbOrderItem> findItems(int extraFbOrderId) throws SQLException;

    /** Compare-and-set. */
    int updateStatus(Connection conn, int extraFbOrderId, String fromDbValue, String toDbValue) throws SQLException;

    /**
     * UC18 — Đọc và khoá (UPDLOCK) trạng thái đơn trước khi bếp đổi trạng thái.
     *
     * @param conn           Connection của transaction do Service mở
     * @param extraFbOrderId đơn gọi thêm
     * @return trạng thái hiện tại trong DB, {@code null} nếu không có đơn
     * @throws SQLException nếu lỗi database
     */
    String findStatusForUpdate(Connection conn, int extraFbOrderId) throws SQLException;

    /** Q-KROWS-EX. */
    List<KitchenOrderRow> findKitchenRowsByDate(LocalDate date) throws SQLException;

    /**
     * UC17 — Dòng món của một đơn gọi thêm cho màn chi tiết của bếp.
     *
     * <p>BR-03: chỉ mã đơn, số villa, món, ghi chú; không có tên khách.
     *
     * @param extraFbOrderId đơn gọi thêm
     * @return các dòng món của đơn (rỗng nếu không có)
     * @throws SQLException nếu lỗi database
     */
    List<KitchenOrderRow> findKitchenRowsByOrder(int extraFbOrderId) throws SQLException;
}
