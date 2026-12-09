package com.grandhaven.service.impl;

import static com.grandhaven.service.impl.FnbScenario.ALEX;
import static com.grandhaven.service.impl.FnbScenario.CHEF_ACCOUNT;
import static com.grandhaven.service.impl.FnbScenario.JANE;
import static com.grandhaven.service.impl.FnbScenario.JANE_ACCOUNT;
import static com.grandhaven.service.impl.FnbScenario.NO_PROFILE;
import static com.grandhaven.service.impl.FnbScenario.TODAY;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grandhaven.constant.KitchenRole;
import com.grandhaven.constant.MealOrderStatus;
import com.grandhaven.constant.MealTime;
import com.grandhaven.dto.request.DaySelectionRequest;
import com.grandhaven.dto.request.KitchenOrderRef;
import com.grandhaven.dto.request.MealSelectionRequest;
import com.grandhaven.dto.request.OrderItemLine;
import com.grandhaven.dto.response.DayPlanResponse;
import com.grandhaven.dto.response.KitchenOrderCard;
import com.grandhaven.dto.response.MealSection;
import com.grandhaven.dto.response.MenuChoice;
import com.grandhaven.dto.response.PrepDashboardResponse;
import com.grandhaven.exception.BusinessException;
import com.grandhaven.model.AuditLog;
import com.grandhaven.model.DailyMealOrder;
import com.grandhaven.model.MealOrderItem;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * MealOrderServiceImplTest — UC16, UC17, UC18, UC20 (GRANDHAVEN-M4-TDD-002 v1.3, TC-SVC-*).
 *
 * <p>Oracle: UC-GRANDHAVEN-SPEC-2026 (UC16 bước 2, AF16-1, EF16-1, EF16-2; UC17 bước 2–4; UC18 bước 3),
 * BR-03, BR-04, BR-05, ADR-M4-001…008. Dữ liệu: {@link FnbScenario} (SYNTHETIC).
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.3
 */
class MealOrderServiceImplTest {

    private static MealSection section(DayPlanResponse plan, MealTime mealTime) {
        for (MealSection s : plan.getMeals()) {
            if (s.getMealTime() == mealTime) {
                return s;
            }
        }
        throw new AssertionError("Không có bữa " + mealTime);
    }

    private static List<String> names(MealSection section) {
        List<String> names = new ArrayList<>();
        for (MenuChoice c : section.getChoices()) {
            if (!c.isBlocked()) {
                names.add(c.getItem().getItemName());   // chỉ món đặt được
            }
        }
        return names;
    }

    private static DaySelectionRequest day(MealSelectionRequest... meals) {
        return new DaySelectionRequest(TODAY, List.of(meals));
    }

    private static MealSelectionRequest meal(MealTime mealTime, String note, int... idQty) {
        List<OrderItemLine> lines = new ArrayList<>();
        for (int i = 0; i < idQty.length; i += 2) {
            lines.add(new OrderItemLine(idQty[i], idQty[i + 1]));
        }
        return new MealSelectionRequest(TODAY, mealTime, lines, note);
    }

    private static String code(Runnable action) {
        return assertThrows(BusinessException.class, action::run).getErrorCode();
    }

    // ------------------------------------------------------------------ UC16

    @Test
    @DisplayName("TC-SVC-001 UC16 bước 2: lọc theo hồ sơ CHÍNH tài khoản, ẩn món dị ứng / không chay")
    void dayPlanFiltersByOwnProfile() {
        FnbScenario s = FnbScenario.create();
        DayPlanResponse plan = s.mealService().getDayPlan(JANE, TODAY);

        assertEquals(3, plan.getMeals().size()); // Full Board
        MealSection lunch = section(plan, MealTime.LUNCH);
        assertEquals(List.of("Charred pumpkin bowl", "Garden tasting plate"), names(lunch));
        assertEquals(2, lunch.getMenu().getRemovedCount()); // prawn (Shellfish) + fish tacos (không chay); tofu hết hàng không tính
        assertTrue(plan.isProfileComplete());
        assertEquals("V-101", plan.getStay().getVillaNumber());
    }

