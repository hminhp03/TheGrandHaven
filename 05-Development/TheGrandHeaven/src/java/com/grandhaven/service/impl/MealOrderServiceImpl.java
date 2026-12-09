package com.grandhaven.service.impl;

import com.grandhaven.constant.FnbErrorCode;
import com.grandhaven.constant.KitchenRole;
import com.grandhaven.constant.MealOrderStatus;
import com.grandhaven.constant.MealTime;
import com.grandhaven.dao.AuditLogDao;
import com.grandhaven.dao.DailyMealOrderDao;
import com.grandhaven.dao.ExtraFbOrderDao;
import com.grandhaven.dao.GuestProfileDao;
import com.grandhaven.dao.HealthProfileDao;
import com.grandhaven.dao.MenuItemDao;
import com.grandhaven.dao.RoomBookingDao;
import com.grandhaven.dao.impl.AuditLogDaoImpl;
import com.grandhaven.dao.impl.DailyMealOrderDaoImpl;
import com.grandhaven.dao.impl.ExtraFbOrderDaoImpl;
import com.grandhaven.dao.impl.GuestProfileDaoImpl;
import com.grandhaven.dao.impl.HealthProfileDaoImpl;
import com.grandhaven.dao.impl.MenuItemDaoImpl;
import com.grandhaven.dao.impl.RoomBookingDaoImpl;
import com.grandhaven.dto.request.DaySelectionRequest;
import com.grandhaven.dto.request.KitchenOrderRef;
import com.grandhaven.dto.request.MealSelectionRequest;
import com.grandhaven.dto.response.ActiveStay;
import com.grandhaven.dto.response.DayPlanResponse;
import com.grandhaven.dto.response.DayTab;
import com.grandhaven.dto.response.ExtraFbOrderResponse;
import com.grandhaven.dto.response.FilteredMenuResponse;
import com.grandhaven.dto.response.KitchenDietFlag;
import com.grandhaven.dto.response.KitchenOrderCard;
import com.grandhaven.dto.response.KitchenOrderRow;
import com.grandhaven.dto.response.MealSection;
import com.grandhaven.dto.response.MealSummary;
import com.grandhaven.dto.response.MenuChoice;
import com.grandhaven.dto.response.MenuItemDto;
import com.grandhaven.dto.response.OrderLineDto;
import com.grandhaven.dto.response.PrepDashboardResponse;
import com.grandhaven.dto.response.StatusStep;
import com.grandhaven.exception.BusinessException;
import com.grandhaven.model.DailyMealOrder;
import com.grandhaven.model.ExtraFbOrder;
import com.grandhaven.model.ExtraFbOrderItem;
import com.grandhaven.model.MealOrderItem;
import com.grandhaven.model.MenuItem;
import com.grandhaven.util.DbContext;
import com.grandhaven.util.FnbDisplayUtil;
import com.grandhaven.util.KitchenCutoffUtil;
import com.grandhaven.util.MealPlanUtil;
import com.grandhaven.util.MenuSafetyUtil;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * MealOrderServiceImpl — Nghiệp vụ UC16 (chọn món), UC17 + UC20 (dashboard bếp), UC18 (trạng thái).
 *
 * <p>Layer:   Service (implementation)
 * <p>Module:  4 — Dietary F&amp;B Management
 * <p>UC:      UC16, AF16-1, EF16-1, EF16-2, UC17, UC18, UC20
 * <p>BR:      BR-03 (bếp chỉ thấy dị ứng / chế độ ăn, lọc tại SQL; không thấy tên khách),
 *             BR-04, BR-05
 * <p>Actor:   Guest, Chef
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   PreselectMealServlet → getDayPlan() / saveDaySelections()
 *     → RoomBookingDao.findActiveStayDetailForGuest() → MealPlanUtil → HealthProfileDao.findOwnDietProfile()
 *       + HealthProfileDao.findCompanionDietByRoomBookingId() (D6: chỉ cảnh báo món gọi giùm)
 *     → MenuItemDao → MenuSafetyUtil.filter() → KitchenCutoffUtil.isOpen() → DailyMealOrderDao
 *   MealPrepDashboardServlet → getPrepDashboard()
 *     → DailyMealOrderDao / ExtraFbOrderDao.findKitchenRowsByDate() + HealthProfileDao.findKitchenSafeByOrderDate()
 * </pre>
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 */
// Lớp cài đặt nghiệp vụ bữa ăn trong gói (UC16) và bếp (UC17, UC18, UC20); Servlet gọi qua interface MealOrderService.
public class MealOrderServiceImpl implements com.grandhaven.service.MealOrderService {

    /** D6: ghi chú tự thêm khi khách đặt nhiều suất (gọi giùm người đi cùng không có tài khoản). */
    // D6_NOTE: dòng ghi chú tự nối vào special_instructions khi đơn có hơn 1 suất (gọi giùm người không có tài khoản).
    static final String D6_NOTE = "[D6] Có suất cho người không có tài khoản — bếp hỏi trực tiếp về dị ứng";

    // KITCHEN_FLOW: thứ tự trạng thái hợp lệ của bếp; updateStatus() chỉ cho đi tới bước kế tiếp.
    private static final List<MealOrderStatus> KITCHEN_FLOW = List.of(MealOrderStatus.ORDERED,
            MealOrderStatus.PREPARING, MealOrderStatus.READY_FOR_DELIVERY, MealOrderStatus.DELIVERED);

    // DAO bảng menu_item.
    private final MenuItemDao menuItemDao;
    // DAO bảng daily_meal_order + meal_order_item.
    private final DailyMealOrderDao dailyMealOrderDao;
    // DAO bảng extra_fb_order + extra_fb_order_item (gọi thêm).
    private final ExtraFbOrderDao extraFbOrderDao;
    // DAO bảng health_profile (Q-OWN, Q-COMPANION, Q-KITCHEN).
    private final HealthProfileDao healthProfileDao;
    // DAO room_booking: kỳ lưu trú đang ở của khách.
    private final RoomBookingDao roomBookingDao;
    // DAO guest_profile: đổi accountId → guestProfileId.
    private final GuestProfileDao guestProfileDao;
    // DAO audit_log: ghi lại mọi thao tác tạo / sửa / huỷ / đọc dữ liệu sức khoẻ.
    private final AuditLogDao auditLogDao;
    // Chính sách giờ phục vụ, giờ chốt, cửa sổ 5 phút.
    private final KitchenCutoffUtil cutoff;
    // Đồng hồ: chạy thật dùng giờ hệ thống; test truyền đồng hồ cố định.
    private final Clock clock;
    // Nguồn Connection (DbContext::getConnection) — Service tự mở transaction.
    private final ConnectionSource connectionSource;
    // Bộ lọc thực đơn theo hồ sơ ăn uống.
    private final MenuSafetyUtil menuSafety = new MenuSafetyUtil();
    // Bộ đọc gói bữa (gói có những bữa nào).
    private final MealPlanUtil mealPlan = new MealPlanUtil();

    /** Dùng trong Servlet: giờ phục vụ / cutoff đọc từ web.xml (ADR-M4-003). */
    // Constructor Servlet dùng: chỉ nhận cutoff, tự tạo DAO thật.
    public MealOrderServiceImpl(KitchenCutoffUtil cutoff) {
        // Gọi constructor đầy đủ với các DAO Impl thật, đồng hồ hệ thống và DbContext::getConnection.
        this(new MenuItemDaoImpl(), new DailyMealOrderDaoImpl(), new ExtraFbOrderDaoImpl(),
                new HealthProfileDaoImpl(), new RoomBookingDaoImpl(), new GuestProfileDaoImpl(),
                new AuditLogDaoImpl(), cutoff, Clock.systemDefaultZone(), DbContext::getConnection);
    }

    /** Dùng trong unit test: truyền DAO giả, đồng hồ cố định, Connection giả. */
    // Constructor đầy đủ (test truyền DAO giả / FnbFakeStore vào đây).
    public MealOrderServiceImpl(MenuItemDao menuItemDao, DailyMealOrderDao dailyMealOrderDao,
                                ExtraFbOrderDao extraFbOrderDao, HealthProfileDao healthProfileDao,
                                RoomBookingDao roomBookingDao, GuestProfileDao guestProfileDao,
                                AuditLogDao auditLogDao, KitchenCutoffUtil cutoff, Clock clock,
                                ConnectionSource connectionSource) {
        // Gán từng tham số vào biến thành viên tương ứng…
        this.menuItemDao = menuItemDao;
        this.dailyMealOrderDao = dailyMealOrderDao;
        this.extraFbOrderDao = extraFbOrderDao;
        this.healthProfileDao = healthProfileDao;
        this.roomBookingDao = roomBookingDao;
        this.guestProfileDao = guestProfileDao;
        this.auditLogDao = auditLogDao;
        // cutoff null → dùng mặc định.
        this.cutoff = cutoff == null ? KitchenCutoffUtil.defaults() : cutoff;
        // Gán đồng hồ.
        this.clock = clock;
        // Gán nguồn Connection.
        this.connectionSource = connectionSource;
    }

    // =====================================================================
    // Guest — UC16
    // =====================================================================

    /**
     * UC16, UC19 — Đổi tài khoản đang đăng nhập thành {@code guest_profile_id}.
     *
     * <p>BR-03: mọi thao tác của khách sau đó chỉ dùng id này, nên khách chỉ chạm được dữ liệu của chính mình.
     *
     * @param accountId tài khoản trong session
     * @return guest_profile_id của tài khoản
     * @throws BusinessException M4-004 nếu tài khoản không có hồ sơ khách; M4-013 nếu lỗi database
     */
    @Override
    // Đổi accountId (session) → guestProfileId (bảng guest_profile). FnbGuard.guestProfileId() gọi hàm này.
    // [DB] Hàm này đọc: guest_profile (M1)
    // [DB] Xem trong SSMS: SELECT TOP 20 * FROM guest_profile;
    public int resolveGuestProfileId(int accountId) {
        try {
            // BR-03: chỉ lấy hồ sơ gắn với chính tài khoản đăng nhập
            // Tra guest_profile theo account_id.
            // → Đi tới GuestProfileDaoImpl.findIdByAccountId(): SELECT từ bảng guest_profile.
            // SSMS xem dữ liệu (database TheGrandHaven): SELECT TOP 20 * FROM guest_profile ORDER BY guest_profile_id
            //   DESC;
            // ← Lấy từ Module 1: GuestProfileDaoImpl.findIdByAccountId đọc bảng guest_profile (tạo lúc đăng ký ở
            //   RegisterServlet), truyền vào đây
            // [DB] SELECT bảng guest_profile (Module 1): guest_profile_id theo account_id
            // [DB] Xem trong SSMS: SELECT guest_profile_id, account_id FROM guest_profile;
            Integer guestProfileId = guestProfileDao.findIdByAccountId(accountId);
            // Tài khoản không có hồ sơ khách (vd tài khoản nhân viên) →
            if (guestProfileId == null) {
                // ném BusinessException M4-004 FORBIDDEN.
                throw FnbErrorCode.FORBIDDEN.exception("This account has no guest profile.");
            }
            // Trả guestProfileId.
            return guestProfileId;
        // Lỗi database →
        } catch (SQLException e) {
            // đổi thành BusinessException M4-013 (lỗi hệ thống) và ghi log.
            throw FnbServiceSupport.internal("resolveGuestProfileId", e);
        }
    }

    /**
     * UC16 bước 1–2 (EF16-1) — Kế hoạch ăn uống một ngày của khách: các bữa trong gói, thực đơn đã lọc,
     * món đã chọn, đơn gọi thêm.
     *
     * <p>BR-03: chỉ đọc đơn của chính khách. BR-04, BR-05: chỉ dùng hồ sơ đã đồng ý và chưa xoá để lọc thực đơn.
     *
     * @param guestProfileId khách đang đăng nhập
     * @param requestedDate  ngày khách chọn; {@code null} = hôm nay; ngoài kỳ lưu trú thì kéo về ngày gần nhất
     * @return dữ liệu cho màn Chọn món / Xác nhận
     * @throws BusinessException M4-003 nếu không có kỳ lưu trú đang hiệu lực; M4-013 nếu lỗi database
     */
    @Override
    // Bản rút gọn: không chọn phòng, không chọn tuần.
    public DayPlanResponse getDayPlan(int guestProfileId, LocalDate requestedDate) {
        // Gọi bản 3 tham số (roomBookingId = null).
        return getDayPlan(guestProfileId, requestedDate, null);
    }

