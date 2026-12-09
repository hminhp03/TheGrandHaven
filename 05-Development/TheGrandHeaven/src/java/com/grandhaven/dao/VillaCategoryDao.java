package com.grandhaven.dao;

import com.grandhaven.dto.request.VillaSearchCriteria;
import com.grandhaven.model.VillaCategory;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * DAO truy vấn và quản lý loại villa trong bảng {@code villa_category}.
 *
 * <p>Layer: DAO
 * <p>Module: 1 và 2
 * <p>UC: UC04, UC06, UC07
 * <p>BR: Không có
 * @author TheGrandHaven Team
 */
public interface VillaCategoryDao {
    /** Kiểm tra lại trạng thái mở bán dưới khóa giao dịch cho đến khi booking commit. */
    boolean isActiveForSale(java.sql.Connection conn, int id) throws SQLException;

    /** Lấy mọi loại villa cho màn quản trị, sắp xếp theo display_order. */
    List<VillaCategory> findAll() throws SQLException;

    /** Lấy loại villa đang mở bán theo thứ tự hiển thị. */
    List<VillaCategory> getActiveCategories() throws SQLException;

    /** Tìm kiếm, lọc và sắp xếp; mọi dữ liệu tìm kiếm được truyền dưới dạng tham số SQL. */
    List<VillaCategory> search(VillaSearchCriteria criteria) throws SQLException;

    /** Tìm loại villa đang mở bán theo ID; trả null nếu không tồn tại hoặc đã ngừng bán. */
    VillaCategory findById(int id) throws SQLException;

    /** Đếm số villa đang khai thác theo từng loại (villa.is_active = 1). */
    Map<Integer, Integer> countVillasByCategory() throws SQLException;

    /** @param amenities ánh xạ amenity_id → trạng thái Included/Optional; thay thế toàn bộ tập tiện nghi cũ */
    int insert(VillaCategory category, Map<Integer, String> amenities) throws SQLException;

    /** Cập nhật loại villa và thay thế danh sách tiện nghi gắn với loại đó. */
    void update(VillaCategory category, Map<Integer, String> amenities) throws SQLException;

    /** Bật hoặc tắt trạng thái mở bán của loại villa. */
    void toggleActive(int categoryId, boolean isActive) throws SQLException;
    /** Đếm booking còn hiệu lực đang giữ suất của loại villa. */
    int countActiveBookings(int categoryId) throws SQLException;
    /** Kiểm tra tên loại villa đã được bản ghi khác sử dụng hay chưa. */
    boolean existsByName(String name, int excludeId) throws SQLException;
}