    @Test
    @DisplayName("UC16: món không hợp hồ sơ vẫn hiện (mờ) ở cuối, kèm lý do, không có suất")
    void unsuitableDishesAreShownBlockedWithReason() {
        FnbScenario s = FnbScenario.create();
        MealSection lunch = section(s.mealService().getDayPlan(JANE, TODAY), MealTime.LUNCH);
        MenuChoice curry = null;
        boolean seenBlocked = false;
        for (MenuChoice c : lunch.getChoices()) {
            if (c.isBlocked()) {
                seenBlocked = true;
            } else {
                assertFalse(seenBlocked, "món đặt được phải đứng trước món bị khoá");
            }
            if ("Prawn green curry".equals(c.getItem().getItemName())) {
                curry = c;
            }
        }
        assertTrue(curry != null && curry.isBlocked());
        assertEquals(0, curry.getQuantity());
        assertEquals(List.of("Shellfish"), curry.getBlockedAllergens());   // Jane dị ứng Shellfish
        assertEquals(List.of("vegetarian"), curry.getMissingDiets());      // Jane ăn chay
        assertEquals((long) lunch.getMenu().getRemovedCount(),
                lunch.getChoices().stream().filter(MenuChoice::isBlocked).count());
    }

    @Test
    @DisplayName("TC-SVC-002 EF16-1: không có hồ sơ → toàn bộ món còn bán + cờ cảnh báo")
    void noProfileShowsFullMenu() {
        FnbScenario s = FnbScenario.create();
        DayPlanResponse plan = s.mealService().getDayPlan(NO_PROFILE, TODAY);
        assertFalse(plan.isProfileComplete());
        assertEquals(2, plan.getMeals().size()); // Half Board = Breakfast + Dinner
        assertEquals(4, section(plan, MealTime.DINNER).getChoices().size());
    }

    @Test
    @DisplayName("TC-SVC-003 M4-003: tài khoản không có phòng Checked-In")
    void noStay() {
        FnbScenario s = FnbScenario.create();
        assertEquals("M4-003", code(() -> s.mealService().getDayPlan(99, TODAY)));
    }

    @Test
    @DisplayName("UC16: ngày check-out là ngày trả phòng — không chọn món, mở ngày đó sẽ về ngày cuối kỳ nghỉ")
    void checkOutDayHasNoMeals() {
        FnbScenario s = FnbScenario.create();
        java.time.LocalDate checkOut = TODAY.plusDays(4);   // V-101: TODAY-1 → TODAY+4 (đêm cuối TODAY+3)

        DayPlanResponse plan = s.mealService().getDayPlan(JANE, checkOut);
        assertEquals(checkOut.minusDays(1), plan.getDate());

        DayPlanResponse week = s.mealService().getDayPlan(JANE, TODAY, checkOut);
        com.grandhaven.dto.response.DayTab tab = week.getDays().stream()
                .filter(d -> d.getIsoDate().equals(checkOut.toString())).findFirst().orElseThrow();
        assertFalse(tab.isInStay());
        assertTrue(tab.isCheckOut());

        MealSelectionRequest breakfast = new MealSelectionRequest(checkOut, MealTime.BREAKFAST,
                List.of(new OrderItemLine(101, 1)), null);
        assertEquals("M4-003", code(() -> s.mealService().saveDaySelections(JANE, 1,
                new DaySelectionRequest(checkOut, List.of(breakfast)))));
    }

    @Test
    @DisplayName("UC16: lật tuần theo lịch Dương — thanh chọn ngày hiện tuần khác, ngày đang chọn và thực đơn giữ nguyên")
    void weekNavigationFollowsCalendar() {
        FnbScenario s = FnbScenario.create();
        java.time.LocalDate nextMonday = TODAY.with(java.time.DayOfWeek.MONDAY).plusWeeks(1);
        DayPlanResponse plan = s.mealService().getDayPlan(JANE, TODAY, nextMonday.plusDays(3));

        assertEquals(TODAY, plan.getDate());                       // ngày đang chọn không đổi
        assertEquals(nextMonday.toString(), plan.getWeekStart());  // tuần được chuẩn hoá về Thứ Hai
        assertEquals(7, plan.getDays().size());
        assertEquals(nextMonday.toString(), plan.getDays().get(0).getIsoDate());
        assertEquals(nextMonday.plusDays(6).toString(), plan.getDays().get(6).getIsoDate());
        assertEquals(TODAY.with(java.time.DayOfWeek.MONDAY).toString(), plan.getPrevWeekStart());
        assertEquals(nextMonday.plusWeeks(1).toString(), plan.getNextWeekStart());
        assertFalse(plan.isCurrentWeek());
        assertEquals(3, plan.getMeals().size());                   // thực đơn vẫn là của ngày đang chọn

        DayPlanResponse same = s.mealService().getDayPlan(JANE, TODAY, null);
        assertEquals(TODAY.with(java.time.DayOfWeek.MONDAY).toString(), same.getWeekStart());
        assertTrue(same.isCurrentWeek());
        assertTrue(same.isWeekInStay());
    }