    /**
     * UC16 — Như {@link #getDayPlan(int, LocalDate)}, thanh chọn ngày hiện tuần chứa {@code weekOf} (lịch Dương).
     *
     * <p>Khách ở nhiều villa: chỉ hiện đơn và món gọi thêm của phòng {@code roomBookingId}; bữa đã chọn cho villa
     * khác (mỗi tài khoản chỉ một đơn mỗi bữa — UX_daily_meal_guest_slot) hiện khoá kèm số villa đó.
     *
     * @param guestProfileId khách đang đăng nhập
     * @param roomBookingId  phòng khách đã chọn; {@code null} khi khách chỉ có một phòng
     * @param requestedDate  ngày muốn xem; ngoài kỳ lưu trú → ngày gần nhất trong kỳ
     * @param weekOf         một ngày trong tuần muốn hiện trên thanh chọn ngày; {@code null} → tuần của ngày đang chọn
     * @return dữ liệu cho màn Chọn món / Xác nhận
     * @throws BusinessException M4-003 nếu không có kỳ lưu trú đang hiệu lực; M4-015 nếu chưa chọn phòng;
     *         M4-013 nếu lỗi database
     */
    @Override
    // dựng dữ liệu 3 bữa của ngày (giờ chốt, gói ăn, món an toàn)
    // LUỒNG Xác nhận món · 11 → 12: PreselectMealServlet.java dòng 348 (hiện trang JSP)
// ChinhSuaMon-10 TuanNay-11 TuanTruoc-11 TuanSau-11 ONgay-11 VeTuanKyNghi-11 BuocChonMon-10 BuocXacNhan-10
//   GoiThemTinhTien-15 ChonMon-10 SuaMon-10 QuayLaiAmThuc-10 XacNhanMon-15 XemBuaDaXacNhan-10 DatMonBietThu-10 →
//   PreselectMealServlet.java dòng 348 · TabAmThuc-9 QuayLaiChonMon-9 DatNgayDauTrang-6 DatNgayCanhThucDon-6
//   DatNgayHoSo-6 DatNgayKhoi1-6 DatNgayKhoi2-6 DatNgayTrongSo-6 DatNgayDongHo-6 DatBuaSang-6 DatBuaTrua-6 DatBuaToi-6
//   → PreselectMealServlet.java dòng 305 · BuocGoiThem-9 GoiThemMon-9 BannerGoiThem-9 → OrderAlacarteServlet.java
//   dòng 245
// Hàm getDayPlan: dựng dữ liệu một ngày cho khách: 3 bữa, giờ chốt, gói ăn, món an toàn, món đã đặt
    // [DB] Hàm này đọc: room_booking (M2), booking (M2), retreat_package (M2), room_booking_member (M2),
    //   health_profile (M1), residence_declaration (M2), daily_meal_order, menu_item (M1 Admin), meal_order_item,
    //   extra_fb_order, extra_fb_order_item
    // [DB] Xem trong SSMS: SELECT TOP 20 * FROM room_booking; SELECT TOP 20 * FROM booking; SELECT TOP 20 * FROM
    //   retreat_package; SELECT TOP 20 * FROM room_booking_member; SELECT TOP 20 * FROM health_profile; SELECT TOP 20 *
    //   FROM residence_declaration; SELECT TOP 20 * FROM daily_meal_order; SELECT TOP 20 * FROM menu_item; SELECT TOP
    //   20 * FROM meal_order_item; SELECT TOP 20 * FROM extra_fb_order; SELECT TOP 20 * FROM extra_fb_order_item;
    public DayPlanResponse getDayPlan(int guestProfileId, Integer roomBookingId, LocalDate requestedDate,
                                      LocalDate weekOf) {
        try {
            // stays = các phòng Checked-In của khách (RoomBookingDao).
            // → Đi tới RoomBookingDaoImpl.findActiveStayDetailsForGuest(): SELECT từ bảng room_booking,
            //   room_booking_member.
            // SSMS xem dữ liệu (database TheGrandHaven): SELECT TOP 20 * FROM room_booking ORDER BY room_booking_id
            //   DESC; SELECT TOP 20 * FROM room_booking_member ORDER BY room_booking_member_id DESC;
            // ← Lấy từ Module 2: RoomBookingDaoImpl.findActiveStayDetailsForGuest đọc room_booking, booking,
            //   retreat_package; villa Checked-In do CheckInServiceImpl.java dòng 541, gói ăn chọn lúc đặt phòng ở
            //   CreateBookingServlet
            // [DB] SELECT room_booking + booking + retreat_package (Module 2): villa Checked-In, gói ăn
            // [DB] Xem trong SSMS: SELECT rb.room_booking_id, rb.assigned_villa_number, rb.status,
            //   b.guest_profile_id, rp.package_name, rp.included_meal_plan FROM room_booking rb JOIN booking b ON
            //   b.booking_id = rb.booking_id JOIN retreat_package rp ON rp.package_id = b.package_id WHERE rb.status =
            //   N'Checked-In';
            List<ActiveStay> stays = roomBookingDao.findActiveStayDetailsForGuest(guestProfileId);
            // stay = phòng đang chọn (pickStay: 1 phòng → lấy luôn; nhiều phòng → theo roomBookingId; không có
            //   → M4-003).
            ActiveStay stay = pickStay(stays, roomBookingId);
            // now = thời điểm hiện tại theo clock.
            LocalDateTime now = LocalDateTime.now(clock);
            // date = ngày cần xem (mặc định hôm nay), kéo về trong khoảng ngày ở (clampToStay).
            LocalDate date = clampToStay(stay, requestedDate == null ? now.toLocalDate() : requestedDate);

            // BR-04, BR-05: hồ sơ ăn uống của CHÍNH khách, SQL chỉ lấy consent_given = 1 và is_deleted = 0
            // EF16-1: chưa có hồ sơ → profile rỗng, thực đơn hiện đủ kèm cảnh báo (profileComplete = false)
            // profile = hồ sơ ăn uống của CHÍNH khách: HealthProfileDao.findOwnDietProfile → DietProfile.of.
            // → Đi tới HealthProfileDaoImpl.findOwnDietProfile(): SELECT từ bảng health_profile.
            // SSMS xem dữ liệu (database TheGrandHaven): SELECT TOP 20 * FROM health_profile ORDER BY
            //   health_profile_id DESC;
// LayHoSoSucKhoe-1 → HealthProfileDaoImpl.java dòng 221
// Dòng này: lấy hồ sơ dị ứng / chế độ ăn của khách (DAO) rồi gom thành DietProfile
            MenuSafetyUtil.DietProfile profile =
                    // ← Lấy từ Module 1: HealthProfileDaoImpl.findOwnDietProfile, dị ứng / chế độ ăn khách tự khai ở
                    //   HealthProfileServlet (/health/profile)
                    // [DB] SELECT bảng health_profile (Module 1): dị ứng / chế độ ăn
                    // [DB] Xem trong SSMS: SELECT guest_profile_id, data_category, condition_name, severity,
                    //   consent_given, is_deleted FROM health_profile WHERE data_category IN (N'FOOD_ALLERGY',
                    //   N'DIETARY_PREFERENCE');
                    MenuSafetyUtil.DietProfile.of(healthProfileDao.findOwnDietProfile(guestProfileId));
            // D6: hồ sơ người đi cùng KHÔNG có tài khoản của phòng này (người đặt phòng nhập hộ, đã đồng ý) —
            // chỉ dùng để CẢNH BÁO món không nên gọi giùm, không lọc thực đơn của chính khách (D5, D6)
            // companionProfile = hồ sơ người đi cùng không có tài khoản của phòng (Q-COMPANION) — chỉ để cảnh báo.
            // → Đi tới HealthProfileDaoImpl.findCompanionDietByRoomBookingId(): SELECT từ bảng health_profile.
            // SSMS xem dữ liệu (database TheGrandHaven): SELECT TOP 20 * FROM health_profile ORDER BY
            //   health_profile_id DESC;
// NguoiDiCung-1 → HealthProfileDaoImpl.java dòng 251
// Dòng này: lấy dị ứng của người đi cùng trong cùng villa
            MenuSafetyUtil.DietProfile companionProfile = MenuSafetyUtil.DietProfile.of(
                    // ← Lấy từ Module 1: HealthProfileDaoImpl.findCompanionDietByRoomBookingId, dị ứng người đi cùng
                    //   khai ở CompanionHealthServlet
                    // [DB] SELECT health_profile + residence_declaration (Module 1, 2): dị ứng người đi cùng
                    // [DB] Xem trong SSMS: SELECT hp.declaration_id, rd.room_booking_id, rd.guest_name,
                    //   hp.data_category, hp.condition_name FROM health_profile hp JOIN residence_declaration rd ON
                    //   rd.declaration_id = hp.declaration_id;
                    healthProfileDao.findCompanionDietByRoomBookingId(stay.getRoomBookingId()));

            // BR-03: chỉ đơn do chính khách đặt (lọc theo ordered_by_guest_profile_id trong SQL), của đúng phòng đang
            //   chọn
            // ordersByMeal: bữa ("Lunch") → đơn của khách ở phòng đang chọn.
            Map<String, DailyMealOrder> ordersByMeal = new HashMap<>();
            // otherRoomByMeal: bữa → phòng khác mà khách đã đặt bữa đó (để báo "đã đặt ở villa khác").
            Map<String, Integer> otherRoomByMeal = new HashMap<>();
            // Duyệt các đơn của khách trong ngày date (DailyMealOrderDao.findByGuestAndDate).
            // → Đi tới DailyMealOrderDaoImpl.findByGuestAndDate(): SELECT từ bảng daily_meal_order.
            // SSMS xem dữ liệu (database TheGrandHaven): SELECT TOP 20 * FROM daily_meal_order ORDER BY meal_order_id
            //   DESC;
            for (DailyMealOrder order : dailyMealOrderDao.findByGuestAndDate(guestProfileId, date)) {
                // Đơn thuộc phòng đang chọn →
                if (order.getRoomBookingId() == stay.getRoomBookingId()) {
                    // cho vào ordersByMeal;
                    ordersByMeal.put(order.getMealTime(), order);
                } else {
                    // ngược lại cho vào otherRoomByMeal.
                    otherRoomByMeal.put(order.getMealTime(), order.getRoomBookingId());
                }
            }

            // sections: dữ liệu từng bữa sẽ hiện trên trang.
            List<MealSection> sections = new ArrayList<>();
            // removedTotal: tổng số món bị ẩn vì hồ sơ (để hiện "N món hiện mờ").
            int removedTotal = 0;
            // packageServings: tổng số suất đã đặt trong ngày (> 0 → trang xác nhận).
            int packageServings = 0;
            // Duyệt 3 bữa.
            for (MealTime mealTime : MealTime.values()) {
                // Gói không có bữa này →
                if (!mealPlan.includes(stay.getIncludedMealPlan(), mealTime)) {
                    // bỏ qua.
                    continue;
                }
                // section = dữ liệu 1 bữa: buildSection(bữa, ngày, now, hồ sơ khách, hồ sơ người đi cùng, đơn đã có).
                MealSection section = buildSection(mealTime, date, now, profile, companionProfile,
                        ordersByMeal.get(mealTime.toDbValue()));
                // otherRoom = phòng khác đã đặt bữa này (nếu có).
                Integer otherRoom = otherRoomByMeal.get(mealTime.toDbValue());
                // Có →
                if (otherRoom != null) {
                    // ghi số villa đó vào section để JSP báo.
                    section.setElsewhereVilla(villaOf(stays, otherRoom));
                }
                // Cộng số món bị ẩn của bữa.
                removedTotal += section.getMenu().getRemovedCount();
                // Cộng số suất đã chọn của bữa.
                packageServings += section.getServingsSelected();
                // Thêm section vào danh sách.
                sections.add(section);
            }

            // extras = các đơn gọi thêm của khách trong ngày ở phòng này.
            List<ExtraFbOrderResponse> extras = loadExtras(guestProfileId, stay.getRoomBookingId(), date);
            // extrasTotal: tổng tiền gọi thêm.
            BigDecimal extrasTotal = BigDecimal.ZERO;
            // Duyệt từng đơn gọi thêm,
            for (ExtraFbOrderResponse extra : extras) {
                // cộng dồn tiền.
                extrasTotal = extrasTotal.add(extra.getTotalAmount());
            }

            // weekStart = thứ Hai của tuần đang xem (thanh chọn ngày).
            LocalDate weekStart = (weekOf == null ? date : weekOf).with(DayOfWeek.MONDAY);
            // Trả DayPlanResponse gồm: phòng, ngày, nhãn ngày, nhãn kỳ ở, các tab ngày, các bữa, đơn gọi thêm, tổng
            //   tiền, số suất, hồ sơ có chưa, số món ẩn, tuần, hôm nay.
            return new DayPlanResponse(stay, date, FnbDisplayUtil.longDate(date), stayLabel(stay),
                    buildDayTabs(guestProfileId, stay, date, weekStart), sections, extras, FnbDisplayUtil.money(extrasTotal),
                    packageServings, profile.isComplete(), removedTotal, weekStart, now.toLocalDate());
        // Lỗi database →
        } catch (SQLException e) {
            // M4-013.
            throw FnbServiceSupport.internal("getDayPlan", e);
        }
    }

