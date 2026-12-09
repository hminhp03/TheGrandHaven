package com.grandhaven.dto.request;

import com.grandhaven.constant.PaymentMethod;

/**
 * Gói dữ liệu lễ tân gửi để tạo booking vãng lai trực tiếp tại quầy.
 * 
 * Layer: DTO Request
 * Module: 2
 * UC: UC08 (AF08-1)
 * BR: L15
 * @author Phan Hải Minh
 */
public class WalkInBookingRequest {
    private String guestEmail;
    private int packageId;
    private int guestCount = 1;
    private int villaCategoryId;
    private String promoCode;
    private PaymentMethod paymentMethod;
    private String receiptRef;

    public WalkInBookingRequest() {}

    public String getGuestEmail() { return guestEmail; }
    public void setGuestEmail(String guestEmail) { this.guestEmail = guestEmail; }

    public int getPackageId() { return packageId; }
    public void setPackageId(int packageId) { this.packageId = packageId; }

    public int getGuestCount() { return guestCount; }
    public void setGuestCount(int guestCount) { this.guestCount = guestCount; }

    public int getVillaCategoryId() { return villaCategoryId; }
    public void setVillaCategoryId(int villaCategoryId) { this.villaCategoryId = villaCategoryId; }

    public String getPromoCode() { return promoCode; }
    public void setPromoCode(String promoCode) { this.promoCode = promoCode; }

    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(PaymentMethod paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getReceiptRef() { return receiptRef; }
    public void setReceiptRef(String receiptRef) { this.receiptRef = receiptRef; }
}