    @Test
    @DisplayName("TC-SVC-004 AF16-1/EF16-2: bữa sáng đã qua cutoff → chỉ đọc; trưa, tối còn sửa")
    void cutoffMakesBreakfastReadOnly() {
        FnbScenario s = FnbScenario.create();
        DayPlanResponse plan = s.mealService().getDayPlan(JANE, TODAY);
        assertFalse(section(plan, MealTime.BREAKFAST).isEditable());
        assertTrue(section(plan, MealTime.LUNCH).isEditable());
        assertTrue(section(plan, MealTime.DINNER).isEditable());
    }

    @Test
    @DisplayName("TC-SVC-005 UC16: lưu đơn mới — giá đọc từ DB, trạng thái Ordered, ghi audit CREATE, commit")
    void saveCreatesOrder() {
        FnbScenario s = FnbScenario.create();
        s.mealService().saveDaySelections(JANE, JANE_ACCOUNT, day(meal(MealTime.LUNCH, " no onion ", 11, 1)));

        DailyMealOrder order = s.store.findActiveByGuestAndMeal(null, JANE, TODAY, MealTime.LUNCH);
        assertEquals("Ordered", order.getOrderStatus());
        assertEquals("no onion", order.getSpecialInstructions());
        assertEquals(Integer.valueOf(JANE), order.getOrderedByGuestProfileId());
        MealOrderItem item = s.store.findItems(order.getMealOrderId()).get(0);
        assertEquals(new BigDecimal("16"), item.getItemPriceAtOrder()); // whole VND
        assertEquals(1, s.store.commits);
        AuditLog log = s.store.audits.get(0);
        assertEquals("CREATE", log.getAction());
        assertEquals("daily_meal_order#" + order.getMealOrderId(), log.getEntityAffected());
        assertFalse(log.getDetails().contains("Shellfish"));
    }

    @Test
    @DisplayName("TC-SVC-006 AF16-1: sửa đơn Ordered — giữ nguyên mã đơn, thay món, audit UPDATE")
    void saveEditsExistingOrder() {
        FnbScenario s = FnbScenario.create().withOrders();
        DailyMealOrder before = s.store.findActiveByGuestAndMeal(null, JANE, TODAY, MealTime.DINNER);
        s.mealService().saveDaySelections(JANE, JANE_ACCOUNT, day(meal(MealTime.DINNER, null, 24, 1)));

        DailyMealOrder after = s.store.findActiveByGuestAndMeal(null, JANE, TODAY, MealTime.DINNER);
        assertEquals(before.getMealOrderId(), after.getMealOrderId());
        assertEquals(1, s.store.findItems(after.getMealOrderId()).size());
        assertEquals(24, s.store.findItems(after.getMealOrderId()).get(0).getMenuItemId());
        assertEquals("UPDATE", s.store.audits.get(0).getAction());
    }

    @Test
    @DisplayName("TC-SVC-007 EF16-2 M4-002: lưu bữa đã qua cutoff bị chặn, không ghi gì")
    void afterCutoffRejected() {
        FnbScenario s = FnbScenario.create();
        assertEquals("M4-002", code(() -> s.mealService().saveDaySelections(JANE, JANE_ACCOUNT,
                day(meal(MealTime.BREAKFAST, null, 1, 1)))));
        assertTrue(s.store.mealOrders.isEmpty());
        assertEquals(1, s.store.rollbacks);
    }

    @Test
    @DisplayName("TC-SVC-008 M4-010: gửi giả món đã bị ẩn → từ chối và rollback CẢ NGÀY (bữa trước đó không được lưu)")
    void unsafeItemRollsBackWholeDay() {
        FnbScenario s = FnbScenario.create();
        assertEquals("M4-010", code(() -> s.mealService().saveDaySelections(JANE, JANE_ACCOUNT,
                day(meal(MealTime.LUNCH, null, 11, 1), meal(MealTime.DINNER, null, 21, 1)))));
        assertTrue(s.store.mealOrders.isEmpty());
        assertTrue(s.store.audits.isEmpty());
    }

    @Test
    @DisplayName("TC-SVC-009 M4-001: quá số khách, sai bữa, số suất âm")
    void validation() {
        FnbScenario s = FnbScenario.create();
        assertEquals("M4-001", code(() -> s.mealService().saveDaySelections(JANE, JANE_ACCOUNT,
                day(meal(MealTime.LUNCH, null, 11, 2, 12, 1)))));          // 3 suất > 2 khách
        assertEquals("M4-001", code(() -> s.mealService().saveDaySelections(JANE, JANE_ACCOUNT,
                day(meal(MealTime.LUNCH, null, 22, 1)))));                  // món bữa tối gửi vào bữa trưa
        assertEquals("M4-001", code(() -> s.mealService().saveDaySelections(JANE, JANE_ACCOUNT,
                day(meal(MealTime.LUNCH, null, 11, -1)))));
        assertEquals("M4-005", code(() -> s.mealService().saveDaySelections(ALEX, 6,
                day(meal(MealTime.LUNCH, null, 15, 1)))));                  // tofu hết hàng
    }