    /**
     * UC16 bước 3–4, AF16-1, EF16-2 — Lưu lựa chọn món của mọi bữa trong một ngày.
     *
     * <p>BR-04, BR-05: kiểm tra lại món an toàn theo hồ sơ của khách. Data BR#9: mỗi bữa ghi 1 dòng audit
     * trên cùng Connection; cả ngày nằm trong MỘT transaction (một bữa lỗi thì không bữa nào được lưu).
     *
     * @param guestProfileId khách đang đăng nhập
     * @param actorAccountId tài khoản ghi vào audit_log
     * @param request        các bữa và món đã chọn
     * @throws BusinessException M4-001, M4-002, M4-003, M4-005, M4-007, M4-008, M4-010; M4-013 nếu lỗi database
     */
    @Override
    // kiểm tra luật rồi lưu các bữa của một ngày
    // LUỒNG Xác nhận món · 5 → 5a: dòng 420 (lấy villa và kiểm tra khách có ở villa đó)
// XacNhanMon-8 → dòng 484
// Hàm saveDaySelections: kiểm tra luật từng bữa (giờ chốt, 5 phút, món an toàn, số suất, gói) rồi lưu cả ngày trong
//   một transaction
    // [DB] Hàm này đọc: health_profile (M1), daily_meal_order, room_booking (M2), booking (M2), retreat_package (M2),
    //   room_booking_member (M2), menu_item (M1 Admin) · ghi: daily_meal_order, meal_order_item, audit_log (chung)
    // [DB] Xem trong SSMS: SELECT TOP 20 * FROM daily_meal_order; SELECT TOP 20 * FROM meal_order_item; SELECT TOP 20
    //   * FROM audit_log; SELECT TOP 20 * FROM health_profile; SELECT TOP 20 * FROM room_booking; SELECT TOP 20 * FROM
    //   booking; SELECT TOP 20 * FROM retreat_package; SELECT TOP 20 * FROM room_booking_member; SELECT TOP 20 * FROM
    //   menu_item;
    public void saveDaySelections(int guestProfileId, Integer roomBookingId, int actorAccountId,
                                  DaySelectionRequest request) {
        // Không có ngày hoặc không có bữa nào →
        if (request == null || request.getDate() == null || request.getMeals().isEmpty()) {
            // M4-001 VALIDATION.
            throw FnbErrorCode.VALIDATION.exception();
        }
        // conn: Connection của transaction (mở bên dưới).
        Connection conn = null;
        try {
            // lấy villa và kiểm tra khách có ở villa đó
            // LUỒNG Xác nhận món · 5a → 5b: dòng 442 (đọc hồ sơ dị ứng, chế độ ăn để lọc món)
            ActiveStay stay = requireStay(guestProfileId, roomBookingId);
            // Ngày đặt nằm ngoài kỳ ở →
            if (!stay.covers(request.getDate())) {
                // M4-003.
                throw FnbErrorCode.NO_ACTIVE_STAY.exception();
            }
            // BR-04, BR-05: hồ sơ đã đồng ý, chưa xoá — dùng để chặn món không an toàn trong saveMealInTx()
            // profile = hồ sơ của chính khách — để chặn món không an toàn (M4-010).
            // → Đi tới HealthProfileDaoImpl.findOwnDietProfile(): SELECT từ bảng health_profile.
            // SSMS xem dữ liệu (database TheGrandHaven): SELECT TOP 20 * FROM health_profile ORDER BY
            //   health_profile_id DESC;
// KiemTraLaiKhiLuu-1 → HealthProfileDaoImpl.java dòng 221
// Dòng này: lúc lưu, đọc lại hồ sơ dị ứng để kiểm tra lần nữa trên server
            MenuSafetyUtil.DietProfile profile =
                    // đọc hồ sơ dị ứng, chế độ ăn để lọc món
                    // LUỒNG Xác nhận món · 5b → 5c: dòng 451 (mở transaction: lưu hết hoặc không lưu gì)
                    // ← Lấy từ Module 1: HealthProfileDaoImpl.findOwnDietProfile, dị ứng / chế độ ăn khách tự khai ở
                    //   HealthProfileServlet (/health/profile)
                    // [DB] SELECT bảng health_profile (Module 1): dị ứng / chế độ ăn
                    // [DB] Xem trong SSMS: SELECT guest_profile_id, data_category, condition_name, severity,
                    //   consent_given, is_deleted FROM health_profile WHERE data_category IN (N'FOOD_ALLERGY',
                    //   N'DIETARY_PREFERENCE');
                    MenuSafetyUtil.DietProfile.of(healthProfileDao.findOwnDietProfile(guestProfileId));
            // now = thời điểm hiện tại.
            LocalDateTime now = LocalDateTime.now(clock);

            // UC16: mọi bữa trong ngày + audit cùng MỘT transaction (ADR-001 rule 9)
            // Mở Connection.
            conn = connectionSource.open();
            // mở transaction: lưu hết hoặc không lưu gì
            // LUỒNG Xác nhận món · 5c → 5d: dòng 464 (lưu từng bữa trong transaction)
            conn.setAutoCommit(false);
            // seen: các bữa đã xử lý (chặn gửi trùng 1 bữa 2 lần).
            Set<MealTime> seen = new HashSet<>();
            // Duyệt từng bữa meal trong request.
            for (MealSelectionRequest meal : request.getMeals()) {
                // Bữa null, trùng, hoặc khác ngày của request →
                if (meal.getMealTime() == null || !seen.add(meal.getMealTime())
                        || !request.getDate().equals(meal.getDate())) {
                    // M4-001.
                    throw FnbErrorCode.VALIDATION.exception();
                }
                // lưu từng bữa trong transaction
                // LUỒNG Xác nhận món · 5d → 6: dòng 1198 (kiểm tra và lưu một bữa)
                saveMealInTx(conn, stay, guestProfileId, actorAccountId, meal, profile, now);
            }
            // Gói "lunch or dinner": sau khi lưu, trong ngày chỉ được còn MỘT trong hai bữa trưa / tối (M4-014)
            // Gói "trưa hoặc tối" mà sau khi lưu có cả đơn trưa lẫn đơn tối ở phòng này
            // → Đi tới DailyMealOrderDaoImpl.findActiveByGuestAndMeal(): SELECT từ bảng daily_meal_order, khoá dòng
            //   UPDLOCK.
            // SSMS xem dữ liệu (database TheGrandHaven): SELECT TOP 20 * FROM daily_meal_order ORDER BY meal_order_id
            //   DESC;
            if (stay.isLunchOrDinner()
                    && inRoom(dailyMealOrderDao.findActiveByGuestAndMeal(conn, guestProfileId, request.getDate(), MealTime.LUNCH), stay)
                    && inRoom(dailyMealOrderDao.findActiveByGuestAndMeal(conn, guestProfileId, request.getDate(), MealTime.DINNER), stay)) {
                // gói "trưa hoặc tối" mà chọn cả hai → lỗi M4-014, rollback
                // LUỒNG Xác nhận món · 5e → 8: dòng 484 (commit: lưu thật vào database)
                throw FnbErrorCode.LUNCH_OR_DINNER.exception();
            }
            // commit: lưu thật vào database
            // LUỒNG Xác nhận món · 8 → 9: PreselectMealServlet.java dòng 204 (lưu lời nhắn "Đã xác nhận món" cho
            //   trang sau)
// XacNhanMon-9 → PreselectMealServlet.java dòng 209
// Dòng này: commit, lưu thật các bữa, món và nhật ký vào database
            conn.commit();
        // Lỗi nghiệp vụ →
        } catch (BusinessException e) {
            // rollback,
            FnbServiceSupport.rollbackQuietly(conn);
            // ném lại cho Servlet.
            throw e;
        // Lỗi database →
        } catch (SQLException e) {
            // rollback,
            FnbServiceSupport.rollbackQuietly(conn);
            // ném M4-013.
            throw FnbServiceSupport.internal("saveDaySelections", e);
        } finally {
            // Luôn đóng Connection.
            close(conn);
        }
    }

    /**
     * AF16-1 — Khách huỷ lựa chọn của một bữa trước giờ chốt.
     *
     * <p>BR-03: chỉ huỷ được đơn của chính khách. Data BR#9: audit UPDATE cùng transaction.
     *
     * @param guestProfileId khách đang đăng nhập
     * @param actorAccountId tài khoản ghi vào audit_log
     * @param mealOrderId    đơn cần huỷ
     * @throws BusinessException M4-002 (quá giờ chốt), M4-007, M4-009; M4-013 nếu lỗi database
     */
    @Override
    // AF16-1 — Huỷ 1 đơn bữa trong gói: guestProfileId (chủ đơn), actorAccountId (audit), mealOrderId.
    // [DB] Hàm này đọc: daily_meal_order · ghi: daily_meal_order, audit_log (chung)
    // [DB] Xem trong SSMS: SELECT TOP 20 * FROM daily_meal_order; SELECT TOP 20 * FROM audit_log;
    public void cancelSelection(int guestProfileId, int actorAccountId, int mealOrderId) {
        // conn: Connection của transaction.
        Connection conn = null;
        try {
            // now = thời điểm hiện tại.
            LocalDateTime now = LocalDateTime.now(clock);
            // Mở Connection.
            conn = connectionSource.open();
            // Bắt đầu transaction.
            conn.setAutoCommit(false);
            // BR-03: tìm đơn theo CẢ id và guest_profile_id — không huỷ được đơn của khách khác
            // order = đơn có id này VÀ thuộc khách này (không huỷ được đơn người khác).
            // → Đi tới DailyMealOrderDaoImpl.findByIdAndGuest(): SELECT từ bảng daily_meal_order, khoá dòng UPDLOCK.
            // SSMS xem dữ liệu (database TheGrandHaven): SELECT TOP 20 * FROM daily_meal_order ORDER BY meal_order_id
            //   DESC;
            DailyMealOrder order = dailyMealOrderDao.findByIdAndGuest(conn, mealOrderId, guestProfileId);
            // Không tìm thấy →
            if (order == null) {
                // M4-009 ORDER_NOT_FOUND.
                throw FnbErrorCode.ORDER_NOT_FOUND.exception();
            }
            // Huỷ trong transaction (cancelInTx: kiểm tra giờ chốt, 5 phút, đổi trạng thái, audit).
            cancelInTx(conn, order, actorAccountId, now);
            // Commit.
            conn.commit();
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
            throw FnbServiceSupport.internal("cancelSelection", e);
        } finally {
            // Đóng Connection.
            close(conn);
        }
    }

    // =====================================================================
    // Kitchen — UC17, UC18, UC20
    // =====================================================================

    /**
     * UC17 + UC20 — Bảng điều phối bếp trong ngày: gom theo bữa, theo món, kèm cờ dị ứng / chế độ ăn.
     *
     * <p>BR-03: bếp chỉ thấy mã đơn, số villa, dị ứng và chế độ ăn — không có tên khách, không có bệnh lý.
     * Data BR#9, ADR-001 rule 9: lần đọc health_profile được audit READ trong cùng transaction.
     *
     * @param date           ngày phục vụ; {@code null} = hôm nay
     * @param actorAccountId tài khoản Chef ghi vào audit_log
     * @return dữ liệu cho màn Meal Operations Dashboard
     * @throws BusinessException M4-013 nếu lỗi database hoặc không ghi được audit
     */
    @Override
    // Bản rút gọn cho Chef: luôn kèm dữ liệu dị ứng.
    public PrepDashboardResponse getPrepDashboard(LocalDate date, int actorAccountId) {
        // Gọi bản đầy đủ với includeHealth = true.
        return getPrepDashboard(date, actorAccountId, true);
    }

    /**
     * UC17 — Bảng điều phối cho từng vai trò. {@code includeHealth = false} (F&amp;B Staff, BR-03): không đọc
     * health_profile, không ghi audit READ, thẻ đơn không có cờ dị ứng / chế độ ăn.
     */
    @Override
    // UC17 — Dựng bảng điều phối bếp của ngày date; actorAccountId (ghi audit READ); includeHealth (F&B Staff = false).
// LogoNhanVien-5 TongQuanBep-5 LamMoiBep-7 NgayTruoc-5 XemNgay-6 NgaySau-5 HomNay-5 TrangThaiBep-15 KhachTraLai-15
//   QuayLaiHangDoi-5 XacNhanHop-13 → MealPrepDashboardServlet.java dòng 92
// Hàm getPrepDashboard: lấy các phiếu của ngày, chia theo trạng thái; cờ dị ứng chỉ đọc khi được phép
    // [DB] Hàm này đọc: daily_meal_order, meal_order_item, menu_item (M1 Admin), room_booking (M2), extra_fb_order,
    //   extra_fb_order_item, health_profile (M1) · ghi: audit_log (chung)
    // [DB] Xem trong SSMS: SELECT TOP 20 * FROM audit_log; SELECT TOP 20 * FROM daily_meal_order; SELECT TOP 20 *
    //   FROM meal_order_item; SELECT TOP 20 * FROM menu_item; SELECT TOP 20 * FROM room_booking; SELECT TOP 20 * FROM
    //   extra_fb_order; SELECT TOP 20 * FROM extra_fb_order_item; SELECT TOP 20 * FROM health_profile;
    public PrepDashboardResponse getPrepDashboard(LocalDate date, int actorAccountId, boolean includeHealth) {
        // day = ngày cần xem (mặc định hôm nay).
        LocalDate day = date == null ? LocalDate.now(clock) : date;
        try {
            // rows = các dòng món của đơn bữa trong gói trong ngày (Q-KROWS, không có tên khách).
            // → Đi tới DailyMealOrderDaoImpl.findKitchenRowsByDate(): SELECT từ bảng daily_meal_order.
            // SSMS xem dữ liệu (database TheGrandHaven): SELECT TOP 20 * FROM daily_meal_order ORDER BY meal_order_id
            //   DESC;
            List<KitchenOrderRow> rows = new ArrayList<>(dailyMealOrderDao.findKitchenRowsByDate(day));
            // Thêm các dòng món của đơn gọi thêm trong ngày.
            // → Đi tới ExtraFbOrderDaoImpl.findKitchenRowsByDate(): SELECT từ bảng extra_fb_order.
            // SSMS xem dữ liệu (database TheGrandHaven): SELECT TOP 20 * FROM extra_fb_order ORDER BY
            //   extra_fb_order_id DESC;
            rows.addAll(extraFbOrderDao.findKitchenRowsByDate(day));
            // byOrder: gom dòng theo mã đơn ("MEAL:12" → các dòng món).
            Map<String, List<KitchenOrderRow>> byOrder = groupByOrder(rows);

            // BR-03: bếp chỉ nhận cờ dị ứng / chế độ ăn (lọc tại SQL), không có tên khách hay ghi chú y tế
            // ADR-001 rule 9 + Data BR#9: đọc health_profile và ghi audit READ trong CÙNG transaction
            // flags: mã đơn → cờ dị ứng / chế độ ăn. Không được xem sức khoẻ → map rỗng;
// CoDiUngBep-1 → HealthProfileDaoImpl.java dòng 279
// Dòng này: Chef thì đọc cờ dị ứng các đơn trong ngày (ghi audit READ); F&B Staff thì để trống
            Map<String, List<KitchenDietFlag>> flags = !includeHealth ? Map.of()
                    // ngược lại đọc health_profile + ghi audit READ trong CÙNG transaction (readHealthWithAudit):
                    : readHealthWithAudit(actorAccountId,
                            // câu đọc = HealthProfileDao.findKitchenSafeByOrderDate(conn, day) (Q-KITCHEN),
                            // → Đi tới HealthProfileDaoImpl.findKitchenSafeByOrderDate(): SELECT từ bảng
                            //   daily_meal_order, meal_order_item, residence_declaration và bảng khác.
                            // SSMS xem dữ liệu (database TheGrandHaven): SELECT TOP 20 * FROM daily_meal_order ORDER
                            //   BY meal_order_id DESC; SELECT TOP 20 * FROM meal_order_item ORDER BY order_item_id
                            //   DESC;
                            // ← Lấy từ Module 1: HealthProfileDaoImpl (cờ dị ứng cho Chef), dữ liệu khách khai ở
                            //   HealthProfileServlet
                            // [DB] SELECT bảng health_profile (Module 1): dị ứng / chế độ ăn
                            // [DB] Xem trong SSMS: SELECT guest_profile_id, data_category, condition_name, severity,
                            //   consent_given, is_deleted FROM health_profile WHERE data_category IN (N'FOOD_ALLERGY',
                            //   N'DIETARY_PREFERENCE');
                            conn -> healthProfileDao.findKitchenSafeByOrderDate(conn, day),
                            // nội dung audit = JSON số đơn và số đơn có cờ (không ghi tên dị ứng).
                            found -> FnbServiceSupport.json("event", "KitchenHealthDataAccessed", "orders",
                                    byOrder.size(), "flaggedOrders", found.size()));

            // cards: thẻ đơn hiện trên bảng.
            List<KitchenOrderCard> cards = new ArrayList<>();
            // serveTimes: mã đơn → giờ phục vụ (để sắp xếp).
            Map<String, LocalDateTime> serveTimes = new HashMap<>();
            // allergyOrders: số đơn có dị ứng (ô thống kê).
            int allergyOrders = 0;
            // Duyệt từng đơn entry (mã đơn → dòng món).
            for (Map.Entry<String, List<KitchenOrderRow>> entry : byOrder.entrySet()) {
                // card = thẻ đơn dựng từ dòng món + cờ của đơn đó (buildCard).
                KitchenOrderCard card = buildCard(entry.getValue(), flags.getOrDefault(entry.getKey(), List.of()), day);
                // Lưu giờ phục vụ của đơn.
                serveTimes.put(card.getOrderCode(), serveTime(entry.getValue().get(0), day));
                // Đơn có dị ứng →
                if (card.isHasAllergy()) {
                    // đếm.
                    allergyOrders++;
                }
                // Thêm thẻ vào danh sách.
                cards.add(card);
            }

            // summaries: tổng hợp theo bữa (số đơn, số suất từng món).
            List<MealSummary> summaries = new ArrayList<>();
            // Duyệt 3 bữa,
            for (MealTime mealTime : MealTime.values()) {
                // tổng hợp các đơn MEAL của bữa đó.
                summaries.add(summarize(mealTime.toDbValue(), byOrder, "MEAL", mealTime.toDbValue()));
            }
            // Thêm 1 dòng tổng hợp cho đơn gọi thêm.
            summaries.add(summarize("À-la-carte", byOrder, "EXTRA", null));

            // Cột cuối "Đã mang tới" (Delivered): đơn F&B Staff đã giao cho khách trong ngày
            // queue = bản sao các thẻ để sắp xếp.
            List<KitchenOrderCard> queue = new ArrayList<>(cards);
            // Sắp theo giờ phục vụ, rồi theo mã đơn.
            queue.sort(Comparator.comparing((KitchenOrderCard c) -> serveTimes.get(c.getOrderCode()))
                    .thenComparing(KitchenOrderCard::getOrderCode));

            // Trả PrepDashboardResponse(ngày, nhãn ngày, tổng hợp, hàng đợi thẻ, số đơn dị ứng) → Servlet đặt vào
            //   attribute "dashboard".
            return new PrepDashboardResponse(day, FnbDisplayUtil.longDate(day), summaries, queue, allergyOrders);
        // Lỗi database →
        } catch (SQLException e) {
            // M4-013.
            throw FnbServiceSupport.internal("getPrepDashboard", e);
        }
    }

