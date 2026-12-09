package com.grandhaven.service.impl;

import com.grandhaven.constant.MealTime;
import com.grandhaven.dto.response.ActiveStay;
import com.grandhaven.util.KitchenCutoffUtil;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;

/**
 * FnbScenario — Bộ dữ liệu SYNTHETIC dùng chung cho test Service Module 4 (FX-001, FX-002, FX-005 mở rộng).
 *
 * <p>Layer:   Test fixture
 * <p>Module:  4 — Dietary F&amp;B Management
 *
 * <ul>
 *   <li>Jane (account 1, guest_profile 1): dị ứng Shellfish (Severe) + Vegetarian; bệnh lý Lower back pain (bếp KHÔNG được thấy).
 *   <li>Alex (account 6, guest_profile 2): thành viên cùng villa, dị ứng Peanut; Sesame chưa đồng ý; Egg đã xoá.
 *   <li>Guest không hồ sơ (account 7, guest_profile 3): ở villa V-102.
 *   <li>Villa V-101 (room_booking 1): 2 khách, Full Board, ở từ hôm qua tới +4 ngày; folio 9 đang Open.
 *   <li>Đồng hồ: hôm nay 08:00 — bữa sáng (07:00) đã đóng, trưa (12:00, chốt 10:00) và tối (18:30) còn mở.
 * </ul>
 * Mỗi lần gọi {@link #create()} trả bộ dữ liệu MỚI (chống AP-AI-002).
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 */
public final class FnbScenario {

    public static final LocalDate TODAY = LocalDate.of(2026, 10, 21);
    public static final LocalDateTime NOW = TODAY.atTime(8, 0);
    public static final int JANE = 1;
    public static final int ALEX = 2;
    public static final int NO_PROFILE = 3;
    public static final int JANE_ACCOUNT = 1;
    public static final int CHEF_ACCOUNT = 4;

    public final FnbFakeStore store = new FnbFakeStore();
    public final KitchenCutoffUtil cutoff = KitchenCutoffUtil.defaults();
    public Clock clock = clockAt(NOW);

    private FnbScenario() {}

    public static Clock clockAt(LocalDateTime time) {
        ZoneId zone = ZoneId.systemDefault();
        return Clock.fixed(time.atZone(zone).toInstant(), zone);
    }

