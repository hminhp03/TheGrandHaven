package com.grandhaven.dto.response;

import com.grandhaven.constant.ArrivalReadiness;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Một booking dự kiến đến trong UC08; đồng thời cung cấp dữ liệu đầu trang chi tiết khách đến.
 *
 * <p>Layer: DTO Response
 * <p>Module: 2
 * <p>UC: UC08
 * <p>BR: BR-06, BR-11
 *
 * @author Phan Hải Minh
 */
public class ArrivalRowResponse {
    private int bookingId;
    private int roomBookingId;
    private String bookingCode;
    private String status;
    private String bookerName;
    private String bookerEmail;
    private String packageName;
    private int villaCategoryId;
    private String categoryName;
    private int villaId;
    private String villaNumber;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private int guestCount;
    private int declaredCount;
    private String guestDetails;
    private String specialRequest;
    private BigDecimal totalCost = BigDecimal.ZERO;
    private BigDecimal paidAmount = BigDecimal.ZERO;
    private ArrivalReadiness readiness;
    private boolean villaAvailable;
    private boolean earlyArrival;
    private int waitlistPosition;
    private LocalDateTime createdAt;

    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }
    public int getRoomBookingId() { return roomBookingId; }
    public void setRoomBookingId(int roomBookingId) { this.roomBookingId = roomBookingId; }
    public String getBookingCode() { return bookingCode; }
    public void setBookingCode(String bookingCode) { this.bookingCode = bookingCode; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getBookerName() { return bookerName; }
    public void setBookerName(String bookerName) { this.bookerName = bookerName; }
    public String getBookerEmail() { return bookerEmail; }
    public void setBookerEmail(String bookerEmail) { this.bookerEmail = bookerEmail; }
    public String getPackageName() { return packageName; }
    public void setPackageName(String packageName) { this.packageName = packageName; }
    public int getVillaCategoryId() { return villaCategoryId; }
    public void setVillaCategoryId(int villaCategoryId) { this.villaCategoryId = villaCategoryId; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public int getVillaId() { return villaId; }
    public void setVillaId(int villaId) { this.villaId = villaId; }
    public String getVillaNumber() { return villaNumber; }
    public void setVillaNumber(String villaNumber) { this.villaNumber = villaNumber; }
    public LocalDate getCheckIn() { return checkIn; }
    public void setCheckIn(LocalDate checkIn) { this.checkIn = checkIn; }
    public LocalDate getCheckOut() { return checkOut; }
    public void setCheckOut(LocalDate checkOut) { this.checkOut = checkOut; }
    public int getGuestCount() { return guestCount; }
    public void setGuestCount(int guestCount) { this.guestCount = guestCount; }
    public int getDeclaredCount() { return declaredCount; }
    public void setDeclaredCount(int declaredCount) { this.declaredCount = declaredCount; }
    public String getGuestDetails() { return guestDetails; }
    public void setGuestDetails(String guestDetails) { this.guestDetails = guestDetails; }
    public String getSpecialRequest() { return specialRequest; }
    public void setSpecialRequest(String specialRequest) { this.specialRequest = specialRequest; }
    public BigDecimal getTotalCost() { return totalCost; }
    public void setTotalCost(BigDecimal totalCost) { this.totalCost = totalCost; }
    public BigDecimal getPaidAmount() { return paidAmount; }
    public void setPaidAmount(BigDecimal paidAmount) { this.paidAmount = paidAmount; }
    public ArrivalReadiness getReadiness() { return readiness; }
    public void setReadiness(ArrivalReadiness readiness) { this.readiness = readiness; }
    /** True khi hiện có villa Vacant và Clean thuộc loại khách đã đặt. */
    public boolean isVillaAvailable() { return villaAvailable; }
    public void setVillaAvailable(boolean villaAvailable) { this.villaAvailable = villaAvailable; }
    /** True khi khách đến đúng ngày nhận phòng nhưng sớm hơn giờ check-in tiêu chuẩn. */
    public boolean isEarlyArrival() { return earlyArrival; }
    public void setEarlyArrival(boolean earlyArrival) { this.earlyArrival = earlyArrival; }
    /** Vị trí trong hàng chờ villa; bằng 0 nếu booking chưa xếp hàng. */
    public int getWaitlistPosition() { return waitlistPosition; }
    public void setWaitlistPosition(int waitlistPosition) { this.waitlistPosition = waitlistPosition; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public boolean isWaitlisted() { return waitlistPosition > 0; }

    /** Số tiền còn phải thu cho kỳ lưu trú. */
    public BigDecimal getBalanceDue() {
        BigDecimal open = totalCost.subtract(paidAmount);
        return open.signum() > 0 ? open : BigDecimal.ZERO;
    }

    /** Tiền cọc bằng 50% tổng giá booking, làm tròn về đơn vị VND. */
    public BigDecimal getDepositAmount() {
        return totalCost.divide(BigDecimal.valueOf(2), com.grandhaven.util.MoneyUtil.SCALE, java.math.RoundingMode.HALF_UP);
    }

    /** EF08-2: xác nhận tiền cọc 50% đã được nhận. */
    public boolean isDepositReceived() {
        return totalCost.signum() > 0 && paidAmount.compareTo(totalCost.divide(BigDecimal.valueOf(2))) >= 0;
    }

    public int getNights() {
        return (int) java.time.temporal.ChronoUnit.DAYS.between(checkIn, checkOut);
    }

    private static final java.time.format.DateTimeFormatter DAY_MONTH =
            java.time.format.DateTimeFormatter.ofPattern("d MMM", java.util.Locale.ENGLISH);

    /** Ngày đến theo định dạng rút gọn, ví dụ "22 Oct". */
    public String getCheckInLabel() { return checkIn == null ? "" : checkIn.format(DAY_MONTH); }
    public String getCheckOutLabel() { return checkOut == null ? "" : checkOut.format(DAY_MONTH); }

    private static final java.time.format.DateTimeFormatter DAY_MONTH_YEAR =
            java.time.format.DateTimeFormatter.ofPattern("d MMM yyyy", java.util.Locale.ENGLISH);
    private static final java.time.format.DateTimeFormatter DAY_MONTH_YEAR_TIME =
            java.time.format.DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm", java.util.Locale.ENGLISH);

    /** Ngày đến kèm năm, ví dụ "22 Oct 2026". */
    public String getCheckInFull() { return checkIn == null ? "" : checkIn.format(DAY_MONTH_YEAR); }
    public String getCheckOutFull() { return checkOut == null ? "" : checkOut.format(DAY_MONTH_YEAR); }
    /** Thời điểm tạo booking, ví dụ "20 Oct 2026, 09:46". */
    public String getCreatedLabel() { return createdAt == null ? "" : createdAt.format(DAY_MONTH_YEAR_TIME); }

    /** Trạng thái booking theo nhãn dùng tại quầy. */
    public String getStatusLabel() {
        return switch (status == null ? "" : status) {
            case "Pending" -> "Awaiting payment";
            case "Confirmed" -> "Confirmed";
            case "Checked-In" -> "In house";
            case "Checked-Out" -> "Checked out";
            case "Cancelled" -> "Cancelled";
            case "No-Show" -> "No-show";
            default -> status;
        };
    }

    /** Nhóm màu chip trạng thái: ok, info, warn, done hoặc urgent. */
    public String getStatusTone() {
        return switch (status == null ? "" : status) {
            case "Pending" -> "warn";
            case "Confirmed" -> "info";
            case "Checked-In" -> "ok";
            case "Cancelled", "No-Show" -> "urgent";
            default -> "done";
        };
    }

    /** Booking Confirmed đã qua ngày đến nhưng chưa check-in, cần lễ tân quyết định no-show. */
    public boolean isOverdue() {
        return "Confirmed".equals(status) && com.grandhaven.util.NoShowPolicy.isOverdue(checkIn, LocalDate.now());
    }

    /** True nếu lễ tân được phép xác nhận booking là no-show tại thời điểm hiện tại. */
    public boolean isNoShowConfirmable() {
        return "Confirmed".equals(status) && com.grandhaven.util.NoShowPolicy.canConfirm(checkIn, LocalDateTime.now());
    }

    /** Trạng thái Paid/Partial/Unpaid tính từ khoản đã hoàn tất so với tổng tiền lưu trú. */
    public String getPaymentLabel() {
        if (totalCost.signum() > 0 && paidAmount.compareTo(totalCost) >= 0) {
            return "Paid";
        }
        return paidAmount.signum() > 0 ? "Partial" : "Unpaid";
    }

    public String getPaymentTone() {
        return switch (getPaymentLabel()) {
            case "Paid" -> "ok";
            case "Partial" -> "info";
            default -> "warn";
        };
    }
}
