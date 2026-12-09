package com.grandhaven.dao;

import com.grandhaven.model.RetreatPackage;
import java.sql.SQLException;
import java.util.List;

/**
 * DAO truy vấn và quản lý các bản ghi {@code retreat_package}.
 * 
 * <p>Layer: DAO
 * <p>Module: 1 và 2
 * <p>UC: UC04, UC06, UC07
 * <p>BR: Không có
 * @author TheGrandHaven Team
 */
public interface RetreatPackageDao {
    /** Kiểm tra lại trạng thái mở bán dưới khóa giao dịch cho đến khi booking commit. */
    boolean isActiveForSale(java.sql.Connection conn, int id) throws SQLException;

    /** Lấy mọi gói, kể cả gói đang ngừng bán. */
    List<RetreatPackage> findAll() throws SQLException;
    /** Lấy các gói đang mở bán. */
    List<RetreatPackage> getActivePackages() throws SQLException;
    /** Tìm gói đang bán theo mục tiêu và từ khóa đã escape cho truy vấn LIKE. */
    List<RetreatPackage> searchActivePackages(String goalCategory, String keyword, Integer villaCategoryId)
            throws SQLException;
    /** Lấy các mục tiêu không trùng từ những gói retreat đang bán. */
    List<String> getActiveGoalCategories() throws SQLException;
    /** Tìm gói đang hoạt động theo ID; trả null nếu không có hoặc đã ngừng bán. */
    RetreatPackage findById(int id) throws SQLException;
    /** Thêm gói (mã gói được sinh theo quy tắc hệ thống) và trả ID mới. */
    int insert(RetreatPackage pkg) throws SQLException;
    /** Cập nhật thông tin gói. */
    void update(RetreatPackage pkg) throws SQLException;
    /** Bật hoặc tắt trạng thái mở bán của gói. */
    void toggleActive(int packageId, boolean isActive) throws SQLException;
    /** Đếm booking còn hiệu lực đang sử dụng gói. */
    int countActiveBookings(int packageId) throws SQLException;
    /** Kiểm tra tên đã được một gói khác sử dụng hay chưa. */
    boolean existsByName(String name, int excludeId) throws SQLException;
}
