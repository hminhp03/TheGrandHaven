package com.grandhaven.dao.impl;

import com.grandhaven.dao.ExtraFbOrderDao;
import com.grandhaven.dto.response.KitchenOrderRow;
import com.grandhaven.model.ExtraFbOrder;
import com.grandhaven.model.ExtraFbOrderItem;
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
import java.util.List;

/**
 * ExtraFbOrderDaoImpl — SQL cho {@code extra_fb_order}, {@code extra_fb_order_item}.
 *
 * <p>Layer:   DAO (implementation)
 * <p>Module:  4 — Dietary F&amp;B Management
 * <p>UC:      UC19, UC17, UC18
 * <p>BR:      BR-03 (Q-KROWS-EX không có tên khách), BR-07
 * <p>Actor:   Guest, Chef
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 */
// DAO bảng extra_fb_order và extra_fb_order_item (đơn gọi thêm); ExtraFbServiceImpl và MealOrderServiceImpl gọi.
public class ExtraFbOrderDaoImpl implements ExtraFbOrderDao {

    // ORDER_COLUMNS: các cột của đơn gọi thêm dùng chung (khớp mapOrder()).
    // [DỊCH SQL → TIẾNG VIỆT] ORDER_COLUMNS (đơn GỌI THÊM, bảng extra_fb_order, bí danh e): mã đơn, mã đặt
    //   phòng/villa, khách đặt, ngày, giờ phục vụ,
    // NÚT BẤM / TRANG: Nút "Gọi thêm · Tính vào biệt thự" (alacarte-selection.jsp, POST /fnb/alacarte) ghi đơn bằng
    //   các cột này; trang xác nhận đọc lại.
    // tổng tiền (total_amount), trạng thái, cách thanh toán (payment_mode: tính vào hoá đơn villa hoặc thanh toán
    //   ngay), mã giao dịch cổng (gateway_txn_ref).
    private static final String ORDER_COLUMNS =  // = [các cột đơn ở trên]
            // = mã đơn gọi thêm, mã đặt phòng, khách đặt, ngày ăn, giờ phục vụ,
            "e.extra_fb_order_id, e.room_booking_id, e.ordered_by_guest_profile_id, e.order_date, e.order_time, "
          // = tổng tiền, trạng thái đơn, cách thanh toán, mã giao dịch cổng
          + "e.total_amount, e.order_status, e.payment_mode, e.gateway_txn_ref";

    // Q-KROWS-EX — ADR-M4-008: không có tên khách
    // KITCHEN_ROWS (Q-KROWS-EX): SELECT/JOIN dòng món đơn gọi thêm cho bếp — chỉ số villa, không có tên khách.
    // [DỊCH SQL → TIẾNG VIỆT] KITCHEN_ROWS — phần đầu câu SQL cho BẾP (đơn gọi thêm), mỗi dòng = 1 món của 1 đơn:
    // NÚT BẤM / TRANG: Màn hình BẾP (Chef): đơn gọi thêm hiện cùng bảng /fnb/chef/dashboard và /fnb/chef/order.
    //   SELECT = mã đơn, giờ phục vụ, trạng thái, SỐ VILLA, tên món, số lượng (không có tên khách)
    // FROM extra_fb_order e JOIN room_booking rb (lấy số villa) JOIN extra_fb_order_item i (các món của đơn) JOIN
    //   menu_item mi (tên món)
    private static final String KITCHEN_ROWS =  // = [KITCHEN_ROWS: đơn+villa+món+số lượng]
            // = lấy mã đơn gọi thêm, giờ phục vụ, trạng thái đơn,
            "SELECT e.extra_fb_order_id, e.order_time, e.order_status, "
          + "       rb.assigned_villa_number, mi.item_name, i.quantity "  // = số villa, tên món, số lượng
          + "FROM extra_fb_order e "  // = từ đơn gọi thêm(extra_fb_order) e
          // = nối với đặt phòng/villa(room_booking) rb khi mã đặt phòng = mã đặt phòng
          + "JOIN room_booking rb       ON rb.room_booking_id  = e.room_booking_id "
          // = nối với dòng món đơn gọi thêm(extra_fb_order_item) i khi mã đơn gọi thêm = mã đơn gọi thêm
          + "JOIN extra_fb_order_item i ON i.extra_fb_order_id = e.extra_fb_order_id "
          // = nối với thực đơn(menu_item) mi khi mã món = mã món
          + "JOIN menu_item mi          ON mi.menu_item_id     = i.menu_item_id ";

