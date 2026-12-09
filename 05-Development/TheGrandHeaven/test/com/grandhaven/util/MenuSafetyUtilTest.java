package com.grandhaven.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grandhaven.model.HealthProfile;
import com.grandhaven.model.MenuItem;
import com.grandhaven.service.impl.M4Fixtures;
import com.grandhaven.util.MenuSafetyUtil.DietProfile;
import com.grandhaven.util.MenuSafetyUtil.FilterResult;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * MenuSafetyUtilTest — TC-UNIT-001…004 (GRANDHAVEN-M4-TDD-002).
 *
 * <p>Oracle: UC16 bước 2, EF16-1, ADR-M4-007. Test data: FX-001, FX-002 (SYNTHETIC).
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 */
class MenuSafetyUtilTest {

    private static List<Integer> ids(List<MenuItem> items) {
        return items.stream().map(MenuItem::getMenuItemId).toList();
    }

    @Test
    @DisplayName("TC-UNIT-001: loại món chứa chất khách dị ứng, so khớp theo token")
    void removesItemsContainingGuestAllergen() {
        FilterResult result = new MenuSafetyUtil().filter(M4Fixtures.lunchMenu(),
                DietProfile.of(M4Fixtures.profileG102()));

        assertEquals(List.of(12, 13, 14, 15), ids(result.safeItems())); // Oracle: UC16 bước 2
        // Oracle: ADR-M4-007 — món 16 hết hàng không tính vào removedCount
        assertEquals(1, result.removedCount());
        assertTrue(result.isProfileComplete());
    }

    @Test
    @DisplayName("TC-UNIT-001 (biến thể Red Gate): dị ứng 'Nut' không được ẩn món 'Tree Nut'")
    void partialWordDoesNotMatchAllergenToken() {
        FilterResult result = new MenuSafetyUtil().filter(M4Fixtures.lunchMenu(),
                DietProfile.of(List.of(M4Fixtures.hp("FOOD_ALLERGY", "Nut"))));

        assertTrue(ids(result.safeItems()).contains(12)); // Oracle: ADR-M4-007, không suy diễn
        assertEquals(0, result.removedCount());
    }

    @Test
    @DisplayName("TC-UNIT-002: chế độ ăn là điều kiện bắt buộc")
    void dietaryPreferenceIsMandatory() {
        FilterResult result = new MenuSafetyUtil().filter(M4Fixtures.lunchMenu(),
                DietProfile.of(M4Fixtures.profileG101()));

        assertEquals(List.of(12, 13), ids(result.safeItems())); // Oracle: UC16 "vegan meals only"
        assertEquals(3, result.removedCount());                 // 11, 14 thiếu tag; 15 có Shellfish
        assertTrue(result.isProfileComplete());
    }

    @Test
    @DisplayName("UC16: món bị loại vẫn trả về kèm lý do để màn khách hiện mờ")
    void blockedItemsCarryReasons() {
        FilterResult result = new MenuSafetyUtil().filter(M4Fixtures.lunchMenu(),
                DietProfile.of(M4Fixtures.profileG101()));
        assertEquals(List.of(11, 14, 15), result.blockedItems().stream()
                .map(b -> b.item().getMenuItemId()).toList());
        assertEquals(result.removedCount(), result.blockedItems().size());
        MenuSafetyUtil.Blocked curry = result.blockedItems().get(2);
        assertEquals(List.of("Shellfish"), curry.allergens());
        assertEquals(List.of("vegetarian"), curry.missingPreferences());
        assertTrue(result.blockedItems().get(0).allergens().isEmpty());   // Pad Thai: chỉ thiếu tag chay
    }

    static Stream<Arguments> tokenCases() {
        return Stream.of(
                Arguments.of(" Peanut ,egg,, SHELLFISH ", Set.of("peanut", "egg", "shellfish")),
                Arguments.of("Tree  Nut", Set.of("tree nut")),
                Arguments.of("", Set.of()),
                Arguments.of(null, Set.of()),
                Arguments.of("Peanuts", Set.of("peanuts")));
    }

    @ParameterizedTest
    @MethodSource("tokenCases")
    @DisplayName("TC-UNIT-003: chuẩn hoá token")
    void tokensAreNormalized(String raw, Set<String> expected) {
        assertEquals(expected, MenuSafetyUtil.tokens(raw)); // Oracle: ADR-M4-007
    }

    @Test
    @DisplayName("TC-UNIT-004: hồ sơ trống → toàn bộ món còn bán + isProfileComplete=false")
    void emptyProfileReturnsWholeMenu() {
        FilterResult result = new MenuSafetyUtil().filter(M4Fixtures.lunchMenu(),
                DietProfile.of(List.of()));

        assertEquals(List.of(11, 12, 13, 14, 15), ids(result.safeItems())); // Oracle: EF16-1
        assertEquals(0, result.removedCount());
        assertFalse(result.isProfileComplete());
    }

    @Test
    @DisplayName("BR-04/BR-05: bản ghi chưa đồng ý hoặc đã xoá không được dùng để lọc")
    void ignoresRecordsWithoutConsentOrDeleted() {
        HealthProfile noConsent = M4Fixtures.hp("FOOD_ALLERGY", "Fish");
        noConsent.setConsentGiven(false);
        HealthProfile deleted = M4Fixtures.hp("FOOD_ALLERGY", "Egg");
        deleted.setDeleted(true);

        DietProfile profile = DietProfile.of(List.of(noConsent, deleted));

        assertFalse(profile.isComplete());
        assertTrue(profile.allergies().isEmpty());
    }

    @Test
    @DisplayName("BR-03: PHYSICAL_CONDITION không bao giờ vào hồ sơ lọc món")
    void physicalConditionIsIgnored() {
        DietProfile profile = DietProfile.of(List.of(
                M4Fixtures.hp("PHYSICAL_CONDITION", "Lower back pain"),
                M4Fixtures.hp("FOOD_ALLERGY", "Shellfish")));

        assertEquals(Set.of("shellfish"), profile.allergies());
        assertTrue(profile.preferences().isEmpty());
    }
}