    /**
     * UC17, UC20 — Chi tiết một đơn cho bếp (màn Meal Order Details).
     *
     * <p>BR-03: chỉ dữ liệu bếp cần để nấu an toàn. Data BR#9, ADR-001 rule 9: audit READ cùng transaction.
     *
     * @param ref            mã đơn MO-… hoặc EX-…
     * @param actorAccountId tài khoản Chef ghi vào audit_log
     * @return thẻ đơn kèm cờ dị ứng và bước trạng thái
     * @throws BusinessException M4-009 nếu không có đơn; M4-013 nếu lỗi database hoặc không ghi được audit
     */
    @Override
    // Bản rút gọn cho Chef: kèm dữ liệu dị ứng.
    public KitchenOrderCard getKitchenOrderDetail(KitchenOrderRef ref, int actorAccountId) {
        // Gọi bản đầy đủ.
        return getKitchenOrderDetail(ref, actorAccountId, true);
    }

    /** UC17 — Chi tiết đơn; {@code includeHealth = false} (F&amp;B Staff, BR-03) thì không đọc health_profile. */
    @Override
    // UC17 — Chi tiết 1 đơn cho bếp: ref (MO-…/EX-…), actorAccountId (audit), includeHealth.
// BamPhieu-5 ChiTiet-5 LamMoiChiTiet-5 TrangThaiChiTiet-15 → MealOrderDetailServlet.java dòng 92
// Hàm getKitchenOrderDetail: lấy chi tiết một phiếu bếp theo mã đơn
    // [DB] Hàm này đọc: daily_meal_order, meal_order_item, menu_item (M1 Admin), room_booking (M2), extra_fb_order,
    //   extra_fb_order_item, health_profile (M1) · ghi: audit_log (chung)
    // [DB] Xem trong SSMS: SELECT TOP 20 * FROM audit_log; SELECT TOP 20 * FROM daily_meal_order; SELECT TOP 20 *
    //   FROM meal_order_item; SELECT TOP 20 * FROM menu_item; SELECT TOP 20 * FROM room_booking; SELECT TOP 20 * FROM
    //   extra_fb_order; SELECT TOP 20 * FROM extra_fb_order_item; SELECT TOP 20 * FROM health_profile;
    public KitchenOrderCard getKitchenOrderDetail(KitchenOrderRef ref, int actorAccountId, boolean includeHealth) {
        // Không có mã đơn →
        if (ref == null) {
            // M4-009.
            throw FnbErrorCode.ORDER_NOT_FOUND.exception();
        }
        try {
            // isMeal = đơn bữa trong gói (MO) hay gọi thêm (EX).
            boolean isMeal = ref.getType() == KitchenOrderRef.OrderType.MEAL;
            // rows = các dòng món của đơn: lấy từ DAO tương ứng theo loại đơn.
            // → Đi tới DailyMealOrderDaoImpl.findKitchenRowsByOrder(): SELECT từ bảng daily_meal_order.
            // SSMS xem dữ liệu (database TheGrandHaven): SELECT TOP 20 * FROM daily_meal_order ORDER BY meal_order_id
            //   DESC;
            // → Đi tới ExtraFbOrderDaoImpl.findKitchenRowsByOrder(): SELECT từ bảng extra_fb_order.
            // SSMS xem dữ liệu (database TheGrandHaven): SELECT TOP 20 * FROM extra_fb_order ORDER BY
            //   extra_fb_order_id DESC;
            List<KitchenOrderRow> rows = isMeal
                    ? dailyMealOrderDao.findKitchenRowsByOrder(ref.getId())
                    : extraFbOrderDao.findKitchenRowsByOrder(ref.getId());
            // Không có dòng nào →
            if (rows.isEmpty()) {
                // M4-009.
                throw FnbErrorCode.ORDER_NOT_FOUND.exception();
            }
            // BR-03: chỉ cờ an toàn cho bếp của người đặt đơn này
            // ADR-001 rule 9 + Data BR#9: đọc health_profile và ghi audit READ trong CÙNG transaction
            // flags = cờ dị ứng của đơn: không được xem → rỗng; ngược lại đọc + audit cùng transaction:
            List<KitchenDietFlag> flags = !includeHealth ? List.of()
                    : readHealthWithAudit(actorAccountId,
                            // câu đọc = HealthProfileDao.findKitchenSafeByOrder(conn, loại đơn, id) (gồm người đi
                            //   cùng nếu đơn > 1 suất),
                            // → Đi tới HealthProfileDaoImpl.findKitchenSafeByOrder(): SELECT từ bảng extra_fb_order,
                            //   extra_fb_order_item, residence_declaration và bảng khác.
                            // SSMS xem dữ liệu (database TheGrandHaven): SELECT TOP 20 * FROM extra_fb_order ORDER BY
                            //   extra_fb_order_id DESC; SELECT TOP 20 * FROM extra_fb_order_item ORDER BY
                            //   extra_fb_item_id DESC;
                            // ← Lấy từ Module 1: HealthProfileDaoImpl (cờ dị ứng cho Chef), dữ liệu khách khai ở
                            //   HealthProfileServlet
                            // [DB] SELECT bảng health_profile (Module 1): dị ứng / chế độ ăn
                            // [DB] Xem trong SSMS: SELECT guest_profile_id, data_category, condition_name, severity,
                            //   consent_given, is_deleted FROM health_profile WHERE data_category IN (N'FOOD_ALLERGY',
                            //   N'DIETARY_PREFERENCE');
                            conn -> healthProfileDao.findKitchenSafeByOrder(conn, isMeal ? "MEAL" : "EXTRA",
                                    ref.getId()),
                            // nội dung audit = mã đơn + số cờ.
                            found -> FnbServiceSupport.json("event", "KitchenHealthDataAccessed", "order",
                                    ref.code(), "flags", found.size()));
            // Ngày phục vụ thật của đơn (để màn chi tiết quay về đúng ngày); không có thì dùng hôm nay
            // serviceDay = ngày phục vụ thật của đơn.
            LocalDate serviceDay = rows.get(0).getServiceDate();
            // Trả thẻ đơn (buildCard) → Servlet đặt vào attribute "order".
            return buildCard(rows, flags, serviceDay == null ? LocalDate.now(clock) : serviceDay);
        // Lỗi database →
        } catch (SQLException e) {
            // M4-013.
            throw FnbServiceSupport.internal("getKitchenOrderDetail", e);
        }
    }

    /**
     * UC18 — Bếp chuyển trạng thái đơn: Ordered → Preparing → Ready for Delivery → Delivered.
     *
     * <p>Data BR#9: ghi thời điểm đổi trạng thái vào audit_log trong cùng transaction (UC18 bước 3).
     * Khoá dòng đơn và so khớp trạng thái cũ (CAS) để hai người bấm cùng lúc không làm nhảy bước.
     *
     * @param ref            mã đơn MO-… hoặc EX-…
     * @param next           trạng thái muốn chuyển tới
     * <p>Phân quyền (spec M4 §0.7): Chef chuyển Preparing, Ready for Delivery; F&amp;B Staff chuyển Delivered
     * (đã mang tới villa); Admin chỉ xem.
     *
     * @param actorAccountId tài khoản ghi vào audit_log
     * @param role           vai trò đang thao tác
     * @throws BusinessException M4-004 (vai trò không được làm bước này), M4-007 (sai thứ tự / bị chen), M4-009;
     *                           M4-013 nếu lỗi database
     */
    @Override
    // Bản không có lý do (đổi trạng thái thường).
    public void updateStatus(KitchenOrderRef ref, MealOrderStatus next, int actorAccountId, KitchenRole role) {
        // Gọi bản đầy đủ với reason = null.
        updateStatus(ref, next, actorAccountId, role, null);
    }

