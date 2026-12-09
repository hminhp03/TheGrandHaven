package com.grandhaven.dto.response;

import java.math.BigDecimal;

/**
 * Một villa khách đã chọn, tương ứng một dòng trong bảng tóm tắt kỳ lưu trú.
 *
 * <p>Layer: DTO Response
 * <p>Module: 2
 * <p>UC: UC07
 * <p>BR: Data BR #8
 *
 * @author TheGrandHaven Team
 */
public class RoomSelectionResponse {
    private final int villaCategoryId;
    private final String categoryName;
    /** Gói bán kèm villa: Bed and Breakfast hoặc một gói retreat. */
    private final int packageId;
    private final String packageName;
    private final int guestCount;
    private final int childCount;
    private final int nights;
    private final BigDecimal subtotal;
    private final BigDecimal taxAmount;
    private final BigDecimal serviceChargeAmount;
    private final BigDecimal total;
    private final String cancellationPolicy;

    public RoomSelectionResponse(int villaCategoryId, String categoryName, int packageId,
                                 String packageName, int guestCount, int childCount, int nights,
                                 PriceQuote quote, String cancellationPolicy) {
        this.villaCategoryId = villaCategoryId;
        this.categoryName = categoryName;
        this.packageId = packageId;
        this.packageName = packageName;
        this.guestCount = guestCount;
        this.childCount = childCount;
        this.nights = nights;
        this.subtotal = quote.getSubtotal();
        this.taxAmount = quote.getTaxAmount();
        this.serviceChargeAmount = quote.getServiceChargeAmount();
        this.total = quote.getTotal();
        this.cancellationPolicy = cancellationPolicy;
    }

    public int getVillaCategoryId() { return villaCategoryId; }
    public String getCategoryName() { return categoryName; }
    public int getPackageId() { return packageId; }
    public String getPackageName() { return packageName; }
    public int getGuestCount() { return guestCount; }
    public int getChildCount() { return childCount; }
    public int getAdultCount() { return guestCount - childCount; }
    public int getNights() { return nights; }
    /** Giá trước thuế và phí dịch vụ. */
    public BigDecimal getSubtotal() { return subtotal; }
    public BigDecimal getTaxAmount() { return taxAmount; }
    public BigDecimal getServiceChargeAmount() { return serviceChargeAmount; }
    /** Tổng thuế và phí dịch vụ. */
    public BigDecimal getTaxesAndFees() { return taxAmount.add(serviceChargeAmount); }
    /** Tổng số tiền phải trả đã bao gồm thuế và phí dịch vụ. */
    public BigDecimal getTotal() { return total; }

    /** Chính sách hủy của gói; null nếu gói không khai báo chính sách. */
    public String getCancellationPolicy() { return cancellationPolicy; }

    /** Giá trị tham số {@code room} đại diện cho lựa chọn này trong request. */
    public String getToken() {
        return villaCategoryId + ":" + packageId + ":" + guestCount + ":" + childCount;
    }
}
