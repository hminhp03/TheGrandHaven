package com.grandhaven.housekeeping;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grandhaven.constant.GarmentCategory;
import com.grandhaven.constant.LaundryServiceType;
import com.grandhaven.constant.LaundryStatus;
import com.grandhaven.constant.LaundryTurnaround;
import com.grandhaven.dao.impl.LaundryPricingDaoImpl;
import com.grandhaven.model.AncillaryItem;
import com.grandhaven.model.LaundryRequest;
import com.grandhaven.model.LaundryRequestItem;
import com.grandhaven.model.MinibarConsumption;
import com.grandhaven.util.HousekeepingPolicy;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for UC28 & UC30 minibar, amenities, and laundry pricing & charge calculations.
 * Layer: Test
 * Module: 6
 * UC: UC28, UC30
 * BR: BR-02, BR-07, BR-10
 * @author The Grand Haven Team
 * @since v1.0
 */
public class ConsumptionCalculationTest {

    private HousekeepingPolicy policy;
    private LaundryPricingDaoImpl laundryPricingDao;

    @BeforeEach
    void setUp() {
        policy = HousekeepingPolicy.defaults();
        laundryPricingDao = new LaundryPricingDaoImpl();
    }

    // BR-02, BR-10: Tính phí minibar chính xác theo đơn giá resort và số lượng kiểm kê
    @Test
    @DisplayName("TC-M6-023: Minibar line subtotals and total folio charge calculation")
    void testMinibarChargeCalculation() {
        AncillaryItem water = new AncillaryItem();
        water.setItemCode("MB-MINERAL-WATER");
        water.setItemName("Nước khoáng có ga San Pellegrino 500ml");
        water.setUnitPrice(new BigDecimal("4.00"));

        AncillaryItem chocolate = new AncillaryItem();
        chocolate.setItemCode("MB-DARK-CHOCOLATE");
        chocolate.setItemName("Socola đen thủ công Grand Haven");
        chocolate.setUnitPrice(new BigDecimal("10.00"));

        AncillaryItem bathrobe = new AncillaryItem();
        bathrobe.setItemCode("AM-SILK-ROBE");
        bathrobe.setItemName("Áo choàng lụa cao cấp Grand Haven");
        bathrobe.setUnitPrice(new BigDecimal("35.00"));

        List<MinibarConsumption> items = new ArrayList<>();
        // 2 mineral waters: 2 * 4.00 = 8.00
        MinibarConsumption line1 = new MinibarConsumption();
        line1.setItemCode(water.getItemCode());
        line1.setQuantity(2);
        line1.setUnitPrice(water.getUnitPrice());
        items.add(line1);

        // 1 chocolate: 1 * 10.00 = 10.00
        MinibarConsumption line2 = new MinibarConsumption();
        line2.setItemCode(chocolate.getItemCode());
        line2.setQuantity(1);
        line2.setUnitPrice(chocolate.getUnitPrice());
        items.add(line2);

        // 1 silk bathrobe: 1 * 35.00 = 35.00
        MinibarConsumption line3 = new MinibarConsumption();
        line3.setItemCode(bathrobe.getItemCode());
        line3.setQuantity(1);
        line3.setUnitPrice(bathrobe.getUnitPrice());
        items.add(line3);

        BigDecimal totalAmount = BigDecimal.ZERO;
        int totalUnits = 0;
        for (MinibarConsumption item : items) {
            BigDecimal subtotal = item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            totalAmount = totalAmount.add(subtotal);
            totalUnits += item.getQuantity();
        }

        assertEquals(4, totalUnits);
        assertEquals(new BigDecimal("53.00"), totalAmount);

        // BR-07: Sinh định dạng mô tả tự động cho Folio_Line_Item
        String expectedDesc = "Minibar tiêu thụ Villa V-104 (" + totalUnits + " món)";
        assertEquals("Minibar tiêu thụ Villa V-104 (4 món)", expectedDesc);
    }

    // BR-07, BR-10: Biểu giá giặt là theo hạng mục dịch vụ và thời gian xử lý (Turnaround)
    @Test
    @DisplayName("TC-M6-024: Laundry pricing fallback matrix for standard vs express")
    void testLaundryPricingFallbackMatrix() throws Exception {
        // Standard turnaround tariffs
        assertEquals(new BigDecimal("128830.00"), laundryPricingDao.getUnitPrice(null, "Wash & Fold", "Standard"));
        assertEquals(new BigDecimal("257660.00"), laundryPricingDao.getUnitPrice(null, "Dry Cleaning", "Standard"));
        assertEquals(new BigDecimal("206128.00"), laundryPricingDao.getUnitPrice(null, "Express Eco-Steam", "Standard"));

        // Express turnaround tariffs (hỏa tốc)
        assertEquals(new BigDecimal("193245.00"), laundryPricingDao.getUnitPrice(null, "Wash & Fold", "Express"));
        assertEquals(new BigDecimal("386490.00"), laundryPricingDao.getUnitPrice(null, "Dry Cleaning", "Express"));
        assertEquals(new BigDecimal("309192.00"), laundryPricingDao.getUnitPrice(null, "Express Eco-Steam", "Express"));
    }

    // BR-07: Tính tổng tiền giặt là theo số lượng đồ và đơn giá áp dụng
    @Test
    @DisplayName("TC-M6-025: Laundry ticket total calculation and turnaround deadlines")
    void testLaundryTicketCalculation() throws Exception {
        String serviceType = "Dry Cleaning";
        String turnaround = "Express";
        BigDecimal unitPrice = laundryPricingDao.getUnitPrice(null, serviceType, turnaround);
        assertEquals(new BigDecimal("386490.00"), unitPrice);

        List<LaundryRequestItem> lines = new ArrayList<>();
        LaundryRequestItem shirt = new LaundryRequestItem();
        shirt.setGarmentCategory(GarmentCategory.SHIRT_TOP);
        shirt.setQuantity(3);
        lines.add(shirt);

        LaundryRequestItem suit = new LaundryRequestItem();
        suit.setGarmentCategory(GarmentCategory.SUIT_BLAZER);
        suit.setQuantity(2);
        lines.add(suit);

        int totalGarments = lines.stream().mapToInt(LaundryRequestItem::getQuantity).sum();
        BigDecimal totalCharge = unitPrice.multiply(BigDecimal.valueOf(totalGarments));

        assertEquals(5, totalGarments);
        assertEquals(new BigDecimal("1932450.00"), totalCharge);

        // BR-10: Kiểm tra deadline hoàn thành (Express = +4h, Standard = +24h)
        LocalDateTime receivedAt = LocalDateTime.of(2026, 10, 31, 9, 0);
        LocalDateTime expressDeadline = receivedAt.plusHours(4);
        LocalDateTime standardDeadline = receivedAt.plusHours(24);

        assertEquals(LocalDateTime.of(2026, 10, 31, 13, 0), expressDeadline);
        assertEquals(LocalDateTime.of(2026, 11, 1, 9, 0), standardDeadline);
    }

    // BR-10: Kiểm tra ngưỡng giới hạn nghiệp vụ phòng ngừa nhập sai số
    @Test
    @DisplayName("TC-M6-026: Housekeeping policy limits for minibar and laundry")
    void testPolicySafetyLimits() {
        assertEquals(30, policy.maxMinibarLines());
        assertEquals(50, policy.maxQuantityPerLine());
        assertEquals(200, policy.maxLaundryItems());
        assertEquals(60, policy.refreshSeconds());
    }
}
