package com.grandhaven.service.impl;

import com.grandhaven.constant.FnbErrorCode;
import com.grandhaven.constant.MealOrderStatus;
import com.grandhaven.constant.PaymentMode;
import com.grandhaven.dao.AuditLogDao;
import com.grandhaven.dao.ExtraFbOrderDao;
import com.grandhaven.dao.FolioDao;
import com.grandhaven.dao.FolioLineItemDao;
import com.grandhaven.dao.MenuItemDao;
import com.grandhaven.dao.RoomBookingDao;
import com.grandhaven.dao.impl.AuditLogDaoImpl;
import com.grandhaven.dao.impl.ExtraFbOrderDaoImpl;
import com.grandhaven.dao.impl.FolioDaoImpl;
import com.grandhaven.dao.impl.FolioLineItemDaoImpl;
import com.grandhaven.dao.impl.MenuItemDaoImpl;
import com.grandhaven.dao.impl.RoomBookingDaoImpl;
import com.grandhaven.dto.request.ExtraFbOrderRequest;
import com.grandhaven.dto.response.ActiveStay;
import com.grandhaven.dto.response.ExtraFbOrderResponse;
import com.grandhaven.dto.response.FilteredMenuResponse;
import com.grandhaven.dto.response.MenuItemDto;
import com.grandhaven.dto.response.OrderLineDto;
import com.grandhaven.exception.BusinessException;
import com.grandhaven.model.ExtraFbOrder;
import com.grandhaven.model.ExtraFbOrderItem;
import com.grandhaven.model.FolioLineItem;
import com.grandhaven.model.MenuItem;
import com.grandhaven.service.ExtraFbService;
import com.grandhaven.util.DbContext;
import com.grandhaven.util.FnbDisplayUtil;
import com.grandhaven.util.KitchenCutoffUtil;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * ExtraFbServiceImpl — UC19: gọi món thêm à-la-carte, cộng phí vào folio của phòng.
 *
 * <p>Layer:   Service (implementation)
 * <p>Module:  4 — Dietary F&amp;B Management
 * <p>UC:      UC19
 * <p>BR:      BR-02 (phí chưa trả chặn check-out — Module 5), BR-07 (gom phí về folio theo room_booking_id)
 * <p>Actor:   Guest
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   OrderAlacarteServlet → placeOrder()
 *     → RoomBookingDao.findActiveStayDetailForGuest() → MenuItemDao.findByIds() (giá từ DB, ADR-M4-004)
 *     → BEGIN TRAN → FolioDao.findOpenByRoomBookingForUpdate() (UPDLOCK)
 *     → ExtraFbOrderDao.insert() + insertItems() → FolioLineItemDao.insertM4Charge() → AuditLogDao
 *     → COMMIT  (ADR-M4-002: không tồn tại "đã gọi món nhưng chưa tính tiền")
 * </pre>
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 */
// Lớp cài đặt nghiệp vụ gọi thêm món tính phí (UC19), cộng phí vào folio của phòng (BR-07).
public class ExtraFbServiceImpl implements ExtraFbService {

    /** Giá trị {@code folio_line_item.charge_type} — theo dữ liệu mẫu chung của {@code resort (3).sql}. */
    // CHARGE_TYPE: loại phí ghi vào folio_line_item.charge_type để Module 5 nhận ra phí F&B.
    static final String CHARGE_TYPE = "Extra F&B (Room Charge)";
    // ALACARTE: giá trị menu_item.meal_type của món gọi thêm.
    private static final String ALACARTE = "A-la-carte";

