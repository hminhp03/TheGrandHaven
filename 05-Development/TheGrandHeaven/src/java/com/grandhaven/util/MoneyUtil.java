package com.grandhaven.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Single source of truth for money in The Grand Haven: every amount is in Vietnamese dong (VND), the only currency
 * of the system. VND has no minor unit, so amounts are whole numbers.
 *
 * <p>Layer: Utility
 * <p>Module: 2, 3, 4, 5, 6 (shared)
 * <p>UC: Không có
 * <p>BR: Không có
 * @author TheGrandHaven Team
 */
public final class MoneyUtil {

    /** ISO 4217 code shown next to every amount. */
    public static final String CURRENCY_CODE = "VND";

    /** VND has no minor unit. */
    public static final int SCALE = 0;

    private static final String PATTERN = "#,##0";

    private MoneyUtil() {
    }

    /** Rounds to whole dong (half up); {@code null} → {@link BigDecimal#ZERO}. */
    public static BigDecimal round(BigDecimal amount) {
        return amount == null ? BigDecimal.ZERO : amount.setScale(SCALE, RoundingMode.HALF_UP);
    }

    /** {@code 8245120 → "8,245,120"} (no currency code), {@code null → "0"}. */
    public static String formatNumber(BigDecimal amount) {
        DecimalFormat format = new DecimalFormat(PATTERN, DecimalFormatSymbols.getInstance(Locale.US));
        format.setRoundingMode(RoundingMode.HALF_UP);
        return format.format(round(amount));
    }

    /** {@code 8245120 → "8,245,120 VNĐ"}, {@code -85000 → "-85,000 VNĐ"}, {@code null → "0 VNĐ"}. */
    public static String format(BigDecimal amount) {
        return formatNumber(amount) + " VNĐ";
    }
}
