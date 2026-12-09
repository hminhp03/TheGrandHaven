package com.grandhaven.dao.impl;

import java.util.Map;
import java.util.LinkedHashMap;
import java.time.LocalDate;
import java.sql.Date;
import com.grandhaven.dto.response.KitchenDietFlag;
import com.grandhaven.dao.HealthProfileDao;
import com.grandhaven.model.HealthProfile;
import com.grandhaven.util.DbContext;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Lớp truy cập bảng health_profile.
 *
 * Layer: DAO
 * Module: 1
 * UC: UC02, UC05
 * BR: BR-03, BR-04, BR-05
 * @author TheGrandHaven Team
 */
public class HealthProfileDaoImpl implements HealthProfileDao {

    // Lấy các thông tin sức khỏe đã được đồng ý chia sẻ, còn hiệu lực và thuộc đúng hồ sơ khách.
    // Đồng thời xác nhận tài khoản quản trị tồn tại, đang hoạt động và có vai trò Admin.
    @Override
    public List<HealthProfile> findSharedForAdmin(Connection conn, int guestProfileId, int adminAccountId)
            throws SQLException {

        String sql = "SELECT hp.health_profile_id, hp.guest_profile_id, hp.data_category, "  // = lấy mã hồ sơ sức khoẻ, hồ sơ khách, loại dữ liệu,
                + "hp.condition_name, hp.severity, hp.notes_encrypted, hp.consent_given, "  // = tên tình trạng, mức độ, notes_encrypted, đã đồng ý,
                + "hp.consent_timestamp, hp.is_deleted, hp.deleted_at FROM health_profile hp "  // = consent_timestamp, đã xoá, deleted_at từ hồ sơ sức khoẻ(health_profile) hp
                + "WHERE hp.guest_profile_id=? AND hp.consent_given=1 AND hp.is_deleted=0 "  // = ĐIỀU KIỆN: hồ sơ khách=? VÀ đã đồng ý=1 VÀ đã xoá=0
                + "AND hp.data_category IN (?, ?, ?, ?, ?) "  // = VÀ loại dữ liệu thuộc (?, ?, ?, ?, ?)
                + "AND EXISTS (SELECT 1 FROM account a JOIN account_role ar ON ar.account_id=a.account_id "  // = VÀ tồn tại (lấy 1 từ account a nối với account_role ar khi ar.account_id=a.account_id
                + "JOIN role r ON r.role_id=ar.role_id WHERE a.account_id=? AND a.is_active=1 AND r.role_name=?) "  // = nối với role r khi r.role_id=ar.role_id ĐIỀU KIỆN: a.account_id=? VÀ a.is_active=1 VÀ r.role_name=?)
                + "ORDER BY hp.health_profile_id";  // = sắp theo mã hồ sơ sức khoẻ
        List<HealthProfile> records = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, guestProfileId);
            ps.setString(2, "PHYSICAL_CONDITION");
            ps.setString(3, "FOOD_ALLERGY");
            ps.setString(4, "DIETARY_PREFERENCE");
            ps.setString(5, "PHYSICAL");
            ps.setString(6, "FOOD");
            ps.setInt(7, adminAccountId);
            ps.setString(8, "Admin");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    records.add(mapRow(rs));
                }
            }
        }
        return records;
    }

    // Mở kết nối mới rồi chuyển sang hàm insert nhận Connection để dùng chung một cách ghi dữ liệu.
    @Override
    public void insert(HealthProfile hp) throws SQLException {
        try (Connection conn = DbContext.getConnection()) {
            insert(conn, hp);
        }
    }

    // Thêm một bản ghi health_profile bằng Connection do bên gọi truyền vào.
    // Các dấu ? được gán lần lượt từ đối tượng HealthProfile để tránh nối dữ liệu người dùng vào SQL.
    @Override
    public void insert(Connection conn, HealthProfile hp) throws SQLException {
        String sql = "INSERT INTO health_profile " +  // = THÊM 1 dòng vào hồ sơ sức khoẻ(health_profile)
                     "(guest_profile_id, data_category, condition_name, severity, notes_encrypted, consent_given, consent_timestamp, is_deleted) " +  // = (hồ sơ khách, loại dữ liệu, tên tình trạng, mức độ, notes_encrypted, đã đồng ý, consent_timestamp, đã xoá)
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";  // = với giá trị (?, ?, ?, ?, ?, ?, ?, ?)
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, hp.getGuestProfileId());
            ps.setString(2, hp.getDataCategory());
            ps.setString(3, hp.getConditionName());
            ps.setString(4, hp.getSeverity());
            ps.setString(5, hp.getNotesEncrypted() != null ? hp.getNotesEncrypted() : "");
            ps.setBoolean(6, hp.isConsentGiven());
            ps.setTimestamp(7, hp.getConsentTimestamp() != null ? Timestamp.valueOf(hp.getConsentTimestamp()) : null);
            ps.setBoolean(8, hp.isDeleted());
            ps.executeUpdate();
        }
    }

    // Tìm mọi hồ sơ chưa bị xóa của một guest profile và sắp xếp theo mã hồ sơ.
    @Override
    public List<HealthProfile> findByGuestProfileId(int id) throws SQLException {
        String sql = "SELECT * FROM health_profile WHERE guest_profile_id = ? AND is_deleted = 0 ORDER BY health_profile_id ASC";  // = lấy * từ hồ sơ sức khoẻ(health_profile) ĐIỀU KIỆN: hồ sơ khách = ? VÀ đã xoá = 0 sắp theo mã hồ sơ sức khoẻ ASC
        List<HealthProfile> list = new ArrayList<>();
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    // Chỉ lấy hồ sơ chưa bị xóa thuộc đúng guest profile và đúng nhóm dữ liệu yêu cầu.
    @Override
    public List<HealthProfile> findByCategory(int id, String category) throws SQLException {
        String sql = "SELECT * FROM health_profile WHERE guest_profile_id = ? AND data_category = ? AND is_deleted = 0 ORDER BY health_profile_id ASC";  // = lấy * từ hồ sơ sức khoẻ(health_profile) ĐIỀU KIỆN: hồ sơ khách = ? VÀ loại dữ liệu = ? VÀ đã xoá = 0 sắp theo mã hồ sơ sức khoẻ ASC
        List<HealthProfile> list = new ArrayList<>();
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setString(2, category);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    // Xóa vật lý toàn bộ hồ sơ sức khỏe của guest profile trong transaction của bên gọi.
    @Override
    public int hardDeleteByGuestProfileId(Connection conn, int id) throws SQLException {
        String sql = "DELETE FROM health_profile WHERE guest_profile_id = ?";  // = XOÁ khỏi hồ sơ sức khoẻ(health_profile) ĐIỀU KIỆN: hồ sơ khách = ?
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate();
        }
    }

    // Xóa vật lý một hồ sơ khi đồng thời khớp mã hồ sơ và mã chủ sở hữu.
    @Override
    public int deleteById(int healthProfileId, int guestProfileId) throws SQLException {
        String sql = "DELETE FROM health_profile WHERE health_profile_id = ? AND guest_profile_id = ?";  // = XOÁ khỏi hồ sơ sức khoẻ(health_profile) ĐIỀU KIỆN: mã hồ sơ sức khoẻ = ? VÀ hồ sơ khách = ?
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, healthProfileId);
            ps.setInt(2, guestProfileId);
            return ps.executeUpdate();
        }
    }

    // Xóa vật lý các hồ sơ thuộc một nhóm dữ liệu của khách trong Connection hiện tại.
    @Override
    public int deleteByCategory(Connection conn, int guestProfileId, String dataCategory) throws SQLException {
        String sql = "DELETE FROM health_profile WHERE guest_profile_id = ? AND data_category = ?";  // = XOÁ khỏi hồ sơ sức khoẻ(health_profile) ĐIỀU KIỆN: hồ sơ khách = ? VÀ loại dữ liệu = ?
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, guestProfileId);
            ps.setString(2, dataCategory);
            return ps.executeUpdate();
        }
    }

    // Truy vấn chế độ ăn và dị ứng của chính khách đặt; chỉ trả dữ liệu đã đồng ý và chưa bị xóa.
