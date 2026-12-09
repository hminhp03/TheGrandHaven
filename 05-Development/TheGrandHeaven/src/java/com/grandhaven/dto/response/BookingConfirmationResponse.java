package com.grandhaven.dto.response;

import com.grandhaven.util.MoneyUtil;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Response DTO cho bước 4 — xác nhận đặt phòng.
 *
 * <p>Layer: DTO Response
 * <p>Module: 2
 * <p>UC: UC07
 * <p>BR: Data BR #8, #14
 *
 * @author Phan Hải Minh
 */
public class BookingConfirmationResponse {
    private int bookingId;
    private String bookingCode;
    private String status;
    private String packageName;
    private String categoryName;
    private String villaNumber;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private int nights;
    private int guestCount;
    private BigDecimal total;
    private String guestName;
    private String guestEmail;
    private long ageSeconds;
    private int adultCount;
    private int childCount;
    private BigDecimal taxAmount = BigDecimal.ZERO;
    private BigDecimal serviceChargeAmount = BigDecimal.ZERO;
    private String cancellationPolicy;
    private BigDecimal paidAmount = BigDecimal.ZERO;
    private String paymentOption;
    private String paymentMethod;
    private String paymentReference;
    private LocalDateTime paidAt;

    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }
    public String getBookingCode() { return bookingCode; }
    public void setBookingCode(String bookingCode) { this.bookingCode = bookingCode; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getPackageName() { return packageName; }
    public void setPackageName(String packageName) { this.packageName = packageName; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public String getVillaNumber() { return villaNumber; }
    public void setVillaNumber(String villaNumber) { this.villaNumber = villaNumber; }
    public LocalDate getCheckIn() { return checkIn; }
    public void setCheckIn(LocalDate checkIn) { this.checkIn = checkIn; }
    public LocalDate getCheckOut() { return checkOut; }
    public void setCheckOut(LocalDate checkOut) { this.checkOut = checkOut; }
    public int getNights() { return nights; }
    public void setNights(int nights) { this.nights = nights; }
    public int getGuestCount() { return guestCount; }
    public void setGuestCount(int guestCount) { this.guestCount = guestCount; }
    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }
    public String getGuestName() { return guestName; }
    public void setGuestName(String guestName) { this.guestName = guestName; }
    public int getAdultCount() { return adultCount; }
    public void setAdultCount(int adultCount) { this.adultCount = adultCount; }
    public int getChildCount() { return childCount; }
    public void setChildCount(int childCount) { this.childCount = childCount; }
    public BigDecimal getTaxAmount() { return taxAmount; }
    public void setTaxAmount(BigDecimal taxAmount) { this.taxAmount = taxAmount; }
    public BigDecimal getServiceChargeAmount() { return serviceChargeAmount; }
    public void setServiceChargeAmount(BigDecimal serviceChargeAmount) { this.serviceChargeAmount = serviceChargeAmount; }
    /** Giá lưu trú trước thuế và phí dịch vụ. */
    public BigDecimal getSubtotal() { return total.subtract(taxAmount).subtract(serviceChargeAmount); }
    public String getCancellationPolicy() { return cancellationPolicy; }
    public void setCancellationPolicy(String cancellationPolicy) { this.cancellationPolicy = cancellationPolicy; }
    /** Giá trung bình mỗi đêm đã gồm thuế và phí dịch vụ. */
    public BigDecimal getAveragePerNight() {
        return nights < 1 ? total : total.divide(BigDecimal.valueOf(nights), MoneyUtil.SCALE, RoundingMode.HALF_UP);
    }
    /** Một nhãn ngày cho mỗi đêm của kỳ lưu trú, định dạng {@code dd/MM/yyyy}. */
    public List<String> getNightLabels() {
        DateTimeFormatter format = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        List<String> labels = new ArrayList<>();
        for (int i = 0; i < nights; i++) {
            labels.add(checkIn.plusDays(i).format(format));
        }
        return labels;
    }
    /** Số giây từ lúc tạo booking, tính theo đồng hồ cơ sở dữ liệu. */
    public long getAgeSeconds() { return ageSeconds; }
    public void setAgeSeconds(long ageSeconds) { this.ageSeconds = ageSeconds; }
    /** Tổng các khoản thanh toán đã hoàn tất của booking này. */
    public BigDecimal getPaidAmount() { return paidAmount; }
    public void setPaidAmount(BigDecimal paidAmount) { this.paidAmount = paidAmount; }
    /** Tổng tiền trừ số đã thanh toán; phần còn phải thu lúc check-in. */
    public BigDecimal getBalanceDue() { return total.subtract(paidAmount); }
    public boolean isPaid() { return paidAmount.signum() > 0; }
    /** {@code Deposit} hoặc {@code Full}; null nếu chưa phát sinh thanh toán. */
    public String getPaymentOption() { return paymentOption; }
    public void setPaymentOption(String paymentOption) { this.paymentOption = paymentOption; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public String getPaymentReference() { return paymentReference; }
    public void setPaymentReference(String paymentReference) { this.paymentReference = paymentReference; }
    public LocalDateTime getPaidAt() { return paidAt; }
    public void setPaidAt(LocalDateTime paidAt) { this.paidAt = paidAt; }
    public String getGuestEmail() { return guestEmail; }
    public void setGuestEmail(String guestEmail) { this.guestEmail = guestEmail; }
}