    // DAO menu_item.
    private final MenuItemDao menuItemDao;
    // DAO extra_fb_order + extra_fb_order_item.
    private final ExtraFbOrderDao extraFbOrderDao;
    // DAO room_booking (phòng đang ở).
    private final RoomBookingDao roomBookingDao;
    // DAO folio (hoá đơn phòng của Module 5).
    private final FolioDao folioDao;
    // DAO folio_line_item (dòng phí).
    private final FolioLineItemDao folioLineItemDao;
    // DAO audit_log.
    private final AuditLogDao auditLogDao;
    // Giờ phục vụ từng bữa.
    private final KitchenCutoffUtil cutoff;
    // Đồng hồ (test truyền đồng hồ cố định).
    private final Clock clock;
    // Nguồn Connection.
    private final ConnectionSource connectionSource;

    /** Dùng trong Servlet. */
    // Constructor Servlet dùng: tự tạo DAO thật.
    public ExtraFbServiceImpl(KitchenCutoffUtil cutoff) {
        // Gọi constructor đầy đủ với DAO Impl thật, đồng hồ hệ thống, DbContext::getConnection.
        this(new MenuItemDaoImpl(), new ExtraFbOrderDaoImpl(), new RoomBookingDaoImpl(), new FolioDaoImpl(),
                new FolioLineItemDaoImpl(), new AuditLogDaoImpl(), cutoff, Clock.systemDefaultZone(),
                DbContext::getConnection);
    }

    /** Dùng trong unit test. */
    // Constructor đầy đủ (test truyền DAO giả).
    public ExtraFbServiceImpl(MenuItemDao menuItemDao, ExtraFbOrderDao extraFbOrderDao, RoomBookingDao roomBookingDao,
                              FolioDao folioDao, FolioLineItemDao folioLineItemDao, AuditLogDao auditLogDao,
                              KitchenCutoffUtil cutoff, Clock clock, ConnectionSource connectionSource) {
        // Gán từng tham số vào biến thành viên…
        this.menuItemDao = menuItemDao;
        this.extraFbOrderDao = extraFbOrderDao;
        this.roomBookingDao = roomBookingDao;
        this.folioDao = folioDao;
        this.folioLineItemDao = folioLineItemDao;
        this.auditLogDao = auditLogDao;
        // cutoff null → mặc định.
        this.cutoff = cutoff == null ? KitchenCutoffUtil.defaults() : cutoff;
        // Gán đồng hồ.
        this.clock = clock;
        // Gán nguồn Connection.
        this.connectionSource = connectionSource;
    }