// LayHoSoSucKhoe-3 → MenuSafetyUtil.java dòng 94
// Dòng này: câu SQL lấy dị ứng (FOOD_ALLERGY) và chế độ ăn (DIETARY_PREFERENCE), chỉ dòng khách đã đồng ý và chưa xoá
    private static final String SQL_OWN_DIET =
            "SELECT hp.health_profile_id, hp.guest_profile_id, hp.data_category, hp.condition_name, hp.severity "  // = lấy mã hồ sơ sức khoẻ, hồ sơ khách, loại dữ liệu, tên tình trạng, mức độ
          + "FROM health_profile hp "  // = từ hồ sơ sức khoẻ(health_profile) hp
          + "WHERE hp.guest_profile_id = ? "  // = ĐIỀU KIỆN: hồ sơ khách = ?
          + "  AND hp.data_category IN (N'FOOD_ALLERGY', N'DIETARY_PREFERENCE') "  // = VÀ loại dữ liệu thuộc ('dị ứng thực phẩm', 'chế độ ăn')
          + "  AND hp.consent_given = 1 AND hp.is_deleted = 0";  // = VÀ đã đồng ý = 1 VÀ đã xoá = 0

    /**
     * D6, BR-03, BR-04, BR-05 (M4 — Q-COMPANION): hồ sơ ăn uống người đặt phòng nhập hộ cho khách chỉ có tên
     * trong bản khai của ĐÚNG phòng này. Chỉ nhãn và mức độ: không ghi chú, không tên.
     */
    // Truy vấn nhãn dị ứng/chế độ ăn của khách đi cùng theo đúng mã đặt phòng, không lấy ghi chú hay tên.