    /** {@inheritDoc} */
    @Override
    // INSERT 1 đơn gọi thêm trong transaction conn; trả extra_fb_order_id mới.
    // [DB] INSERT bảng extra_fb_order (Module 4): tạo đơn gọi thêm
    // [DB] Xem trong SSMS: SELECT TOP 20 * FROM extra_fb_order ORDER BY extra_fb_order_id DESC;
    public int insert(Connection conn, ExtraFbOrder order) throws SQLException {
        // sql: 8 cột, 8 dấu ?.
        // [DỊCH SQL → TIẾNG VIỆT] THÊM 1 đơn gọi thêm vào bảng extra_fb_order: (phòng/villa, khách đặt, ngày, giờ,
        //   tổng tiền, trạng thái, cách thanh toán, mã giao dịch) = 8 dấu ? điền bên dưới; mã đơn DB tự sinh.
        // NÚT BẤM / TRANG: Nút "Gọi thêm · Tính vào biệt thự": tạo đơn gọi thêm mới.
        // = THÊM 1 dòng vào đơn gọi thêm(extra_fb_order) (mã đặt phòng, khách đặt, ngày ăn,
        String sql = "INSERT INTO extra_fb_order (room_booking_id, ordered_by_guest_profile_id, order_date, "
                   // = giờ phục vụ, tổng tiền, trạng thái đơn, cách thanh toán, mã giao dịch cổng)
                   + "order_time, total_amount, order_status, payment_mode, gateway_txn_ref) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";  // = với giá trị (?, ?, ?, ?, ?, ?, ?, ?)
        // Chuẩn bị câu lệnh, yêu cầu trả khoá tự tăng.
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            // ? 1 = room_booking_id.
            ps.setInt(1, order.getRoomBookingId());
            // Người đặt null →
            if (order.getOrderedByGuestProfileId() == null) {
                // ghi NULL;
                ps.setNull(2, Types.INTEGER);
            } else {
                // ngược lại ? 2 = ordered_by_guest_profile_id.
                ps.setInt(2, order.getOrderedByGuestProfileId());
            }
            // ? 3 = order_date.
            ps.setDate(3, Date.valueOf(order.getOrderDate()));
            // ? 4 = order_time (giờ phục vụ).
            ps.setTimestamp(4, Timestamp.valueOf(order.getOrderTime()));
            // ? 5 = total_amount.
            ps.setBigDecimal(5, order.getTotalAmount());
            // ? 6 = order_status ("Ordered").
            ps.setString(6, order.getOrderStatus());
            // ? 7 = payment_mode ("ROOM").
            ps.setString(7, order.getPaymentMode());
            // ? 8 = gateway_txn_ref (null).
            ps.setString(8, order.getGatewayTxnRef());
            // Chạy INSERT.
            // SSMS xem dữ liệu (database TheGrandHaven, dòng mới nhất ở trên): SELECT TOP 20 * FROM extra_fb_order
            //   ORDER BY extra_fb_order_id DESC;
            ps.executeUpdate();
            // Đọc khoá vừa sinh,
            try (ResultSet keys = ps.getGeneratedKeys()) {
                // có →
                if (keys.next()) {
                    // trả id mới.
                    return keys.getInt(1);
                }
            }
        }
        // Không có khoá → ném SQLException.
        throw new SQLException("Không lấy được extra_fb_order_id vừa tạo");
    }

    /** {@inheritDoc} */
    @Override
    // INSERT các dòng món của đơn gọi thêm (theo lô) trong transaction conn.
    // [DB] INSERT bảng extra_fb_order_item (Module 4): các món của đơn gọi thêm
    // [DB] Xem trong SSMS: SELECT TOP 20 x.*, m.item_name FROM extra_fb_order_item x JOIN menu_item m ON
    //   m.menu_item_id = x.menu_item_id ORDER BY x.extra_fb_item_id DESC;
    public void insertItems(Connection conn, int extraFbOrderId, List<ExtraFbOrderItem> items) throws SQLException {
        // sql: INSERT 1 dòng extra_fb_order_item.
        // [DỊCH SQL → TIẾNG VIỆT] THÊM 1 dòng món vào đơn gọi thêm: (mã đơn, mã món, số lượng, giá món tại thời điểm
        //   đặt) vào bảng extra_fb_order_item.
        // NÚT BẤM / TRANG: Nút "Gọi thêm · Tính vào biệt thự": ghi từng món gọi thêm (kèm số lượng) vào đơn.
        // = THÊM 1 dòng vào dòng món đơn gọi thêm(extra_fb_order_item) (mã đơn gọi thêm, mã món, số lượng, giá lúc
        //   đặt)
        String sql = "INSERT INTO extra_fb_order_item (extra_fb_order_id, menu_item_id, quantity, item_price_at_order) "
                   + "VALUES (?, ?, ?, ?)";  // = với giá trị (?, ?, ?, ?)
        // Chuẩn bị câu lệnh trên conn.
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            // Duyệt từng dòng món:
            for (ExtraFbOrderItem item : items) {
                // ? 1 = extra_fb_order_id,
                ps.setInt(1, extraFbOrderId);
                // ? 2 = menu_item_id,
                ps.setInt(2, item.getMenuItemId());
                // ? 3 = quantity,
                ps.setInt(3, item.getQuantity());
                // ? 4 = item_price_at_order,
                ps.setBigDecimal(4, item.getItemPriceAtOrder());
                // đưa vào lô.
                ps.addBatch();
            }
            // Chạy cả lô.
            // SSMS xem dữ liệu (database TheGrandHaven, dòng mới nhất ở trên): SELECT TOP 20 * FROM
            //   extra_fb_order_item ORDER BY extra_fb_item_id DESC;
            ps.executeBatch();
        }
    }

    /** {@inheritDoc} */
    @Override
    // Các đơn gọi thêm còn hiệu lực của khách trong 1 ngày (sắp theo giờ phục vụ).
    // [DB] SELECT bảng extra_fb_order (Module 4): đơn gọi thêm của khách trong ngày
    // [DB] Xem trong SSMS: SELECT TOP 20 * FROM extra_fb_order ORDER BY extra_fb_order_id DESC;
    public List<ExtraFbOrder> findByGuestAndDate(int guestProfileId, LocalDate date) throws SQLException {
        // sql: lọc người đặt, ngày, bỏ đơn huỷ.
        // [DỊCH SQL → TIẾNG VIỆT] Lấy các đơn gọi thêm của khách trong 1 ngày:
        // NÚT BẤM / TRANG: Phần "Gọi thêm" trên trang xác nhận /fnb/meals/confirmation (các đơn EX-... của ngày).
        // WHERE = đúng khách (? 1) VÀ đúng ngày (? 2) VÀ chưa huỷ · ORDER BY order_time, mã đơn = sắp theo giờ phục
        //   vụ rồi theo mã đơn
        // = lấy [các cột đơn ở trên] từ đơn gọi thêm(extra_fb_order) e
        String sql = "SELECT " + ORDER_COLUMNS + " FROM extra_fb_order e "
                   // = ĐIỀU KIỆN: khách đặt = ? VÀ ngày ăn = ?
                   + "WHERE e.ordered_by_guest_profile_id = ? AND e.order_date = ? "
                   // = VÀ trạng thái đơn khác 'Đã huỷ' sắp theo giờ phục vụ, mã đơn gọi thêm
                   + "  AND e.order_status <> N'Cancelled' ORDER BY e.order_time, e.extra_fb_order_id";
        // orders: kết quả.
        List<ExtraFbOrder> orders = new ArrayList<>();
        // Mở Connection riêng.
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // ? 1 = guestProfileId.
            ps.setInt(1, guestProfileId);
            // ? 2 = ngày.
            ps.setDate(2, Date.valueOf(date));
            // Chạy truy vấn,
            // SSMS xem dữ liệu (database TheGrandHaven): SELECT TOP 20 * FROM extra_fb_order ORDER BY
            //   extra_fb_order_id DESC;
            try (ResultSet rs = ps.executeQuery()) {
                // mỗi dòng →
                while (rs.next()) {
                    // đổi thành ExtraFbOrder và thêm vào orders.
                    orders.add(mapOrder(rs));
                }
            }
        }
        // Trả danh sách.
        return orders;
    }

    /** {@inheritDoc} */
    @Override
    // Các dòng món của 1 đơn gọi thêm.
    // [DB] SELECT bảng extra_fb_order_item (Module 4): các món trong một đơn gọi thêm
    // [DB] Xem trong SSMS: SELECT TOP 20 x.*, m.item_name FROM extra_fb_order_item x JOIN menu_item m ON
    //   m.menu_item_id = x.menu_item_id ORDER BY x.extra_fb_item_id DESC;
    public List<ExtraFbOrderItem> findItems(int extraFbOrderId) throws SQLException {
        // sql: các cột của extra_fb_order_item, sắp theo thứ tự thêm.
        // [DỊCH SQL → TIẾNG VIỆT] Lấy các DÒNG MÓN của 1 đơn gọi thêm (extra_fb_order_id = ?), sắp theo thứ tự thêm
        //   vào (extra_fb_item_id).
        // NÚT BẤM / TRANG: Phần "Gọi thêm" trên trang xác nhận: các món trong từng đơn EX-...
        // = lấy mã dòng món gọi thêm, mã đơn gọi thêm, mã món, số lượng, giá lúc đặt
        String sql = "SELECT extra_fb_item_id, extra_fb_order_id, menu_item_id, quantity, item_price_at_order "
                   // = từ dòng món đơn gọi thêm(extra_fb_order_item) ĐIỀU KIỆN: mã đơn gọi thêm = ? sắp theo mã dòng
                   //   món gọi thêm
                   + "FROM extra_fb_order_item WHERE extra_fb_order_id = ? ORDER BY extra_fb_item_id";
        // items: kết quả.
        List<ExtraFbOrderItem> items = new ArrayList<>();
        // Mở Connection riêng.
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // ? 1 = extraFbOrderId.
            ps.setInt(1, extraFbOrderId);
            // Chạy truy vấn,
            // SSMS xem dữ liệu (database TheGrandHaven): SELECT TOP 20 * FROM extra_fb_order_item ORDER BY
            //   extra_fb_item_id DESC;
            try (ResultSet rs = ps.executeQuery()) {
                // mỗi dòng →
                while (rs.next()) {
                    // tạo ExtraFbOrderItem(menu_item_id, quantity, item_price_at_order),
                    ExtraFbOrderItem item = new ExtraFbOrderItem(rs.getInt("menu_item_id"), rs.getInt("quantity"),
                            rs.getBigDecimal("item_price_at_order"));
                    // gán extra_fb_item_id,
                    item.setExtraFbItemId(rs.getInt("extra_fb_item_id"));
                    // gán extra_fb_order_id,
                    item.setExtraFbOrderId(rs.getInt("extra_fb_order_id"));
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
    // Đổi trạng thái có điều kiện (CAS) cho đơn gọi thêm.
    // [DB] UPDATE bảng extra_fb_order (Module 4): đổi cột order_status
    // [DB] Xem trong SSMS: SELECT TOP 20 * FROM extra_fb_order ORDER BY extra_fb_order_id DESC;
    public int updateStatus(Connection conn, int extraFbOrderId, String fromDbValue, String toDbValue)
            throws SQLException {
        // Chuẩn bị câu UPDATE … WHERE id = ? AND order_status = ?.
        // [DỊCH SQL → TIẾNG VIỆT] ĐỔI TRẠNG THÁI đơn gọi thêm: SET order_status = ? cho đơn extra_fb_order_id = ?,
        //   chỉ khi trạng thái hiện tại đúng giá trị mong đợi (AND order_status = ?);
        // NÚT BẤM / TRANG: Màn BẾP: các nút "Bắt đầu nấu", "Đã nấu xong", "Đã mang tới villa" cho đơn gọi thêm.
        //   số dòng sửa = 0 nghĩa là đã có người đổi trước.
        try (PreparedStatement ps = conn.prepareStatement(
                // = SỬA đơn gọi thêm(extra_fb_order) đặt trạng thái đơn = ? ĐIỀU KIỆN: mã đơn gọi thêm = ? VÀ trạng
                //   thái đơn = ?
                "UPDATE extra_fb_order SET order_status = ? WHERE extra_fb_order_id = ? AND order_status = ?")) {
            // ? 1 = trạng thái mới.
            ps.setString(1, toDbValue);
            // ? 2 = extraFbOrderId.
            ps.setInt(2, extraFbOrderId);
            // ? 3 = trạng thái cũ mong đợi.
            ps.setString(3, fromDbValue);
            // Trả số dòng đổi (0 = người khác đã đổi trước).
            // SSMS xem dữ liệu (database TheGrandHaven): SELECT * FROM extra_fb_order WHERE extra_fb_order_id = 15;
            //   -- thay 15 bằng số trong mã đơn EX-15
            return ps.executeUpdate();
        }
    }

    /** {@inheritDoc} */
    @Override
    // Đọc trạng thái hiện tại kèm khoá dòng.
    // [DB] SELECT bảng extra_fb_order (Module 4) có khoá dòng: đọc order_status trước khi đổi
    // [DB] Xem trong SSMS: SELECT TOP 20 * FROM extra_fb_order ORDER BY extra_fb_order_id DESC;
    public String findStatusForUpdate(Connection conn, int extraFbOrderId) throws SQLException {
        // Chuẩn bị câu SELECT … WITH (UPDLOCK, ROWLOCK).
        // [DỊCH SQL → TIẾNG VIỆT] ĐỌC trạng thái hiện tại của đơn gọi thêm (extra_fb_order_id = ?) và KHOÁ dòng đó
        //   (UPDLOCK, ROWLOCK) trong transaction.
        // NÚT BẤM / TRANG: Màn BẾP: kiểm tra đơn gọi thêm đang ở đúng bước trước khi đổi trạng thái.
        try (PreparedStatement ps = conn.prepareStatement(
                // = lấy trạng thái đơn từ đơn gọi thêm(extra_fb_order) [khoá dòng này] ĐIỀU KIỆN: mã đơn gọi thêm = ?
                "SELECT order_status FROM extra_fb_order WITH (UPDLOCK, ROWLOCK) WHERE extra_fb_order_id = ?")) {
            // ? 1 = extraFbOrderId.
            ps.setInt(1, extraFbOrderId);
            // Chạy truy vấn,
            // SSMS xem dữ liệu (database TheGrandHaven): SELECT TOP 20 * FROM extra_fb_order ORDER BY
            //   extra_fb_order_id DESC;
            try (ResultSet rs = ps.executeQuery()) {
                // có → chuỗi trạng thái; không → null.
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }

    /** {@inheritDoc} */
    @Override
    // Dòng món của mọi đơn gọi thêm trong 1 ngày cho bảng bếp.
    // [DB] SELECT extra_fb_order + room_booking (Module 2) + extra_fb_order_item + menu_item: phiếu gọi thêm trong
    //   ngày
    // [DB] Xem trong SSMS: SELECT e.extra_fb_order_id, rb.assigned_villa_number, e.order_status, m.item_name,
    //   x.quantity FROM extra_fb_order e JOIN room_booking rb ON rb.room_booking_id = e.room_booking_id JOIN
    //   extra_fb_order_item x ON x.extra_fb_order_id = e.extra_fb_order_id JOIN menu_item m ON m.menu_item_id =
    //   x.menu_item_id;
    public List<KitchenOrderRow> findKitchenRowsByDate(LocalDate date) throws SQLException {
        // sql = KITCHEN_ROWS + lọc ngày, bỏ đơn huỷ / chờ thanh toán, sắp theo giờ phục vụ.
        // [DỊCH SQL → TIẾNG VIỆT] Bảng BẾP theo ngày (đơn gọi thêm) = KITCHEN_ROWS + WHERE order_date = ? + bỏ đơn
        //   'Cancelled' / 'Pending Payment' + ORDER BY giờ phục vụ, mã đơn, tên món.
        // NÚT BẤM / TRANG: Màn BẾP: danh sách đơn gọi thêm của cả ngày /fnb/chef/dashboard.
        String sql = KITCHEN_ROWS  // = [KITCHEN_ROWS: đơn+villa+món+số lượng]
                   // = ĐIỀU KIỆN: ngày ăn = ? VÀ trạng thái đơn KHÔNG thuộc ('Đã huỷ', 'Chờ thanh toán')
                   + "WHERE e.order_date = ? AND e.order_status NOT IN (N'Cancelled', N'Pending Payment') "
                   // = sắp theo giờ phục vụ, mã đơn gọi thêm, tên món
                   + "ORDER BY e.order_time, e.extra_fb_order_id, mi.item_name";
        // Mở Connection riêng.
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // ? 1 = ngày.
            ps.setDate(1, Date.valueOf(date));
            // Đọc kết quả thành danh sách KitchenOrderRow.
            return readRows(ps);
        }
    }

    /** {@inheritDoc} */
    @Override
    // Dòng món của 1 đơn gọi thêm cho trang chi tiết bếp.
    // [DB] SELECT extra_fb_order + room_booking + extra_fb_order_item + menu_item: một phiếu gọi thêm
    // [DB] Xem trong SSMS: SELECT e.extra_fb_order_id, rb.assigned_villa_number, e.order_status, m.item_name,
    //   x.quantity FROM extra_fb_order e JOIN room_booking rb ON rb.room_booking_id = e.room_booking_id JOIN
    //   extra_fb_order_item x ON x.extra_fb_order_id = e.extra_fb_order_id JOIN menu_item m ON m.menu_item_id =
    //   x.menu_item_id;
    public List<KitchenOrderRow> findKitchenRowsByOrder(int extraFbOrderId) throws SQLException {
        // sql = KITCHEN_ROWS + lọc đúng đơn.
        // [DỊCH SQL → TIẾNG VIỆT] Chi tiết 1 đơn gọi thêm cho bếp = KITCHEN_ROWS + WHERE extra_fb_order_id = ? +
        //   ORDER BY tên món.
        // NÚT BẤM / TRANG: Màn BẾP: trang chi tiết đơn gọi thêm /fnb/chef/order.
        // = [KITCHEN_ROWS: đơn+villa+món+số lượng] ĐIỀU KIỆN: mã đơn gọi thêm = ? sắp theo tên món
        String sql = KITCHEN_ROWS + "WHERE e.extra_fb_order_id = ? ORDER BY mi.item_name";
        // Mở Connection riêng.
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            // ? 1 = extraFbOrderId.
            ps.setInt(1, extraFbOrderId);
            // Đọc kết quả.
            return readRows(ps);
        }
    }

    // Đổi ResultSet của Q-KROWS-EX thành danh sách KitchenOrderRow.
    private List<KitchenOrderRow> readRows(PreparedStatement ps) throws SQLException {
        // rows: kết quả.
        List<KitchenOrderRow> rows = new ArrayList<>();
        // Chạy truy vấn,
        // SSMS xem dữ liệu (database TheGrandHaven): SELECT TOP 20 * FROM extra_fb_order ORDER BY extra_fb_order_id
        //   DESC;
        try (ResultSet rs = ps.executeQuery()) {
            // mỗi dòng →
            while (rs.next()) {
                // tạo KitchenOrderRow(id đơn, "EXTRA", bữa = null, giờ phục vụ, trạng thái, villa, tên món, số lượng,
                //   ghi chú = null, trong gói = false) và thêm vào rows.
                rows.add(new KitchenOrderRow(rs.getInt("extra_fb_order_id"), "EXTRA", null,
                        rs.getTimestamp("order_time").toLocalDateTime(), rs.getString("order_status"),
                        rs.getString("assigned_villa_number"), rs.getString("item_name"),
                        rs.getInt("quantity"), null, false));
            }
        }
        // Trả danh sách.
        return rows;
    }

    // Đổi 1 dòng ResultSet (cột ORDER_COLUMNS) thành ExtraFbOrder.
    private ExtraFbOrder mapOrder(ResultSet rs) throws SQLException {
        // order = đối tượng mới:
        ExtraFbOrder order = new ExtraFbOrder();
        // extra_fb_order_id,
        order.setExtraFbOrderId(rs.getInt("extra_fb_order_id"));
        // room_booking_id,
        order.setRoomBookingId(rs.getInt("room_booking_id"));
        // orderedBy = ordered_by_guest_profile_id (0 nếu NULL),
        int orderedBy = rs.getInt("ordered_by_guest_profile_id");
        // wasNull() → null thật; ngược lại số,
        order.setOrderedByGuestProfileId(rs.wasNull() ? null : orderedBy);
        // order_date,
        order.setOrderDate(rs.getDate("order_date").toLocalDate());
        // order_time,
        order.setOrderTime(rs.getTimestamp("order_time").toLocalDateTime());
        // total_amount,
        order.setTotalAmount(rs.getBigDecimal("total_amount"));
        // order_status,
        order.setOrderStatus(rs.getString("order_status"));
        // payment_mode,
        order.setPaymentMode(rs.getString("payment_mode"));
        // gateway_txn_ref.
        order.setGatewayTxnRef(rs.getString("gateway_txn_ref"));
        // Trả đơn.
        return order;
    }
}
