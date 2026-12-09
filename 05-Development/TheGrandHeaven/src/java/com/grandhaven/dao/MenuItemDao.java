package com.grandhaven.dao;

import com.grandhaven.model.MenuItem;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * MenuItemDao — Đọc và quản lý thực đơn {@code menu_item}.
 *
 * <p>Layer:   DAO (interface)
 * <p>Module:  4 — Dietary F&amp;B Management
 * <p>UC:      UC16, UC19
 * <p>BR:      Không có
 * <p>Actor:   Guest
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 * @version 1.0
 */
public interface MenuItemDao {

    /** Món còn bán theo {@code meal_type} (Breakfast | Lunch | Dinner | A-la-carte), xếp theo category, tên. */
    List<MenuItem> findAvailableByMealType(String mealType) throws SQLException;

    /** Danh sách đầy đủ cho Admin quản lý thực đơn, bao gồm món đang ẩn. */
    List<MenuItem> findAll() throws SQLException;

    /** Tìm một món để kiểm tra trước khi sửa hoặc đổi trạng thái. */
    MenuItem findById(int menuItemId) throws SQLException;

    /** Kiểm tra trùng tên trong cùng loại bữa ăn. */
    boolean existsByNameAndMealType(String itemName, String mealType, int excludeId) throws SQLException;

    /** Thêm món và trả về khoá chính vừa tạo. */
    int insert(MenuItem item) throws SQLException;

    /** Cập nhật toàn bộ dữ liệu món, gồm đường dẫn ảnh. */
    void update(MenuItem item) throws SQLException;

    /** Hiện hoặc ẩn món khỏi Dining. */
    void setAvailable(int menuItemId, boolean available) throws SQLException;

    /** Giá hiện tại của các món (kể cả món hết hàng) — dùng trong transaction đặt món (ADR-M4-004). */
    Map<Integer, MenuItem> findByIds(Connection conn, Collection<Integer> ids) throws SQLException;

    /** Như trên nhưng tự mở connection — dùng khi chỉ hiển thị. */
    Map<Integer, MenuItem> findByIds(Collection<Integer> ids) throws SQLException;
}
