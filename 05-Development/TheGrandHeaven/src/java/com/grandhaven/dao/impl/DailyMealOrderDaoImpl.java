package com.grandhaven.dao.impl;

import com.grandhaven.constant.MealTime;
import com.grandhaven.dao.DailyMealOrderDao;
import com.grandhaven.dto.response.KitchenOrderRow;
import com.grandhaven.model.DailyMealOrder;
import com.grandhaven.model.MealOrderItem;
import com.grandhaven.util.DbContext;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * DailyMealOrderDaoImpl — SQL cho {@code daily_meal_order}, {@code meal_order_item}.
 *
 * <p>Layer:   DAO (implementation)
 * <p>Module:  4 — Dietary F&amp;B Management
 * <p>UC:      UC16, UC17, UC18
 * <p>BR:      BR-03 (Q-KROWS không có cột tên khách — ADR-M4-008)
 * <p>Actor:   Guest, Chef
 *
 * <p>Method nhận {@code Connection} chạy trong transaction của Service và KHÔNG đóng Connection.
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 */
// DAO bảng daily_meal_order và meal_order_item (đơn bữa trong gói); Service gọi qua interface DailyMealOrderDao.
public class DailyMealOrderDaoImpl implements DailyMealOrderDao {

    // ORDER_COLUMNS: danh sách cột của đơn dùng chung cho các câu SELECT (khớp mapOrder()).
    // [DỊCH SQL → TIẾNG VIỆT] ORDER_COLUMNS — danh sách cột lấy ra của bảng daily_meal_order (bí danh o = đơn bữa ăn
    //   trong ngày):
    // NÚT BẤM / TRANG: Dùng cho mọi câu ĐỌC đơn: khách bấm nút "Xác nhận món trong ngày" (meal-selection.jsp, POST
    //   /fnb/meals) → lưu đơn; trang "Bữa ăn của bạn đã được xác nhận" (/fnb/meals/confirmation) đọc lại bằng các cột
    //   này.
    //   meal_order_id = mã đơn · room_booking_id = mã đặt phòng/villa · ordered_by_guest_profile_id = hồ sơ khách đặt
    // order_date = ngày ăn · meal_time = bữa (Sáng/Trưa/Tối) · order_status = trạng thái đơn · is_package_included =
    //   bữa nằm trong gói
    //   special_instructions = ghi chú đặc biệt · ordered_at = giờ đặt. Các câu SELECT bên dưới dùng lại chuỗi này.
    private static final String ORDER_COLUMNS =  // = [các cột đơn ở trên]
            // = mã đơn, mã đặt phòng, khách đặt, ngày ăn,
            "o.meal_order_id, o.room_booking_id, o.ordered_by_guest_profile_id, o.order_date, "
          // = bữa, trạng thái đơn, có trong gói, ghi chú đặc biệt, giờ đặt
          + "o.meal_time, o.order_status, o.is_package_included, o.special_instructions, o.ordered_at";

    // Q-KROWS — ADR-M4-008: chỉ số villa, KHÔNG có tên / email / SĐT khách
    // KITCHEN_ROWS (Q-KROWS): phần SELECT/JOIN dòng món cho bếp — chỉ số villa, không có tên khách.
    // [DỊCH SQL → TIẾNG VIỆT] KITCHEN_ROWS — phần đầu câu SQL cho BẾP (bữa trong gói), mỗi dòng kết quả = 1 món của 1
    //   đơn:
    // NÚT BẤM / TRANG: Màn hình BẾP (Chef): bảng đơn /fnb/chef/dashboard và trang chi tiết đơn /fnb/chef/order.
    // SELECT = lấy mã đơn, ngày, bữa, trạng thái, ghi chú, cờ 'trong gói', SỐ VILLA (rb.assigned_villa_number), tên
    //   món (mi.item_name), số lượng (i.quantity)
    //   FROM daily_meal_order o = bắt đầu từ bảng đơn bữa ăn trong ngày
    // JOIN room_booking rb = nối sang bảng đặt phòng để lấy số villa (bếp chỉ thấy số villa, KHÔNG có tên/email/SĐT
    //   khách — ADR-M4-008)
    //   JOIN meal_order_item i = nối sang bảng dòng món của đơn để biết đơn có những món nào, mỗi món mấy phần
    //   JOIN menu_item mi = nối sang bảng thực đơn để lấy tên món. Câu WHERE / ORDER BY được nối thêm ở hàm gọi.
    private static final String KITCHEN_ROWS =  // = [KITCHEN_ROWS: đơn+villa+món+số lượng]
            // = lấy mã đơn, ngày ăn, bữa, trạng thái đơn, ghi chú đặc biệt,
            "SELECT o.meal_order_id, o.order_date, o.meal_time, o.order_status, o.special_instructions, "
          // = có trong gói, số villa, tên món, số lượng
          + "       o.is_package_included, rb.assigned_villa_number, mi.item_name, i.quantity "
          + "FROM daily_meal_order o "  // = từ đơn bữa ăn trong ngày(daily_meal_order) o
          // = nối với đặt phòng/villa(room_booking) rb khi mã đặt phòng = mã đặt phòng
          + "JOIN room_booking rb   ON rb.room_booking_id = o.room_booking_id "
          // = nối với dòng món của đơn(meal_order_item) i khi mã đơn = mã đơn
          + "JOIN meal_order_item i ON i.meal_order_id   = o.meal_order_id "
          // = nối với thực đơn(menu_item) mi khi mã món = mã món
          + "JOIN menu_item mi      ON mi.menu_item_id   = i.menu_item_id ";

