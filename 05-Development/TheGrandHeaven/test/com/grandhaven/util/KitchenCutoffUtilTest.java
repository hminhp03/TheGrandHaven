package com.grandhaven.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.grandhaven.constant.MealTime;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * KitchenCutoffUtilTest — TC-UNIT-006 (GRANDHAVEN-M4-TDD-002).
 *
 * <p>Oracle: AF16-1, EF16-2, ADR-M4-003.
 * <p>Cấu hình FX-005: B 07:00, L 12:00, D 18:30, cutoff 120 phút.
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 */
class KitchenCutoffUtilTest {

    /** FX-005 — tạo MỚI mỗi lần gọi. */
    private static KitchenCutoffUtil fx005() {
        Map<String, String> params = Map.of(
                KitchenCutoffUtil.PARAM_BREAKFAST, "07:00",
                KitchenCutoffUtil.PARAM_LUNCH, "12:00",
                KitchenCutoffUtil.PARAM_DINNER, "18:30",
                KitchenCutoffUtil.PARAM_CUTOFF_MINUTES, "120");
        return KitchenCutoffUtil.fromConfig(params::get);
    }

    static Stream<Arguments> boundaryCases() {
        LocalDate oct21 = LocalDate.of(2026, 10, 21);
        LocalDate oct22 = LocalDate.of(2026, 10, 22);
        return Stream.of(
                Arguments.of(oct21, MealTime.LUNCH, oct21.atTime(9, 59, 59), true),
                Arguments.of(oct21, MealTime.LUNCH, oct21.atTime(10, 0, 0), false),
                Arguments.of(oct21, MealTime.LUNCH, oct21.atTime(10, 0, 1), false),
                Arguments.of(oct22, MealTime.LUNCH, oct21.atTime(11, 0, 0), true),
                Arguments.of(oct21, MealTime.BREAKFAST, oct21.atTime(4, 59, 59), true),
                Arguments.of(oct21, MealTime.DINNER, oct21.atTime(16, 30, 0), false));
    }

    @ParameterizedTest
    @MethodSource("boundaryCases")
    @DisplayName("TC-UNIT-006: đúng thời điểm cutoff là đã đóng")
    void isOpenRespectsBoundary(LocalDate date, MealTime mealTime, LocalDateTime now,
                                boolean isOpenExpected) {
        // Oracle: ADR-M4-003 (so sánh <)
        assertEquals(isOpenExpected, fx005().isOpen(date, mealTime, now));
    }

    @Test
    @DisplayName("TC-UNIT-006: cutoffAt = ngày + giờ phục vụ − 120 phút")
    void cutoffAtIsServeTimeMinusCutoff() {
        assertEquals(LocalDateTime.of(2026, 10, 21, 10, 0),
                fx005().cutoffAt(LocalDate.of(2026, 10, 21), MealTime.LUNCH));
        assertEquals(LocalDateTime.of(2026, 10, 21, 16, 30),
                fx005().cutoffAt(LocalDate.of(2026, 10, 21), MealTime.DINNER));
    }

    @Test
    @DisplayName("ADR-M4-003: thiếu tham số → dùng mặc định")
    void missingParamsFallBackToDefaults() {
        KitchenCutoffUtil policy = KitchenCutoffUtil.fromConfig(name -> null);

        assertEquals(LocalTime.of(7, 0), policy.serveTime(MealTime.BREAKFAST));
        assertEquals(LocalTime.of(12, 0), policy.serveTime(MealTime.LUNCH));
        assertEquals(LocalTime.of(18, 30), policy.serveTime(MealTime.DINNER));
        assertEquals(120, policy.cutoffMinutes());
    }

    @Test
    @DisplayName("ADR-M4-003: tham số sai định dạng → IllegalStateException khi khởi tạo")
    void invalidParamsFailFast() {
        assertThrows(IllegalStateException.class, () -> KitchenCutoffUtil.fromConfig(
                Map.of(KitchenCutoffUtil.PARAM_LUNCH, "12h")::get));
        assertThrows(IllegalStateException.class, () -> KitchenCutoffUtil.fromConfig(
                Map.of(KitchenCutoffUtil.PARAM_CUTOFF_MINUTES, "two hours")::get));
        assertThrows(IllegalStateException.class, () -> KitchenCutoffUtil.fromConfig(
                Map.of(KitchenCutoffUtil.PARAM_CUTOFF_MINUTES, "-5")::get));
    }

    @Test
    @DisplayName("Chỉnh sửa: đặt lúc 15:40 thì khoá lúc 15:45 (fnb.change.window.minutes mặc định 5)")
    void lockAtIsFiveMinutesAfterOrder() {
        LocalDate oct21 = LocalDate.of(2026, 10, 21);
        LocalDate oct22 = LocalDate.of(2026, 10, 22);
        LocalDateTime orderedAt = oct21.atTime(15, 40);
        KitchenCutoffUtil policy = fx005();
        assertEquals(oct21.atTime(15, 45), policy.lockAt(oct22, MealTime.LUNCH, orderedAt));
        assertEquals(true, policy.canChange(oct22, MealTime.LUNCH, orderedAt, oct21.atTime(15, 44, 59)));
        assertEquals(false, policy.canChange(oct22, MealTime.LUNCH, orderedAt, oct21.atTime(15, 45)));
    }

    @Test
    @DisplayName("Chỉnh sửa: đặt sát giờ chốt thì giờ chốt đến trước 5 phút")
    void lockAtNeverPassesCutoff() {
        LocalDate oct21 = LocalDate.of(2026, 10, 21);
        assertEquals(oct21.atTime(10, 0), fx005().lockAt(oct21, MealTime.LUNCH, oct21.atTime(9, 58)));
    }

    @Test
    @DisplayName("Chỉnh sửa: đơn cũ chưa có ordered_at hoặc cấu hình 0 phút → chỉ còn giờ chốt")
    void lockAtFallsBackToCutoff() {
        LocalDate oct21 = LocalDate.of(2026, 10, 21);
        assertEquals(oct21.atTime(10, 0), fx005().lockAt(oct21, MealTime.LUNCH, null));
        KitchenCutoffUtil noWindow = KitchenCutoffUtil.fromConfig(
                Map.of(KitchenCutoffUtil.PARAM_CHANGE_WINDOW_MINUTES, "0")::get);
        assertEquals(oct21.atTime(10, 0), noWindow.lockAt(oct21, MealTime.LUNCH, oct21.atTime(8, 0)));
    }
}
