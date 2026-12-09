package com.grandhaven.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Dữ liệu một booking trên màn hình "Đặt chỗ của tôi" (UC10).
 *
 * <p>Layer: DTO Response
 * <p>Module: 2
 * <p>UC: UC10
 * <p>BR: Không có
 *
 * @author Phan Hải Minh
 */
public class MyBookingCardDto {
    private int bookingId;
    private String bookingCode;
    private String packageName;
    private String categoryName;
    private String villaNumber;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private int nights;
    private int guestCount;
    private String status;
    private BigDecimal total;
    private String guestDetails;
    private String specialRequest;
    private LocalDateTime createdAt;
    private BigDecimal paidAmount = BigDecimal.ZERO;
    private List<PaymentLineDto> payments = new ArrayList<>();
    private int holdMinutesLeft;
    private long ageSeconds;
    private long holdSecondsLeft;

    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }
    public String getBookingCode() { return bookingCode; }
    public void setBookingCode(String bookingCode) { this.bookingCode = bookingCode; }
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
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }
    public String getGuestDetails() { return guestDetails; }
    public void setGuestDetails(String guestDetails) { this.guestDetails = guestDetails; }
    public String getSpecialRequest() { return specialRequest; }
    public void setSpecialRequest(String specialRequest) { this.specialRequest = specialRequest; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public BigDecimal getPaidAmount() { return paidAmount; }
    public void setPaidAmount(BigDecimal paidAmount) { this.paidAmount = paidAmount; }
    /** Các khoản thanh toán đã hoàn tất, sắp xếp từ cũ đến mới. */
    public List<PaymentLineDto> getPayments() { return payments; }
    public void setPayments(List<PaymentLineDto> payments) { this.payments = payments; }
    /** Số phút còn lại để thanh toán booking Pending trước khi trả lại suất villa. */
    public int getHoldMinutesLeft() { return holdMinutesLeft; }
    public void setHoldMinutesLeft(int holdMinutesLeft) { this.holdMinutesLeft = holdMinutesLeft; }
    /** Số giây từ khi tạo booking, tính theo đồng hồ cơ sở dữ liệu. */
    public long getAgeSeconds() { return ageSeconds; }
    public void setAgeSeconds(long ageSeconds) { this.ageSeconds = ageSeconds; }
    /** Số giây còn để thanh toán trước khi booking chưa trả tiền được giải phóng; bằng 0 nếu không chờ thanh toán. */
    public long getHoldSecondsLeft() { return holdSecondsLeft; }
    public void setHoldSecondsLeft(long holdSecondsLeft) { this.holdSecondsLeft = holdSecondsLeft; }

    /** Số dư còn phải trả cho kỳ lưu trú, thu tại quầy sau khi khách đặt cọc. */
    public BigDecimal getBalanceDue() {
        if (total == null || "Cancelled".equals(status)) {
            return BigDecimal.ZERO;
        }
        BigDecimal open = total.subtract(paidAmount);
        return open.signum() > 0 ? open : BigDecimal.ZERO;
    }

    /** Khách được hủy khi kỳ lưu trú chưa bắt đầu: trạng thái Pending/Confirmed, không bao gồm sau check-in. */
    public boolean isCancellable() {
        return "Pending".equals(status) || "Confirmed".equals(status);
    }

    /** Booking kết thúc mà khách không lưu trú do bị hủy hoặc được xác nhận no-show. */
    public boolean isReleased() {
        return "Cancelled".equals(status) || "No-Show".equals(status);
    }

    /** Nhóm trạng thái dùng làm tab: đang ở, chờ thanh toán, sắp tới, đã qua hoặc đã hủy. */
    public String getGroup() {
        switch (status == null ? "" : status) {
            case "Checked-In": return "staying";
            case "Pending": return "pending";
            case "Cancelled": case "No-Show": return "cancelled";
            case "Confirmed": return checkOut != null && checkOut.isBefore(LocalDate.now()) ? "past" : "upcoming";
            default: return "past";
        }
    }

    /** Trạng thái thanh toán dạng chữ: chờ trả, đã cọc, đã trả đủ hoặc giữ tiền cọc khi hủy. */
    public String getPaymentState() {
        if (isReleased()) {
            return paidAmount != null && paidAmount.signum() > 0 ? "Non-refundable" : "No payment taken";
        }
        if (paidAmount == null || paidAmount.signum() == 0) {
            return "Awaiting payment";
        }
        return total != null && paidAmount.compareTo(total) >= 0 ? "Paid in full" : "Deposit paid";
    }

    /** Tên khách lưu trú lấy từ form booking, bỏ danh xưng và giữ thông tin nhóm tuổi. */
    public List<String> getGuestNames() {
        List<String> names = new ArrayList<>();
        if (guestDetails == null) {
            return names;
        }
        for (String line : guestDetails.split("\\R")) {
            String trimmed = line.trim();
            if (trimmed.matches("(?i)Guest \\d+:.*")) {
                String name = trimmed.substring(trimmed.indexOf(':') + 1).trim()
                        .replaceAll("(?i)\\s*\\((adult|child)\\)\\s*$", "")
                        .replaceFirst("^(?i)(Mr|Ms|Mrs|Miss|Mx|Dr|Prof)\\.?\\s+", "").trim();
                if (!name.isEmpty() && !"-".equals(name)) {
                    names.add(name);
                }
            }
        }
        return names;
    }

    /** Tên và liên hệ của người đặt lấy từ dòng thông tin đầu tiên trong form. */
    public String getBookerLine() {
        if (guestDetails == null) {
            return null;
        }
        for (String line : guestDetails.split("\\R")) {
            if (line.trim().startsWith("Booker:")) {
                return line.trim().substring(7).trim();
            }
        }
        return null;
    }

    private static final java.time.format.DateTimeFormatter WEEKDAY =
            java.time.format.DateTimeFormatter.ofPattern("EEE", java.util.Locale.ENGLISH);
    private static final java.time.format.DateTimeFormatter DAY_MONTH =
            java.time.format.DateTimeFormatter.ofPattern("d MMM", java.util.Locale.ENGLISH);

    /** Nhãn thứ, ví dụ "Thu", dùng trong khối ngày của danh sách. */
    public String getCheckInWeekday() { return checkIn == null ? "" : checkIn.format(WEEKDAY); }
    /** Ngày dạng rút gọn, ví dụ "24 Oct". */
    public String getCheckInDayMonth() { return checkIn == null ? "" : checkIn.format(DAY_MONTH); }
    public String getCheckInYear() { return checkIn == null ? "" : String.valueOf(checkIn.getYear()); }
    public String getCheckOutDayMonth() { return checkOut == null ? "" : checkOut.format(DAY_MONTH); }
}
