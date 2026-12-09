package com.grandhaven.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Một khoản thanh toán đã hoàn tất của booking, hiển thị trong màn hình check-in.
 *
 * <p>Layer: DTO Response
 * <p>Module: 2
 * <p>UC: UC08
 * <p>BR: Data BR #14
 *
 * @author Phan Hải Minh
 */
public class PaymentLineDto {
    private String option;
    private String method;
    private BigDecimal amount;
    private String reference;
    private LocalDateTime paidAt;

    public String getOption() { return option; }
    public void setOption(String option) { this.option = option; }
    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }
    public LocalDateTime getPaidAt() { return paidAt; }
    public void setPaidAt(LocalDateTime paidAt) { this.paidAt = paidAt; }

    /** Thời điểm thanh toán dạng "Mon, 21 Feb 2025 (15:24)". */
    public String getPaidLabel() {
        return paidAt == null ? "" : paidAt.format(java.time.format.DateTimeFormatter.ofPattern(
                "EEE, d MMM yyyy (HH:mm)", java.util.Locale.ENGLISH));
    }
}
