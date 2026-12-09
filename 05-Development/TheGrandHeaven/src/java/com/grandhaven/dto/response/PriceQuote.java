package com.grandhaven.dto.response;

import java.math.BigDecimal;

/**
 * Bảng phân rã giá bất biến của một villa: giá thuần theo gói, thuế và phí dịch vụ.
 *
 * <p>Layer: DTO Response
 * <p>Module: 2
 * <p>UC: UC07
 * <p>BR: ADR-M2-004
 *
 * @author Phan Hải Minh
 */
public class PriceQuote {
    private final BigDecimal subtotal;
    private final BigDecimal taxAmount;
    private final BigDecimal serviceChargeAmount;
    private final BigDecimal total;

    public PriceQuote(BigDecimal subtotal, BigDecimal taxAmount, BigDecimal serviceChargeAmount) {
        this.subtotal = subtotal;
        this.taxAmount = taxAmount;
        this.serviceChargeAmount = serviceChargeAmount;
        this.total = subtotal.add(taxAmount).add(serviceChargeAmount);
    }

    /** Giá gói cho kỳ lưu trú trước thuế và phí dịch vụ. */
    public BigDecimal getSubtotal() { return subtotal; }
    public BigDecimal getTaxAmount() { return taxAmount; }
    public BigDecimal getServiceChargeAmount() { return serviceChargeAmount; }
    /** Tổng thuế và phí dịch vụ, hiển thị dưới mục "thuế và phí đã gồm". */
    public BigDecimal getTaxesAndFees() { return taxAmount.add(serviceChargeAmount); }
    /** Tổng khách phải trả, bằng giá thuần cộng thuế và phí dịch vụ. */
    public BigDecimal getTotal() { return total; }
}
