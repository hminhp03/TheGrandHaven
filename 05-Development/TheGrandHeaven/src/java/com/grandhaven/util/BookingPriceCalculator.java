package com.grandhaven.util;

import com.grandhaven.dto.response.PriceQuote;
import java.math.BigDecimal;

/**
 * Hàm thuần tính giá booking theo gói, không truy cập cơ sở dữ liệu hay trạng thái giao diện.
 *
 * <p>Layer: Utility
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú
 * <p>UC: UC07
 * <p>BR: ADR-M2-004
 * @author Phan Hải Minh
 */
public final class BookingPriceCalculator {

    private BookingPriceCalculator() {
    }

    /**
     * ADR-M2-004: giá được tính theo villa. Giá thuần bằng giá mỗi đêm nhân số đêm hoặc một giá cố định cho toàn kỳ
     * (retreat tuyển chọn); tổng booking cộng thêm thuế và phí dịch vụ. Khách trả 50% hoặc toàn bộ lúc đặt, không áp dụng mã khuyến mãi.
     *
     * @throws IllegalArgumentException nếu giá không hợp lệ hoặc số đêm nằm ngoài giới hạn hỗ trợ
     */
    public static PriceQuote quote(BigDecimal netRate, boolean perStay, int nights, PricingPolicy policy) {
        if (netRate == null || netRate.signum() < 0) {
            throw new IllegalArgumentException("Prices must be valid and non-negative.");
        }
        if (nights < 1) {
            throw new IllegalArgumentException("A stay needs at least one night.");
        }
        BigDecimal subtotal = MoneyUtil.round(perStay ? netRate : netRate.multiply(BigDecimal.valueOf(nights)));
        return new PriceQuote(subtotal, policy.tax(subtotal), policy.serviceCharge(subtotal));
    }
}
