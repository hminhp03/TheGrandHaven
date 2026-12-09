package com.grandhaven.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grandhaven.constant.MealTime;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * MealPlanUtilTest — TC-UNIT-008 (GRANDHAVEN-M4-TDD-002).
 *
 * <p>Oracle: spec Logic Issue L9 (Full Board = B/L/D; Half Board = B/D; Bed &amp; Breakfast = B),
 * cộng các mô tả gói tự do của resort.sql bản gộp (xem MealPlanUtil).
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 */
class MealPlanUtilTest {

    static Stream<Arguments> planCases() {
        return Stream.of(
                Arguments.of("Full Board", true, true, true),
                Arguments.of("Half Board", true, false, true),
                Arguments.of("Bed & Breakfast", true, false, false),
                Arguments.of("full board", true, true, true),
                // Mô tả gói tự do trong resort.sql bản gộp 20/10
                Arguments.of("Full board (plant-forward daily meals, juices, and infusions)", true, true, true),
                Arguments.of("All inclusive (breakfast, lunch, dinner, selected beverages)", true, true, true),
                Arguments.of("Half board (breakfast + dinner, children's menu)", true, false, true),
                // Gói Nourish: trưa HOẶC tối → cả hai bữa hiện, Service chỉ cho giữ một trong hai mỗi ngày
                Arguments.of("Half board (breakfast + lunch or dinner)", true, true, true),
                Arguments.of("Bed & breakfast + daily dining credit", true, false, false),
                Arguments.of("Bed & breakfast + one private romantic dinner", true, false, false),
                Arguments.of("Breakfast + daily Ayurveda-inspired lunch", true, true, false),
                Arguments.of("Breakfast + daily light dinner", true, false, true),
                Arguments.of("Breakfast + nutrition lunch + sunset dinner", true, true, true),
                Arguments.of("Breakfast + one spa-friendly dinner", true, false, false),
                Arguments.of("Breakfast + three wellness dinners + one chef's table dinner", true, false, false),
                Arguments.of("Unknown Plan", false, false, false),
                Arguments.of(null, false, false, false));
    }

    @ParameterizedTest
    @MethodSource("planCases")
    @DisplayName("TC-UNIT-008: gói ăn ↔ bữa")
    void includesMatchesPlanTable(String plan, boolean hasBreakfast, boolean hasLunch,
                                  boolean hasDinner) {
        MealPlanUtil policy = new MealPlanUtil();

        assertEquals(hasBreakfast, policy.includes(plan, MealTime.BREAKFAST),
                plan + " / Breakfast");
        assertEquals(hasLunch, policy.includes(plan, MealTime.LUNCH), plan + " / Lunch");
        assertEquals(hasDinner, policy.includes(plan, MealTime.DINNER), plan + " / Dinner");
    }

    @Test
    @DisplayName("TC-UNIT-008b: gói 'lunch or dinner' được nhận ra, gói khác thì không")
    void detectsLunchOrDinnerPlans() {
        assertTrue(MealPlanUtil.isLunchOrDinner("Half board (breakfast + lunch or dinner)"));
        assertTrue(MealPlanUtil.isLunchOrDinner("Breakfast + Dinner  or  Lunch"));
        assertFalse(MealPlanUtil.isLunchOrDinner("Half board (breakfast + dinner, children's menu)"));
        assertFalse(MealPlanUtil.isLunchOrDinner("All inclusive (breakfast, lunch, dinner, selected beverages)"));
        assertFalse(MealPlanUtil.isLunchOrDinner(null));
    }
}
