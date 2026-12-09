package com.grandhaven.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grandhaven.constant.PaymentOption;
import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * MoneyUtilTest — VND is the only currency: whole-dong rounding, display format, tax/deposit rounding.
 *
 * <p>Layer: Utility test
 * <p>Module: 2, 3, 4, 5, 6 (shared)
 * <p>UC: UC07
 * <p>BR: ADR-M2-004
 *
 * @author TheGrandHaven Team
 */
class MoneyUtilTest {

    @Test
    @DisplayName("round: half up to whole VND, null → 0")
    void roundsToWholeDong() {
        assertEquals(new BigDecimal("2577"), MoneyUtil.round(new BigDecimal("2576.60")));
        assertEquals(new BigDecimal("1288"), MoneyUtil.round(new BigDecimal("1288.30")));
        assertEquals(new BigDecimal("4122561"), MoneyUtil.round(new BigDecimal("4122560.50")));
        assertEquals(BigDecimal.ZERO, MoneyUtil.round(null));
    }

    @Test
    @DisplayName("format: '8,245,120 VNĐ', negative '-85,000 VNĐ', null '0 VNĐ'")
    void formatsWithCurrencyCode() {
        assertEquals("8,245,120 VNĐ", MoneyUtil.format(new BigDecimal("8245120.00")));
        assertEquals("-2,073,310 VNĐ", MoneyUtil.format(new BigDecimal("-2073310")));
        assertEquals("0 VNĐ", MoneyUtil.format(null));
        assertEquals("8,245,120", MoneyUtil.formatNumber(new BigDecimal("8245120.40")));
    }

    @Test
    @DisplayName("PricingPolicy: tax 10% + service 5% on 8,245,120 VNĐ are whole dong")
    void taxAndServiceChargeAreWholeDong() {
        PricingPolicy policy = PricingPolicy.DEFAULT;
        BigDecimal base = new BigDecimal("8245120");
        assertEquals(new BigDecimal("824512"), policy.tax(base));
        assertEquals(new BigDecimal("412256"), policy.serviceCharge(base));
        assertEquals(new BigDecimal("9481888"), policy.withCharges(base));

        // one USD of the old tariff = 25,766 VND: 10% = 2,576.6 → 2,577; 5% = 1,288.3 → 1,288
        BigDecimal odd = new BigDecimal("25766");
        assertEquals(new BigDecimal("2577"), policy.tax(odd));
        assertEquals(new BigDecimal("1288"), policy.serviceCharge(odd));
        assertEquals(new BigDecimal("29631"), policy.withCharges(odd));
    }

    @Test
    @DisplayName("PaymentOption: 50% deposit is rounded to whole VND; full pays the whole total")
    void depositIsWholeDong() {
        BigDecimal total = new BigDecimal("8245121");
        assertEquals(new BigDecimal("4122561"), PaymentOption.DEPOSIT.amountOf(total));
        assertEquals(new BigDecimal("8245121"), PaymentOption.FULL.amountOf(total));
    }
}