    /** v1.6 — như trên, kèm lý do khi khách trả lại món (Delivered → Returned). */
    @Override
    // UC18 — Đổi trạng thái đơn: ref, next (trạng thái mới), actorAccountId (audit), role (quyền), reason (lý do
    //   khách trả món).
// TrangThaiBep-10 KhachTraLai-10 TrangThaiChiTiet-10 XacNhanHop-8 → UpdateMealOrderStatusServlet.java dòng 126
// Hàm updateStatus: kiểm tra vai trò và bước hợp lệ rồi đổi trạng thái phiếu, ghi nhật ký
    // [DB] Hàm này đọc: daily_meal_order, extra_fb_order · ghi: daily_meal_order, extra_fb_order, audit_log (chung)
    // [DB] Xem trong SSMS: SELECT TOP 20 * FROM daily_meal_order; SELECT TOP 20 * FROM extra_fb_order; SELECT TOP 20
    //   * FROM audit_log;
    public void updateStatus(KitchenOrderRef ref, MealOrderStatus next, int actorAccountId, KitchenRole role,
                             String reason) {
        // Không có mã đơn →
        if (ref == null) {
            // M4-009.
            throw FnbErrorCode.ORDER_NOT_FOUND.exception();
        }
        // Không có vai trò, hoặc vai trò không được chuyển sang bước này (vd F&B Staff bấm "nấu") →
        if (role == null || (!role.mayMoveTo(next) && (next == MealOrderStatus.PREPARING
                || next == MealOrderStatus.READY_FOR_DELIVERY || next == MealOrderStatus.DELIVERED
                || next == MealOrderStatus.RETURNED))) {
            // M4-004 FORBIDDEN.
            throw FnbErrorCode.FORBIDDEN.exception();
        }
        // Bếp chỉ đẩy đơn đi tiếp hoặc ghi nhận khách trả món; huỷ đơn là việc của khách (trước cutoff) hoặc Module 5.
        // Bếp chỉ được chuyển sang Preparing / Ready for Delivery / Delivered / Returned →
        if (next != MealOrderStatus.PREPARING && next != MealOrderStatus.READY_FOR_DELIVERY
                && next != MealOrderStatus.DELIVERED && next != MealOrderStatus.RETURNED) {
            // trạng thái khác (vd Cancelled) → M4-007.
            throw FnbErrorCode.INVALID_TRANSITION.exception();
        }
        // cleanReason = lý do đã bỏ ký tự điều khiển và khoảng trắng 2 đầu.
        String cleanReason = reason == null ? "" : reason.replaceAll("[\\p{Cntrl}]+", " ").trim();
        // Dài quá 200 ký tự →
        if (cleanReason.length() > 200) {
            // cắt còn 200.
            cleanReason = cleanReason.substring(0, 200);
        }
        // isMeal = đơn MO hay EX.
        boolean isMeal = ref.getType() == KitchenOrderRef.OrderType.MEAL;
        // conn: Connection của transaction.
        Connection conn = null;
        try {
            // now = thời điểm hiện tại.
            LocalDateTime now = LocalDateTime.now(clock);
            // Mở Connection.
            conn = connectionSource.open();
            // Bắt đầu transaction.
            conn.setAutoCommit(false);
            // currentValue = trạng thái hiện tại của đơn, đọc kèm khoá dòng (UPDLOCK) để 2 người bấm cùng lúc không
            //   đè nhau.
            // → Đi tới DailyMealOrderDaoImpl.findStatusForUpdate(): SELECT từ bảng daily_meal_order, khoá dòng UPDLOCK.
            // SSMS xem dữ liệu (database TheGrandHaven): SELECT TOP 20 * FROM daily_meal_order ORDER BY meal_order_id
            //   DESC;
            // → Đi tới ExtraFbOrderDaoImpl.findStatusForUpdate(): SELECT từ bảng extra_fb_order, khoá dòng UPDLOCK.
            // SSMS xem dữ liệu (database TheGrandHaven): SELECT TOP 20 * FROM extra_fb_order ORDER BY
            //   extra_fb_order_id DESC;
            String currentValue = isMeal
                    ? dailyMealOrderDao.findStatusForUpdate(conn, ref.getId())
                    : extraFbOrderDao.findStatusForUpdate(conn, ref.getId());
            // Không có đơn →
            if (currentValue == null) {
                // M4-009.
                throw FnbErrorCode.ORDER_NOT_FOUND.exception();
            }
            // current = trạng thái hiện tại dạng enum.
            MealOrderStatus current = MealOrderStatus.fromDbValue(currentValue);
            // UC18 bước 2: chỉ đi tiếp đúng một bước theo CK_daily_meal_status
            // Không đi đúng 1 bước kế tiếp →
            if (!current.canTransitionTo(next)) {
                // M4-007.
                throw FnbErrorCode.INVALID_TRANSITION.exception();
            }
            // changed = số dòng cập nhật: UPDATE … WHERE status = current (so khớp trạng thái cũ — CAS).
            // → Đi tới DailyMealOrderDaoImpl.updateStatus(): UPDATE bảng daily_meal_order.
            // SSMS xem dữ liệu (database TheGrandHaven): SELECT * FROM daily_meal_order WHERE meal_order_id = 15;  --
            //   thay 15 bằng số trong mã đơn MO-15
            // → Đi tới ExtraFbOrderDaoImpl.updateStatus(): UPDATE bảng extra_fb_order.
            // SSMS xem dữ liệu (database TheGrandHaven): SELECT * FROM extra_fb_order WHERE extra_fb_order_id = 15;
            //   -- thay 15 bằng số trong mã đơn EX-15
            int changed = isMeal
                    ? dailyMealOrderDao.updateStatus(conn, ref.getId(), current.toDbValue(), next.toDbValue())
                    : extraFbOrderDao.updateStatus(conn, ref.getId(), current.toDbValue(), next.toDbValue());
            // 0 dòng (người khác vừa đổi trước) →
            if (changed == 0) {
                // M4-007.
                throw FnbErrorCode.INVALID_TRANSITION.exception(); // thao tác khác đã chen trước (CAS)
            }
            // UC18 bước 3: "records status change with timestamp" — audit_log.timestamp
            // Data BR#9 + ADR-001 rule 9: audit trên cùng Connection, commit cùng lần đổi trạng thái
            // Ghi audit UPDATE trên cùng conn: người làm, đơn nào, JSON from/to (kèm lý do nếu khách trả món), thời
            //   điểm now.
            // → Đi tới FnbServiceSupport.audit() → AuditLogDaoImpl.insert(): INSERT vào bảng audit_log, cùng
            //   transaction.
            // SSMS xem dữ liệu (database TheGrandHaven, dòng mới nhất ở trên): SELECT TOP 20 * FROM audit_log ORDER
            //   BY log_id DESC;
            FnbServiceSupport.audit(auditLogDao, conn, actorAccountId, "UPDATE",
                    (isMeal ? "daily_meal_order#" : "extra_fb_order#") + ref.getId(),
                    next == MealOrderStatus.RETURNED
                            ? FnbServiceSupport.json("event", "MealOrderReturnedByGuest", "from", current.toDbValue(),
                                    "to", next.toDbValue(), "reason", cleanReason)
                            : FnbServiceSupport.json("event", "MealOrderStatusChanged", "from", current.toDbValue(),
                                    "to", next.toDbValue()), now);
            // Commit đổi trạng thái + audit cùng lúc.
            conn.commit();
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
            throw FnbServiceSupport.internal("updateStatus", e);
        } finally {
            // Đóng Connection.
            close(conn);
        }
    }

    // =====================================================================
    // Private — UC16
    // =====================================================================

    @Override
    // danh sách villa khách đang ở
    // LUỒNG Xác nhận món · 4e → 4f: PreselectMealServlet.java dòng 200 (lưu các món vào DB)
// DoiBietThu-5 → StaySelectServlet.java dòng 125
// Hàm listStays: lấy danh sách villa khách đang ở (Checked-In)
    // [DB] Hàm này đọc: room_booking (M2), booking (M2), retreat_package (M2), room_booking_member (M2)
    // [DB] Xem trong SSMS: SELECT TOP 20 * FROM room_booking; SELECT TOP 20 * FROM booking; SELECT TOP 20 * FROM
    //   retreat_package; SELECT TOP 20 * FROM room_booking_member;
    public List<ActiveStay> listStays(int guestProfileId) {
        try {
            // Gọi RoomBookingDao.findActiveStayDetailsForGuest(guestProfileId).
            // → Đi tới RoomBookingDaoImpl.findActiveStayDetailsForGuest(): SELECT từ bảng room_booking,
            //   room_booking_member.
            // SSMS xem dữ liệu (database TheGrandHaven): SELECT TOP 20 * FROM room_booking ORDER BY room_booking_id
            //   DESC; SELECT TOP 20 * FROM room_booking_member ORDER BY room_booking_member_id DESC;
            // ← Lấy từ Module 2: RoomBookingDaoImpl.findActiveStayDetailsForGuest đọc room_booking, booking,
            //   retreat_package; villa Checked-In do CheckInServiceImpl.java dòng 541, gói ăn chọn lúc đặt phòng ở
            //   CreateBookingServlet
            // [DB] SELECT room_booking + booking + retreat_package (Module 2): villa Checked-In, gói ăn
            // [DB] Xem trong SSMS: SELECT rb.room_booking_id, rb.assigned_villa_number, rb.status,
            //   b.guest_profile_id, rp.package_name, rp.included_meal_plan FROM room_booking rb JOIN booking b ON
            //   b.booking_id = rb.booking_id JOIN retreat_package rp ON rp.package_id = b.package_id WHERE rb.status =
            //   N'Checked-In';
            return roomBookingDao.findActiveStayDetailsForGuest(guestProfileId);
        // Lỗi database →
        } catch (SQLException e) {
            // M4-013.
            throw FnbServiceSupport.internal("listStays", e);
        }
    }

    // lấy villa theo roomBookingId, sai thì báo lỗi
    // LUỒNG Xác nhận món · 5a → 5b: dòng 442 (đọc hồ sơ dị ứng, chế độ ăn để lọc món)
    // [DB] Hàm này đọc: room_booking (M2), booking (M2), retreat_package (M2), room_booking_member (M2)
    // [DB] Xem trong SSMS: SELECT TOP 20 * FROM room_booking; SELECT TOP 20 * FROM booking; SELECT TOP 20 * FROM
    //   retreat_package; SELECT TOP 20 * FROM room_booking_member;
    private ActiveStay requireStay(int guestProfileId, Integer roomBookingId) throws SQLException {
        // Đọc danh sách phòng rồi chọn bằng pickStay.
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
        return pickStay(roomBookingDao.findActiveStayDetailsForGuest(guestProfileId), roomBookingId);
    }

    /**
     * Phòng khách đang đặt món. BR-03: chỉ chấp nhận phòng nằm trong danh sách phòng Checked-In của chính khách,
     * không tin {@code roomBookingId} gửi từ trình duyệt.
     */
    // Chọn phòng: stays (phòng của khách), roomBookingId (phòng khách chọn, có thể null).
    static ActiveStay pickStay(List<ActiveStay> stays, Integer roomBookingId) {
        // Không có phòng nào →
        if (stays == null || stays.isEmpty()) {
            // M4-003 NO_ACTIVE_STAY.
            throw FnbErrorCode.NO_ACTIVE_STAY.exception();
        }
        // Khách chưa chọn phòng →
        if (roomBookingId == null) {
            // nhưng có nhiều phòng →
            if (stays.size() > 1) {
                // M4-015 STAY_REQUIRED (phải chọn phòng).
                throw FnbErrorCode.STAY_REQUIRED.exception();
            }
            // 1 phòng → lấy luôn.
            return stays.get(0);
        }
        // Duyệt các phòng,
        for (ActiveStay stay : stays) {
            // trùng phòng khách chọn →
            if (stay.getRoomBookingId() == roomBookingId) {
                // trả phòng đó.
                return stay;
            }
        }
        // Phòng khách chọn không thuộc khách → M4-003.
        throw FnbErrorCode.NO_ACTIVE_STAY.exception();
    }

    // Tìm số villa của phòng roomBookingId trong stays.
    private static String villaOf(List<ActiveStay> stays, int roomBookingId) {
        // Duyệt các phòng,
        for (ActiveStay stay : stays) {
            // trùng →
            if (stay.getRoomBookingId() == roomBookingId) {
                // trả số villa.
                return stay.getVillaNumber();
            }
        }
        // Không thấy → "—".
        return "—";
    }

    // Đơn có tồn tại và thuộc đúng phòng stay không (dùng cho kiểm tra M4-014).
    private static boolean inRoom(DailyMealOrder order, ActiveStay stay) {
        // true khi order khác null và cùng room_booking_id.
        return order != null && order.getRoomBookingId() == stay.getRoomBookingId();
    }

    // Kéo ngày date về trong kỳ ở.
    private LocalDate clampToStay(ActiveStay stay, LocalDate date) {
        // Trước ngày check-in →
        if (date.isBefore(stay.getCheckInDate())) {
            // dùng ngày check-in.
            return stay.getCheckInDate();
        }
        // Sau ngày có bữa cuối →
        if (date.isAfter(stay.getLastMealDate())) {
            // dùng ngày có bữa cuối.
            return stay.getLastMealDate();   // ngày check-out là ngày trả phòng, không còn bữa
        }
        // Trong kỳ → giữ nguyên.
        return date;
    }