    /**
     * UC19 bước 1 — Thực đơn gọi thêm còn bán.
     *
     * <p>Theo GRANDHAVEN-M4-IMP-002 v1.3 §0.5: thực đơn này KHÔNG lọc theo hồ sơ; khách xem nhãn "Contains".
     *
     * @param guestProfileId khách đang đăng nhập (phải có kỳ lưu trú đang hiệu lực)
     * @return các món gọi thêm và nhóm món
     * @throws BusinessException M4-003 nếu không có kỳ lưu trú; M4-013 nếu lỗi database
     */
    @Override
    // UC19 — Thực đơn gọi thêm: guestProfileId, roomBookingId (phòng chọn).
// BuocGoiThem-11 GoiThemMon-11 BannerGoiThem-11 → OrderAlacarteServlet.java dòng 266
// Hàm getAlacarteMenu: lấy thực đơn gọi thêm (món còn bán, giá) cho villa của khách
    // [DB] Hàm này đọc: menu_item (M1 Admin), room_booking (M2), booking (M2), retreat_package (M2),
    //   room_booking_member (M2)
    // [DB] Xem trong SSMS: SELECT TOP 20 * FROM menu_item; SELECT TOP 20 * FROM room_booking; SELECT TOP 20 * FROM
    //   booking; SELECT TOP 20 * FROM retreat_package; SELECT TOP 20 * FROM room_booking_member;
    public FilteredMenuResponse getAlacarteMenu(int guestProfileId, Integer roomBookingId) {
        try {
            // Kiểm tra khách có phòng hợp lệ (không có → M4-003 / M4-015).
            requireStay(guestProfileId, roomBookingId);
            // items: món gọi thêm dạng DTO.
            List<MenuItemDto> items = new ArrayList<>();
            // categories: các nhóm món (Beverages, Sides…) giữ thứ tự, không trùng.
            Set<String> categories = new LinkedHashSet<>();
            // Duyệt các món A-la-carte còn bán (MenuItemDao.findAvailableByMealType("A-la-carte")):
            // → Đi tới MenuItemDaoImpl.findAvailableByMealType(): SELECT từ bảng menu_item.
            // SSMS xem dữ liệu (database TheGrandHaven): SELECT TOP 20 * FROM menu_item ORDER BY menu_item_id DESC;
            // ← Lấy từ Module 1 (Master Data): bảng menu_item do Admin thêm / sửa ở
            //   MasterDataServiceImpl.saveMenuItem
            // [DB] SELECT bảng menu_item (Admin, Module 1): món, giá, allergens, dietary_tags
            // [DB] Xem trong SSMS: SELECT menu_item_id, item_name, meal_type, price, allergens, dietary_tags,
            //   is_available FROM menu_item;
            for (MenuItem item : menuItemDao.findAvailableByMealType(ALACARTE)) {
                // đổi sang DTO và thêm vào items,
                items.add(FnbServiceSupport.toDto(item));
                // thêm nhóm món vào categories.
                categories.add(item.getCategory());
            }
            // UC19 (spec v1.3 §0.5): không lọc theo hồ sơ — trả đủ món còn bán, khách tự xem nhãn "Contains".
            // Trả FilteredMenuResponse (không lọc theo hồ sơ, khách tự xem nhãn "Contains") → Servlet đặt vào
            //   attribute "menu".
            return new FilteredMenuResponse(items, 0, true, new ArrayList<>(categories));
        // Lỗi database →
        } catch (SQLException e) {
            // M4-013.
            throw FnbServiceSupport.internal("getAlacarteMenu", e);
        }
    }