    @Test
    @DisplayName("TC-SVC-010 D6: đặt nhiều suất → tự thêm ghi chú cho bếp; khách không thấy ghi chú tự động")
    void companionNote() {
        FnbScenario s = FnbScenario.create();
        s.mealService().saveDaySelections(JANE, JANE_ACCOUNT, day(meal(MealTime.LUNCH, "", 11, 2)));
        DailyMealOrder order = s.store.findActiveByGuestAndMeal(null, JANE, TODAY, MealTime.LUNCH);
        assertEquals(MealOrderServiceImpl.D6_NOTE, order.getSpecialInstructions());
        MealSection lunch = section(s.mealService().getDayPlan(JANE, TODAY), MealTime.LUNCH);
        assertEquals(null, lunch.getSpecialInstructions());
        assertEquals(2, lunch.getServingsSelected());
    }

    @Test
    @DisplayName("TC-SVC-011 AF16-1: đặt 0 suất cho bữa đã chọn → huỷ đơn (Ordered → Cancelled)")
    void zeroServingsCancels() {
        FnbScenario s = FnbScenario.create().withOrders();
        int id = s.store.findActiveByGuestAndMeal(null, JANE, TODAY, MealTime.DINNER).getMealOrderId();
        s.mealService().saveDaySelections(JANE, JANE_ACCOUNT, day(meal(MealTime.DINNER, null, 22, 0)));
        assertEquals("Cancelled", s.store.mealOrders.get(id).getOrderStatus());
    }

    @Test
    @DisplayName("TC-SVC-012 M4-007/M4-009: không huỷ được đơn bếp đã nhận, không huỷ được đơn người khác")
    void cancelRules() {
        FnbScenario s = FnbScenario.create().withOrders();
        s.clock = FnbScenario.clockAt(TODAY.minusDays(1).atTime(20, 0)); // trước cutoff bữa sáng
        int breakfast = s.store.findActiveByGuestAndMeal(null, JANE, TODAY, MealTime.BREAKFAST).getMealOrderId();
        int alexLunch = s.store.findActiveByGuestAndMeal(null, ALEX, TODAY, MealTime.LUNCH).getMealOrderId();
        assertEquals("M4-007", code(() -> s.mealService().cancelSelection(JANE, JANE_ACCOUNT, breakfast)));
        assertEquals("M4-009", code(() -> s.mealService().cancelSelection(JANE, JANE_ACCOUNT, alexLunch)));
    }

    @Test
    @DisplayName("TC-SVC-018 AF16-1: món trong đơn cũ không còn được chọn (hồ sơ đổi / hết hàng) → báo trước cho khách")
    void droppedItemsAreReported() {
        FnbScenario s = FnbScenario.create().withOrders(); // bữa tối có "Line-caught fish" — không hợp Vegetarian
        MealSection dinner = section(s.mealService().getDayPlan(JANE, TODAY), MealTime.DINNER);
        assertEquals(List.of("Line-caught fish"), dinner.getDroppedItems());
        assertEquals(2, dinner.getServingsSelected());
        assertEquals("Avoid shared shellfish utensils", dinner.getSpecialInstructions());
    }

    // ------------------------------------------------------------------ UC17 + UC20

    @Test
    @DisplayName("TC-SVC-013 UC17/UC20/BR-03: dashboard bếp — số villa, dị ứng + chế độ ăn; KHÔNG bệnh lý, KHÔNG bản ghi chưa đồng ý / đã xoá")
    void kitchenDashboardIsMinimised() {
        FnbScenario s = FnbScenario.create().withOrders();
        PrepDashboardResponse dashboard = s.mealService().getPrepDashboard(TODAY, CHEF_ACCOUNT);

        assertEquals(4, dashboard.getQueue().size()); // sáng (Preparing), trưa, tối, 1 đơn gọi thêm — chưa đơn nào Delivered
        StringBuilder everything = new StringBuilder();
        int flagged = 0;
        for (KitchenOrderCard card : dashboard.getQueue()) {
            assertEquals("V-101", card.getVillaNumber());
            everything.append(card.getFoodAllergies()).append(card.getDietaryPreferences())
                      .append(card.getSpecialInstructions());
            if (card.isHasAllergy()) {
                flagged++;
            }
        }
        String text = everything.toString();
        assertTrue(text.contains("Shellfish allergy: severe"));
        assertTrue(text.contains("Peanut allergy: severe"));
        assertFalse(text.contains("back pain"));   // PHYSICAL_CONDITION
        assertFalse(text.contains("Sesame"));      // chưa đồng ý (BR-04)
        assertFalse(text.contains("Egg allergy")); // đã xoá mềm (BR-05)
        assertEquals(flagged, dashboard.getAllergyFlagCount());

        AuditLog read = s.store.audits.get(s.store.audits.size() - 1);
        assertEquals("READ", read.getAction());
        assertEquals("health_profile", read.getEntityAffected());
        assertFalse(read.getDetails().contains("Shellfish"));
    }

