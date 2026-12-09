package com.grandhaven.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Tax and service charge added on top of the base stay price. Both percentages apply to the base amount.
 * Every price a guest sees is the base price plus these two charges.
 *
 * <p>Layer: Utility
 * <p>Module: 2
 * <p>UC: UC07
 * <p>BR: ADR-M2-004
 * @author TheGrandHaven Team
 */
public final class PricingPolicy {

    /** Used when pricing_rule has no active row for a charge. */
    public static final PricingPolicy DEFAULT =
            new PricingPolicy(new BigDecimal("10"), new BigDecimal("5"));

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final BigDecimal taxPercent;
    private final BigDecimal serviceChargePercent;

    public PricingPolicy(BigDecimal taxPercent, BigDecimal serviceChargePercent) {
        this.taxPercent = taxPercent;
        this.serviceChargePercent = serviceChargePercent;
    }

    public BigDecimal getTaxPercent() { return taxPercent; }
    public BigDecimal getServiceChargePercent() { return serviceChargePercent; }

    /** Tax percentage for display, e.g. "10" or "7.5". */
    public String getTaxLabel() { return label(taxPercent); }

    /** Service charge percentage for display, e.g. "5". */
    public String getServiceChargeLabel() { return label(serviceChargePercent); }

    private static String label(BigDecimal percent) {
        BigDecimal trimmed = percent.stripTrailingZeros();
        return (trimmed.scale() < 0 ? trimmed.setScale(0) : trimmed).toPlainString();
    }

    /** Tax on a base amount, rounded to whole VND. */
    public BigDecimal tax(BigDecimal base) {
        return percentOf(base, taxPercent);
    }

    /** Service charge on a base amount, rounded to whole VND. */
    public BigDecimal serviceCharge(BigDecimal base) {
        return percentOf(base, serviceChargePercent);
    }

    /** Base amount plus tax and service charge: the price shown to guests. */
    // Đọc hiểu: Cộng giá gốc, thuế và phí dịch vụ; hai khoản phụ thu đều tính trên giá gốc.
    public BigDecimal withCharges(BigDecimal base) {
        BigDecimal scaled = MoneyUtil.round(base);
        return scaled.add(tax(scaled)).add(serviceCharge(scaled));
    }

    private static BigDecimal percentOf(BigDecimal base, BigDecimal percent) {
        return base.multiply(percent).divide(HUNDRED, MoneyUtil.SCALE, RoundingMode.HALF_UP);
    }
}
