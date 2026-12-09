package com.grandhaven.constant;

import com.grandhaven.util.MoneyUtil;
import java.math.BigDecimal;

/**
 * Quy định phần tổng giá booking mà khách thanh toán ngay trong lúc đặt.
 *
 * <p>Layer: Constant
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú
 * <p>UC: UC07
 * <p>BR: Không có
 *
 * @author TheGrandHaven Team
 */
public enum PaymentOption {
    /** Thanh toán 50% trước; số còn lại thu tại quầy lúc check-in. */
    DEPOSIT("Deposit", new BigDecimal("0.50")),
    /** Thanh toán toàn bộ tổng giá ngay khi đặt. */
    FULL("Full", BigDecimal.ONE),
    /** Số tiền còn nợ sau khi đặt cọc; chỉ lễ tân thu khoản dư này khi khách check-in. */
    BALANCE("Balance", BigDecimal.ONE);

    private final String dbValue;
    private final BigDecimal share;

    PaymentOption(String dbValue, BigDecimal share) {
        this.dbValue = dbValue;
        this.share = share;
    }

    /** Giá trị lưu trong {@code booking_payment.payment_option}. */
    public String toDbValue() {
        return dbValue;
    }

    /** Phần của {@code total} phải thanh toán ngay, làm tròn theo đơn vị VND. */
    public BigDecimal amountOf(BigDecimal total) {
        return MoneyUtil.round(total.multiply(share));
    }

    /** Phân tích lựa chọn form trực tuyến ({@code DEPOSIT}/{@code FULL}); trả null nếu lạ hoặc chỉ dùng tại quầy. */
    public static PaymentOption fromParameter(String value) {
        if (value == null) {
            return null;
        }
        for (PaymentOption option : values()) {
            if (option != BALANCE && option.name().equalsIgnoreCase(value.trim())) {
                return option;
            }
        }
        return null;
    }
}