    /**
     * UC19 bước 2–4 — Đặt món gọi thêm và cộng phí vào folio của villa.
     *
     * <p>BR-07: phí gom về folio đang mở của room_booking. BR-02: đơn, món và dòng phí ghi trong MỘT transaction,
     * nên không có đơn nào đã gọi mà chưa tính tiền (Module 5 dựa vào folio để chặn check-out).
     * Data BR#9: audit CREATE cho đơn và cho dòng phí trên cùng Connection.
     *
     * @param guestProfileId khách đang đăng nhập
     * @param actorAccountId tài khoản ghi vào audit_log
     * @param request        ngày, bữa phục vụ kèm, danh sách món
     * @return đơn vừa tạo (mã EX-…, tổng tiền, giờ phục vụ)
     * @throws BusinessException M4-001, M4-002, M4-003, M4-005, M4-006; M4-013 nếu lỗi database
     */
    @Override
    // UC19 — Đặt đơn gọi thêm: guestProfileId, roomBookingId, actorAccountId (audit), request (ngày, bữa phục vụ
    //   cùng, các món).
// GoiThemTinhTien-8 → dòng 377
// Hàm placeOrder: kiểm tra món, giờ phục vụ, hoá đơn villa còn mở, rồi lưu đơn gọi thêm và cộng tiền vào hoá đơn
    // [DB] Hàm này đọc: menu_item (M1 Admin), folio (M5), room_booking (M2), booking (M2), retreat_package (M2),
    //   room_booking_member (M2) · ghi: extra_fb_order, extra_fb_order_item, folio_line_item (M5), audit_log (chung)
    // [DB] Xem trong SSMS: SELECT TOP 20 * FROM extra_fb_order; SELECT TOP 20 * FROM extra_fb_order_item; SELECT TOP
    //   20 * FROM folio_line_item; SELECT TOP 20 * FROM audit_log; SELECT TOP 20 * FROM menu_item; SELECT TOP 20 * FROM
    //   folio; SELECT TOP 20 * FROM room_booking; SELECT TOP 20 * FROM booking; SELECT TOP 20 * FROM retreat_package;
    //   SELECT TOP 20 * FROM room_booking_member;
    public ExtraFbOrderResponse placeOrder(int guestProfileId, Integer roomBookingId, int actorAccountId,
                                           ExtraFbOrderRequest request) {
        // Thiếu ngày hoặc bữa →
        if (request == null || request.getServiceDate() == null || request.getServeWith() == null) {
            // M4-001.
            throw FnbErrorCode.VALIDATION.exception();
        }
        // lines = gộp các dòng món: menuItemId → tổng số lượng.
        Map<Integer, Integer> lines = FnbServiceSupport.mergeLines(request.getItems());
        // Không chọn món nào →
        if (lines.isEmpty()) {
            // M4-001 kèm câu nhắc.
            throw FnbErrorCode.VALIDATION.exception("Add at least one dish or drink.");
        }

        // conn: Connection của transaction.
        Connection conn = null;
        try {
            // BR-07: phí cộng vào folio của ĐÚNG phòng khách đã chọn (khách ở nhiều villa)
            // stay = phòng hợp lệ của khách (phí vào folio của đúng phòng này).
            ActiveStay stay = requireStay(guestProfileId, roomBookingId);
            // Ngày phục vụ nằm ngoài kỳ ở →
            if (!stay.covers(request.getServiceDate())) {
                // M4-003.
                throw FnbErrorCode.NO_ACTIVE_STAY.exception();
            }
            // now = thời điểm hiện tại.
            LocalDateTime now = LocalDateTime.now(clock);
            // serveAt = ngày phục vụ + giờ phục vụ của bữa đã chọn (vd 2026-11-10 18:30).
            LocalDateTime serveAt = request.getServiceDate().atTime(cutoff.serveTime(request.getServeWith()));
            // UC19: không gọi thêm cho giờ phục vụ đã qua (M4-002)
            // Giờ phục vụ đã qua →
            if (!serveAt.isAfter(now)) {
                // M4-002.
                throw FnbErrorCode.CUTOFF_PASSED.exception("This service time has already passed.");
            }

            // Mở Connection.
            conn = connectionSource.open();
            // Bắt đầu transaction.
            conn.setAutoCommit(false);

            // ADR-M4-004: giá từ DB, không từ request
            // items = MenuItem của các món đã chọn, đọc lại từ DB (giá thật).
            // → Đi tới MenuItemDaoImpl.findByIds(): SELECT từ bảng menu_item.
            // SSMS xem dữ liệu (database TheGrandHaven): SELECT TOP 20 * FROM menu_item ORDER BY menu_item_id DESC;
            // ← Lấy từ Module 1 (Master Data): bảng menu_item do Admin thêm / sửa ở
            //   MasterDataServiceImpl.saveMenuItem
            // [DB] SELECT bảng menu_item (Admin, Module 1): món, giá, allergens, dietary_tags
            // [DB] Xem trong SSMS: SELECT menu_item_id, item_name, meal_type, price, allergens, dietary_tags,
            //   is_available FROM menu_item;
            Map<Integer, MenuItem> items = menuItemDao.findByIds(conn, lines.keySet());
            // orderItems: các dòng extra_fb_order_item sẽ ghi.
            List<ExtraFbOrderItem> orderItems = new ArrayList<>();
            // lineDtos: dòng hiển thị cho trang xác nhận.
            List<OrderLineDto> lineDtos = new ArrayList<>();
            // description: mô tả phí, vd "2× Lime leaf cooler, 1× Coconut rice".
            StringBuilder description = new StringBuilder();
            // total: tổng tiền.
            BigDecimal total = BigDecimal.ZERO;
            // Duyệt (menuItemId, số lượng):
            for (Map.Entry<Integer, Integer> line : lines.entrySet()) {
                // item = món tương ứng,
                MenuItem item = items.get(line.getKey());
                // không có món hoặc không phải món A-la-carte →
                if (item == null || !ALACARTE.equalsIgnoreCase(item.getMealType())) {
                    // M4-001;
                    throw FnbErrorCode.VALIDATION.exception();
                }
                // món đã hết →
                if (!item.isAvailable()) {
                    // M4-005;
                    throw FnbErrorCode.ITEM_UNAVAILABLE.exception(item.getItemName() + " is no longer available.");
                }
                // price = giá món (làm tròn tiền),
                BigDecimal price = FnbServiceSupport.money(item.getPrice());
                // cộng giá × số lượng vào total,
                total = total.add(price.multiply(BigDecimal.valueOf(line.getValue())));
                // thêm dòng extra_fb_order_item (id món, số lượng, giá lúc đặt),
                orderItems.add(new ExtraFbOrderItem(item.getMenuItemId(), line.getValue(), price));
                // thêm dòng hiển thị,
                lineDtos.add(FnbServiceSupport.toLine(item, item.getItemName(), line.getValue(), price));
                // nối "số× tên" vào mô tả.
                description.append(description.length() == 0 ? "" : ", ")
                           .append(line.getValue()).append("× ").append(item.getItemName());
            }
            // Làm tròn tổng tiền.
            total = FnbServiceSupport.money(total);

            // BR-07: folio Open của room_booking, khoá UPDLOCK để Module 5 không đóng folio giữa chừng
            // folioId = folio đang Open của phòng, đọc kèm khoá UPDLOCK (Module 5 không đóng folio giữa chừng).
            // → Đi tới FolioDaoImpl.findOpenByRoomBookingForUpdate(): SELECT từ bảng folio, khoá dòng UPDLOCK.
            // SSMS xem dữ liệu (database TheGrandHaven): SELECT TOP 20 * FROM folio ORDER BY folio_id DESC;
            // ← Lấy từ Module 5: FolioDaoImpl.findOpenByRoomBookingForUpdate đọc hoá đơn villa (folio) đang Open; hoá
            //   đơn được mở lúc check-in ở CheckInServiceImpl.java dòng 555 (Module 2)
            // [DB] SELECT bảng folio (Module 5): hoá đơn villa, cột folio_status phải là Open
            // [DB] Xem trong SSMS: SELECT folio_id, room_booking_id, folio_status, total_extra_fb FROM folio;
            Integer folioId = folioDao.findOpenByRoomBookingForUpdate(conn, stay.getRoomBookingId());
            // Không có folio mở →
            if (folioId == null) {
                // M4-006 NO_OPEN_FOLIO.
                throw FnbErrorCode.NO_OPEN_FOLIO.exception();
            }

            // order = đơn gọi thêm mới:
            ExtraFbOrder order = new ExtraFbOrder();
            // phòng,
            order.setRoomBookingId(stay.getRoomBookingId());
            // người đặt = khách đang đăng nhập,
            order.setOrderedByGuestProfileId(guestProfileId);
            // ngày phục vụ,
            order.setOrderDate(request.getServiceDate());
            // giờ phục vụ,
            order.setOrderTime(serveAt);
            // tổng tiền,
            order.setTotalAmount(total);
            // trạng thái Ordered,
            order.setOrderStatus(MealOrderStatus.ORDERED.toDbValue());
            // trả vào phòng (ROOM),
            order.setPaymentMode(PaymentMode.ROOM.toDbValue());
            // không qua cổng thanh toán.
            order.setGatewayTxnRef(null);
            // INSERT extra_fb_order, nhận orderId.
            // → Đi tới ExtraFbOrderDaoImpl.insert(): INSERT vào bảng extra_fb_order.
            // SSMS xem dữ liệu (database TheGrandHaven, dòng mới nhất ở trên): SELECT TOP 20 * FROM extra_fb_order
            //   ORDER BY extra_fb_order_id DESC;
            int orderId = extraFbOrderDao.insert(conn, order);
            // INSERT các dòng extra_fb_order_item.
            // → Đi tới ExtraFbOrderDaoImpl.insertItems(): INSERT vào bảng extra_fb_order_item.
            // SSMS xem dữ liệu (database TheGrandHaven, dòng mới nhất ở trên): SELECT TOP 20 * FROM
            //   extra_fb_order_item ORDER BY extra_fb_item_id DESC;
            extraFbOrderDao.insertItems(conn, orderId, orderItems);

            // BR-02 + BR-07: dòng phí ghi CÙNG transaction với đơn (ADR-M4-002)
            // charge = dòng phí vào folio:
            FolioLineItem charge = new FolioLineItem();
            // folio của phòng,
            charge.setFolioId(folioId);
            // loại phí "Extra F&B (Room Charge)",
            charge.setChargeType(CHARGE_TYPE);
            // mô tả "EX-<id> · Dinner · 2× …" (cắt tối đa 500 ký tự),
            charge.setDescription(truncate("EX-" + orderId + " · " + request.getServeWith().toDbValue() + " · "
                    + description, 500));
            // số tiền,
            charge.setAmount(total);
            // ngày ghi phí,
            charge.setChargeDate(now);
            // nguồn = Module 4.
            charge.setSourceModule("M4");
            // INSERT folio_line_item, nhận lineItemId.
            // → Đi tới FolioLineItemDaoImpl.insertM4Charge(): INSERT vào bảng folio_line_item.
            // SSMS xem dữ liệu (database TheGrandHaven, dòng mới nhất ở trên): SELECT TOP 20 * FROM folio_line_item
            //   ORDER BY line_item_id DESC;
            // → Gửi sang Module 5: ghi dòng tiền vào folio_line_item (FolioLineItemDaoImpl.insertM4Charge); Module 5
            //   đọc lại khi trả phòng ở CheckoutServiceImpl.java dòng 2398
            // [DB] INSERT bảng folio_line_item (Module 5): dòng tiền gọi thêm, source_module = M4
            // [DB] Xem trong SSMS: SELECT TOP 20 * FROM folio_line_item WHERE source_module = N'M4' ORDER BY
            //   line_item_id DESC;
            int lineItemId = folioLineItemDao.insertM4Charge(conn, charge);

            // Data BR#9 + ADR-001 rule 9: audit đơn và dòng phí trên cùng Connection, commit một lần

            // Audit CREATE đơn gọi thêm (số món, số tiền, hình thức trả).
            // → Đi tới FnbServiceSupport.audit() → AuditLogDaoImpl.insert(): INSERT vào bảng audit_log, cùng
            //   transaction.
            // SSMS xem dữ liệu (database TheGrandHaven, dòng mới nhất ở trên): SELECT TOP 20 * FROM audit_log ORDER
            //   BY log_id DESC;
            FnbServiceSupport.audit(auditLogDao, conn, actorAccountId, "CREATE", "extra_fb_order#" + orderId,
                    FnbServiceSupport.json("event", "ExtraFbOrderPlaced", "items", lines.size(),
                            "amount", total.toPlainString(), "paymentMode", PaymentMode.ROOM.toDbValue()), now);
            // Audit CREATE dòng phí (đơn nào, folio nào, số tiền).
            // → Đi tới FnbServiceSupport.audit() → AuditLogDaoImpl.insert(): INSERT vào bảng audit_log, cùng
            //   transaction.
            // SSMS xem dữ liệu (database TheGrandHaven, dòng mới nhất ở trên): SELECT TOP 20 * FROM audit_log ORDER
            //   BY log_id DESC;
            FnbServiceSupport.audit(auditLogDao, conn, actorAccountId, "CREATE", "folio_line_item#" + lineItemId,
                    FnbServiceSupport.json("event", "ExtraFbChargePosted", "extraFbOrderId", orderId,
                            "folioId", folioId, "amount", total.toPlainString()), now);
            // Commit: đơn + dòng món + dòng phí + 2 audit cùng thành công.
// GoiThemTinhTien-9 → OrderAlacarteServlet.java dòng 180
// Dòng này: commit, lưu thật đơn gọi thêm, các món và dòng tiền vào database
            conn.commit();

            // Trả ExtraFbOrderResponse (id, ngày, nhãn bữa · giờ, trạng thái, tổng tiền số/chuỗi, dòng món, giờ phục
            //   vụ, bữa) → Servlet hiện lời nhắn.
            return new ExtraFbOrderResponse(orderId, request.getServiceDate(),
                    request.getServeWith().toDbValue() + " · " + FnbDisplayUtil.time(serveAt.toLocalTime()),
                    MealOrderStatus.ORDERED.toDbValue(), total, FnbDisplayUtil.money(total), lineDtos,
                    serveAt, request.getServeWith());
        // Lỗi nghiệp vụ →
        } catch (BusinessException e) {
            // rollback,
            FnbServiceSupport.rollbackQuietly(conn);
            // ném lại.
            throw e;
        // Lỗi database →
        } catch (SQLException e) {
            // rollback,
            FnbServiceSupport.rollbackQuietly(conn);
            // M4-013.
            throw FnbServiceSupport.internal("placeOrder", e);
        } finally {
            // Có Connection thì
            if (conn != null) {
                try {
                    // đóng.
                    conn.close();
                } catch (SQLException ignored) {
                    // đã commit / rollback
                }
            }
        }
    }