    public static FnbScenario create() {
        FnbScenario s = new FnbScenario();
        FnbFakeStore db = s.store;
        // Thực đơn — tên và nhóm món theo Figma 24, 26
        db.addMenu(1, "Coconut chia & tropical fruit", "Breakfast", "Breakfast", "9.00", "Coconut, Seeds", "Vegan, Vegetarian, Dairy-Free, Gluten-Free", true);
        db.addMenu(2, "Garden eggs on sourdough", "Breakfast", "Breakfast", "11.00", "Egg, Wheat", "Vegetarian", true);
        db.addMenu(3, "Banana & oat pancakes", "Breakfast", "Breakfast", "10.00", "Wheat, Milk, Egg", "Vegetarian", true);
        db.addMenu(4, "Smoked fish kedgeree", "Breakfast", "Breakfast", "14.00", "Fish, Egg", "", true);
        db.addMenu(11, "Charred pumpkin bowl", "Garden", "Lunch", "16.00", "Seeds, Sesame", "Vegan, Vegetarian, Dairy-Free, Gluten-Free", true);
        db.addMenu(12, "Garden tasting plate", "Garden", "Lunch", "15.00", "Tree Nut", "Vegan, Vegetarian", true);
        db.addMenu(13, "Prawn green curry", "Reef & fire", "Lunch", "22.00", "Shellfish, Coconut", "Gluten-Free", true);
        db.addMenu(14, "Reef fish tacos", "Reef & fire", "Lunch", "20.00", "Fish, Wheat", "", true);
        db.addMenu(15, "Tofu stir-fry", "Garden", "Lunch", "15.00", "Soy", "Vegan, Vegetarian", false);
        db.addMenu(21, "Line-caught fish", "Reef & fire", "Dinner", "38.00", "Fish, Coconut", "Dairy-Free, Gluten-Free", true);
        db.addMenu(22, "Pumpkin over flame", "Garden", "Dinner", "28.00", "Seeds, Sesame", "Vegan, Vegetarian, Dairy-Free, Gluten-Free", true);
        db.addMenu(23, "Hearth-roasted chicken", "Reef & fire", "Dinner", "34.00", "Soy, Wheat", "Dairy-Free", true);
        db.addMenu(24, "Warm mushroom tart", "Garden", "Dinner", "24.00", "Wheat, Milk, Egg", "Vegetarian", true);
        db.addMenu(31, "Lime leaf cooler", "Beverages", "A-la-carte", "10.00", "None", "Vegan, Vegetarian, Dairy-Free, Gluten-Free", true);
        db.addMenu(32, "Coconut rice", "Sides", "A-la-carte", "9.00", "Coconut", "Vegan, Vegetarian, Dairy-Free, Gluten-Free", true);
        db.addMenu(33, "Grilled prawn skewers", "Reef & fire", "A-la-carte", "18.00", "Shellfish", "Gluten-Free", true);
        db.addMenu(34, "Cacao & banana", "Sweet", "A-la-carte", "16.00", "Milk, Egg", "Vegetarian, Gluten-Free", true);
        db.addMenu(35, "Tea or coffee", "Beverages", "A-la-carte", "5.00", "None", "Vegan, Vegetarian", false);

        // Hồ sơ sức khoẻ (FX-002)
        db.addHealth(JANE, "FOOD_ALLERGY", "Shellfish", "Severe", true, false);
        db.addHealth(JANE, "DIETARY_PREFERENCE", "Vegetarian", null, true, false);
        db.addHealth(JANE, "PHYSICAL_CONDITION", "Lower back pain", "Moderate", true, false);
        db.addHealth(ALEX, "FOOD_ALLERGY", "Peanut", "Severe", true, false);
        db.addHealth(ALEX, "FOOD_ALLERGY", "Sesame", "Mild", false, false);
        db.addHealth(ALEX, "FOOD_ALLERGY", "Egg", "Mild", true, true);

        // Tài khoản → hồ sơ khách, phòng, folio
        db.guestByAccount.put(JANE_ACCOUNT, JANE);
        db.guestByAccount.put(6, ALEX);
        db.guestByAccount.put(7, NO_PROFILE);
        ActiveStay v101 = new ActiveStay(1, 1, "V-101", TODAY.minusDays(1), TODAY.plusDays(4), "Full Board",
                "5-Day Mindful Zen", 2);
        db.stayByGuest.put(JANE, v101);
        db.stayByGuest.put(ALEX, v101);
        db.stayByGuest.put(NO_PROFILE, new ActiveStay(2, 2, "V-102", TODAY, TODAY.plusDays(2), "Half Board",
                "3-Day Detox Rejuvenation", 1));
        db.villaByRoomBooking.put(1, "V-101");
        db.villaByRoomBooking.put(2, "V-102");
        db.openFolioByRoomBooking.put(1, 9);
        return s;
    }

    /** Thêm vài đơn có sẵn để xem dashboard bếp và trang xác nhận. */
    public FnbScenario withOrders() {
        store.addMealOrder(1, JANE, TODAY, MealTime.BREAKFAST, "Preparing", null, new int[][] {{1, 2}});
        store.addMealOrder(1, JANE, TODAY, MealTime.DINNER, "Ordered",
                "Avoid shared shellfish utensils\n" + MealOrderServiceImpl.D6_NOTE, new int[][] {{22, 1}, {21, 1}});
        store.addMealOrder(1, ALEX, TODAY, MealTime.LUNCH, "Ordered", null, new int[][] {{14, 1}});
        store.addExtraOrder(1, JANE, TODAY.atTime(LocalTime.of(18, 30)), "Ordered", new int[][] {{31, 2}, {32, 1}});
        return this;
    }

    public MealOrderServiceImpl mealService() {
        return new MealOrderServiceImpl(store, store, store.extraDao, store, store.roomBookings(), store.guestProfiles(), store.auditLogs(), cutoff, clock,
                store::connection);
    }

    public ExtraFbServiceImpl extraService() {
        return new ExtraFbServiceImpl(store, store.extraDao, store.roomBookings(), store.folios(), store.folioLineItems(), store.auditLogs(), cutoff, clock,
                store::connection);
    }
}
