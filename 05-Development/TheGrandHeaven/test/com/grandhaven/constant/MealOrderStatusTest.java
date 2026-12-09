package com.grandhaven.constant;

import static com.grandhaven.constant.MealOrderStatus.CANCELLED;
import static com.grandhaven.constant.MealOrderStatus.DELIVERED;
import static com.grandhaven.constant.MealOrderStatus.RETURNED;
import static com.grandhaven.constant.MealOrderStatus.ORDERED;
import static com.grandhaven.constant.MealOrderStatus.PENDING_PAYMENT;
import static com.grandhaven.constant.MealOrderStatus.PREPARING;
import static com.grandhaven.constant.MealOrderStatus.READY_FOR_DELIVERY;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * MealOrderStatusTest — TC-UNIT-007 (GRANDHAVEN-M4-TDD-002).
 *
 * <p>Oracle: spec GRANDHAVEN-M4-IMP-002 §6.4. Kỹ thuật: State Transition, bảng đầy đủ 6 × 6.
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 */
class MealOrderStatusTest {

    /** Chuyển tiếp HỢP LỆ theo §6.4 — mọi cặp khác phải false. */
    private static final Map<MealOrderStatus, Set<MealOrderStatus>> VALID = Map.of(
            PENDING_PAYMENT, EnumSet.of(ORDERED, CANCELLED),
            ORDERED, EnumSet.of(PREPARING, CANCELLED),
            PREPARING, EnumSet.of(READY_FOR_DELIVERY),
            READY_FOR_DELIVERY, EnumSet.of(DELIVERED),
            DELIVERED, EnumSet.of(RETURNED),
            CANCELLED, EnumSet.noneOf(MealOrderStatus.class),
            RETURNED, EnumSet.noneOf(MealOrderStatus.class));

    @Test
    @DisplayName("TC-UNIT-007: bảng chuyển tiếp 7 × 7 khớp §6.4 (v1.6: Delivered → Returned)")
    void transitionTableMatchesSpec() {
        for (MealOrderStatus from : MealOrderStatus.values()) {
            for (MealOrderStatus to : MealOrderStatus.values()) {
                boolean isValidExpected = VALID.get(from).contains(to);
                assertEquals(isValidExpected, from.canTransitionTo(to), from + " -> " + to);
            }
        }
    }

    @Test
    @DisplayName("TC-UNIT-007: chuyển sang null luôn false")
    void transitionToNullIsRejected() {
        for (MealOrderStatus from : MealOrderStatus.values()) {
            assertFalse(from.canTransitionTo(null));
        }
    }

    @Test
    @DisplayName("TC-UNIT-007: fromDbValue không phân biệt hoa thường, giữ dấu cách")
    void fromDbValueIsCaseInsensitive() {
        assertEquals(READY_FOR_DELIVERY, MealOrderStatus.fromDbValue("Ready for Delivery"));
        assertEquals(READY_FOR_DELIVERY, MealOrderStatus.fromDbValue("ready for delivery"));
        assertEquals(PENDING_PAYMENT, MealOrderStatus.fromDbValue("Pending Payment"));
    }

    @Test
    @DisplayName("TC-UNIT-007: trạng thái Figma 'Accepted' (L4) và null bị từ chối")
    void fromDbValueRejectsUnknown() {
        assertThrows(IllegalArgumentException.class, () -> MealOrderStatus.fromDbValue("Accepted"));
        assertThrows(IllegalArgumentException.class, () -> MealOrderStatus.fromDbValue(null));
    }

    @Test
    @DisplayName("TC-UNIT-007: toDbValue giữ đúng chuỗi DB có dấu cách")
    void toDbValueMatchesDatabase() {
        assertEquals("Ready for Delivery", READY_FOR_DELIVERY.toDbValue());
        assertEquals("Pending Payment", PENDING_PAYMENT.toDbValue());
    }
}