    // Dựng dữ liệu 1 bữa cho trang: mealTime, date, now, profile (hồ sơ khách), companionProfile (người đi cùng),
    //   order (đơn đã có hoặc null).
    // [DB] Hàm này đọc: menu_item (M1 Admin), meal_order_item
    // [DB] Xem trong SSMS: SELECT TOP 20 * FROM menu_item; SELECT TOP 20 * FROM meal_order_item;
    private MealSection buildSection(MealTime mealTime, LocalDate date, LocalDateTime now,
                                     MenuSafetyUtil.DietProfile profile, MenuSafetyUtil.DietProfile companionProfile,
                                     DailyMealOrder order) throws SQLException {
        // menu = món còn bán của bữa (MenuItemDao.findAvailableByMealType("Lunch")).
        // → Đi tới MenuItemDaoImpl.findAvailableByMealType(): SELECT từ bảng menu_item.
        // SSMS xem dữ liệu (database TheGrandHaven): SELECT TOP 20 * FROM menu_item ORDER BY menu_item_id DESC;
        // ← Lấy từ Module 1 (Master Data): bảng menu_item do Admin thêm / sửa ở MasterDataServiceImpl.saveMenuItem
        // [DB] SELECT bảng menu_item (Admin, Module 1): món, giá, allergens, dietary_tags
        // [DB] Xem trong SSMS: SELECT menu_item_id, item_name, meal_type, price, allergens, dietary_tags,
        //   is_available FROM menu_item;
        List<MenuItem> menu = menuItemDao.findAvailableByMealType(mealTime.toDbValue());
        // result = lọc menu theo hồ sơ của khách (món an toàn + món bị khoá kèm lý do).
// LocDiUng-1 → MenuSafetyUtil.java dòng 211 · LayHoSoSucKhoe-8 → LocDiUng-1 bắt đầu ở cùng dòng này
// Dòng này: lọc thực đơn của bữa theo hồ sơ khách (gọi MenuSafetyUtil.filter)
        MenuSafetyUtil.FilterResult result = menuSafety.filter(menu, profile);

        // selected: menuItemId → số suất khách đã đặt.
        Map<Integer, Integer> selected = new LinkedHashMap<>();
        // orderedNames: menuItemId → tên món đã đặt (để báo món đã bị gỡ khỏi thực đơn).
        Map<Integer, String> orderedNames = new LinkedHashMap<>();
        // lines: các dòng đơn đã đặt (tên, số suất, giá) cho trang xác nhận.
        List<OrderLineDto> lines = new ArrayList<>();
        // servings: tổng số suất đã đặt của bữa.
        int servings = 0;
        // Đã có đơn →
        if (order != null) {
            // items = các dòng món của đơn (meal_order_item).
            // → Đi tới DailyMealOrderDaoImpl.findItems(): SELECT từ bảng meal_order_item.
            // SSMS xem dữ liệu (database TheGrandHaven): SELECT TOP 20 * FROM meal_order_item ORDER BY order_item_id
            //   DESC;
            List<MealOrderItem> items = dailyMealOrderDao.findItems(order.getMealOrderId());
            // ids: danh sách menuItemId để tra tên món 1 lần.
            List<Integer> ids = new ArrayList<>();
            // Duyệt dòng món,
            for (MealOrderItem item : items) {
                // lấy menuItemId.
                ids.add(item.getMenuItemId());
            }
            // byId: menuItemId → MenuItem (tên, giá) tra 1 câu SQL.
            // → Đi tới MenuItemDaoImpl.findByIds(): SELECT từ bảng menu_item.
            // SSMS xem dữ liệu (database TheGrandHaven): SELECT TOP 20 * FROM menu_item ORDER BY menu_item_id DESC;
            // ← Lấy từ Module 1 (Master Data): bảng menu_item do Admin thêm / sửa ở
            //   MasterDataServiceImpl.saveMenuItem
            // [DB] SELECT bảng menu_item (Admin, Module 1): món, giá, allergens, dietary_tags
            // [DB] Xem trong SSMS: SELECT menu_item_id, item_name, meal_type, price, allergens, dietary_tags,
            //   is_available FROM menu_item;
            Map<Integer, MenuItem> byId = menuItemDao.findByIds(ids);
            // Duyệt lại từng dòng món:
            for (MealOrderItem item : items) {
                // cộng số suất vào selected của món đó,
                selected.merge(item.getMenuItemId(), item.getQuantity(), Integer::sum);
                // cộng vào tổng servings,
                servings += item.getQuantity();
                // line = dòng hiển thị (tên món, số suất, giá lúc đặt); món đã xoá → "Dish #id",
                OrderLineDto line = FnbServiceSupport.toLine(byId.get(item.getMenuItemId()),
                        "Dish #" + item.getMenuItemId(), item.getQuantity(), item.getItemPriceAtOrder());
                // nhớ tên món đã đặt,
                orderedNames.put(item.getMenuItemId(), line.getItemName());
                // thêm vào lines.
                lines.add(line);
            }
        }

        // dtos: món an toàn dạng DTO cho FilteredMenuResponse.
        List<MenuItemDto> dtos = new ArrayList<>();
        // choices: từng món trên trang (an toàn trước, bị khoá sau).
        List<MenuChoice> choices = new ArrayList<>();
        // offered: id các món đang bán và khách đặt được.
        Set<Integer> offered = new HashSet<>();
        // D6: món khách đặt được nhưng không hợp hồ sơ người đi cùng → vẫn đặt được, kèm cảnh báo "đừng gọi giùm"
        // companionConflicts: menuItemId → lý do món không hợp người đi cùng (D6).
        Map<Integer, MenuSafetyUtil.Blocked> companionConflicts = new HashMap<>();
        // Lọc lại các món an toàn của khách theo hồ sơ người đi cùng; duyệt các món bị loại,
// NguoiDiCung-5 → meal-selection.jsp (món hiện cảnh báo dị ứng của người đi cùng)
// Dòng này: món an toàn với khách nhưng không an toàn với người đi cùng → gắn cảnh báo
        for (MenuSafetyUtil.Blocked conflict : menuSafety.filter(result.safeItems(), companionProfile).blockedItems()) {
            // ghi vào map theo id món.
            companionConflicts.put(conflict.item().getMenuItemId(), conflict);
        }
        // Duyệt từng món an toàn của khách:
        for (MenuItem item : result.safeItems()) {
            // dto = MenuItem đổi sang MenuItemDto (dữ liệu cho JSP),
            MenuItemDto dto = FnbServiceSupport.toDto(item);
            // thêm vào dtos,
            dtos.add(dto);
            // đánh dấu đang bán,
            offered.add(item.getMenuItemId());
            // choice = món + số suất khách đã đặt (0 nếu chưa),
            MenuChoice choice = new MenuChoice(dto, selected.getOrDefault(item.getMenuItemId(), 0));
            // conflict = lý do không hợp người đi cùng (nếu có),
            MenuSafetyUtil.Blocked conflict = companionConflicts.get(item.getMenuItemId());
            // có thì
            if (conflict != null) {
                // gắn cảnh báo D6 vào choice (JSP hiện dòng đỏ),
                choice = choice.withCompanionConflict(conflict.allergens(), conflict.missingPreferences());
            }
            // thêm vào choices.
            choices.add(choice);
        }
        // Món không hợp hồ sơ: hiện mờ ở cuối danh sách (xem được, không đặt được — saveMealInTx vẫn chặn)
        // Duyệt các món bị khoá theo hồ sơ khách,
// LocDiUng-7 → meal-selection.jsp (món bị chặn hiện mờ kèm lý do)
// Dòng này: món bị chặn vẫn gửi sang trang nhưng kèm lý do (dị ứng / thiếu chế độ ăn) để hiện mờ
        for (MenuSafetyUtil.Blocked blocked : result.blockedItems()) {
            // thêm vào cuối choices dạng blocked (hiện mờ + lý do, không có ô số suất).
            choices.add(MenuChoice.blocked(FnbServiceSupport.toDto(blocked.item()),
                    blocked.allergens(), blocked.missingPreferences()));
        }
        // dropped: tên các món khách đã đặt nhưng nay không còn bán / không còn an toàn.
        List<String> dropped = new ArrayList<>();
        // Duyệt các món đã đặt,
        for (Map.Entry<Integer, String> ordered : orderedNames.entrySet()) {
            // không còn trong offered →
            if (!offered.contains(ordered.getKey())) {
                // thêm tên vào dropped.
                dropped.add(ordered.getValue());
            }
        }
        // filtered = thông tin thực đơn: món an toàn, số món ẩn, hồ sơ có chưa.
        FilteredMenuResponse filtered =
                new FilteredMenuResponse(dtos, result.removedCount(), result.isProfileComplete(), null);

        // open = bữa còn trước giờ chốt không.
        boolean open = cutoff.isOpen(date, mealTime, now);
        // Đơn đã đặt chỉ chỉnh sửa / huỷ được trong fnb.change.window.minutes (mặc định 5) phút đầu và trước giờ chốt
        // lockAt = mốc khoá: chưa có đơn → giờ chốt; có đơn → sớm hơn giữa (lúc đặt + 5') và giờ chốt.
        LocalDateTime lockAt = order == null ? cutoff.cutoffAt(date, mealTime)
                : cutoff.lockAt(date, mealTime, order.getOrderedAt());
        // editable = còn mở VÀ (chưa có đơn HOẶC đơn đang Ordered và chưa tới mốc khoá).
        boolean editable = open && (order == null
                || (MealOrderStatus.ORDERED.toDbValue().equals(order.getOrderStatus()) && now.isBefore(lockAt)));
        // section = dữ liệu bữa: bữa, giờ phục vụ, giờ chốt, open, editable, thực đơn, choices, mã đơn MO-…, trạng
        //   thái, số suất, ghi chú (đã bỏ dòng D6), dòng đơn, món bị gỡ, giờ phục vụ/chốt dạng thời gian.
        MealSection section = new MealSection(mealTime, FnbDisplayUtil.time(cutoff.serveTime(mealTime)),
                FnbDisplayUtil.dateTime(cutoff.cutoffAt(date, mealTime)), open, editable, filtered, choices,
                order == null ? null : "MO-" + order.getMealOrderId(),
                order == null ? null : order.getOrderStatus(), servings,
                order == null ? null : stripD6(order.getSpecialInstructions()), lines, dropped,
                cutoff.serveTime(mealTime), cutoff.cutoffAt(date, mealTime));
        // Gắn thông tin khoá: lúc đặt, mốc khoá, khoá do 5 phút (true) hay do giờ chốt.
        section.setLock(order == null ? null : order.getOrderedAt(), lockAt,
                lockAt.isBefore(cutoff.cutoffAt(date, mealTime)));
        // Trả section cho getDayPlan().
        return section;
    }

    // kiểm tra và lưu một bữa
    // LUỒNG Xác nhận món · 6 → 6a: dòng 1241 (tìm đơn cũ của bữa này)
    // [DB] Hàm này đọc: daily_meal_order, menu_item (M1 Admin) · ghi: daily_meal_order, meal_order_item, audit_log
    //   (chung)
    // [DB] Xem trong SSMS: SELECT TOP 20 * FROM daily_meal_order; SELECT TOP 20 * FROM meal_order_item; SELECT TOP 20
    //   * FROM audit_log; SELECT TOP 20 * FROM menu_item;
    private void saveMealInTx(Connection conn, ActiveStay stay, int guestProfileId, int actorAccountId,
                              MealSelectionRequest meal, MenuSafetyUtil.DietProfile profile,
                              LocalDateTime now) throws SQLException {
        // mealTime = bữa đang lưu.
        MealTime mealTime = meal.getMealTime();
        // Gói không có bữa này →
        if (!mealPlan.includes(stay.getIncludedMealPlan(), mealTime)) {
            // M4-008 NOT_IN_PACKAGE.
            throw FnbErrorCode.NOT_IN_PACKAGE.exception();
        }
        // lines = gộp các dòng trùng món: menuItemId → tổng số suất (bỏ dòng 0 suất, báo lỗi số âm).
        Map<Integer, Integer> lines = FnbServiceSupport.mergeLines(meal.getItems());
        // servings: tổng số suất của bữa.
        int servings = 0;
        // Duyệt số suất từng món,
        for (int quantity : lines.values()) {
            // cộng dồn.
            servings += quantity;
        }
        // D5: mỗi khách một suất cho mỗi bữa trong gói
        // Nhiều suất hơn số khách của phòng (D5: mỗi khách 1 suất) →
        if (servings > stay.getGuestCount()) {
            // M4-001 kèm câu giải thích.
            throw FnbErrorCode.VALIDATION.exception("Choose at most one dish per guest ("
                    + stay.getGuestCount() + " servings for " + mealTime.toDbValue() + ").");
        }
        // instructions = ghi chú cho bếp đã bỏ khoảng trắng 2 đầu (hoặc null).
        String instructions = meal.getSpecialInstructions() == null ? null : meal.getSpecialInstructions().trim();
        // Ghi chú dài quá 500 ký tự →
        if (instructions != null && instructions.length() > FnbServiceSupport.MAX_INSTRUCTIONS) {
            // M4-001.
            throw FnbErrorCode.VALIDATION.exception("Special instructions must be 500 characters or fewer.");
        }

        // EF16-2 / AF16-1: chỉ sửa được trước giờ chốt
        // Đã quá giờ chốt của bữa →
        if (!cutoff.isOpen(meal.getDate(), mealTime, now)) {
            // M4-002 CUTOFF_PASSED.
            throw FnbErrorCode.CUTOFF_PASSED.exception();
        }

        // tìm đơn cũ của bữa này
        // LUỒNG Xác nhận món · 6a → 6b: dòng 1283 (đọc giá và trạng thái các món đã chọn)
        DailyMealOrder existing = dailyMealOrderDao.findActiveByGuestAndMeal(conn, guestProfileId, meal.getDate(), mealTime);
        // Khách ở nhiều villa: mỗi tài khoản chỉ một đơn mỗi bữa. Bữa đã chọn cho villa khác thì không đụng tới
        // (0 suất), còn chọn món thì báo M4-016 — không huỷ ngầm đơn của villa kia.
        // Đơn đó thuộc villa khác →
        if (existing != null && existing.getRoomBookingId() != stay.getRoomBookingId()) {
            // form gửi 0 suất →
            if (lines.isEmpty()) {
                // bỏ qua, không đụng đơn villa kia;
                return;
            }
            // có chọn món → M4-016 MEAL_IN_OTHER_VILLA.
            throw FnbErrorCode.MEAL_IN_OTHER_VILLA.exception();
        }
        // Đơn đã qua trạng thái Ordered (bếp đang nấu…) →
        if (existing != null && !MealOrderStatus.ORDERED.toDbValue().equals(existing.getOrderStatus())) {
            // M4-007.
            throw FnbErrorCode.INVALID_TRANSITION.exception();
        }
        // Quá số phút chỉnh sửa kể từ lúc đặt: đơn đã chuyển cho bếp (M4-017)
        // Quá 5 phút kể từ lúc đặt →
        if (existing != null && !cutoff.canChange(existing.getOrderDate(), mealTime, existing.getOrderedAt(), now)) {
            // M4-017 CHANGE_WINDOW_PASSED.
            throw FnbErrorCode.CHANGE_WINDOW_PASSED.exception();
        }

        // Form gửi 0 suất cho bữa này →
        if (lines.isEmpty()) {
            // nếu đang có đơn →
            if (existing != null) {
                // huỷ đơn đó,
                cancelInTx(conn, existing, actorAccountId, now);
            }
            // xong.
            return;
        }

        // đọc giá và trạng thái các món đã chọn
        // LUỒNG Xác nhận món · 6b → 7: dòng 1349 (đơn mới → INSERT)
        // ← Lấy từ Module 1 (Master Data): bảng menu_item do Admin thêm / sửa ở MasterDataServiceImpl.saveMenuItem
        // [DB] SELECT bảng menu_item (Admin, Module 1): món, giá, allergens, dietary_tags
        // [DB] Xem trong SSMS: SELECT menu_item_id, item_name, meal_type, price, allergens, dietary_tags,
        //   is_available FROM menu_item;
        Map<Integer, MenuItem> items = menuItemDao.findByIds(conn, lines.keySet());
        // chosen: các món hợp lệ để kiểm tra an toàn.
        List<MenuItem> chosen = new ArrayList<>();
        // Duyệt từng id món:
        for (Integer id : lines.keySet()) {
            // item = món tương ứng,
            MenuItem item = items.get(id);
            // không có món hoặc món không thuộc bữa này →
            if (item == null || !mealTime.toDbValue().equalsIgnoreCase(item.getMealType())) {
                // M4-001;
                throw FnbErrorCode.VALIDATION.exception();
            }
            // món đã hết →
            if (!item.isAvailable()) {
                // M4-005 ITEM_UNAVAILABLE kèm tên món;
                throw FnbErrorCode.ITEM_UNAVAILABLE.exception(item.getItemName() + " is no longer available.");
            }
            // hợp lệ → thêm vào chosen.
            chosen.add(item);
        }
        // BR-04, BR-05 + D6: chặn món không hợp hồ sơ dù request bị sửa tay (M4-010)
        // Lọc lại chosen theo hồ sơ khách; có món bị loại (form bị sửa tay) →
// KiemTraLaiKhiLuu-4 → MenuSafetyUtil.java dòng 211
// Dòng này: lọc lại các món khách chọn; có món không an toàn → lỗi NOT_SAFE
        if (menuSafety.filter(chosen, profile).safeItems().size() != chosen.size()) {
            // M4-010 NOT_SAFE.
            throw FnbErrorCode.NOT_SAFE.exception();
        }

        // storedInstructions = ghi chú + dòng [D6] nếu đơn có hơn 1 suất (withD6).
        String storedInstructions = withD6(instructions == null || instructions.isEmpty() ? null : instructions,
                servings > 1);
        // orderItems: các dòng meal_order_item sẽ ghi.
        List<MealOrderItem> orderItems = new ArrayList<>();
        // Duyệt (menuItemId, số suất),
        for (Map.Entry<Integer, Integer> line : lines.entrySet()) {
            // tạo MealOrderItem(id món, số suất, giá lúc đặt lấy từ DB).
            orderItems.add(new MealOrderItem(line.getKey(), line.getValue(),
                    FnbServiceSupport.money(items.get(line.getKey()).getPrice())));
        }

        // mealOrderId: id đơn sau khi ghi.
        int mealOrderId;
        // action: CREATE hoặc UPDATE (ghi audit).
        String action;
        // Chưa có đơn → tạo mới:
        if (existing == null) {
            // order = đối tượng DailyMealOrder mới,
            DailyMealOrder order = new DailyMealOrder();
            // phòng = phòng đang chọn,
            order.setRoomBookingId(stay.getRoomBookingId());
            // người đặt = khách đang đăng nhập (D5),
            order.setOrderedByGuestProfileId(guestProfileId);
            // ngày phục vụ,
            order.setOrderDate(meal.getDate());
            // bữa ("Lunch"…),
            order.setMealTime(mealTime.toDbValue());
            // trạng thái Ordered,
            order.setOrderStatus(MealOrderStatus.ORDERED.toDbValue());
            // là bữa trong gói,
            order.setPackageIncluded(true);
            // ghi chú (kèm [D6] nếu có),
            order.setSpecialInstructions(storedInstructions);
            order.setOrderedAt(now);   // mốc tính 5 phút được chỉnh sửa / huỷ
            // đơn mới → INSERT
            // LUỒNG Xác nhận món · 7 → 5e: dòng 477 (gói "trưa hoặc tối" mà chọn cả hai → lỗi M4-014, rollback)
            mealOrderId = dailyMealOrderDao.insert(conn, order);
            // action = CREATE.
            action = "CREATE";
        // Đã có đơn → sửa:
        } else {
            // dùng id đơn cũ,
            mealOrderId = existing.getMealOrderId();
            // đơn đã có → sửa ghi chú
            // LUỒNG Xác nhận món · 7 → 5e: dòng 477 (gói "trưa hoặc tối" mà chọn cả hai → lỗi M4-014, rollback)
            dailyMealOrderDao.updateInstructions(conn, mealOrderId, storedInstructions);
            // action = UPDATE.
            action = "UPDATE";
        }
        // ghi lại danh sách món
        // LUỒNG Xác nhận món · 7 → 5e: dòng 477 (gói "trưa hoặc tối" mà chọn cả hai → lỗi M4-014, rollback)
        dailyMealOrderDao.replaceItems(conn, mealOrderId, orderItems);
        // ghi nhật ký thay đổi (audit)
        // LUỒNG Xác nhận món · 7 → 5e: dòng 477 (gói "trưa hoặc tối" mà chọn cả hai → lỗi M4-014, rollback)
        FnbServiceSupport.audit(auditLogDao, conn, actorAccountId, action, "daily_meal_order#" + mealOrderId,
                FnbServiceSupport.json("event", "MealSelectionSaved", "mealTime", mealTime.toDbValue(),
                        "date", meal.getDate().toString(), "servings", servings), now);
    }

