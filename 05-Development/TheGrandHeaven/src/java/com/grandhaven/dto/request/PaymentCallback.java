package com.grandhaven.dto.request;

import java.math.BigDecimal;

/**
 * DTO chứa dữ liệu callback/trả về từ cổng thanh toán để xác minh giao dịch.
 * 
 * Layer: DTO Request
 * Module: 2, 5
 * UC: UC07 (include Process Online Deposit Payment)
 * BR: ADR-M2-003, L3
 * @author Phan Hải Minh
 */
public class PaymentCallback {
    private boolean valid;
    private boolean success;
    private String txnRef;
    private String gatewayRef;
    private BigDecimal amount;

    public PaymentCallback() {}

    public PaymentCallback(boolean valid, boolean success, String txnRef, String gatewayRef, BigDecimal amount) {
        this.valid = valid;
        this.success = success;
        this.txnRef = txnRef;
        this.gatewayRef = gatewayRef;
        this.amount = amount;
    }

    public boolean isValid() { return valid; }
    public void setValid(boolean valid) { this.valid = valid; }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getTxnRef() { return txnRef; }
    public void setTxnRef(String txnRef) { this.txnRef = txnRef; }

    public String getGatewayRef() { return gatewayRef; }
    public void setGatewayRef(String gatewayRef) { this.gatewayRef = gatewayRef; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
}
