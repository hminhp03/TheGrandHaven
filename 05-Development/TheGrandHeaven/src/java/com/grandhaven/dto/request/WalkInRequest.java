package com.grandhaven.dto.request;

import java.util.ArrayList;
import java.util.List;

/**
 * UC08 / AF08-1: tạo booking tại quầy cho khách vãng lai chưa đặt trước và nhận phòng trong ngày.
 *
 * <p>Layer: DTO Request
 * <p>Module: 2
 * <p>UC: UC08
 * <p>BR: Data BR #14
 *
 * @author TheGrandHaven Team
 */
public class WalkInRequest {
    private String guestEmail;
    private int villaCategoryId;
    /** Gói bán kèm villa: Bed and Breakfast hoặc một gói retreat. */
    private int packageId;
    private int nights;
    private String specialRequest;
    private List<String> guestNames = new ArrayList<>();
    /** Booking vãng lai phải thanh toán toàn bộ tại quầy. */
    private com.grandhaven.constant.PaymentOption paymentOption;
    /** Phương thức thu tiền tại quầy: tiền mặt, thẻ hoặc chuyển khoản. */
    private com.grandhaven.constant.PaymentMethod paymentMethod;

    public String getGuestEmail() { return guestEmail; }
    public void setGuestEmail(String guestEmail) { this.guestEmail = guestEmail; }
    public int getVillaCategoryId() { return villaCategoryId; }
    public void setVillaCategoryId(int villaCategoryId) { this.villaCategoryId = villaCategoryId; }
    public int getPackageId() { return packageId; }
    public void setPackageId(int packageId) { this.packageId = packageId; }
    public int getNights() { return nights; }
    public void setNights(int nights) { this.nights = nights; }
    public String getSpecialRequest() { return specialRequest; }
    public void setSpecialRequest(String specialRequest) { this.specialRequest = specialRequest; }
    public List<String> getGuestNames() { return guestNames; }
    public void setGuestNames(List<String> guestNames) { this.guestNames = guestNames; }
    public com.grandhaven.constant.PaymentOption getPaymentOption() { return paymentOption; }
    public void setPaymentOption(com.grandhaven.constant.PaymentOption paymentOption) { this.paymentOption = paymentOption; }
    public com.grandhaven.constant.PaymentMethod getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(com.grandhaven.constant.PaymentMethod paymentMethod) { this.paymentMethod = paymentMethod; }
}