    // Huỷ 1 đơn trong transaction conn: order (đơn), actorAccountId (audit), now.
    // [DB] Hàm này ghi: daily_meal_order, audit_log (chung)
    // [DB] Xem trong SSMS: SELECT TOP 20 * FROM daily_meal_order; SELECT TOP 20 * FROM audit_log;
    private void cancelInTx(Connection conn, DailyMealOrder order, int actorAccountId, LocalDateTime now)
            throws SQLException {
        // mealTime = bữa của đơn (đổi chuỗi "Lunch" → enum).
        MealTime mealTime = MealTime.fromDbValue(order.getMealTime());
        // AF16-1 / EF16-2: chỉ huỷ được trước giờ chốt của bữa
        // Đã quá giờ chốt →
        if (!cutoff.isOpen(order.getOrderDate(), mealTime, now)) {
            // M4-002.
            throw FnbErrorCode.CUTOFF_PASSED.exception();
        }
        // Chỉ huỷ được trong số phút cho phép kể từ lúc đặt (M4-017)
        // Đã quá 5 phút kể từ lúc đặt →
        if (!cutoff.canChange(order.getOrderDate(), mealTime, order.getOrderedAt(), now)) {
            // M4-017.
            throw FnbErrorCode.CHANGE_WINDOW_PASSED.exception();
        }
        // changed = UPDATE trạng thái Ordered → Cancelled (chỉ khi đơn vẫn đang Ordered).
        // → Đi tới DailyMealOrderDaoImpl.updateStatus(): UPDATE bảng daily_meal_order.
        // SSMS xem dữ liệu (database TheGrandHaven): SELECT * FROM daily_meal_order WHERE meal_order_id = 15;  --
        //   thay 15 bằng số trong mã đơn MO-15
        int changed = dailyMealOrderDao.updateStatus(conn, order.getMealOrderId(),
                MealOrderStatus.ORDERED.toDbValue(), MealOrderStatus.CANCELLED.toDbValue());
        // 0 dòng (bếp vừa nhận đơn) →
        if (changed == 0) {
            // M4-007.
            throw FnbErrorCode.INVALID_TRANSITION.exception();
        }
        // Data BR#9 + ADR-001 rule 9: audit huỷ đơn cùng transaction
        // Ghi audit huỷ đơn trên cùng conn.
        // → Đi tới FnbServiceSupport.audit() → AuditLogDaoImpl.insert(): INSERT vào bảng audit_log, cùng transaction.
        // SSMS xem dữ liệu (database TheGrandHaven, dòng mới nhất ở trên): SELECT TOP 20 * FROM audit_log ORDER BY
        //   log_id DESC;
        FnbServiceSupport.audit(auditLogDao, conn, actorAccountId, "UPDATE",
                "daily_meal_order#" + order.getMealOrderId(),
                FnbServiceSupport.json("event", "MealSelectionCancelled", "mealTime", order.getMealTime()), now);
    }

    // Đọc các đơn gọi thêm của khách trong ngày ở đúng phòng, đổi thành DTO hiển thị.
    // [DB] Hàm này đọc: extra_fb_order, extra_fb_order_item, menu_item (M1 Admin)
    // [DB] Xem trong SSMS: SELECT TOP 20 * FROM extra_fb_order; SELECT TOP 20 * FROM extra_fb_order_item; SELECT TOP
    //   20 * FROM menu_item;
    private List<ExtraFbOrderResponse> loadExtras(int guestProfileId, int roomBookingId, LocalDate date)
            throws SQLException {
        // result: danh sách đơn gọi thêm.
        List<ExtraFbOrderResponse> result = new ArrayList<>();
        // Duyệt các đơn gọi thêm của khách trong ngày date.
        // → Đi tới ExtraFbOrderDaoImpl.findByGuestAndDate(): SELECT từ bảng extra_fb_order.
        // SSMS xem dữ liệu (database TheGrandHaven): SELECT TOP 20 * FROM extra_fb_order ORDER BY extra_fb_order_id
        //   DESC;
        for (ExtraFbOrder order : extraFbOrderDao.findByGuestAndDate(guestProfileId, date)) {
            // Đơn của phòng khác →
            if (order.getRoomBookingId() != roomBookingId) {
                // bỏ qua.
                continue;   // món gọi thêm của villa khác (khách ở nhiều villa) — hoá đơn riêng của villa đó
            }
            // items = các dòng món của đơn.
            // → Đi tới ExtraFbOrderDaoImpl.findItems(): SELECT từ bảng extra_fb_order_item.
            // SSMS xem dữ liệu (database TheGrandHaven): SELECT TOP 20 * FROM extra_fb_order_item ORDER BY
            //   extra_fb_item_id DESC;
            List<ExtraFbOrderItem> items = extraFbOrderDao.findItems(order.getExtraFbOrderId());
            // ids: id món để tra tên 1 lần.
            List<Integer> ids = new ArrayList<>();
            // Duyệt dòng món,
            for (ExtraFbOrderItem item : items) {
                // lấy id món.
                ids.add(item.getMenuItemId());
            }
            // byId: id → MenuItem.
            // → Đi tới MenuItemDaoImpl.findByIds(): SELECT từ bảng menu_item.
            // SSMS xem dữ liệu (database TheGrandHaven): SELECT TOP 20 * FROM menu_item ORDER BY menu_item_id DESC;
            // ← Lấy từ Module 1 (Master Data): bảng menu_item do Admin thêm / sửa ở
            //   MasterDataServiceImpl.saveMenuItem
            // [DB] SELECT bảng menu_item (Admin, Module 1): món, giá, allergens, dietary_tags
            // [DB] Xem trong SSMS: SELECT menu_item_id, item_name, meal_type, price, allergens, dietary_tags,
            //   is_available FROM menu_item;
            Map<Integer, MenuItem> byId = menuItemDao.findByIds(ids);
            // lines: dòng hiển thị.
            List<OrderLineDto> lines = new ArrayList<>();
            // Duyệt dòng món,
            for (ExtraFbOrderItem item : items) {
                // tạo dòng hiển thị (tên, số lượng, giá lúc đặt).
                lines.add(FnbServiceSupport.toLine(byId.get(item.getMenuItemId()), "Dish #" + item.getMenuItemId(),
                        item.getQuantity(), item.getItemPriceAtOrder()));
            }
            // extra = DTO đơn gọi thêm: id, ngày, nhãn bữa + giờ, trạng thái, tổng tiền (số và chuỗi), dòng món, giờ
            //   phục vụ, bữa.
            ExtraFbOrderResponse extra = new ExtraFbOrderResponse(order.getExtraFbOrderId(), order.getOrderDate(),
                    serviceLabelForExtra(order.getOrderTime()), order.getOrderStatus(), order.getTotalAmount(),
                    FnbDisplayUtil.money(order.getTotalAmount()), lines, order.getOrderTime(),
                    mealFor(order.getOrderTime()));
            // Thêm vào result.
            result.add(extra);
        }
        // Trả danh sách.
        return result;
    }

    /** Bữa có giờ phục vụ trùng với {@code serveTime}; {@code null} nếu không trùng. */
    // Tìm bữa có giờ phục vụ trùng giờ của đơn gọi thêm.
    private MealTime mealFor(LocalDateTime serveTime) {
        // Duyệt 3 bữa,
        for (MealTime mealTime : MealTime.values()) {
            // giờ phục vụ trùng →
            if (cutoff.serveTime(mealTime).equals(serveTime.toLocalTime())) {
                // trả bữa đó.
                return mealTime;
            }
        }
        // Không trùng → null.
        return null;
    }

    // Nhãn hiển thị cho đơn gọi thêm, vd "Dinner · 18:30".
    private String serviceLabelForExtra(LocalDateTime serveTime) {
        // Duyệt 3 bữa,
        for (MealTime mealTime : MealTime.values()) {
            // giờ trùng →
            if (cutoff.serveTime(mealTime).equals(serveTime.toLocalTime())) {
                // trả "Bữa · giờ".
                return mealTime.toDbValue() + " · " + FnbDisplayUtil.time(serveTime.toLocalTime());
            }
        }
        // Không trùng → chỉ giờ.
        return FnbDisplayUtil.time(serveTime.toLocalTime());
    }

