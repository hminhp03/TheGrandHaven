package com.grandhaven.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Thực thể ánh xạ bảng {@code booking_payment}; mỗi bản ghi đại diện một lần thanh toán của booking.
 *
 * <p>Layer: Model
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú
 * <p>UC: UC07
 * <p>BR: Không có
 *
 * @author TheGrandHaven Team
 */
public class BookingPayment {

    private int bookingPaymentId;           // booking_payment_id (PK)
    private int bookingId;                  // booking_id (FK → booking)
    private String paymentOption;           // payment_option: Deposit | Full
    private String paymentMethod;           // payment_method: Credit Card | Bank Transfer
    private BigDecimal amount;              // amount
    private String paymentStatus;           // payment_status: Completed | Failed
    private String transactionRef;          // transaction_ref
    private String failureReason;           // failure_reason
    private LocalDateTime paidAt;           // paid_at
    private LocalDateTime createdAt;        // created_at

    public BookingPayment() {}

    public int getBookingPaymentId() { return bookingPaymentId; }
    public void setBookingPaymentId(int bookingPaymentId) { this.bookingPaymentId = bookingPaymentId; }
    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }
    public String getPaymentOption() { return paymentOption; }
    public void setPaymentOption(String paymentOption) { this.paymentOption = paymentOption; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }
    public String getTransactionRef() { return transactionRef; }
    public void setTransactionRef(String transactionRef) { this.transactionRef = transactionRef; }
    public String getFailureReason() { return failureReason; }
    public void setFailureReason(String failureReason) { this.failureReason = failureReason; }
    public LocalDateTime getPaidAt() { return paidAt; }
    public void setPaidAt(LocalDateTime paidAt) { this.paidAt = paidAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