    // Lấy phòng hợp lệ của khách (dùng chung quy tắc với màn Chọn món).
    // [DB] Hàm này đọc: room_booking (M2), booking (M2), retreat_package (M2), room_booking_member (M2)
    // [DB] Xem trong SSMS: SELECT TOP 20 * FROM room_booking; SELECT TOP 20 * FROM booking; SELECT TOP 20 * FROM
    //   retreat_package; SELECT TOP 20 * FROM room_booking_member;
    private ActiveStay requireStay(int guestProfileId, Integer roomBookingId) throws SQLException {
        // BR-03: phòng phải thuộc khách — cùng quy tắc với màn Chọn món
        // Đọc phòng Checked-In của khách rồi chọn bằng MealOrderServiceImpl.pickStay.
        // → Đi tới RoomBookingDaoImpl.findActiveStayDetailsForGuest(): SELECT từ bảng room_booking,
        //   room_booking_member.
        // SSMS xem dữ liệu (database TheGrandHaven): SELECT TOP 20 * FROM room_booking ORDER BY room_booking_id DESC;
        //   SELECT TOP 20 * FROM room_booking_member ORDER BY room_booking_member_id DESC;
        // ← Lấy từ Module 2: RoomBookingDaoImpl.findActiveStayDetailsForGuest đọc room_booking, booking,
        //   retreat_package; villa Checked-In do CheckInServiceImpl.java dòng 541, gói ăn chọn lúc đặt phòng ở
        //   CreateBookingServlet
        // [DB] SELECT room_booking + booking + retreat_package (Module 2): villa Checked-In, gói ăn
        // [DB] Xem trong SSMS: SELECT rb.room_booking_id, rb.assigned_villa_number, rb.status, b.guest_profile_id,
        //   rp.package_name, rp.included_meal_plan FROM room_booking rb JOIN booking b ON b.booking_id = rb.booking_id
        //   JOIN retreat_package rp ON rp.package_id = b.package_id WHERE rb.status = N'Checked-In';
        return MealOrderServiceImpl.pickStay(roomBookingDao.findActiveStayDetailsForGuest(guestProfileId), roomBookingId);
    }

    // Cắt chuỗi dài quá max ký tự.
    private static String truncate(String value, int max) {
        // Ngắn → giữ; dài → cắt và thêm "…".
        return value.length() <= max ? value : value.substring(0, max - 1) + "…";
    }
}