    @Test
    @DisplayName("TC-SVC-014 UC17 bước 1, 3: gom theo bữa và theo món")
    void dashboardAggregates() {
        FnbScenario s = FnbScenario.create().withOrders();
        PrepDashboardResponse dashboard = s.mealService().getPrepDashboard(TODAY, CHEF_ACCOUNT);
        assertEquals("Breakfast", dashboard.getSummaries().get(0).getLabel());
        assertEquals(2, dashboard.getSummaries().get(0).getCovers());
        assertEquals(1, dashboard.getSummaries().get(0).getPreparing());
        assertEquals(2, dashboard.getSummaries().get(2).getCovers()); // dinner 1 + 1
        assertEquals(3, dashboard.getSummaries().get(3).getCovers()); // à-la-carte 2 + 1
    }

    // ------------------------------------------------------------------ UC18

    /** Tài khoản F&B Staff giả lập (role mẫu "F&B Staff", spec M4 §0.7). */
    private static final int FNB_ACCOUNT = 5;

    private static void cook(MealOrderServiceImpl service, KitchenOrderRef ref) {
        service.updateStatus(ref, MealOrderStatus.PREPARING, CHEF_ACCOUNT, KitchenRole.CHEF);
        service.updateStatus(ref, MealOrderStatus.READY_FOR_DELIVERY, CHEF_ACCOUNT, KitchenRole.CHEF);
    }

    private static void deliver(MealOrderServiceImpl service, KitchenOrderRef ref) {
        service.updateStatus(ref, MealOrderStatus.DELIVERED, FNB_ACCOUNT, KitchenRole.FNB_STAFF);
    }

    @Test
    @DisplayName("TC-SVC-015 UC18: Chef Ordered → Preparing → Ready for Delivery, F&B Staff → Delivered; mỗi bước ghi audit có thời điểm và đúng người")
    void statusFlow() {
        FnbScenario s = FnbScenario.create().withOrders();
        int id = s.store.findActiveByGuestAndMeal(null, JANE, TODAY, MealTime.DINNER).getMealOrderId();
        KitchenOrderRef ref = new KitchenOrderRef(KitchenOrderRef.OrderType.MEAL, id);
        MealOrderServiceImpl service = s.mealService();
        cook(service, ref);
        deliver(service, ref);

        assertEquals("Delivered", s.store.mealOrders.get(id).getOrderStatus());
        assertEquals(3, s.store.audits.size());
        assertEquals(CHEF_ACCOUNT, s.store.audits.get(1).getAccountId());
        AuditLog last = s.store.audits.get(2);
        assertEquals("UPDATE", last.getAction());
        assertEquals(FNB_ACCOUNT, last.getAccountId());
        assertTrue(last.getDetails().contains("\"to\": \"Delivered\""));
        assertEquals(FnbScenario.NOW, last.getTimestamp());
    }

    @Test
    @DisplayName("TC-SVC-031 v1.6: khách trả lại món — F&B Staff ghi nhận Delivered → Returned kèm lý do, Chef không được ghi, chỉ từ Delivered")
    void guestReturnsFood() {
        FnbScenario s = FnbScenario.create().withOrders();
        int id = s.store.findActiveByGuestAndMeal(null, JANE, TODAY, MealTime.DINNER).getMealOrderId();
        KitchenOrderRef ref = new KitchenOrderRef(KitchenOrderRef.OrderType.MEAL, id);
        MealOrderServiceImpl service = s.mealService();

        // Chưa giao thì chưa trả được (M4-007); Chef không có quyền ghi nhận trả món (M4-004)
        assertEquals("M4-007", code(() -> service.updateStatus(ref, MealOrderStatus.RETURNED,
                FNB_ACCOUNT, KitchenRole.FNB_STAFF, "nguội")));
        cook(service, ref);
        deliver(service, ref);
        assertEquals("M4-004", code(() -> service.updateStatus(ref, MealOrderStatus.RETURNED,
                CHEF_ACCOUNT, KitchenRole.CHEF, "nguội")));

        service.updateStatus(ref, MealOrderStatus.RETURNED, FNB_ACCOUNT, KitchenRole.FNB_STAFF,
                "  Món \"nguội\"\nquá  ");
        assertEquals("Returned", s.store.mealOrders.get(id).getOrderStatus());
        AuditLog last = s.store.audits.get(s.store.audits.size() - 1);
        assertEquals(FNB_ACCOUNT, last.getAccountId());
        assertTrue(last.getDetails().contains("MealOrderReturnedByGuest"));
        assertTrue(last.getDetails().contains("\"to\": \"Returned\""));
        assertTrue(last.getDetails().contains("nguội"));
        assertFalse(last.getDetails().contains("\n"));

        // Returned là bước cuối: không đổi tiếp, không trả lần hai
        assertEquals("M4-007", code(() -> service.updateStatus(ref, MealOrderStatus.RETURNED,
                FNB_ACCOUNT, KitchenRole.FNB_STAFF, "")));
        assertEquals("Returned", s.store.mealOrders.get(id).getOrderStatus());
        // Chef vẫn thấy đơn Returned trên bảng bếp để biết
        PrepDashboardResponse board = service.getPrepDashboard(TODAY, CHEF_ACCOUNT, true);
        assertTrue(board.getQueue().stream().anyMatch(c -> "Returned".equals(c.getStatus())));
    }