// NguoiDiCung-3 → MenuSafetyUtil.java dòng 94
// Dòng này: câu SQL lấy dị ứng người đi cùng (chỉ nhãn và mức độ, không ghi chú)
    private static final String SQL_COMPANION_DIET =
            "SELECT hp.health_profile_id, hp.data_category, hp.condition_name, hp.severity "  // = lấy mã hồ sơ sức khoẻ, loại dữ liệu, tên tình trạng, mức độ
          + "FROM health_profile hp "  // = từ hồ sơ sức khoẻ(health_profile) hp
          + "JOIN residence_declaration rd ON rd.declaration_id = hp.declaration_id "  // = nối với bản khai cư trú(residence_declaration) rd khi mã bản khai = mã bản khai
          + "WHERE rd.room_booking_id = ? "  // = ĐIỀU KIỆN: mã đặt phòng = ?
          + "  AND hp.data_category IN (N'FOOD_ALLERGY', N'DIETARY_PREFERENCE') "  // = VÀ loại dữ liệu thuộc ('dị ứng thực phẩm', 'chế độ ăn')
          + "  AND hp.consent_given = 1 AND hp.is_deleted = 0";  // = VÀ đã đồng ý = 1 VÀ đã xoá = 0

    // BR-03: Bếp chỉ nhận nhãn dị ứng/chế độ ăn gắn với đơn, không nhận tên khách.
    // Người đặt đơn luôn được tính; khách đi cùng chỉ được tính khi đơn có nhiều hơn một suất.
