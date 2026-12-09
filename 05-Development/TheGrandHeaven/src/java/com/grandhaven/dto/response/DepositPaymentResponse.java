package com.grandhaven.dto.response;

import java.time.LocalDateTime;

/**
 * Kết quả trả về khi khởi tạo chuyển hướng thanh toán tiền cọc.
 * 
 * Layer: DTO Response
 * Module: 2
 * UC: UC07 (Step 5)
 * BR: L3, ADR-M2-003
 * @author Phan Hải Minh
 */
public class DepositPaymentResponse {
    private String paymentUrl;
    private LocalDateTime holdExpiresAt;
    private int bookingId;
    private String bookingCode;

    public DepositPaymentResponse() {}

    public DepositPaymentResponse(String paymentUrl, LocalDateTime holdExpiresAt, int bookingId, String bookingCode) {
        this.paymentUrl = paymentUrl;
        this.holdExpiresAt = holdExpiresAt;
        this.bookingId = bookingId;
        this.bookingCode = bookingCode;
    }

    public String getPaymentUrl() { return paymentUrl; }
    public void setPaymentUrl(String paymentUrl) { this.paymentUrl = paymentUrl; }

    public LocalDateTime getHoldExpiresAt() { return holdExpiresAt; }
    public void setHoldExpiresAt(LocalDateTime holdExpiresAt) { this.holdExpiresAt = holdExpiresAt; }

    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }

    public String getBookingCode() { return bookingCode; }
    public void setBookingCode(String bookingCode) { this.bookingCode = bookingCode; }
}
