package com.grandhaven.service.impl;

import com.grandhaven.constant.MealTime;
import com.grandhaven.dao.AuditLogDao;
import com.grandhaven.dao.DailyMealOrderDao;
import com.grandhaven.dao.ExtraFbOrderDao;
import com.grandhaven.dao.FolioDao;
import com.grandhaven.dao.FolioLineItemDao;
import com.grandhaven.dao.GuestProfileDao;
import com.grandhaven.dao.HealthProfileDao;
import com.grandhaven.dao.MenuItemDao;
import com.grandhaven.dao.RoomBookingDao;
import com.grandhaven.dto.response.ActiveStay;
import com.grandhaven.dto.response.KitchenDietFlag;
import com.grandhaven.dto.response.KitchenOrderRow;
import com.grandhaven.model.AuditLog;
import com.grandhaven.model.DailyMealOrder;
import com.grandhaven.model.ExtraFbOrder;
import com.grandhaven.model.ExtraFbOrderItem;
import com.grandhaven.model.FolioLineItem;
import com.grandhaven.model.HealthProfile;
import com.grandhaven.model.MealOrderItem;
import com.grandhaven.model.MenuItem;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * FnbFakeStore — "Database" trong bộ nhớ cho unit test Service Module 4 (không cần SQL Server).
 *
 * <p>Layer:   Test fixture
 * <p>Module:  4 — Dietary F&amp;B Management
 * <p>UC:      UC16–UC20
 * <p>BR:      BR-03 (truy vấn bếp giả lập đúng 3 mệnh đề ADR-M4-001)
 *
 * <p>Cài đặt mọi DAO mà Service Module 4 dùng. {@link #connection()} trả Connection giả có
 * transaction thật sự: {@code setAutoCommit(false)} chụp trạng thái, {@code rollback()} khôi phục —
 * để test được ADR-M4-002 ("không có đơn mà thiếu dòng phí").
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 */
public class FnbFakeStore implements MenuItemDao, DailyMealOrderDao, HealthProfileDao {
    @Override
    public List<HealthProfile> findSharedForAdmin(Connection conn, int guestProfileId, int adminAccountId) {
        throw new UnsupportedOperationException();
    }


    // ---- dữ liệu ----
    public final Map<Integer, MenuItem> menu = new LinkedHashMap<>();
    public final List<HealthProfile> health = new ArrayList<>();
    public final Map<Integer, Integer> guestByAccount = new HashMap<>();
    public final Map<Integer, ActiveStay> stayByGuest = new HashMap<>();
    public final Map<Integer, Integer> openFolioByRoomBooking = new HashMap<>();
    public final Map<Integer, String> villaByRoomBooking = new HashMap<>();
    /** declaration_id → room_booking_id (khách đi cùng chỉ có tên trong bản khai lưu trú). */
    public final Map<Integer, Integer> roomBookingByDeclaration = new HashMap<>();

    public Map<Integer, DailyMealOrder> mealOrders = new TreeMap<>();
    public Map<Integer, List<MealOrderItem>> mealItems = new HashMap<>();
    public Map<Integer, ExtraFbOrder> extraOrders = new TreeMap<>();
    public Map<Integer, List<ExtraFbOrderItem>> extraItems = new HashMap<>();
    public List<FolioLineItem> folioLines = new ArrayList<>();
    public List<AuditLog> audits = new ArrayList<>();
    private int nextId = 100;

    public int commits;
    /** true: lần ghi audit kế tiếp ném SQLException (thử rollback theo ADR-001 rule 9). */
    public boolean failNextAudit;
    public int rollbacks;
    private Object[] snapshot;

    // =====================================================================
    // Builder cho fixture
    // =====================================================================

    public MenuItem addMenu(int id, String name, String category, String mealType, String price,
                            String allergens, String tags, boolean available) {
        MenuItem item = new MenuItem();
        item.setMenuItemId(id);
        item.setItemName(name);
        item.setCategory(category);
        item.setMealType(mealType);
        item.setPrice(new BigDecimal(price));
        item.setAllergens(allergens);
        item.setDietaryTags(tags);
        item.setAvailable(available);
        menu.put(id, item);
        return item;
    }

    public void addHealth(int guestProfileId, String category, String name, String severity,
                          boolean consent, boolean deleted) {
        HealthProfile hp = new HealthProfile();
        hp.setGuestProfileId(guestProfileId);
        hp.setDataCategory(category);
        hp.setConditionName(name);
        hp.setSeverity(severity);
        hp.setNotesEncrypted("ENC-SECRET");
        hp.setConsentGiven(consent);
        hp.setDeleted(deleted);
        health.add(hp);
    }

    /** D6: hồ sơ người đặt phòng nhập hộ cho khách đi cùng chỉ có tên (health_profile.declaration_id). */
    public void addCompanionHealth(int roomBookingId, int declarationId, String category, String name,
                                   String severity, boolean consent, boolean deleted) {
        roomBookingByDeclaration.put(declarationId, roomBookingId);
        HealthProfile hp = new HealthProfile();
        hp.setDeclarationId(declarationId);
        hp.setDataCategory(category);
        hp.setConditionName(name);
        hp.setSeverity(severity);
        hp.setNotesEncrypted("ENC-SECRET");
        hp.setConsentGiven(consent);
        hp.setDeleted(deleted);
        health.add(hp);
    }

    public DailyMealOrder addMealOrder(int roomBookingId, int guestProfileId, LocalDate date, MealTime mealTime,
                                       String status, String instructions, int[][] items) {
        DailyMealOrder order = new DailyMealOrder();
        order.setMealOrderId(++nextId);
        order.setRoomBookingId(roomBookingId);
        order.setOrderedByGuestProfileId(guestProfileId);
        order.setOrderDate(date);
        order.setMealTime(mealTime.toDbValue());
        order.setOrderStatus(status);
        order.setPackageIncluded(true);
        order.setSpecialInstructions(instructions);
        mealOrders.put(order.getMealOrderId(), order);
        List<MealOrderItem> list = new ArrayList<>();
        for (int[] item : items) {
            list.add(new MealOrderItem(item[0], item[1], menu.get(item[0]).getPrice()));
        }
        mealItems.put(order.getMealOrderId(), list);
        return order;
    }

    public ExtraFbOrder addExtraOrder(int roomBookingId, int guestProfileId, java.time.LocalDateTime serveAt,
                                      String status, int[][] items) {
        ExtraFbOrder order = new ExtraFbOrder();
        order.setExtraFbOrderId(++nextId);
        order.setRoomBookingId(roomBookingId);
        order.setOrderedByGuestProfileId(guestProfileId);
        order.setOrderDate(serveAt.toLocalDate());
        order.setOrderTime(serveAt);
        order.setOrderStatus(status);
        order.setPaymentMode("ROOM");
        List<ExtraFbOrderItem> list = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (int[] item : items) {
            BigDecimal price = menu.get(item[0]).getPrice();
            list.add(new ExtraFbOrderItem(item[0], item[1], price));
            total = total.add(price.multiply(BigDecimal.valueOf(item[1])));
        }
        order.setTotalAmount(total);
        extraOrders.put(order.getExtraFbOrderId(), order);
        extraItems.put(order.getExtraFbOrderId(), list);
        return order;
    }

    // =====================================================================
    // Connection giả có transaction
    // =====================================================================

    public Connection connection() {
        return (Connection) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[] {Connection.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "setAutoCommit":
                            if (Boolean.FALSE.equals(args[0])) {
                                takeSnapshot();
                            }
                            return null;
                        case "commit":
                            commits++;
                            snapshot = null;
                            return null;
                        case "rollback":
                            rollbacks++;
                            restoreSnapshot();
                            return null;
                        case "close":
                            return null;
                        case "isClosed":
                            return false;
                        default:
                            throw new UnsupportedOperationException(method.getName());
                    }
                });
    }

    private void takeSnapshot() {
        Map<Integer, DailyMealOrder> orders = new TreeMap<>();
        for (DailyMealOrder o : mealOrders.values()) {
            orders.put(o.getMealOrderId(), copy(o));
        }
        Map<Integer, ExtraFbOrder> extras = new TreeMap<>();
        for (ExtraFbOrder o : extraOrders.values()) {
            extras.put(o.getExtraFbOrderId(), copy(o));
        }
        snapshot = new Object[] {orders, new HashMap<>(mealItems), extras, new HashMap<>(extraItems),
                new ArrayList<>(folioLines), new ArrayList<>(audits), nextId};
    }

    @SuppressWarnings("unchecked")
    private void restoreSnapshot() {
        if (snapshot == null) {
            return;
        }
        mealOrders = (Map<Integer, DailyMealOrder>) snapshot[0];
        mealItems = (Map<Integer, List<MealOrderItem>>) snapshot[1];
        extraOrders = (Map<Integer, ExtraFbOrder>) snapshot[2];
        extraItems = (Map<Integer, List<ExtraFbOrderItem>>) snapshot[3];
        folioLines = (List<FolioLineItem>) snapshot[4];
        audits = (List<AuditLog>) snapshot[5];
        nextId = (Integer) snapshot[6];
        snapshot = null;
    }

    private static DailyMealOrder copy(DailyMealOrder o) {
        DailyMealOrder c = new DailyMealOrder();
        c.setMealOrderId(o.getMealOrderId());
        c.setRoomBookingId(o.getRoomBookingId());
        c.setOrderedByGuestProfileId(o.getOrderedByGuestProfileId());
        c.setOrderDate(o.getOrderDate());
        c.setMealTime(o.getMealTime());
        c.setOrderStatus(o.getOrderStatus());
        c.setPackageIncluded(o.isPackageIncluded());
        c.setSpecialInstructions(o.getSpecialInstructions());
        c.setOrderedAt(o.getOrderedAt());
        return c;
    }

    private static ExtraFbOrder copy(ExtraFbOrder o) {
        ExtraFbOrder c = new ExtraFbOrder();
        c.setExtraFbOrderId(o.getExtraFbOrderId());
        c.setRoomBookingId(o.getRoomBookingId());
        c.setOrderedByGuestProfileId(o.getOrderedByGuestProfileId());
        c.setOrderDate(o.getOrderDate());
        c.setOrderTime(o.getOrderTime());
        c.setTotalAmount(o.getTotalAmount());
        c.setOrderStatus(o.getOrderStatus());
        c.setPaymentMode(o.getPaymentMode());
        return c;
    }

    // =====================================================================
    // MenuItemDao
    // =====================================================================

    @Override
    public List<MenuItem> findAvailableByMealType(String mealType) {
        List<MenuItem> list = new ArrayList<>();
        for (MenuItem item : menu.values()) {
            if (item.getMealType().equals(mealType) && item.isAvailable()) {
                list.add(item);
            }
        }
        list.sort((a, b) -> a.getCategory().equals(b.getCategory())
                ? a.getItemName().compareTo(b.getItemName()) : a.getCategory().compareTo(b.getCategory()));
        return list;
    }

    // Admin quản lý thực đơn (Master Data) — M4 không dùng; giả lập đủ để lớp giả cài trọn interface.
    @Override
    public List<MenuItem> findAll() {
        return new ArrayList<>(menu.values());
    }

    @Override
    public MenuItem findById(int menuItemId) {
        return menu.get(menuItemId);
    }

    @Override
    public boolean existsByNameAndMealType(String itemName, String mealType, int excludeId) {
        for (MenuItem item : menu.values()) {
            if (item.getMenuItemId() != excludeId && item.getItemName().equalsIgnoreCase(itemName)
                    && item.getMealType().equals(mealType)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public int insert(MenuItem item) {
        int id = menu.keySet().stream().mapToInt(Integer::intValue).max().orElse(0) + 1;
        item.setMenuItemId(id);
        menu.put(id, item);
        return id;
    }

    @Override
    public void update(MenuItem item) {
        menu.put(item.getMenuItemId(), item);
    }

    @Override
    public void setAvailable(int menuItemId, boolean available) {
        MenuItem item = menu.get(menuItemId);
        if (item != null) {
            item.setAvailable(available);
        }
    }

    @Override
    public Map<Integer, MenuItem> findByIds(Connection conn, Collection<Integer> ids) {
        return findByIds(ids);
    }

    @Override
    public Map<Integer, MenuItem> findByIds(Collection<Integer> ids) {
        Map<Integer, MenuItem> result = new LinkedHashMap<>();
        for (Integer id : ids) {
            if (menu.containsKey(id)) {
                result.put(id, menu.get(id));
            }
        }
        return result;
    }

    // =====================================================================
    // DailyMealOrderDao
    // =====================================================================

    @Override
    public DailyMealOrder findActiveByGuestAndMeal(Connection conn, int guestProfileId, LocalDate date, MealTime mealTime) {
        for (DailyMealOrder o : mealOrders.values()) {
            if (o.getOrderedByGuestProfileId() == guestProfileId && o.getOrderDate().equals(date)
                    && o.getMealTime().equals(mealTime.toDbValue()) && !"Cancelled".equals(o.getOrderStatus())) {
                return copy(o);
            }
        }
        return null;
    }

    @Override
    public List<DailyMealOrder> findByGuestAndDate(int guestProfileId, LocalDate date) {
        List<DailyMealOrder> list = new ArrayList<>();
        for (DailyMealOrder o : mealOrders.values()) {
            if (o.getOrderedByGuestProfileId() == guestProfileId && o.getOrderDate().equals(date)
                    && !"Cancelled".equals(o.getOrderStatus())) {
                list.add(copy(o));
            }
        }
        return list;
    }

    @Override
    public List<MealOrderItem> findItems(int mealOrderId) {
        return new ArrayList<>(mealItems.getOrDefault(mealOrderId, List.of()));
    }

    @Override
    public DailyMealOrder findByIdAndGuest(Connection conn, int mealOrderId, int guestProfileId) {
        DailyMealOrder o = mealOrders.get(mealOrderId);
        return o != null && o.getOrderedByGuestProfileId() == guestProfileId ? copy(o) : null;
    }

    @Override
    public int insert(Connection conn, DailyMealOrder order) throws SQLException {
        for (DailyMealOrder o : mealOrders.values()) { // UX_daily_meal_guest_slot
            if (o.getOrderedByGuestProfileId().equals(order.getOrderedByGuestProfileId())
                    && o.getOrderDate().equals(order.getOrderDate()) && o.getMealTime().equals(order.getMealTime())
                    && !"Cancelled".equals(o.getOrderStatus())) {
                throw new SQLException("Cannot insert duplicate key row UX_daily_meal_guest_slot");
            }
        }
        DailyMealOrder c = copy(order);
        c.setMealOrderId(++nextId);
        mealOrders.put(c.getMealOrderId(), c);
        return c.getMealOrderId();
    }

    @Override
    public void replaceItems(Connection conn, int mealOrderId, List<MealOrderItem> items) {
        mealItems.put(mealOrderId, new ArrayList<>(items));
    }

    @Override
    public int updateInstructions(Connection conn, int mealOrderId, String text) {
        DailyMealOrder o = mealOrders.get(mealOrderId);
        if (o == null) {
            return 0;
        }
        DailyMealOrder c = copy(o);
        c.setSpecialInstructions(text);
        mealOrders.put(mealOrderId, c);
        return 1;
    }

    @Override
    public int updateStatus(Connection conn, int mealOrderId, String fromDbValue, String toDbValue) {
        DailyMealOrder o = mealOrders.get(mealOrderId);
        if (o == null || !o.getOrderStatus().equals(fromDbValue)) {
            return 0;
        }
        DailyMealOrder c = copy(o);
        c.setOrderStatus(toDbValue);
        mealOrders.put(mealOrderId, c);
        return 1;
    }

    @Override
    public String findStatusForUpdate(Connection conn, int mealOrderId) {
        DailyMealOrder o = mealOrders.get(mealOrderId);
        return o == null ? null : o.getOrderStatus();
    }

    @Override
    public List<KitchenOrderRow> findKitchenRowsByDate(LocalDate date) {
        List<KitchenOrderRow> rows = new ArrayList<>();
        for (DailyMealOrder o : mealOrders.values()) {
            if (o.getOrderDate().equals(date) && !"Cancelled".equals(o.getOrderStatus())) {
                rows.addAll(mealRows(o));
            }
        }
        return rows;
    }

    @Override
    public List<KitchenOrderRow> findKitchenRowsByOrder(int mealOrderId) {
        DailyMealOrder o = mealOrders.get(mealOrderId);
        return o == null ? new ArrayList<>() : mealRows(o);
    }

    private List<KitchenOrderRow> mealRows(DailyMealOrder o) {
        List<KitchenOrderRow> rows = new ArrayList<>();
        for (MealOrderItem i : mealItems.getOrDefault(o.getMealOrderId(), List.of())) {
            rows.add(new KitchenOrderRow(o.getMealOrderId(), "MEAL", o.getMealTime(), null, o.getOrderStatus(),
                    villaByRoomBooking.get(o.getRoomBookingId()), menu.get(i.getMenuItemId()).getItemName(),
                    i.getQuantity(), o.getSpecialInstructions(), o.isPackageIncluded()));
        }
        return rows;
    }

    // =====================================================================
    // ExtraFbOrderDao (lớp trong — trùng tên method với DailyMealOrderDao)
    // =====================================================================

    public final ExtraFbOrderDao extraDao = new ExtraDao();

    private final class ExtraDao implements ExtraFbOrderDao {

        @Override
        public int insert(Connection conn, ExtraFbOrder order) {
            ExtraFbOrder c = copy(order);
            c.setExtraFbOrderId(++nextId);
            extraOrders.put(c.getExtraFbOrderId(), c);
            return c.getExtraFbOrderId();
        }

        @Override
        public void insertItems(Connection conn, int extraFbOrderId, List<ExtraFbOrderItem> items) {
            extraItems.put(extraFbOrderId, new ArrayList<>(items));
        }

        @Override
        public List<ExtraFbOrder> findByGuestAndDate(int guestProfileId, LocalDate date) {
            List<ExtraFbOrder> list = new ArrayList<>();
            for (ExtraFbOrder o : extraOrders.values()) {
                if (o.getOrderedByGuestProfileId() == guestProfileId && o.getOrderDate().equals(date)
                        && !"Cancelled".equals(o.getOrderStatus())) {
                    list.add(copy(o));
                }
            }
            return list;
        }

        @Override
        public List<ExtraFbOrderItem> findItems(int extraFbOrderId) {
            return new ArrayList<>(extraItems.getOrDefault(extraFbOrderId, List.of()));
        }

        @Override
        public int updateStatus(Connection conn, int extraFbOrderId, String fromDbValue, String toDbValue) {
            ExtraFbOrder o = extraOrders.get(extraFbOrderId);
            if (o == null || !o.getOrderStatus().equals(fromDbValue)) {
                return 0;
            }
            ExtraFbOrder c = copy(o);
            c.setOrderStatus(toDbValue);
            extraOrders.put(extraFbOrderId, c);
            return 1;
        }

        @Override
        public String findStatusForUpdate(Connection conn, int extraFbOrderId) {
            ExtraFbOrder o = extraOrders.get(extraFbOrderId);
            return o == null ? null : o.getOrderStatus();
        }

        @Override
        public List<KitchenOrderRow> findKitchenRowsByDate(LocalDate date) {
            List<KitchenOrderRow> rows = new ArrayList<>();
            for (ExtraFbOrder o : extraOrders.values()) {
                if (o.getOrderDate().equals(date) && !"Cancelled".equals(o.getOrderStatus())) {
                    rows.addAll(extraRows(o));
                }
            }
            return rows;
        }

        @Override
        public List<KitchenOrderRow> findKitchenRowsByOrder(int extraFbOrderId) {
            ExtraFbOrder o = extraOrders.get(extraFbOrderId);
            return o == null ? new ArrayList<>() : extraRows(o);
        }

        private List<KitchenOrderRow> extraRows(ExtraFbOrder o) {
            List<KitchenOrderRow> rows = new ArrayList<>();
            for (ExtraFbOrderItem i : extraItems.getOrDefault(o.getExtraFbOrderId(), List.of())) {
                rows.add(new KitchenOrderRow(o.getExtraFbOrderId(), "EXTRA", null, o.getOrderTime(), o.getOrderStatus(),
                        villaByRoomBooking.get(o.getRoomBookingId()), menu.get(i.getMenuItemId()).getItemName(),
                        i.getQuantity(), null, false));
            }
            return rows;
        }
    }

    // =====================================================================
    // HealthProfileDao (chỉ 3 method Module 4; method Module 1 không dùng trong test)
    // =====================================================================

    @Override
    public void insert(HealthProfile hp) {
        throw new UnsupportedOperationException();
    }

    @Override
    public List<HealthProfile> findByGuestProfileId(int id) {
        throw new UnsupportedOperationException();
    }

    @Override
    public List<HealthProfile> findByCategory(int id, String category) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int hardDeleteByGuestProfileId(Connection conn, int id) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void insert(Connection conn, HealthProfile hp) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int deleteById(int healthProfileId, int guestProfileId) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int deleteByCategory(Connection conn, int guestProfileId, String dataCategory) {
        throw new UnsupportedOperationException();
    }

    private static boolean kitchenSafe(HealthProfile hp) { // ADR-M4-001: đủ 3 mệnh đề
        return ("FOOD_ALLERGY".equals(hp.getDataCategory()) || "DIETARY_PREFERENCE".equals(hp.getDataCategory()))
                && hp.isConsentGiven() && !hp.isDeleted();
    }

    @Override
    public List<HealthProfile> findOwnDietProfile(int guestProfileId) {
        List<HealthProfile> list = new ArrayList<>();
        for (HealthProfile hp : health) {
            if (hp.getGuestProfileId() == guestProfileId && kitchenSafe(hp)) {
                list.add(hp);
            }
        }
        return list;
    }

    @Override
    public List<HealthProfile> findCompanionDietByRoomBookingId(int roomBookingId) {
        List<HealthProfile> list = new ArrayList<>();
        for (HealthProfile hp : health) {
            if (kitchenSafe(hp) && isCompanionOf(hp, roomBookingId)) {
                list.add(hp);
            }
        }
        return list;
    }

    private boolean isCompanionOf(HealthProfile hp, int roomBookingId) {
        return hp.getDeclarationId() > 0
                && Integer.valueOf(roomBookingId).equals(roomBookingByDeclaration.get(hp.getDeclarationId()));
    }

    @Override
    public Map<String, List<KitchenDietFlag>> findKitchenSafeByOrderDate(Connection conn, LocalDate date) {
        Map<String, List<KitchenDietFlag>> map = new LinkedHashMap<>();
        for (DailyMealOrder o : mealOrders.values()) {
            if (o.getOrderDate().equals(date) && !"Cancelled".equals(o.getOrderStatus())) {
                List<KitchenDietFlag> flags = flagsFor(o.getOrderedByGuestProfileId(), o.getRoomBookingId(),
                        mealServings(o.getMealOrderId()));
                if (!flags.isEmpty()) {
                    map.put("MEAL:" + o.getMealOrderId(), flags);
                }
            }
        }
        for (ExtraFbOrder o : extraOrders.values()) {
            if (o.getOrderDate().equals(date) && !"Cancelled".equals(o.getOrderStatus())) {
                List<KitchenDietFlag> flags = flagsFor(o.getOrderedByGuestProfileId(), o.getRoomBookingId(),
                        extraServings(o.getExtraFbOrderId()));
                if (!flags.isEmpty()) {
                    map.put("EXTRA:" + o.getExtraFbOrderId(), flags);
                }
            }
        }
        return map;
    }

    @Override
    public List<KitchenDietFlag> findKitchenSafeByOrder(Connection conn, String orderType, int orderId) {
        if ("EXTRA".equals(orderType)) {
            ExtraFbOrder o = extraOrders.get(orderId);
            return o == null ? new ArrayList<>()
                    : flagsFor(o.getOrderedByGuestProfileId(), o.getRoomBookingId(), extraServings(orderId));
        }
        DailyMealOrder o = mealOrders.get(orderId);
        return o == null ? new ArrayList<>()
                : flagsFor(o.getOrderedByGuestProfileId(), o.getRoomBookingId(), mealServings(orderId));
    }

    private int mealServings(int mealOrderId) {
        int total = 0;
        for (MealOrderItem item : mealItems.getOrDefault(mealOrderId, List.of())) {
            total += item.getQuantity();
        }
        return total;
    }

    private int extraServings(int extraOrderId) {
        int total = 0;
        for (ExtraFbOrderItem item : extraItems.getOrDefault(extraOrderId, List.of())) {
            total += item.getQuantity();
        }
        return total;
    }

    /** Giống SQL_KITCHEN_*: người đặt đơn; đơn &gt; 1 suất (D6) thêm người đi cùng của phòng; cờ trùng giữ một. */
    private List<KitchenDietFlag> flagsFor(Integer orderedBy, int roomBookingId, int servings) {
        List<KitchenDietFlag> flags = new ArrayList<>();
        java.util.Set<String> seen = new java.util.HashSet<>();
        for (HealthProfile hp : health) {
            boolean owner = orderedBy != null && hp.getGuestProfileId() > 0 && hp.getGuestProfileId() == orderedBy;
            boolean companion = servings > 1 && isCompanionOf(hp, roomBookingId);
            if (kitchenSafe(hp) && (owner || companion)
                    && seen.add(hp.getDataCategory() + "|" + hp.getConditionName() + "|" + hp.getSeverity())) {
                flags.add(new KitchenDietFlag(hp.getDataCategory(), hp.getConditionName(), hp.getSeverity()));
            }
        }
        return flags;
    }

    // =====================================================================
    // RoomBookingDao, GuestProfileDao, FolioDao, FolioLineItemDao, AuditLogDao
    // =====================================================================

    public ActiveStay findActiveStayDetailForGuest(int guestProfileId) {
        return stayByGuest.get(guestProfileId);
    }

    public Integer findIdByAccountId(int accountId) {
        return guestByAccount.get(accountId);
    }

    public Integer findOpenByRoomBookingForUpdate(Connection conn, int roomBookingId) {
        return openFolioByRoomBooking.get(roomBookingId);
    }

    public int insertM4Charge(Connection conn, FolioLineItem item) {
        item.setLineItemId(++nextId);
        folioLines.add(item);
        return item.getLineItemId();
    }

    public void insert(AuditLog auditLog) {
        audits.add(auditLog);
    }

    public void insert(Connection conn, AuditLog auditLog) throws SQLException {
        if (failNextAudit) {
            failNextAudit = false;
            throw new SQLException("audit_log tạm thời không ghi được");
        }
        audits.add(auditLog);
    }

    // RoomBookingDao (Module 2) và GuestProfileDao (Module 1/2) có nhiều hàm M4 không dùng,
    // và trùng tên findById với FolioDao → cấp riêng bằng Proxy: chỉ trả lời đúng các hàm M4 gọi.
    public RoomBookingDao roomBookings() {
        // Service giờ lấy danh sách phòng (màn Chọn biệt thự): giả lập khách chỉ ở đúng 1 phòng.
        return only(RoomBookingDao.class, java.util.Map.of(
                "findActiveStayDetailForGuest", a -> findActiveStayDetailForGuest((Integer) a[0]),
                "findActiveStayDetailsForGuest", a -> {
                    Object stay = findActiveStayDetailForGuest((Integer) a[0]);
                    return stay == null ? java.util.List.of() : java.util.List.of(stay);
                }));
    }

    public AuditLogDao auditLogs() {
        return only(AuditLogDao.class, "insert", a -> { try { insert((Connection) a[0], (AuditLog) a[1]); } catch (Exception e) { throw new IllegalStateException(e); } return null; });
    }

    public FolioLineItemDao folioLineItems() {
        return only(FolioLineItemDao.class, "insertM4Charge", a -> insertM4Charge((Connection) a[0], (FolioLineItem) a[1]));
    }

    public FolioDao folios() {
        return only(FolioDao.class, "findOpenByRoomBookingForUpdate", a -> findOpenByRoomBookingForUpdate((Connection) a[0], (Integer) a[1]));
    }

    public GuestProfileDao guestProfiles() {
        return only(GuestProfileDao.class, "findIdByAccountId", a -> a.length == 1 ? findIdByAccountId((Integer) a[0]) : null);
    }

    private <T> T only(Class<T> type, String method, java.util.function.Function<Object[], Object> answer) {
        return only(type, java.util.Map.of(method, answer));
    }

    private <T> T only(Class<T> type, java.util.Map<String, java.util.function.Function<Object[], Object>> answers) {
        return type.cast(Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[] {type}, (proxy, m, a) -> {
            java.util.function.Function<Object[], Object> answer = answers.get(m.getName());
            if (answer != null) {
                try {
                    return answer.apply(a);
                } catch (IllegalStateException e) {
                    throw e.getCause() instanceof SQLException ? e.getCause() : e;   // giữ nguyên lỗi SQL như DAO thật
                }
            }
            if (m.getDeclaringClass() == Object.class) {
                return m.getName().equals("hashCode") ? System.identityHashCode(proxy)
                        : m.getName().equals("equals") ? proxy == a[0] : type.getSimpleName() + " (giả)";
            }
            throw new UnsupportedOperationException(type.getSimpleName() + "." + m.getName());
        }));
    }
}