// CoDiUngBep-3 → chef-dashboard.jsp (nhãn dị ứng trên phiếu, chỉ Chef thấy)
// Dòng này: câu SQL cờ dị ứng cho đơn bữa trong gói
    private static final String SQL_KITCHEN_MEAL =
            "SELECT DISTINCT o.meal_order_id AS order_id, N'MEAL' AS order_type, "  // = lấy (mỗi giá trị một lần) mã đơn gọi là order_id, 'đơn trong gói' gọi là order_type,
          + "       hp.data_category, hp.condition_name, hp.severity "  // = loại dữ liệu, tên tình trạng, mức độ
          + "FROM daily_meal_order o "  // = từ đơn bữa ăn trong ngày(daily_meal_order) o
          + "JOIN health_profile hp ON (hp.guest_profile_id = o.ordered_by_guest_profile_id "  // = nối với hồ sơ sức khoẻ(health_profile) hp khi (hồ sơ khách = khách đặt
          + "    OR ((SELECT SUM(i.quantity) FROM meal_order_item i WHERE i.meal_order_id = o.meal_order_id) > 1 "  // = HOẶC ((lấy tổng(số lượng) từ dòng món của đơn(meal_order_item) i ĐIỀU KIỆN: mã đơn = mã đơn) > 1
          + "        AND hp.declaration_id IN (SELECT rd.declaration_id FROM residence_declaration rd "  // = VÀ mã bản khai thuộc (lấy mã bản khai từ bản khai cư trú(residence_declaration) rd
          + "                                  WHERE rd.room_booking_id = o.room_booking_id))) "  // = ĐIỀU KIỆN: mã đặt phòng = mã đặt phòng)))
          + "WHERE %s AND o.order_status NOT IN (N'Cancelled', N'Pending Payment') "  // = ĐIỀU KIỆN: %s VÀ trạng thái đơn KHÔNG thuộc ('Đã huỷ', 'Chờ thanh toán')
          + "  AND hp.data_category IN (N'FOOD_ALLERGY', N'DIETARY_PREFERENCE') "  // = VÀ loại dữ liệu thuộc ('dị ứng thực phẩm', 'chế độ ăn')
          + "  AND hp.is_deleted = 0 AND hp.consent_given = 1";  // = VÀ đã xoá = 0 VÀ đã đồng ý = 1

    // Cùng quy tắc BR-03 cho đơn gọi thêm: chỉ trả thông tin cần thiết để cảnh báo món ăn.
    private static final String SQL_KITCHEN_EXTRA =
            "SELECT DISTINCT e.extra_fb_order_id AS order_id, N'EXTRA' AS order_type, "  // = lấy (mỗi giá trị một lần) mã đơn gọi thêm gọi là order_id, 'đơn gọi thêm' gọi là order_type,
          + "       hp.data_category, hp.condition_name, hp.severity "  // = loại dữ liệu, tên tình trạng, mức độ
          + "FROM extra_fb_order e "  // = từ đơn gọi thêm(extra_fb_order) e
          + "JOIN health_profile hp ON (hp.guest_profile_id = e.ordered_by_guest_profile_id "  // = nối với hồ sơ sức khoẻ(health_profile) hp khi (hồ sơ khách = khách đặt
          + "    OR ((SELECT SUM(i.quantity) FROM extra_fb_order_item i WHERE i.extra_fb_order_id = e.extra_fb_order_id) > 1 "  // = HOẶC ((lấy tổng(số lượng) từ dòng món đơn gọi thêm(extra_fb_order_item) i ĐIỀU KIỆN: mã đơn gọi thêm = mã đơn gọi thêm) > 1
          + "        AND hp.declaration_id IN (SELECT rd.declaration_id FROM residence_declaration rd "  // = VÀ mã bản khai thuộc (lấy mã bản khai từ bản khai cư trú(residence_declaration) rd
          + "                                  WHERE rd.room_booking_id = e.room_booking_id))) "  // = ĐIỀU KIỆN: mã đặt phòng = mã đặt phòng)))
          + "WHERE %s AND e.order_status NOT IN (N'Cancelled', N'Pending Payment') "  // = ĐIỀU KIỆN: %s VÀ trạng thái đơn KHÔNG thuộc ('Đã huỷ', 'Chờ thanh toán')
          + "  AND hp.data_category IN (N'FOOD_ALLERGY', N'DIETARY_PREFERENCE') "  // = VÀ loại dữ liệu thuộc ('dị ứng thực phẩm', 'chế độ ăn')
          + "  AND hp.is_deleted = 0 AND hp.consent_given = 1";  // = VÀ đã xoá = 0 VÀ đã đồng ý = 1

    @Override
    // M4 — Hồ sơ ăn uống của chính khách; MealOrderServiceImpl.getDayPlan() và saveDaySelections() gọi.
// LayHoSoSucKhoe-2 → dòng 163 · KiemTraLaiKhiLuu-2 → MenuSafetyUtil.java dòng 94
// Hàm findOwnDietProfile: chạy câu SQL_OWN_DIET, trả các dòng health_profile của khách
    // [DB] SELECT bảng health_profile (Module 1): dị ứng / chế độ ăn của chính khách
    // [DB] Xem trong SSMS: SELECT guest_profile_id, data_category, condition_name, severity, consent_given,
    //   is_deleted FROM health_profile WHERE data_category IN (N'FOOD_ALLERGY', N'DIETARY_PREFERENCE');
    public List<HealthProfile> findOwnDietProfile(int guestProfileId) throws SQLException {
        // list: kết quả.
        List<HealthProfile> list = new ArrayList<>();
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_OWN_DIET)) {
            ps.setInt(1, guestProfileId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    HealthProfile hp = new HealthProfile();
                    hp.setHealthProfileId(rs.getInt("health_profile_id"));
                    hp.setGuestProfileId(rs.getInt("guest_profile_id"));
                    hp.setDataCategory(rs.getString("data_category"));
                    hp.setConditionName(rs.getString("condition_name"));
                    hp.setSeverity(rs.getString("severity"));
                    hp.setConsentGiven(true);   // đã lọc ở SQL
                    hp.setDeleted(false);       // đã lọc ở SQL
                    list.add(hp);
                }
            }
        }
        return list;
    }

    @Override
