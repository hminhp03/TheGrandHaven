package com.grandhaven.dto.request;

import com.grandhaven.constant.PaymentMethod;
import com.grandhaven.constant.PaymentOption;

/**
 * Khoản tiền lễ tân thu tại quầy: tiền cọc, toàn bộ tiền booking vãng lai hoặc số dư khi check-in.
 *
 * <p>Layer: DTO Request
 * <p>Module: 2
 * <p>UC: UC08 (AF08-1, EF08-2)
 * <p>BR: Data BR #14
 *
 * @author Phan Hải Minh
 */
public class DeskPaymentRequest {
    private int bookingId;
    private PaymentOption option;
    private PaymentMethod method;

    public DeskPaymentRequest() {
    }

    public DeskPaymentRequest(int bookingId, PaymentOption option, PaymentMethod method) {
        this.bookingId = bookingId;
        this.option = option;
        this.method = method;
    }

    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }
    public PaymentOption getOption() { return option; }
    public void setOption(PaymentOption option) { this.option = option; }
    public PaymentMethod getMethod() { return method; }
    public void setMethod(PaymentMethod method) { this.method = method; }
}