    /** {@inheritDoc} */
    @Override
    // SELECT đơn đang có của khách theo ngày + bữa
    // LUỒNG Xác nhận món · 6a → 6b: MealOrderServiceImpl.java dòng 1283 (đọc giá và trạng thái các món đã chọn)
    // [DB] SELECT bảng daily_meal_order (Module 4): đơn đang có của khách theo ngày + bữa
    // [DB] Xem trong SSMS: SELECT TOP 20 * FROM daily_meal_order ORDER BY meal_order_id DESC;
    public DailyMealOrder findActiveByGuestAndMeal(Connection conn, int guestProfileId, LocalDate date,
                                                   MealTime mealTime) throws SQLException {
        // sql: WITH (UPDLOCK, HOLDLOCK) giữ khoá tới hết transaction để 2 lần lưu cùng lúc không tạo 2 đơn.
        // [DỊCH SQL → TIẾNG VIỆT] Lấy đơn ĐANG HIỆU LỰC của khách cho đúng (ngày, bữa):
        // NÚT BẤM / TRANG: Nút "Xác nhận món trong ngày": khi bấm, hệ thống tìm đơn cũ của đúng bữa này — đã có thì
        //   SỬA, chưa có thì THÊM mới.
        //   SELECT ORDER_COLUMNS FROM daily_meal_order = lấy các cột đơn từ bảng đơn bữa ăn trong ngày
        // WITH (UPDLOCK, HOLDLOCK) = KHOÁ dòng này cho tới hết transaction, để hai lần bấm lưu cùng lúc không tạo ra
        //   2 đơn trùng
        // WHERE = đúng khách đặt (? 1) VÀ đúng ngày (? 2) VÀ đúng bữa (? 3) VÀ trạng thái khác 'Cancelled' (bỏ đơn đã
        //   huỷ)
        // = lấy [các cột đơn ở trên] từ đơn bữa ăn trong ngày(daily_meal_order) o [khoá dòng tới hết transaction]
        String sql = "SELECT " + ORDER_COLUMNS + " FROM daily_meal_order o WITH (UPDLOCK, HOLDLOCK) "
                   // = ĐIỀU KIỆN: khách đặt = ? VÀ ngày ăn = ? VÀ bữa = ?
                   + "WHERE o.ordered_by_guest_profile_id = ? AND o.order_date = ? AND o.meal_time = ? "
                   + "  AND o.order_status <> N'Cancelled'";  // = VÀ trạng thái đơn khác 'Đã huỷ'
        // Chuẩn bị câu lệnh trên conn của Service (không đóng conn ở đây).
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            // ? thứ 1 = guestProfileId (người đặt).
            ps.setInt(1, guestProfileId);
            // ? thứ 2 = ngày (LocalDate → java.sql.Date).
            ps.setDate(2, Date.valueOf(date));
            // ? thứ 3 = bữa dạng chuỗi DB ("Lunch").
            ps.setString(3, mealTime.toDbValue());
            // Chạy truy vấn,
            // SSMS xem dữ liệu (database TheGrandHaven): SELECT TOP 20 * FROM daily_meal_order ORDER BY meal_order_id
            //   DESC;
            try (ResultSet rs = ps.executeQuery()) {
                // có dòng → đổi thành DailyMealOrder (mapOrder); không có → null.
                return rs.next() ? mapOrder(rs) : null;
            }
        }
    }

    /** {@inheritDoc} */
    @Override
    // Các đơn còn hiệu lực của khách trong 1 ngày (mọi phòng) — getDayPlan() dùng.
    // [DB] SELECT bảng daily_meal_order (Module 4): các đơn của khách trong một ngày
    // [DB] Xem trong SSMS: SELECT TOP 20 * FROM daily_meal_order ORDER BY meal_order_id DESC;
    public List<DailyMealOrder> findByGuestAndDate(int guestProfileId, LocalDate date) throws SQLException {
        // sql: lọc theo người đặt, ngày, bỏ đơn đã huỷ.
        // [DỊCH SQL → TIẾNG VIỆT] Lấy mọi đơn còn hiệu lực của khách trong 1 ngày:
        // NÚT BẤM / TRANG: Mở trang chọn món hoặc trang xác nhận: hiện lại các bữa khách đã chọn (sau khi bấm "Xác
        //   nhận món trong ngày" trang xác nhận đọc lại bằng câu này).
        //   SELECT ORDER_COLUMNS FROM daily_meal_order = lấy các cột đơn từ bảng đơn bữa ăn
        //   WHERE = đúng khách đặt (? 1) VÀ đúng ngày (? 2) VÀ chưa bị huỷ (order_status <> 'Cancelled')
        // = lấy [các cột đơn ở trên] từ đơn bữa ăn trong ngày(daily_meal_order) o
        String sql = "SELECT " + ORDER_COLUMNS + " FROM daily_meal_order o "
                   // = ĐIỀU KIỆN: khách đặt = ? VÀ ngày ăn = ?
                   + "WHERE o.ordered_by_guest_profile_id = ? AND o.order_date = ? "
                   + "  AND o.order_status <> N'Cancelled'";  // = VÀ trạng thái đơn khác 'Đã huỷ'
        // orders: kết quả.
        List<DailyMealOrder> orders = new ArrayList<>();
        // Mở Connection riêng (đọc, không cần transaction) — try-with-resources tự đóng.
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // ? 1 = guestProfileId.
            ps.setInt(1, guestProfileId);
            // ? 2 = ngày.
            ps.setDate(2, Date.valueOf(date));
            // Chạy truy vấn,
            // SSMS xem dữ liệu (database TheGrandHaven): SELECT TOP 20 * FROM daily_meal_order ORDER BY meal_order_id
            //   DESC;
            try (ResultSet rs = ps.executeQuery()) {
                // mỗi dòng →
                while (rs.next()) {
                    // đổi thành DailyMealOrder và thêm vào orders.
                    orders.add(mapOrder(rs));
                }
            }
        }
        // Trả danh sách đơn.
        return orders;
    }

    /** {@inheritDoc} Một kết nối, một câu SQL cho cả khoảng ngày (thay vì 7 lần cho 7 ô ngày). */
    @Override
    // Các ngày (trong khoảng from–to) khách đã có đơn ở đúng phòng — dùng cho dấu ✓ trên thanh chọn ngày.
    // [DB] SELECT bảng daily_meal_order (Module 4): những ngày khách đã đặt món (dấu ✓ ở ô ngày)
    // [DB] Xem trong SSMS: SELECT TOP 20 * FROM daily_meal_order ORDER BY meal_order_id DESC;
    public Set<LocalDate> findActiveOrderDates(int guestProfileId, int roomBookingId, LocalDate from, LocalDate to)
            throws SQLException {
        // BR-03: đơn của chính khách VÀ của đúng phòng đang chọn (khách ở nhiều villa)
        // sql: DISTINCT order_date, lọc người đặt, phòng, khoảng ngày, bỏ đơn huỷ.
        // [DỊCH SQL → TIẾNG VIỆT] Lấy danh sách NGÀY khách đã có đơn ở đúng phòng (để hiện dấu ✓ trên thanh chọn ngày):
        // NÚT BẤM / TRANG: Thanh "CHỌN NGÀY": dấu ✓ nhỏ ở góc các ô ngày (T3, T4, T5...) = ngày đó đã có món.
        // SELECT DISTINCT o.order_date = lấy cột ngày, mỗi ngày chỉ một lần (DISTINCT bỏ trùng khi 1 ngày có nhiều
        //   bữa)
        // WHERE = đúng khách (? 1) VÀ đúng phòng/villa (? 2) VÀ ngày nằm giữa ngày đầu và ngày cuối (BETWEEN ? 3 và ?
        //   4) VÀ chưa huỷ
        // = lấy (mỗi giá trị một lần) ngày ăn từ đơn bữa ăn trong ngày(daily_meal_order) o
        String sql = "SELECT DISTINCT o.order_date FROM daily_meal_order o "
                   // = ĐIỀU KIỆN: khách đặt = ? VÀ mã đặt phòng = ?
                   + "WHERE o.ordered_by_guest_profile_id = ? AND o.room_booking_id = ? "
                   // = VÀ ngày ăn nằm trong khoảng ? VÀ ? VÀ trạng thái đơn khác 'Đã huỷ'
                   + "  AND o.order_date BETWEEN ? AND ? AND o.order_status <> N'Cancelled'";
        // days: tập ngày.
        Set<LocalDate> days = new HashSet<>();
        // Mở Connection riêng.
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // ? 1 = guestProfileId.
            ps.setInt(1, guestProfileId);
            // ? 2 = roomBookingId.
            ps.setInt(2, roomBookingId);
            // ? 3 = ngày đầu.
            ps.setDate(3, Date.valueOf(from));
            // ? 4 = ngày cuối.
            ps.setDate(4, Date.valueOf(to));
            // Chạy truy vấn,
            // SSMS xem dữ liệu (database TheGrandHaven): SELECT TOP 20 * FROM daily_meal_order ORDER BY meal_order_id
            //   DESC;
            try (ResultSet rs = ps.executeQuery()) {
                // mỗi dòng →
                while (rs.next()) {
                    // thêm ngày vào tập.
                    days.add(rs.getDate(1).toLocalDate());
                }
            }
        }
        // Trả tập ngày.
        return days;
    }

    /** {@inheritDoc} */
    @Override
    // Bản cũ không lọc phòng (giữ cho tương thích).
    // [DB] SELECT bảng daily_meal_order (Module 4): những ngày đã đặt món của một villa
    // [DB] Xem trong SSMS: SELECT TOP 20 * FROM daily_meal_order ORDER BY meal_order_id DESC;
    public Set<LocalDate> findActiveOrderDates(int guestProfileId, LocalDate from, LocalDate to) throws SQLException {
        // sql: lọc người đặt và khoảng ngày.
        // [DỊCH SQL → TIẾNG VIỆT] Như câu trên nhưng KHÔNG lọc theo phòng (bản cũ giữ cho tương thích):
        // NÚT BẤM / TRANG: Thanh "CHỌN NGÀY": dấu ✓ trên ô ngày (bản cũ không lọc phòng).
        // lấy các ngày khác nhau (DISTINCT) mà khách (? 1) có đơn trong khoảng ngày (BETWEEN ? 2 AND ? 3), bỏ đơn đã
        //   huỷ
        // = lấy (mỗi giá trị một lần) ngày ăn từ đơn bữa ăn trong ngày(daily_meal_order) o
        String sql = "SELECT DISTINCT o.order_date FROM daily_meal_order o "
                   // = ĐIỀU KIỆN: khách đặt = ? VÀ ngày ăn nằm trong khoảng ? VÀ ?
                   + "WHERE o.ordered_by_guest_profile_id = ? AND o.order_date BETWEEN ? AND ? "
                   + "  AND o.order_status <> N'Cancelled'";  // = VÀ trạng thái đơn khác 'Đã huỷ'
        // days: tập ngày.
        Set<LocalDate> days = new HashSet<>();
        // Mở Connection riêng.
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // ? 1 = guestProfileId.
            ps.setInt(1, guestProfileId);
            // ? 2 = ngày đầu.
            ps.setDate(2, Date.valueOf(from));
            // ? 3 = ngày cuối.
            ps.setDate(3, Date.valueOf(to));
            // Chạy truy vấn,
            // SSMS xem dữ liệu (database TheGrandHaven): SELECT TOP 20 * FROM daily_meal_order ORDER BY meal_order_id
            //   DESC;
            try (ResultSet rs = ps.executeQuery()) {
                // mỗi dòng →
                while (rs.next()) {
                    // thêm ngày vào tập.
                    days.add(rs.getDate(1).toLocalDate());
                }
            }
        }
        // Trả tập ngày.
        return days;
    }

    /** {@inheritDoc} */
    @Override
    // Các dòng món (meal_order_item) của 1 đơn.
    // [DB] SELECT bảng meal_order_item (Module 4): các món trong một đơn bữa
    // [DB] Xem trong SSMS: SELECT TOP 20 i.*, m.item_name FROM meal_order_item i JOIN menu_item m ON m.menu_item_id =
    //   i.menu_item_id ORDER BY i.order_item_id DESC;
    public List<MealOrderItem> findItems(int mealOrderId) throws SQLException {
        // sql: chọn đúng các cột của meal_order_item, sắp theo thứ tự thêm.
        // [DỊCH SQL → TIẾNG VIỆT] Lấy các DÒNG MÓN của 1 đơn:
        // NÚT BẤM / TRANG: Hiện từng món trong mỗi bữa ở trang chọn món và trang xác nhận.
        // SELECT = mã dòng, mã đơn, mã món, số lượng, giá món TẠI THỜI ĐIỂM đặt (item_price_at_order — giá đã chốt,
        //   đổi giá sau này không ảnh hưởng)
        // FROM meal_order_item = từ bảng dòng món · WHERE meal_order_id = ? = chỉ của đơn này · ORDER BY
        //   order_item_id = sắp theo thứ tự thêm vào
        // = lấy mã dòng món, mã đơn, mã món, số lượng, giá lúc đặt
        String sql = "SELECT order_item_id, meal_order_id, menu_item_id, quantity, item_price_at_order "
                   // = từ dòng món của đơn(meal_order_item) ĐIỀU KIỆN: mã đơn = ? sắp theo mã dòng món
                   + "FROM meal_order_item WHERE meal_order_id = ? ORDER BY order_item_id";
        // items: kết quả.
        List<MealOrderItem> items = new ArrayList<>();
        // Mở Connection riêng.
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // ? 1 = mealOrderId.
            ps.setInt(1, mealOrderId);
            // Chạy truy vấn,
            // SSMS xem dữ liệu (database TheGrandHaven): SELECT TOP 20 * FROM meal_order_item ORDER BY order_item_id
            //   DESC;
            try (ResultSet rs = ps.executeQuery()) {
                // mỗi dòng →
                while (rs.next()) {
                    // tạo MealOrderItem(menu_item_id, quantity, item_price_at_order),
                    MealOrderItem item = new MealOrderItem(rs.getInt("menu_item_id"), rs.getInt("quantity"),
                            rs.getBigDecimal("item_price_at_order"));
                    // gán order_item_id,
                    item.setOrderItemId(rs.getInt("order_item_id"));
                    // gán meal_order_id,
                    item.setMealOrderId(rs.getInt("meal_order_id"));
                    // thêm vào items.
                    items.add(item);
                }
            }
        }
        // Trả danh sách dòng món.
        return items;
    }

    /** {@inheritDoc} */
    @Override
    // Tìm đơn theo id VÀ người đặt (khách chỉ huỷ được đơn của mình), khoá dòng trong transaction conn.
    // [DB] SELECT bảng daily_meal_order (Module 4) có khoá dòng: đơn của khách để huỷ / sửa
    // [DB] Xem trong SSMS: SELECT TOP 20 * FROM daily_meal_order ORDER BY meal_order_id DESC;
    public DailyMealOrder findByIdAndGuest(Connection conn, int mealOrderId, int guestProfileId)
            throws SQLException {
        // sql: WITH (UPDLOCK, ROWLOCK) khoá đúng dòng đơn.
        // [DỊCH SQL → TIẾNG VIỆT] Lấy 1 đơn theo mã đơn, có kiểm tra CHỦ ĐƠN:
        // NÚT BẤM / TRANG: Luồng HUỶ BỮA: POST /fnb/meals/cancel (khách huỷ bữa trước giờ chốt); chỉ chủ đơn mới huỷ
        //   được.
        //   WITH (UPDLOCK, ROWLOCK) = khoá đúng dòng đơn này trong transaction để không ai sửa/huỷ chen vào
        // WHERE meal_order_id = ? (đúng đơn) AND ordered_by_guest_profile_id = ? (đúng người đặt — người khác không
        //   đụng được đơn của bạn)
        // = lấy [các cột đơn ở trên] từ đơn bữa ăn trong ngày(daily_meal_order) o [khoá dòng này]
        String sql = "SELECT " + ORDER_COLUMNS + " FROM daily_meal_order o WITH (UPDLOCK, ROWLOCK) "
                   // = ĐIỀU KIỆN: mã đơn = ? VÀ khách đặt = ?
                   + "WHERE o.meal_order_id = ? AND o.ordered_by_guest_profile_id = ?";
        // Chuẩn bị câu lệnh trên conn của Service.
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            // ? 1 = mealOrderId.
            ps.setInt(1, mealOrderId);
            // ? 2 = guestProfileId.
            ps.setInt(2, guestProfileId);
            // Chạy truy vấn,
            // SSMS xem dữ liệu (database TheGrandHaven): SELECT TOP 20 * FROM daily_meal_order ORDER BY meal_order_id
            //   DESC;
            try (ResultSet rs = ps.executeQuery()) {
                // có → DailyMealOrder; không → null (Service báo M4-009).
                return rs.next() ? mapOrder(rs) : null;
            }
        }
    }

    /** {@inheritDoc} */
    @Override
    // INSERT daily_meal_order, trả mã đơn mới
    // LUỒNG Xác nhận món · 7 → 5e: MealOrderServiceImpl.java dòng 477 (gói "trưa hoặc tối" mà chọn cả hai → lỗi
    //   M4-014, rollback)
    // [DB] INSERT bảng daily_meal_order (Module 4): tạo đơn mới cho một bữa
    // [DB] Xem trong SSMS: SELECT TOP 20 * FROM daily_meal_order ORDER BY meal_order_id DESC;
    public int insert(Connection conn, DailyMealOrder order) throws SQLException {
        // sql: 8 cột, 8 dấu ? theo đúng thứ tự.
        // [DỊCH SQL → TIẾNG VIỆT] THÊM 1 đơn bữa ăn mới vào bảng daily_meal_order:
        // NÚT BẤM / TRANG: Nút "Xác nhận món trong ngày" khi bữa đó CHƯA có đơn → tạo đơn mới.
        // INSERT INTO daily_meal_order (...) = ghi 1 dòng mới với các cột: phòng/villa, khách đặt, ngày ăn, bữa,
        //   trạng thái, có nằm trong gói không, ghi chú, giờ đặt
        // VALUES (?, ?, ?, ?, ?, ?, ?, ?) = 8 dấu ? tương ứng 8 cột theo đúng thứ tự (điền bằng ps.setXxx bên dưới);
        //   mã đơn do DB tự sinh (RETURN_GENERATED_KEYS)
        // = THÊM 1 dòng vào đơn bữa ăn trong ngày(daily_meal_order) (mã đặt phòng, khách đặt, ngày ăn,
        String sql = "INSERT INTO daily_meal_order (room_booking_id, ordered_by_guest_profile_id, order_date, "
                   // = bữa, trạng thái đơn, có trong gói, ghi chú đặc biệt, giờ đặt)
                   + "meal_time, order_status, is_package_included, special_instructions, ordered_at) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";  // = với giá trị (?, ?, ?, ?, ?, ?, ?, ?)
        // Chuẩn bị câu lệnh, yêu cầu trả khoá tự tăng (RETURN_GENERATED_KEYS).
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            // ? 1 = room_booking_id.
            ps.setInt(1, order.getRoomBookingId());
            // Người đặt null (dữ liệu cũ) →
            if (order.getOrderedByGuestProfileId() == null) {
                // ghi NULL;
                ps.setNull(2, Types.INTEGER);
            } else {
                // ngược lại ? 2 = ordered_by_guest_profile_id.
                ps.setInt(2, order.getOrderedByGuestProfileId());
            }
            // ? 3 = order_date.
            ps.setDate(3, Date.valueOf(order.getOrderDate()));
            // ? 4 = meal_time ("Lunch").
            ps.setString(4, order.getMealTime());
            // ? 5 = order_status ("Ordered").
            ps.setString(5, order.getOrderStatus());
            // ? 6 = is_package_included.
            ps.setBoolean(6, order.isPackageIncluded());
            // ? 7 = special_instructions (có thể kèm dòng [D6]).
            ps.setString(7, order.getSpecialInstructions());
            // Lúc đặt lấy từ Clock của Service (cùng đồng hồ với kiểm tra 5 phút), không dùng SYSDATETIME() của DB
            // Không có lúc đặt →
            if (order.getOrderedAt() == null) {
                // ghi NULL;
                ps.setNull(8, Types.TIMESTAMP);
            } else {
                // ngược lại ? 8 = ordered_at (mốc tính 5 phút).
                ps.setTimestamp(8, Timestamp.valueOf(order.getOrderedAt()));
            }
            // Chạy INSERT.
            // SSMS xem dữ liệu (database TheGrandHaven, dòng mới nhất ở trên): SELECT TOP 20 * FROM daily_meal_order
            //   ORDER BY meal_order_id DESC;
            ps.executeUpdate();
            // Đọc khoá vừa sinh,
            try (ResultSet keys = ps.getGeneratedKeys()) {
                // có →
                if (keys.next()) {
                    // trả meal_order_id mới.
                    return keys.getInt(1);
                }
            }
        }
        // Không đọc được khoá → ném SQLException (Service rollback, báo M4-013).
        throw new SQLException("Không lấy được meal_order_id vừa tạo");
    }

    /** {@inheritDoc} */
    @Override
    // xoá món cũ rồi thêm món mới
    // LUỒNG Xác nhận món · 7 → 5e: MealOrderServiceImpl.java dòng 477 (gói "trưa hoặc tối" mà chọn cả hai → lỗi
    //   M4-014, rollback)
    // [DB] DELETE rồi INSERT bảng meal_order_item (Module 4): ghi lại danh sách món của bữa
    // [DB] Xem trong SSMS: SELECT TOP 20 i.*, m.item_name FROM meal_order_item i JOIN menu_item m ON m.menu_item_id =
    //   i.menu_item_id ORDER BY i.order_item_id DESC;
    public void replaceItems(Connection conn, int mealOrderId, List<MealOrderItem> items) throws SQLException {
        // Chuẩn bị câu DELETE các dòng món cũ của đơn,
        // [DỊCH SQL → TIẾNG VIỆT] XOÁ toàn bộ dòng món cũ của đơn (meal_order_item) có meal_order_id = ? — trước khi
        //   ghi lại danh sách món mới khi khách sửa món.
        // NÚT BẤM / TRANG: Nút "Xác nhận món trong ngày" khi bữa đã có đơn → xoá danh sách món cũ rồi ghi lại danh
        //   sách mới.
        // = XOÁ khỏi dòng món của đơn(meal_order_item) ĐIỀU KIỆN: mã đơn = ?
        try (PreparedStatement delete = conn.prepareStatement("DELETE FROM meal_order_item WHERE meal_order_id = ?")) {
            // ? 1 = mealOrderId,
            delete.setInt(1, mealOrderId);
            // chạy DELETE.
            // SSMS xem dữ liệu (database TheGrandHaven): SELECT * FROM meal_order_item WHERE meal_order_id = 15;  --
            //   thay 15 bằng số trong mã đơn MO-15
            delete.executeUpdate();
        }
        // sql: INSERT 1 dòng meal_order_item.
        // [DỊCH SQL → TIẾNG VIỆT] THÊM 1 dòng món vào đơn: ghi (mã đơn, mã món, số lượng, giá món tại thời điểm đặt)
        //   vào bảng meal_order_item; 4 dấu ? điền ở dưới.
        // NÚT BẤM / TRANG: Nút "Xác nhận món trong ngày": ghi từng món khách đã chọn (kèm số lượng) vào đơn.
        // = THÊM 1 dòng vào dòng món của đơn(meal_order_item) (mã đơn, mã món, số lượng, giá lúc đặt)
        String sql = "INSERT INTO meal_order_item (meal_order_id, menu_item_id, quantity, item_price_at_order) "
                   + "VALUES (?, ?, ?, ?)";  // = với giá trị (?, ?, ?, ?)
        // Chuẩn bị câu INSERT trên conn.
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            // Duyệt từng dòng món mới:
            for (MealOrderItem item : items) {
                // ? 1 = meal_order_id,
                ps.setInt(1, mealOrderId);
                // ? 2 = menu_item_id,
                ps.setInt(2, item.getMenuItemId());
                // ? 3 = quantity,
                ps.setInt(3, item.getQuantity());
                // ? 4 = item_price_at_order (giá lấy từ DB lúc đặt),
                ps.setBigDecimal(4, item.getItemPriceAtOrder());
                // đưa vào lô (batch).
                ps.addBatch();
            }
            // Chạy cả lô INSERT một lần.
            // SSMS xem dữ liệu (database TheGrandHaven, dòng mới nhất ở trên): SELECT TOP 20 * FROM meal_order_item
            //   ORDER BY order_item_id DESC;
            ps.executeBatch();
        }
    }

    /** {@inheritDoc} */
    @Override
    // UPDATE ghi chú của đơn
    // LUỒNG Xác nhận món · 7 → 5e: MealOrderServiceImpl.java dòng 477 (gói "trưa hoặc tối" mà chọn cả hai → lỗi
    //   M4-014, rollback)
    // [DB] UPDATE bảng daily_meal_order (Module 4): sửa cột special_instructions (ghi chú)
    // [DB] Xem trong SSMS: SELECT TOP 20 * FROM daily_meal_order ORDER BY meal_order_id DESC;
    public int updateInstructions(Connection conn, int mealOrderId, String text) throws SQLException {
        // Chuẩn bị câu UPDATE special_instructions.
        // [DỊCH SQL → TIẾNG VIỆT] SỬA ghi chú đặc biệt (special_instructions) của đơn có meal_order_id = ?  (UPDATE
        //   ... SET = đổi giá trị cột).
        // NÚT BẤM / TRANG: Nút "Xác nhận món trong ngày": lưu ghi chú ăn uống của khách (nếu có nhập).
        try (PreparedStatement ps = conn.prepareStatement(
                // = SỬA đơn bữa ăn trong ngày(daily_meal_order) đặt ghi chú đặc biệt = ? ĐIỀU KIỆN: mã đơn = ?
                "UPDATE daily_meal_order SET special_instructions = ? WHERE meal_order_id = ?")) {
            // ? 1 = ghi chú mới.
            ps.setString(1, text);
            // ? 2 = mealOrderId.
            ps.setInt(2, mealOrderId);
            // Chạy và trả số dòng cập nhật.
            // SSMS xem dữ liệu (database TheGrandHaven): SELECT * FROM daily_meal_order WHERE meal_order_id = 15;  --
            //   thay 15 bằng số trong mã đơn MO-15
            return ps.executeUpdate();
        }
    }

    /** {@inheritDoc} */
    @Override
    // Đổi trạng thái có điều kiện (CAS): chỉ đổi khi trạng thái hiện tại đúng bằng fromDbValue.
    // [DB] UPDATE bảng daily_meal_order (Module 4): đổi cột order_status (trạng thái bếp)
    // [DB] Xem trong SSMS: SELECT TOP 20 * FROM daily_meal_order ORDER BY meal_order_id DESC;
    public int updateStatus(Connection conn, int mealOrderId, String fromDbValue, String toDbValue)
            throws SQLException {
        // Chuẩn bị câu UPDATE … WHERE meal_order_id = ? AND order_status = ?.
        // [DỊCH SQL → TIẾNG VIỆT] ĐỔI TRẠNG THÁI đơn: SET order_status = ? (trạng thái mới) cho đơn meal_order_id = ?,
        // NÚT BẤM / TRANG: Màn BẾP: các nút "Bắt đầu nấu", "Đã nấu xong", "Đã mang tới villa" (POST
        //   /fnb/chef/order-status); cũng dùng khi huỷ bữa (→ Đã huỷ).
        // CHỈ KHI trạng thái hiện tại đúng bằng giá trị mong đợi (AND order_status = ? — kiểm tra 'đang ở bước đúng',
        //   tránh hai người đổi chồng nhau). Số dòng bị sửa = 0 nghĩa là trạng thái đã bị người khác đổi trước.
        try (PreparedStatement ps = conn.prepareStatement(
                // = SỬA đơn bữa ăn trong ngày(daily_meal_order) đặt trạng thái đơn = ? ĐIỀU KIỆN: mã đơn = ? VÀ trạng
                //   thái đơn = ?
                "UPDATE daily_meal_order SET order_status = ? WHERE meal_order_id = ? AND order_status = ?")) {
            // ? 1 = trạng thái mới.
            ps.setString(1, toDbValue);
            // ? 2 = mealOrderId.
            ps.setInt(2, mealOrderId);
            // ? 3 = trạng thái cũ mong đợi.
            ps.setString(3, fromDbValue);
            // Trả số dòng đổi: 0 nghĩa là người khác đã đổi trước (Service báo M4-007).
            // SSMS xem dữ liệu (database TheGrandHaven): SELECT * FROM daily_meal_order WHERE meal_order_id = 15;  --
            //   thay 15 bằng số trong mã đơn MO-15
            return ps.executeUpdate();
        }
    }

    /** {@inheritDoc} */
    @Override
    // Đọc trạng thái hiện tại của đơn kèm khoá dòng (bếp đổi trạng thái).
    // [DB] SELECT bảng daily_meal_order (Module 4) có khoá dòng: đọc order_status trước khi đổi
    // [DB] Xem trong SSMS: SELECT TOP 20 * FROM daily_meal_order ORDER BY meal_order_id DESC;
    public String findStatusForUpdate(Connection conn, int mealOrderId) throws SQLException {
        // Chuẩn bị câu SELECT … WITH (UPDLOCK, ROWLOCK).
        // [DỊCH SQL → TIẾNG VIỆT] ĐỌC trạng thái hiện tại của đơn (meal_order_id = ?) và KHOÁ dòng đó (UPDLOCK,
        //   ROWLOCK) để đổi trạng thái an toàn trong cùng transaction.
        // NÚT BẤM / TRANG: Màn BẾP: ngay trước khi bấm "Bắt đầu nấu" / "Đã nấu xong" / "Đã mang tới villa", kiểm tra
        //   đơn đang ở đúng bước.
        try (PreparedStatement ps = conn.prepareStatement(
                // = lấy trạng thái đơn từ đơn bữa ăn trong ngày(daily_meal_order) [khoá dòng này] ĐIỀU KIỆN: mã đơn =
                //   ?
                "SELECT order_status FROM daily_meal_order WITH (UPDLOCK, ROWLOCK) WHERE meal_order_id = ?")) {
            // ? 1 = mealOrderId.
            ps.setInt(1, mealOrderId);
            // Chạy truy vấn,
            // SSMS xem dữ liệu (database TheGrandHaven): SELECT TOP 20 * FROM daily_meal_order ORDER BY meal_order_id
            //   DESC;
            try (ResultSet rs = ps.executeQuery()) {
                // có → chuỗi trạng thái; không → null.
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }

    /** {@inheritDoc} */
    @Override
    // Dòng món của mọi đơn bữa trong gói trong 1 ngày cho bảng bếp.
    // [DB] SELECT daily_meal_order + room_booking (Module 2) + meal_order_item + menu_item: phiếu bếp trong ngày
    // [DB] Xem trong SSMS: SELECT o.meal_order_id, rb.assigned_villa_number, o.meal_time, o.order_status,
    //   m.item_name, i.quantity FROM daily_meal_order o JOIN room_booking rb ON rb.room_booking_id = o.room_booking_id
    //   JOIN meal_order_item i ON i.meal_order_id = o.meal_order_id JOIN menu_item m ON m.menu_item_id =
    //   i.menu_item_id;
    public List<KitchenOrderRow> findKitchenRowsByDate(LocalDate date) throws SQLException {
        // sql = KITCHEN_ROWS + lọc ngày, bỏ đơn huỷ / chờ thanh toán, sắp Sáng → Trưa → Tối, rồi theo đơn và tên món.
        // [DỊCH SQL → TIẾNG VIỆT] Bảng BẾP theo ngày = KITCHEN_ROWS (đơn + số villa + món + số lượng) cộng thêm:
        // NÚT BẤM / TRANG: Màn BẾP: danh sách đơn của cả ngày /fnb/chef/dashboard.
        // WHERE o.order_date = ? = đúng ngày bếp xem · order_status NOT IN ('Cancelled','Pending Payment') = bỏ đơn
        //   đã huỷ và đơn chờ thanh toán
        //   ORDER BY CASE meal_time ... = sắp Sáng (1) → Trưa (2) → Tối (3), rồi theo mã đơn, rồi theo tên món
        String sql = KITCHEN_ROWS  // = [KITCHEN_ROWS: đơn+villa+món+số lượng]
                   // = ĐIỀU KIỆN: ngày ăn = ? VÀ trạng thái đơn KHÔNG thuộc ('Đã huỷ', 'Chờ thanh toán')
                   + "WHERE o.order_date = ? AND o.order_status NOT IN (N'Cancelled', N'Pending Payment') "
                   // = sắp theo tuỳ bữa nếu 'Sáng' thì 1 nếu 'Trưa' thì 2 còn lại 3 hết,
                   + "ORDER BY CASE o.meal_time WHEN N'Breakfast' THEN 1 WHEN N'Lunch' THEN 2 ELSE 3 END, "
                   + "         o.meal_order_id, mi.item_name";  // = mã đơn, tên món
        // Mở Connection riêng.
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // ? 1 = ngày.
            ps.setDate(1, Date.valueOf(date));
            // Đọc kết quả thành danh sách KitchenOrderRow (readRows).
            return readRows(ps);
        }
    }

    /** {@inheritDoc} */
    @Override
    // Dòng món của 1 đơn cho trang chi tiết bếp.
    // [DB] SELECT daily_meal_order + room_booking + meal_order_item + menu_item: một phiếu bếp
    // [DB] Xem trong SSMS: SELECT o.meal_order_id, rb.assigned_villa_number, o.meal_time, o.order_status,
    //   m.item_name, i.quantity FROM daily_meal_order o JOIN room_booking rb ON rb.room_booking_id = o.room_booking_id
    //   JOIN meal_order_item i ON i.meal_order_id = o.meal_order_id JOIN menu_item m ON m.menu_item_id =
    //   i.menu_item_id;
    public List<KitchenOrderRow> findKitchenRowsByOrder(int mealOrderId) throws SQLException {
        // sql = KITCHEN_ROWS + lọc đúng đơn, sắp theo tên món.
        // [DỊCH SQL → TIẾNG VIỆT] Chi tiết 1 đơn cho bếp = KITCHEN_ROWS + WHERE meal_order_id = ? (đúng đơn đó) +
        //   ORDER BY tên món (A→Z).
        // NÚT BẤM / TRANG: Màn BẾP: bấm vào 1 đơn → trang chi tiết đơn /fnb/chef/order.
        // = [KITCHEN_ROWS: đơn+villa+món+số lượng] ĐIỀU KIỆN: mã đơn = ? sắp theo tên món
        String sql = KITCHEN_ROWS + "WHERE o.meal_order_id = ? ORDER BY mi.item_name";
        // Mở Connection riêng.
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // ? 1 = mealOrderId.
            ps.setInt(1, mealOrderId);
            // Đọc kết quả thành danh sách.
            return readRows(ps);
        }
    }

    // Đổi ResultSet của Q-KROWS thành danh sách KitchenOrderRow.
    private List<KitchenOrderRow> readRows(PreparedStatement ps) throws SQLException {
        // rows: kết quả.
        List<KitchenOrderRow> rows = new ArrayList<>();
        // Chạy truy vấn,
        // SSMS xem dữ liệu (database TheGrandHaven): SELECT TOP 20 * FROM daily_meal_order ORDER BY meal_order_id DESC;
        try (ResultSet rs = ps.executeQuery()) {
            // mỗi dòng →
            while (rs.next()) {
                // tạo KitchenOrderRow(id đơn, "MEAL", bữa, giờ phục vụ = null, trạng thái, số villa, tên món, số
                //   suất, ghi chú, trong gói?, ngày) và thêm vào rows.
                rows.add(new KitchenOrderRow(rs.getInt("meal_order_id"), "MEAL", rs.getString("meal_time"), null,
                        rs.getString("order_status"), rs.getString("assigned_villa_number"),
                        rs.getString("item_name"), rs.getInt("quantity"),
                        rs.getString("special_instructions"), rs.getBoolean("is_package_included"),
                        rs.getDate("order_date").toLocalDate()));
            }
        }
        // Trả danh sách.
        return rows;
    }

    // Đổi 1 dòng ResultSet (cột ORDER_COLUMNS) thành DailyMealOrder.
    private DailyMealOrder mapOrder(ResultSet rs) throws SQLException {
        // order = đối tượng mới:
        DailyMealOrder order = new DailyMealOrder();
        // meal_order_id,
        order.setMealOrderId(rs.getInt("meal_order_id"));
        // room_booking_id,
        order.setRoomBookingId(rs.getInt("room_booking_id"));
        // orderedBy = ordered_by_guest_profile_id (getInt trả 0 nếu NULL),
        int orderedBy = rs.getInt("ordered_by_guest_profile_id");
        // wasNull() kiểm tra NULL thật → gán null; ngược lại gán số,
        order.setOrderedByGuestProfileId(rs.wasNull() ? null : orderedBy);
        // order_date,
        order.setOrderDate(rs.getDate("order_date").toLocalDate());
        // meal_time,
        order.setMealTime(rs.getString("meal_time"));
        // order_status,
        order.setOrderStatus(rs.getString("order_status"));
        // is_package_included,
        order.setPackageIncluded(rs.getBoolean("is_package_included"));
        // special_instructions,
        order.setSpecialInstructions(rs.getString("special_instructions"));
        // orderedAt = ordered_at (có thể NULL),
        Timestamp orderedAt = rs.getTimestamp("ordered_at");
        // gán LocalDateTime hoặc null.
        order.setOrderedAt(orderedAt == null ? null : orderedAt.toLocalDateTime());
        // Trả đơn.
        return order;
    }
}
