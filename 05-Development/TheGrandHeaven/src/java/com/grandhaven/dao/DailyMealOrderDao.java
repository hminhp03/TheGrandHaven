package com.grandhaven.dao;

import com.grandhaven.constant.MealTime;
import com.grandhaven.dto.response.KitchenOrderRow;
import com.grandhaven.model.DailyMealOrder;
import com.grandhaven.model.MealOrderItem;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * DailyMealOrderDao — Bảng {@code daily_meal_order} + {@code meal_order_item}. Module 4 sở hữu.
 *
 * <p>Layer:   DAO (interface)
 * <p>Module:  4 — Dietary F&amp;B Management
 * <p>UC:      UC16, UC17, UC18
 * <p>BR:      BR-03 (truy vấn bếp không trả tên khách — ADR-M4-008)
 * <p>Actor:   Guest, Chef
 *
 * <p>Không có {@code delete()}: huỷ đơn = chuyển {@code Cancelled}. Mọi đổi trạng thái dùng
 * compare-and-set ({@code WHERE order_status = ?}).
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 * @version 1.0
 */
public interface DailyMealOrderDao {

    /** Q-ACTIVE: đơn chưa huỷ của tài khoản cho (ngày, bữa); khoá UPDLOCK chống 2 tab cùng lưu. */
    DailyMealOrder findActiveByGuestAndMeal(Connection conn, int guestProfileId, LocalDate date,
                                            MealTime mealTime) throws SQLException;

    /** Các đơn chưa huỷ của tài khoản trong ngày. */
    List<DailyMealOrder> findByGuestAndDate(int guestProfileId, LocalDate date) throws SQLException;

    /**
     * Những ngày trong [from, to] tài khoản có ít nhất một đơn chưa huỷ (dấu ✓ trên hàng ô ngày).
     * Mặc định hỏi từng ngày; bản JDBC dùng MỘT câu SQL cho cả tuần.
     */
    default Set<LocalDate> findActiveOrderDates(int guestProfileId, int roomBookingId, LocalDate from, LocalDate to)
            throws SQLException {
        Set<LocalDate> days = new HashSet<>();
        for (LocalDate day = from; !day.isAfter(to); day = day.plusDays(1)) {
            for (DailyMealOrder order : findByGuestAndDate(guestProfileId, day)) {
                if (order.getRoomBookingId() == roomBookingId) {
                    days.add(day);
                }
            }
        }
        return days;
    }

    /** Như trên nhưng mọi phòng của tài khoản. */
    default Set<LocalDate> findActiveOrderDates(int guestProfileId, LocalDate from, LocalDate to) throws SQLException {
        Set<LocalDate> days = new HashSet<>();
        for (LocalDate day = from; !day.isAfter(to); day = day.plusDays(1)) {
            if (!findByGuestAndDate(guestProfileId, day).isEmpty()) {
                days.add(day);
            }
        }
        return days;
    }

    /** Món của 1 đơn. */
    List<MealOrderItem> findItems(int mealOrderId) throws SQLException;

    /** Đơn của đúng tài khoản (kiểm quyền sở hữu); null nếu không có. */
    DailyMealOrder findByIdAndGuest(Connection conn, int mealOrderId, int guestProfileId) throws SQLException;

    /** @return {@code meal_order_id} vừa tạo */
    int insert(Connection conn, DailyMealOrder order) throws SQLException;

    /** Xoá món cũ và thêm món mới của đơn trong cùng transaction. */
    void replaceItems(Connection conn, int mealOrderId, List<MealOrderItem> items) throws SQLException;

    /**
     * UC16 bước 3 — Cập nhật ghi chú cho bếp của đơn đang sửa (cùng transaction với {@link #replaceItems}).
     *
     * @param conn        Connection của transaction do Service mở
     * @param mealOrderId đơn chọn món
     * @param text        ghi chú đã cắt khoảng trắng (≤ 500 ký tự), có thể {@code null}
     * @return số dòng được cập nhật
     * @throws SQLException nếu lỗi database
     */
    int updateInstructions(Connection conn, int mealOrderId, String text) throws SQLException;

    /** Q-STATUS (compare-and-set). @return số dòng đổi (0 = trạng thái đã khác {@code fromDbValue}) */
    int updateStatus(Connection conn, int mealOrderId, String fromDbValue, String toDbValue) throws SQLException;

    /** Trạng thái hiện tại, khoá dòng; null nếu không có đơn. */
    String findStatusForUpdate(Connection conn, int mealOrderId) throws SQLException;

    /** Q-KROWS: các dòng món của mọi đơn chưa huỷ trong ngày, cho bếp. */
    List<KitchenOrderRow> findKitchenRowsByDate(LocalDate date) throws SQLException;

    /** Q-KROWS theo 1 đơn (màn hình chi tiết). */
    List<KitchenOrderRow> findKitchenRowsByOrder(int mealOrderId) throws SQLException;
}