    @Test
    @DisplayName("TC-SVC-016 M4-007/M4-009: nhảy cóc, huỷ từ màn bếp, đơn không tồn tại")
    void statusRules() {
        FnbScenario s = FnbScenario.create().withOrders();
        int id = s.store.findActiveByGuestAndMeal(null, JANE, TODAY, MealTime.DINNER).getMealOrderId();
        KitchenOrderRef ref = new KitchenOrderRef(KitchenOrderRef.OrderType.MEAL, id);
        assertEquals("M4-007", code(() -> s.mealService().updateStatus(ref, MealOrderStatus.READY_FOR_DELIVERY,
                CHEF_ACCOUNT, KitchenRole.CHEF)));                                   // Ordered → Ready: nhảy cóc
        assertEquals("M4-007", code(() -> s.mealService().updateStatus(ref, MealOrderStatus.DELIVERED,
                FNB_ACCOUNT, KitchenRole.FNB_STAFF)));                               // chưa nấu xong
        assertEquals("M4-007", code(() -> s.mealService().updateStatus(ref, MealOrderStatus.CANCELLED,
                CHEF_ACCOUNT, KitchenRole.CHEF)));
        assertEquals("M4-009", code(() -> s.mealService().updateStatus(
                new KitchenOrderRef(KitchenOrderRef.OrderType.MEAL, 9999), MealOrderStatus.PREPARING,
                CHEF_ACCOUNT, KitchenRole.CHEF)));
        assertEquals("Ordered", s.store.mealOrders.get(id).getOrderStatus());
    }

    @Test
    @DisplayName("TC-SVC-027 Phân quyền: Chef không báo đã mang tới, F&B Staff không nấu → M4-004; Admin điều phối được mọi bước; F&B Staff không đọc health_profile")
    void kitchenRolesAreSeparated() {
        FnbScenario s = FnbScenario.create().withOrders();
        int id = s.store.findActiveByGuestAndMeal(null, JANE, TODAY, MealTime.DINNER).getMealOrderId();
        KitchenOrderRef ref = new KitchenOrderRef(KitchenOrderRef.OrderType.MEAL, id);
        MealOrderServiceImpl service = s.mealService();

        assertEquals("M4-004", code(() -> service.updateStatus(ref, MealOrderStatus.PREPARING,
                FNB_ACCOUNT, KitchenRole.FNB_STAFF)));
        // Admin (VIEWER) được điều phối mọi bước vận hành (commit 2821936 — KitchenRole.mayMoveTo)
        assertTrue(KitchenRole.VIEWER.mayMoveTo(MealOrderStatus.PREPARING));
        assertTrue(KitchenRole.VIEWER.mayMoveTo(MealOrderStatus.DELIVERED));
        assertEquals("M4-004", code(() -> service.updateStatus(ref, MealOrderStatus.PREPARING, CHEF_ACCOUNT, null)));
        cook(service, ref);
        assertEquals("M4-004", code(() -> service.updateStatus(ref, MealOrderStatus.DELIVERED,
                CHEF_ACCOUNT, KitchenRole.CHEF)));
        assertEquals("Ready for Delivery", s.store.mealOrders.get(id).getOrderStatus());

        // BR-03: F&B Staff thấy đơn nhưng không có cờ dị ứng, không có lần đọc health_profile nào được audit
        int auditsBefore = s.store.audits.size();
        PrepDashboardResponse forStaff = service.getPrepDashboard(TODAY, FNB_ACCOUNT, false);
        assertEquals(0, forStaff.getAllergyFlagCount());
        for (KitchenOrderCard card : forStaff.getQueue()) {
            assertTrue(card.getFoodAllergies().isEmpty());
            assertTrue(card.getDietaryPreferences().isEmpty());
        }
        assertTrue(service.getKitchenOrderDetail(ref, FNB_ACCOUNT, false).getFoodAllergies().isEmpty());
        assertEquals(auditsBefore, s.store.audits.size());

        assertTrue(KitchenRole.FNB_STAFF.mayMoveTo(MealOrderStatus.DELIVERED));
        assertEquals(KitchenRole.FNB_STAFF, KitchenRole.fromSessionRole("F&B Staff"));
        assertEquals(null, KitchenRole.fromSessionRole("Guest"));
    }

