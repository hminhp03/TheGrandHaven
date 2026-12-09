package com.grandhaven.dao;

import java.util.Map;
import java.time.LocalDate;
import com.grandhaven.dto.response.KitchenDietFlag;
import com.grandhaven.model.HealthProfile;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * DAO Interface cho bảng health_profile.
 * Layer: DAO
 * Module: 1
 * UC: UC02, UC05
 * BR: BR-03, BR-04, BR-05
 *
 * @author TheGrandHaven Team
 */
public interface HealthProfileDao {
    void insert(HealthProfile hp) throws SQLException;
    void insert(Connection conn, HealthProfile hp) throws SQLException;
    List<HealthProfile> findByGuestProfileId(int id) throws SQLException;
    /** BR-03/BR-04: Admin đang hoạt động đọc dữ liệu được phép chia sẻ trong giao dịch hiện tại. */
    List<HealthProfile> findSharedForAdmin(Connection conn, int guestProfileId, int adminAccountId)
            throws SQLException;
    /** BR-03: Liệt kê mục hồ sơ theo một nhóm dữ liệu của khách. */
    List<HealthProfile> findByCategory(int id, String category) throws SQLException;
    /** BR-05: Xóa vĩnh viễn các mục của khách trong giao dịch và trả về số dòng đã xóa. */
    int hardDeleteByGuestProfileId(Connection conn, int id) throws SQLException;
    int deleteById(int healthProfileId, int guestProfileId) throws SQLException;
    int deleteByCategory(Connection conn, int guestProfileId, String dataCategory) throws SQLException;

    List<HealthProfile> findOwnDietProfile(int guestProfileId) throws SQLException;

    /**
     * UC16, D6 — Hồ sơ dị ứng / chế độ ăn của người đi cùng KHÔNG có tài khoản trong một phòng (M4).
     *
     * <p>Là hồ sơ người đặt phòng nhập hộ cho khách chỉ có tên trong bản khai lưu trú
     * ({@code health_profile.declaration_id} → {@code residence_declaration.room_booking_id}).
     * Dùng để CẢNH BÁO khi khách gọi giùm nhiều suất, không dùng để lọc thực đơn của chính khách (D5, D6).
     * <p>BR-03: chỉ {@code FOOD_ALLERGY}, {@code DIETARY_PREFERENCE}; chỉ nhãn và mức độ, không ghi chú, không tên.
     * <p>BR-04, BR-05: chỉ dòng {@code consent_given = 1} và {@code is_deleted = 0}.
     *
     * @param roomBookingId phòng đang đặt món
     * @return hồ sơ ăn uống của người đi cùng; rỗng nếu chưa ai được khai
     * @throws SQLException nếu lỗi database
     */
    List<HealthProfile> findCompanionDietByRoomBookingId(int roomBookingId) throws SQLException;

    Map<String, List<KitchenDietFlag>> findKitchenSafeByOrderDate(Connection conn, LocalDate date) throws SQLException;

    List<KitchenDietFlag> findKitchenSafeByOrder(Connection conn, String orderType, int orderId) throws SQLException;
}