// NguoiDiCung-2 → dòng 177
// Hàm findCompanionDietByRoomBookingId: dị ứng người đi cùng theo bản khai của villa
    // [DB] SELECT health_profile + residence_declaration (Module 1, 2): dị ứng người đi cùng của villa
    // [DB] Xem trong SSMS: SELECT hp.declaration_id, rd.room_booking_id, rd.guest_name, hp.data_category,
    //   hp.condition_name FROM health_profile hp JOIN residence_declaration rd ON rd.declaration_id =
    //   hp.declaration_id;
    public List<HealthProfile> findCompanionDietByRoomBookingId(int roomBookingId) throws SQLException {
        List<HealthProfile> list = new ArrayList<>();
        // SECURITY: BR-03 — chỉ đọc nhãn dị ứng / chế độ ăn đã đồng ý của người đi cùng trong ĐÚNG phòng này
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_COMPANION_DIET)) {
            ps.setInt(1, roomBookingId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    HealthProfile hp = new HealthProfile();
                    hp.setHealthProfileId(rs.getInt("health_profile_id"));
                    hp.setDataCategory(rs.getString("data_category"));
                    hp.setConditionName(rs.getString("condition_name"));
                    hp.setSeverity(rs.getString("severity"));
                    hp.setConsentGiven(true);   // đã lọc ở SQL
                    hp.setDeleted(false);       // đã lọc ở SQL
                    list.add(hp);
                }
            }
        }
        return list;
    }

    @Override
// CoDiUngBep-2 → dòng 189
// Hàm findKitchenSafeByOrderDate: lấy cờ dị ứng theo từng đơn của ngày cho bảng bếp
    // [DB] SELECT health_profile (Module 1) theo các đơn trong ngày: cờ dị ứng cho bảng bếp
    // [DB] Xem trong SSMS: SELECT guest_profile_id, data_category, condition_name, severity, consent_given,
    //   is_deleted FROM health_profile WHERE data_category IN (N'FOOD_ALLERGY', N'DIETARY_PREFERENCE');
    public Map<String, List<KitchenDietFlag>> findKitchenSafeByOrderDate(Connection conn, LocalDate date)
            throws SQLException {
        // Ghép dữ liệu từ đơn bữa ăn và đơn gọi thêm trong cùng ngày; khóa kết quả bằng loại đơn và mã đơn.
        String sql = String.format(SQL_KITCHEN_MEAL, "o.order_date = ?")
                   + " UNION ALL "
                   + String.format(SQL_KITCHEN_EXTRA, "e.order_date = ?");
        Map<String, List<KitchenDietFlag>> flags = new LinkedHashMap<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(date));
            ps.setDate(2, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String key = rs.getString("order_type") + ":" + rs.getInt("order_id");
                    flags.computeIfAbsent(key, k -> new ArrayList<>()).add(mapFlag(rs));
                }
            }
        }
        return flags;
    }

    @Override
    // [DB] SELECT health_profile (Module 1) theo một đơn: cờ dị ứng ở trang chi tiết phiếu
    // [DB] Xem trong SSMS: SELECT guest_profile_id, data_category, condition_name, severity, consent_given,
    //   is_deleted FROM health_profile WHERE data_category IN (N'FOOD_ALLERGY', N'DIETARY_PREFERENCE');
    public List<KitchenDietFlag> findKitchenSafeByOrder(Connection conn, String orderType, int orderId)
            throws SQLException {
        String sql = "EXTRA".equals(orderType)
                ? String.format(SQL_KITCHEN_EXTRA, "e.extra_fb_order_id = ?")
                : String.format(SQL_KITCHEN_MEAL, "o.meal_order_id = ?");
        List<KitchenDietFlag> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapFlag(rs));
                }
            }
        }
        return list;
    }

    private KitchenDietFlag mapFlag(ResultSet rs) throws SQLException {
        return new KitchenDietFlag(rs.getString("data_category"), rs.getString("condition_name"),
                rs.getString("severity"));
    }

    private HealthProfile mapRow(ResultSet rs) throws SQLException {
        HealthProfile hp = new HealthProfile();
        hp.setHealthProfileId(rs.getInt("health_profile_id"));
        hp.setGuestProfileId(rs.getInt("guest_profile_id"));
        hp.setDataCategory(rs.getString("data_category"));
        hp.setConditionName(rs.getString("condition_name"));
        hp.setSeverity(rs.getString("severity"));
        hp.setNotesEncrypted(rs.getString("notes_encrypted"));
        hp.setConsentGiven(rs.getBoolean("consent_given"));
        hp.setConsentTimestamp(rs.getTimestamp("consent_timestamp") != null ? rs.getTimestamp("consent_timestamp").toLocalDateTime() : null);
        hp.setDeleted(rs.getBoolean("is_deleted"));
        hp.setDeletedAt(rs.getTimestamp("deleted_at") != null ? rs.getTimestamp("deleted_at").toLocalDateTime() : null);
        return hp;
    }
}