    @Test
    @DisplayName("TC-SVC-017 KitchenOrderRef: đọc MO-/EX-, từ chối chuỗi lạ")
    void refParsing() {
        assertEquals("MO-57", KitchenOrderRef.parse("mo-57").code());
        assertEquals(KitchenOrderRef.OrderType.EXTRA, KitchenOrderRef.parse("EX-3").getType());
        assertEquals(null, KitchenOrderRef.parse("MO-abc"));
        assertEquals(null, KitchenOrderRef.parse("XX-1"));
        assertEquals(null, KitchenOrderRef.parse("MO-0"));
    }

    @Test
    @DisplayName("TC-SVC-024 ADR-001 rule 9: bếp đọc health_profile và ghi audit READ trong CÙNG transaction; audit lỗi thì không trả dữ liệu")
    void kitchenHealthReadIsAuditedInSameTransaction() {
        FnbScenario s = FnbScenario.create().withOrders();
        int id = s.store.findActiveByGuestAndMeal(null, JANE, TODAY, MealTime.DINNER).getMealOrderId();
        KitchenOrderRef ref = new KitchenOrderRef(KitchenOrderRef.OrderType.MEAL, id);
        MealOrderServiceImpl service = s.mealService();

        int commitsBefore = s.store.commits;
        KitchenOrderCard card = service.getKitchenOrderDetail(ref, CHEF_ACCOUNT);
        assertTrue(card.isHasAllergy());
        assertEquals(commitsBefore + 1, s.store.commits);      // đọc + audit chung 1 commit
        AuditLog read = s.store.audits.get(s.store.audits.size() - 1);
        assertEquals("READ", read.getAction());
        assertEquals("health_profile", read.getEntityAffected());
        assertTrue(read.getDetails().contains(ref.code()));
        assertFalse(read.getDetails().contains("Shellfish"));  // không ghi tên dị ứng vào audit

        int auditsBefore = s.store.audits.size();
        int rollbacksBefore = s.store.rollbacks;
        s.store.failNextAudit = true;
        assertThrows(BusinessException.class, () -> service.getPrepDashboard(TODAY, CHEF_ACCOUNT));
        assertEquals(rollbacksBefore + 1, s.store.rollbacks);  // lần đọc bị huỷ cùng audit
        assertEquals(auditsBefore, s.store.audits.size());
    }

    // ------------------------------------------------------------------ D6: người đi cùng không có tài khoản

    private static MenuChoice choice(MealSection section, String itemName) {
        return section.getChoices().stream()
                .filter(c -> itemName.equals(c.getItem().getItemName())).findFirst().orElseThrow();
    }

    @Test
    @DisplayName("TC-SVC-025 D5/D6: dị ứng của người đi cùng chỉ CẢNH BÁO món, không khoá thực đơn của chính khách")
    void companionConflictIsWarnedNotBlocked() {
        FnbScenario s = FnbScenario.create();
        s.store.addCompanionHealth(1, 501, "FOOD_ALLERGY", "Tree Nut", "Severe", true, false);

        DayPlanResponse plan = s.mealService().getDayPlan(JANE, TODAY);
        MealSection lunch = section(plan, MealTime.LUNCH);
        assertEquals(List.of("Charred pumpkin bowl", "Garden tasting plate"), names(lunch));  // vẫn đặt được
        MenuChoice plate = choice(lunch, "Garden tasting plate");
        assertFalse(plate.isBlocked());
        assertTrue(plate.isCompanionWarning());
        assertEquals(List.of("Tree Nut"), plate.getCompanionAllergens());
        assertFalse(choice(lunch, "Charred pumpkin bowl").isCompanionWarning());

        String vi = com.grandhaven.util.FnbI18nUtil.companionReason(plate, "vi");
        assertTrue(vi.startsWith("Người đi cùng đã khai dị ứng"), vi);
        assertTrue(vi.endsWith("Không nên gọi giùm món này"), vi);
    }

