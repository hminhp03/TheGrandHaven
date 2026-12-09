package com.grandhaven.service.impl;

import static com.grandhaven.service.impl.FnbScenario.JANE;
import static com.grandhaven.service.impl.FnbScenario.JANE_ACCOUNT;
import static com.grandhaven.service.impl.FnbScenario.TODAY;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grandhaven.constant.MealTime;
import com.grandhaven.dto.request.ExtraFbOrderRequest;
import com.grandhaven.dto.request.OrderItemLine;
import com.grandhaven.dto.response.ExtraFbOrderResponse;
import com.grandhaven.dto.response.FilteredMenuResponse;
import com.grandhaven.dto.response.MenuItemDto;
import com.grandhaven.exception.BusinessException;
import com.grandhaven.model.ExtraFbOrder;
import com.grandhaven.model.FolioLineItem;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * ExtraFbServiceImplTest — UC19 gọi món thêm, cộng vào phòng (GRANDHAVEN-M4-TDD-002 v1.3, TC-SVC-02x).
 *
 * <p>Oracle: UC19 (tài liệu chung: "Charges are added to their villa folio"), BR-07, ADR-M4-002, ADR-M4-004.
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.3
 */
class ExtraFbServiceImplTest {

    private static ExtraFbOrderRequest request(LocalDate date, MealTime serveWith, int... idQty) {
        List<OrderItemLine> lines = new ArrayList<>();
        for (int i = 0; i < idQty.length; i += 2) {
            lines.add(new OrderItemLine(idQty[i], idQty[i + 1]));
        }
        return new ExtraFbOrderRequest(date, serveWith, lines);
    }

    private static String code(Runnable action) {
        return assertThrows(BusinessException.class, action::run).getErrorCode();
    }

    @Test
    @DisplayName("TC-SVC-020 UC19: thực đơn à-la-carte KHÔNG lọc theo hồ sơ (UC19 không yêu cầu) và có nhãn Contains")
    void alacarteMenuNotFiltered() {
        FnbScenario s = FnbScenario.create();
        FilteredMenuResponse menu = s.extraService().getAlacarteMenu(JANE);
        List<String> names = new ArrayList<>();
        String prawnContains = null;
        for (MenuItemDto item : menu.getItems()) {
            names.add(item.getItemName());
            if (item.getItemName().startsWith("Grilled prawn")) {
                prawnContains = item.getContainsLabel();
            }
        }
        assertTrue(names.contains("Grilled prawn skewers"));   // Jane dị ứng Shellfish vẫn thấy — tự xem "Contains"
        assertTrue(!names.contains("Tea or coffee"));           // hết hàng thì ẩn
        assertEquals("shellfish", prawnContains);
        assertEquals(List.of("Beverages", "Reef & fire", "Sides", "Sweet"), menu.getCategories());
    }

    @Test
    @DisplayName("TC-SVC-021 UC19/ADR-M4-002: đơn + món + dòng phí folio + 2 audit trong MỘT transaction; giá từ DB")
    void placeOrderChargesVilla() {
        FnbScenario s = FnbScenario.create();
        ExtraFbOrderResponse response = s.extraService().placeOrder(JANE, JANE_ACCOUNT,
                request(TODAY, MealTime.DINNER, 31, 2, 32, 1));

        assertEquals(new BigDecimal("29"), response.getTotalAmount());
        assertEquals("29 VNĐ", response.getTotalLabel());
        ExtraFbOrder order = s.store.extraOrders.get(response.getExtraFbOrderId());
        assertEquals("Ordered", order.getOrderStatus());
        assertEquals("ROOM", order.getPaymentMode());
        assertEquals(TODAY.atTime(18, 30), order.getOrderTime());
        FolioLineItem charge = s.store.folioLines.get(0);
        assertEquals(9, charge.getFolioId());
        assertEquals(new BigDecimal("29"), charge.getAmount());
        assertEquals("Extra F&B (Room Charge)", charge.getChargeType());
        assertEquals("M4", charge.getSourceModule());
        assertTrue(charge.getDescription().startsWith("EX-" + order.getExtraFbOrderId()));
        assertEquals(2, s.store.audits.size());
        assertEquals(1, s.store.commits);
    }

    @Test
    @DisplayName("TC-SVC-022 M4-006: folio không Open → rollback, không có đơn nào được tạo")
    void noOpenFolioRollsBack() {
        FnbScenario s = FnbScenario.create();
        s.store.openFolioByRoomBooking.clear();
        assertEquals("M4-006", code(() -> s.extraService().placeOrder(JANE, JANE_ACCOUNT,
                request(TODAY, MealTime.DINNER, 31, 1))));
        assertTrue(s.store.extraOrders.isEmpty());
        assertTrue(s.store.folioLines.isEmpty());
        assertEquals(1, s.store.rollbacks);
    }

    @Test
    @DisplayName("TC-SVC-023 M4-001/M4-005/M4-002/M4-003: món không phải à-la-carte, hết hàng, giờ đã qua, ngoài kỳ lưu trú")
    void validation() {
        FnbScenario s = FnbScenario.create();
        assertEquals("M4-001", code(() -> s.extraService().placeOrder(JANE, JANE_ACCOUNT, request(TODAY, MealTime.DINNER, 21, 1))));
        assertEquals("M4-001", code(() -> s.extraService().placeOrder(JANE, JANE_ACCOUNT, request(TODAY, MealTime.DINNER))));
        assertEquals("M4-001", code(() -> s.extraService().placeOrder(JANE, JANE_ACCOUNT, request(TODAY, MealTime.DINNER, 31, 11))));
        assertEquals("M4-005", code(() -> s.extraService().placeOrder(JANE, JANE_ACCOUNT, request(TODAY, MealTime.DINNER, 35, 1))));
        assertEquals("M4-002", code(() -> s.extraService().placeOrder(JANE, JANE_ACCOUNT, request(TODAY, MealTime.BREAKFAST, 31, 1))));
        assertEquals("M4-003", code(() -> s.extraService().placeOrder(JANE, JANE_ACCOUNT, request(TODAY.plusDays(9), MealTime.DINNER, 31, 1))));
        // Ngày check-out (TODAY+4) là ngày trả phòng: không gọi thêm được
        assertEquals("M4-003", code(() -> s.extraService().placeOrder(JANE, JANE_ACCOUNT, request(TODAY.plusDays(4), MealTime.DINNER, 31, 1))));
        assertTrue(s.store.extraOrders.isEmpty());
    }
}
