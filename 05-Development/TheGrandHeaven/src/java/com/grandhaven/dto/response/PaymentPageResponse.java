package com.grandhaven.dto.response;

import com.grandhaven.constant.PaymentOption;

import java.math.BigDecimal;
import java.util.List;

/**
 * Dữ liệu bước thanh toán: booking chưa trả, hai lựa chọn số tiền và thời gian còn lại để thanh toán.
 *
 * <p>Layer: DTO Response
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú
 * <p>UC: UC07
 * <p>BR: Không có
 *
 * @author TheGrandHaven Team
 */
public class PaymentPageResponse {

    private final List<BookingConfirmationResponse> bookings;
    private final BigDecimal total;
    private final BigDecimal depositAmount;
    private final BigDecimal balanceAfterDeposit;
    private final long secondsLeft;
    private final BigDecimal subtotal;
    private final BigDecimal taxAmount;
    private final BigDecimal serviceChargeAmount;
    private final String taxLabel;
    private final String serviceChargeLabel;

    public PaymentPageResponse(List<BookingConfirmationResponse> bookings, int holdMinutes,
                               String taxLabel, String serviceChargeLabel) {
        this.taxLabel = taxLabel;
        this.serviceChargeLabel = serviceChargeLabel;
        this.subtotal = bookings.stream().map(BookingConfirmationResponse::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.taxAmount = bookings.stream().map(BookingConfirmationResponse::getTaxAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.serviceChargeAmount = bookings.stream().map(BookingConfirmationResponse::getServiceChargeAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.bookings = bookings;
        long oldest = bookings.stream().mapToLong(BookingConfirmationResponse::getAgeSeconds).max().orElse(0);
        this.secondsLeft = Math.max(0, holdMinutes * 60L - oldest);
        this.total = bookings.stream().map(BookingConfirmationResponse::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.depositAmount = bookings.stream().map(b -> PaymentOption.DEPOSIT.amountOf(b.getTotal()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.balanceAfterDeposit = total.subtract(depositAmount);
    }

    public List<BookingConfirmationResponse> getBookings() { return bookings; }
    /** Tổng giá mọi booking, đã gồm thuế và phí dịch vụ. */
    public BigDecimal getTotal() { return total; }
    /** Số tiền phải trả ngay khi chọn phương án cọc 50%. */
    public BigDecimal getDepositAmount() { return depositAmount; }
    /** Số dư sẽ được thu tại quầy lúc check-in nếu chọn cọc 50%. */
    public BigDecimal getBalanceAfterDeposit() { return balanceAfterDeposit; }
    public BigDecimal getSubtotal() { return subtotal; }
    public BigDecimal getTaxAmount() { return taxAmount; }
    public BigDecimal getServiceChargeAmount() { return serviceChargeAmount; }
    /** Thuế suất dạng chuỗi, ví dụ {@code 10}. */
    public String getTaxLabel() { return taxLabel; }
    public String getServiceChargeLabel() { return serviceChargeLabel; }
    /** Số giây còn để thanh toán theo đồng hồ cơ sở dữ liệu, không bao giờ âm. */
    public long getSecondsLeft() { return secondsLeft; }
    /** Số phút nguyên còn lại, làm tròn lên để không hiển thị 0 khi vẫn còn thời gian. */
    public long getMinutesLeft() { return (secondsLeft + 59) / 60; }
}