    @Test
    @DisplayName("TC-SVC-026 BR-03/BR-04/BR-05: không dùng hồ sơ người đi cùng của phòng khác, chưa đồng ý hoặc đã xoá")
    void otherRoomUnconsentedAndDeletedCompanionDataIgnored() {
        FnbScenario s = FnbScenario.create();
        s.store.addCompanionHealth(2, 502, "FOOD_ALLERGY", "Tree Nut", "Severe", true, false);  // phòng V-102
        s.store.addCompanionHealth(1, 503, "FOOD_ALLERGY", "Seeds", "Mild", false, false);     // chưa đồng ý
        s.store.addCompanionHealth(1, 504, "FOOD_ALLERGY", "Sesame", "Mild", true, true);      // đã xoá mềm

        MealSection lunch = section(s.mealService().getDayPlan(JANE, TODAY), MealTime.LUNCH);
        assertTrue(lunch.getChoices().stream().noneMatch(MenuChoice::isCompanionWarning));
    }

    @Test
    @DisplayName("TC-SVC-027 D6: chỉ người đi cùng có hồ sơ → thực đơn của khách vẫn đủ (EF16-1), món không hợp được cảnh báo")
    void companionProfileDoesNotReplaceOwnProfile() {
        FnbScenario s = FnbScenario.create();
        s.store.addCompanionHealth(2, 505, "DIETARY_PREFERENCE", "Vegetarian", null, true, false);

        DayPlanResponse plan = s.mealService().getDayPlan(NO_PROFILE, TODAY);
        assertFalse(plan.isProfileComplete());                     // hồ sơ của CHÍNH khách vẫn trống
        MealSection dinner = section(plan, MealTime.DINNER);
        assertEquals(4, names(dinner).size());                     // không món nào bị khoá
        assertEquals(List.of("vegetarian"), choice(dinner, "Line-caught fish").getCompanionMissingDiets());
        assertFalse(choice(dinner, "Warm mushroom tart").isCompanionWarning());
    }

    @Test
    @DisplayName("TC-SVC-028 D6: gọi giùm nhiều suất món bị cảnh báo vẫn lưu được, đơn có ghi chú [D6] cho bếp")
    void warnedDishCanStillBeOrderedWithD6Note() {
        FnbScenario s = FnbScenario.create();
        s.store.addCompanionHealth(1, 501, "FOOD_ALLERGY", "Tree Nut", "Severe", true, false);
        s.mealService().saveDaySelections(JANE, JANE_ACCOUNT, day(meal(MealTime.LUNCH, null, 12, 2)));

        assertEquals(1, s.store.mealOrders.size());
        DailyMealOrder saved = s.store.mealOrders.values().iterator().next();
        assertTrue(saved.getSpecialInstructions().contains(MealOrderServiceImpl.D6_NOTE));
    }

    @Test
    @DisplayName("TC-SVC-029 UC17/D6/BR-03: thẻ bếp của đơn nhiều suất có thêm cờ người đi cùng (không tên, không trùng); đơn 1 suất thì không")
    void kitchenCardAddsCompanionFlagsOnlyForSharedOrders() {
        FnbScenario s = FnbScenario.create().withOrders();
        s.store.addCompanionHealth(1, 501, "FOOD_ALLERGY", "Tree Nut", "Severe", true, false);
        s.store.addCompanionHealth(1, 506, "FOOD_ALLERGY", "Tree Nut", "Severe", true, false);  // người thứ 2 cùng dị ứng
        MealOrderServiceImpl service = s.mealService();

        int dinnerId = s.store.findActiveByGuestAndMeal(null, JANE, TODAY, MealTime.DINNER).getMealOrderId();  // 2 suất
        String dinner = String.valueOf(service.getKitchenOrderDetail(
                new KitchenOrderRef(KitchenOrderRef.OrderType.MEAL, dinnerId), CHEF_ACCOUNT).getFoodAllergies());
        assertTrue(dinner.contains("Shellfish allergy: severe"));   // người đặt
        assertTrue(dinner.contains("Tree Nut allergy: severe"));    // người đi cùng
        assertEquals(dinner.indexOf("Tree Nut"), dinner.lastIndexOf("Tree Nut"));

        int lunchId = s.store.findActiveByGuestAndMeal(null, ALEX, TODAY, MealTime.LUNCH).getMealOrderId();    // 1 suất
        String lunch = String.valueOf(service.getKitchenOrderDetail(
                new KitchenOrderRef(KitchenOrderRef.OrderType.MEAL, lunchId), CHEF_ACCOUNT).getFoodAllergies());
        assertFalse(lunch.contains("Tree Nut"));
    }
}