    // Dựng 7 ô ngày của tuần đang xem cho thanh chọn ngày.
    // [DB] Hàm này đọc: daily_meal_order
    // [DB] Xem trong SSMS: SELECT TOP 20 * FROM daily_meal_order;
    private List<DayTab> buildDayTabs(int guestProfileId, ActiveStay stay, LocalDate selected, LocalDate weekStart)
            throws SQLException {
        // Luôn đủ 7 ngày của tuần đang xem (Thứ Hai → Chủ Nhật), theo lịch Dương; khách lật từng tuần một.
        // Ngày ngoài kỳ lưu trú vẫn hiện nhưng khách không chọn được (clampToStay vẫn chặn ở server)
        // tabs: danh sách ô ngày.
        List<DayTab> tabs = new ArrayList<>();
        // today = hôm nay.
        LocalDate today = LocalDate.now(clock);
        // BR-03: chỉ đơn của chính khách; một câu SQL cho cả tuần
        // orderedDays = các ngày trong tuần mà khách đã có đơn (1 câu SQL cho cả tuần).
        // → Đi tới DailyMealOrderDaoImpl.findActiveOrderDates(): SELECT từ bảng daily_meal_order.
        // SSMS xem dữ liệu (database TheGrandHaven): SELECT TOP 20 * FROM daily_meal_order ORDER BY meal_order_id DESC;
        Set<LocalDate> orderedDays = dailyMealOrderDao.findActiveOrderDates(guestProfileId, stay.getRoomBookingId(),
                weekStart, weekStart.plusDays(6));
        // Lặp 7 ngày từ thứ Hai:
        for (int i = 0; i < 7; i++) {
            // day = ngày thứ i,
            LocalDate day = weekStart.plusDays(i);
            // inStay = ngày nằm trong kỳ ở (chọn được),
            boolean inStay = stay.covers(day);   // tới ngày trước check-out
            // Ô ngày có dấu ✓ khi đã xác nhận ít nhất một bữa (chưa huỷ)
            // ordered = có đơn trong ngày (hiện dấu ✓),
            boolean ordered = inStay && orderedDays.contains(day);
            // tạo DayTab(ngày ISO, thứ viết tắt, số ngày, đang chọn?, trong kỳ?, hôm nay?, đã đặt?, ngày check-out?).
            tabs.add(new DayTab(day.toString(), day.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.ENGLISH),
                    day.getDayOfMonth(), day.equals(selected), inStay, day.equals(today), ordered,
                    stay.isCheckOutDay(day)));
        }
        // Trả 7 ô ngày.
        return tabs;
    }

    // Nhãn kỳ ở, vd "8–12 November 2026".
    private static String stayLabel(ActiveStay stay) {
        // in = ngày check-in.
        LocalDate in = stay.getCheckInDate();
        // out = ngày check-out.
        LocalDate out = stay.getCheckOutDate();
        // month = tên tháng của ngày check-out.
        String month = out.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
        // Cùng tháng, cùng năm →
        if (in.getMonth() == out.getMonth() && in.getYear() == out.getYear()) {
            // "8–12 November 2026".
            return in.getDayOfMonth() + "–" + out.getDayOfMonth() + " " + month + " " + out.getYear();
        }
        // Khác tháng → "30 Oct – 2 Nov 2026".
        return FnbDisplayUtil.shortDate(in) + " – " + FnbDisplayUtil.shortDate(out) + " " + out.getYear();
    }

    // Nối dòng D6_NOTE vào ghi chú khi đơn có hơn 1 suất.
    static String withD6(String instructions, boolean multipleServings) {
        // 1 suất →
        if (!multipleServings) {
            // giữ nguyên ghi chú.
            return instructions;
        }
        // Không có ghi chú → chỉ D6_NOTE; có → ghi chú + xuống dòng + D6_NOTE.
        return instructions == null ? D6_NOTE : instructions + "\n" + D6_NOTE;
    }

    // Bỏ dòng D6_NOTE khỏi ghi chú trước khi hiện cho khách.
    static String stripD6(String stored) {
        // null →
        if (stored == null) {
            // null.
            return null;
        }
        // cleaned = ghi chú đã bỏ D6_NOTE và khoảng trắng.
        String cleaned = stored.replace(D6_NOTE, "").trim();
        // Rỗng → null; còn chữ → trả cleaned.
        return cleaned.isEmpty() ? null : cleaned;
    }

    // =====================================================================
    // Private — Kitchen
    // =====================================================================

    // Gom các dòng món theo mã đơn ("MEAL:12").
    private Map<String, List<KitchenOrderRow>> groupByOrder(List<KitchenOrderRow> rows) {
        // byOrder: map giữ thứ tự xuất hiện.
        Map<String, List<KitchenOrderRow>> byOrder = new LinkedHashMap<>();
        // Duyệt từng dòng,
        for (KitchenOrderRow row : rows) {
            // thêm vào danh sách của mã đơn (tạo danh sách nếu chưa có).
            byOrder.computeIfAbsent(row.key(), k -> new ArrayList<>()).add(row);
        }
        // Trả map.
        return byOrder;
    }

    // Giờ phục vụ của đơn trên bảng bếp.
    private LocalDateTime serveTime(KitchenOrderRow row, LocalDate day) {
        // Đơn gọi thêm có giờ phục vụ riêng →
        if (row.getServeTime() != null) {
            // dùng giờ đó.
            return row.getServeTime();
        }
        // Đơn bữa trong gói → ngày + giờ phục vụ của bữa.
        return day.atTime(cutoff.serveTime(MealTime.fromDbValue(row.getMealTime())));
    }

    // Dựng thẻ đơn cho bếp: rows (dòng món của 1 đơn), flags (cờ dị ứng / chế độ ăn), day.
    private KitchenOrderCard buildCard(List<KitchenOrderRow> rows, List<KitchenDietFlag> flags, LocalDate day) {
        // first = dòng đầu (chứa thông tin chung của đơn).
        KitchenOrderRow first = rows.get(0);
        // isMeal = đơn bữa trong gói?
        boolean isMeal = "MEAL".equals(first.getOrderType());
        // code = mã hiển thị MO-12 hoặc EX-3.
        String code = (isMeal ? "MO-" : "EX-") + first.getOrderId();

        // lines: dòng món trên thẻ.
        List<OrderLineDto> lines = new ArrayList<>();
        // servings: tổng số suất.
        int servings = 0;
        // Duyệt dòng món,
        for (KitchenOrderRow row : rows) {
            // thêm (tên món, số suất) — bếp không cần giá,
            lines.add(new OrderLineDto(row.getItemName(), row.getQuantity(), "", "", "", ""));
            // cộng số suất.
            servings += row.getQuantity();
        }
        // allergies: nhãn dị ứng (vd "Shellfish allergy: severe").
        List<String> allergies = new ArrayList<>();
        // preferences: nhãn chế độ ăn.
        List<String> preferences = new ArrayList<>();
        // Duyệt từng cờ,
        for (KitchenDietFlag flag : flags) {
            // là dị ứng →
            if (flag.isFoodAllergy()) {
                // thêm vào allergies;
                allergies.add(flag.getLabel());
            } else {
                // ngược lại thêm vào preferences.
                preferences.add(flag.getLabel());
            }
        }

        // status = trạng thái hiện tại của đơn.
        MealOrderStatus status = MealOrderStatus.fromDbValue(first.getStatus());
        // next = bước kế tiếp của bếp:
        MealOrderStatus next = switch (status) {
            // Ordered → Preparing,
            case ORDERED -> MealOrderStatus.PREPARING;
            // Preparing → Ready for Delivery,
            case PREPARING -> MealOrderStatus.READY_FOR_DELIVERY;
            // Ready for Delivery → Delivered,
            case READY_FOR_DELIVERY -> MealOrderStatus.DELIVERED;
            // trạng thái khác → không còn bước.
            default -> null;
        };
        // nextLabel = chữ trên nút bấm của bước kế tiếp.
        String nextLabel = next == null ? null : switch (next) {
            case PREPARING -> "Start preparing";
            case READY_FOR_DELIVERY -> "Mark ready";
            default -> "Mark delivered";
        };
        // currentIndex = vị trí trạng thái hiện tại trong KITCHEN_FLOW.
        int currentIndex = KITCHEN_FLOW.indexOf(status);
        // steps: thanh tiến trình 4 bước.
        List<StatusStep> steps = new ArrayList<>();
        // Duyệt 4 bước:
        for (int i = 0; i < KITCHEN_FLOW.size(); i++) {
            // done = đã qua bước này,
            boolean done = status == MealOrderStatus.DELIVERED || (currentIndex >= 0 && i < currentIndex);
            // current = đang ở bước này,
            boolean current = status != MealOrderStatus.DELIVERED && i == currentIndex;
            // thêm StatusStep(tên bước, done, current).
            steps.add(new StatusStep(KITCHEN_FLOW.get(i).toDbValue(), done, current));
        }

        // serve = giờ phục vụ của đơn.
        LocalDateTime serve = serveTime(first, day);
        // Trả KitchenOrderCard: mã, villa, bữa, giờ, trạng thái, trong gói?, số suất, dòng món, dị ứng, chế độ ăn,
        //   ghi chú, bước kế tiếp + nhãn nút, tiến trình, ngày.
        return new KitchenOrderCard(code, first.getVillaNumber(), isMeal ? first.getMealTime() : "À-la-carte",
                FnbDisplayUtil.time(serve.toLocalTime()), status.toDbValue(), first.isPackageIncluded(), servings,
                lines, allergies, preferences, first.getSpecialInstructions(),
                next == null ? null : next.toDbValue(), nextLabel, steps, day);
    }

    // Tổng hợp 1 bữa cho bảng bếp: label (tên bữa), byOrder, type (MEAL/EXTRA), mealTime.
    private MealSummary summarize(String label, Map<String, List<KitchenOrderRow>> byOrder, String type,
                                  String mealTime) {
        // covers: tổng số suất.
        int covers = 0;
        // ordered: số đơn chờ nấu.
        int ordered = 0;
        // preparing: số đơn đang nấu.
        int preparing = 0;
        // ready: số đơn nấu xong.
        int ready = 0;
        // delivered: số đơn đã mang tới.
        int delivered = 0;
        // dishes: tên món → tổng số suất.
        Map<String, Integer> dishes = new LinkedHashMap<>();
        // Duyệt từng đơn,
        for (List<KitchenOrderRow> rows : byOrder.values()) {
            // first = dòng đầu của đơn,
            KitchenOrderRow first = rows.get(0);
            // khác loại đơn hoặc khác bữa →
            if (!type.equals(first.getOrderType()) || (mealTime != null && !mealTime.equals(first.getMealTime()))) {
                // bỏ qua.
                continue;
            }
            // Đếm theo trạng thái:
            switch (MealOrderStatus.fromDbValue(first.getStatus())) {
                case ORDERED -> ordered++;
                case PREPARING -> preparing++;
                case READY_FOR_DELIVERY -> ready++;
                case DELIVERED -> delivered++;
                default -> { }
            }
            // Duyệt dòng món,
            for (KitchenOrderRow row : rows) {
                // cộng số suất,
                covers += row.getQuantity();
                // cộng vào món tương ứng.
                dishes.merge(row.getItemName(), row.getQuantity(), Integer::sum);
            }
        }
        // dishCounts: danh sách (món, số suất).
        List<MealSummary.DishCount> dishCounts = new ArrayList<>();
        // Sắp xếp món: nhiều suất trước, cùng số thì theo tên; rồi đổ vào dishCounts.
        dishes.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed().thenComparing(Map.Entry.comparingByKey()))
                .forEach(e -> dishCounts.add(new MealSummary.DishCount(e.getKey(), e.getValue())));
        // Trả MealSummary.
        return new MealSummary(label, covers, ordered, preparing, ready, delivered, dishCounts);
    }

    /**
     * ADR-001 rule 9, Data BR#9 — đọc dữ liệu sức khoẻ cho bếp và ghi 1 dòng audit READ trên CÙNG Connection,
     * trong CÙNG transaction: ghi audit lỗi thì lần đọc bị huỷ và bếp không nhận được dữ liệu.
     * {@code details} chỉ chứa mã đơn và số lượng, không chứa tên dị ứng.
     *
     * @param actorAccountId tài khoản Chef đang đọc
     * @param read           truy vấn health_profile nhận Connection của transaction
     * @param details        tạo JSON cho {@code audit_log.details} từ kết quả đọc
     * @param <T>            kiểu kết quả đọc
     * @return kết quả đọc, chỉ trả về sau khi audit đã commit
     * @throws SQLException nếu đọc, ghi audit hoặc commit lỗi (transaction đã rollback)
     */
    // Đọc health_profile và ghi audit READ trong CÙNG 1 transaction: read (câu đọc), details (tạo nội dung audit từ
    //   kết quả).
    // [DB] Hàm này ghi: audit_log (chung)
    // [DB] Xem trong SSMS: SELECT TOP 20 * FROM audit_log;
    private <T> T readHealthWithAudit(int actorAccountId, HealthRead<T> read,
                                      java.util.function.Function<T, String> details) throws SQLException {
        // conn: Connection.
        Connection conn = null;
        try {
            // Mở Connection.
            conn = connectionSource.open();
            // Bắt đầu transaction.
            conn.setAutoCommit(false);
            // result = chạy câu đọc trên conn.
            T result = read.apply(conn);
            // Ghi audit READ "health_profile" với nội dung details(result) và thời điểm hiện tại.
            // → Đi tới FnbServiceSupport.audit() → AuditLogDaoImpl.insert(): INSERT vào bảng audit_log, cùng
            //   transaction.
            // SSMS xem dữ liệu (database TheGrandHaven, dòng mới nhất ở trên): SELECT TOP 20 * FROM audit_log ORDER
            //   BY log_id DESC;
            FnbServiceSupport.audit(auditLogDao, conn, actorAccountId, "READ", "health_profile",
                    details.apply(result), LocalDateTime.now(clock));
            // Commit (đọc + audit cùng thành công).
            conn.commit();
            // Trả kết quả đọc.
            return result;
        // Có lỗi (kể cả lỗi ghi audit) →
        } catch (SQLException | RuntimeException e) {
            // rollback,
            FnbServiceSupport.rollbackQuietly(conn);
            // ném lại — không trả dữ liệu sức khoẻ khi chưa audit được.
            throw e;
        } finally {
            // Đóng Connection.
            close(conn);
        }
    }

    /** Một lần đọc health_profile chạy trên Connection của transaction (xem {@link #readHealthWithAudit}). */
    @FunctionalInterface
    // Interface hàm: nhận Connection, trả kết quả kiểu T (dùng cho lambda conn -> dao.find…).
    private interface HealthRead<T> {
        // Hàm duy nhất apply(conn).
        T apply(Connection conn) throws SQLException;
    }

    // Đóng Connection an toàn.
    private static void close(Connection conn) {
        // null →
        if (conn == null) {
            // thôi.
            return;
        }
        try {
            // Đóng.
            conn.close();
        // Lỗi khi đóng → bỏ qua.
        } catch (SQLException ignored) {
            // Đã commit / rollback; lỗi đóng không ảnh hưởng dữ liệu
        }
    }
}
