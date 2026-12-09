package com.grandhaven.dto.response;

import com.grandhaven.util.SpaFormat;
import java.time.LocalDate;
import java.util.List;

/**
 * SpaBookingPageResponse — dữ liệu trang "Spa Booking" của khách (UC11 bước 1).
 *
 * <p>{@code paidServices} luôn có trong kỳ lưu trú; dịch vụ còn đặt được trong gói có
 * {@code includedAvailable = true} (Q6 sửa 2026-10-14 — bỏ cờ {@code paidAllowed} của bản 2.0).
 *
 * <p>Layer:   DTO
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11 (AF11-2)
 * <p>BR:      Không có
 * <p>Actor:   Guest
 *
 * <p>Spec: TS §8.3
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaSessionServiceImpl.getBookingPage() → [SpaBookingPageResponse] → ScheduleSpaSessionServlet
 *     → spa-booking.jsp / spa-time-slot.jsp
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public final class SpaBookingPageResponse {

    private final String villaNumber;
    private final int includedTotal;
    private final int remainingTotal;
    private final List<SpaIncludedServiceDto> includedServices;
    private final List<PaidServiceDto> paidServices;
    private final List<SpaSessionResponse> mySessions;
    private final LocalDate checkInDate;
    private final LocalDate checkOutDate;
    private final LocalDate firstBookableDate;
    private final LocalDate lastBookableDate;
    private final int roomBookingId;
    private final String bookingCode;
    private final String packageName;
    private final int stayCount;
    private final int memberCount;

    public SpaBookingPageResponse(String villaNumber, int includedTotal, int remainingTotal,
            List<SpaIncludedServiceDto> includedServices, List<PaidServiceDto> paidServices,
            List<SpaSessionResponse> mySessions, LocalDate checkInDate, LocalDate checkOutDate,
            LocalDate firstBookableDate, LocalDate lastBookableDate) {
        this(villaNumber, includedTotal, remainingTotal, includedServices, paidServices, mySessions, checkInDate,
                checkOutDate, firstBookableDate, lastBookableDate, 0, null, null, 1);
    }

    /**
     * Kèm phòng đang thao tác: {@code roomBookingId}, mã booking, tên gói và số phòng Checked-In của tài khoản
     * ({@code stayCount > 1} → hiện nút "Đổi gói").
     */
    public SpaBookingPageResponse(String villaNumber, int includedTotal, int remainingTotal,
            List<SpaIncludedServiceDto> includedServices, List<PaidServiceDto> paidServices,
            List<SpaSessionResponse> mySessions, LocalDate checkInDate, LocalDate checkOutDate,
            LocalDate firstBookableDate, LocalDate lastBookableDate, int roomBookingId, String bookingCode,
            String packageName, int stayCount) {
        this(villaNumber, includedTotal, remainingTotal, includedServices, paidServices, mySessions, checkInDate,
                checkOutDate, firstBookableDate, lastBookableDate, roomBookingId, bookingCode, packageName,
                stayCount, 1);
    }

    /**
     * Kèm số người của phòng ({@code memberCount} = người đặt phòng + thành viên): lớn hơn 1 thì mỗi buổi hiện tên
     * người dùng liệu trình và trước khi chọn giờ khách phải chọn ai sẽ dùng liệu trình.
     */
    public SpaBookingPageResponse(String villaNumber, int includedTotal, int remainingTotal,
            List<SpaIncludedServiceDto> includedServices, List<PaidServiceDto> paidServices,
            List<SpaSessionResponse> mySessions, LocalDate checkInDate, LocalDate checkOutDate,
            LocalDate firstBookableDate, LocalDate lastBookableDate, int roomBookingId, String bookingCode,
            String packageName, int stayCount, int memberCount) {
        this.memberCount = memberCount;
        this.roomBookingId = roomBookingId;
        this.bookingCode = bookingCode;
        this.packageName = packageName;
        this.stayCount = stayCount;
        this.villaNumber = villaNumber;
        this.includedTotal = includedTotal;
        this.remainingTotal = remainingTotal;
        this.includedServices = List.copyOf(includedServices);
        this.paidServices = List.copyOf(paidServices);
        this.mySessions = List.copyOf(mySessions);
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.firstBookableDate = firstBookableDate;
        this.lastBookableDate = lastBookableDate;
    }

    public String getVillaNumber() { return villaNumber; }
    /** Phòng ({@code room_booking}) đang thao tác; {@code 0} nếu bản dựng không kèm phòng. */
    public int getRoomBookingId() { return roomBookingId; }
    /** Mã booking, vd {@code GH-000123}; {@code null} nếu không có. */
    public String getBookingCode() { return bookingCode; }
    /** Tên gói của phòng; {@code null} nếu không có. */
    public String getPackageName() { return packageName; }
    /** Số phòng Checked-In của tài khoản; lớn hơn 1 thì khách có thể đổi phòng. */
    public int getStayCount() { return stayCount; }
    /** Tài khoản có nhiều phòng Checked-In → hiện nút "Đổi gói". */
    public boolean isMultiStay() { return stayCount > 1; }
    /** Số người dùng được liệu trình của phòng (người đặt phòng + thành viên đã gắn phòng). */
    public int getMemberCount() { return memberCount; }
    /** Phòng có từ hai người trở lên → có bước chọn người dùng liệu trình. */
    public boolean isMultiMember() { return memberCount > 1; }
    public int getIncludedTotal() { return includedTotal; }
    public int getRemainingTotal() { return remainingTotal; }
    /** Số buổi trong gói đã dùng = tổng − còn lại. */
    public int getUsedTotal() { return includedTotal - remainingTotal; }
    public List<SpaIncludedServiceDto> getIncludedServices() { return includedServices; }
    public List<PaidServiceDto> getPaidServices() { return paidServices; }
    public List<SpaSessionResponse> getMySessions() { return mySessions; }
    public LocalDate getCheckInDate() { return checkInDate; }
    public LocalDate getCheckOutDate() { return checkOutDate; }
    public LocalDate getFirstBookableDate() { return firstBookableDate; }
    /** Ngày cuối khách đặt được: ngày trước ngày check-out. */
    public LocalDate getLastBookableDate() { return lastBookableDate; }
    /** Kỳ lưu trú, vd "20/10/2026 – 24/10/2026". */
    public String getStayLabel() { return SpaFormat.date(checkInDate) + " – " + SpaFormat.date(checkOutDate); }
    /** Còn ngày khách đặt được (từ hôm nay tới ngày trước ngày check-out). */
    public boolean isStayOpen() { return firstBookableDate != null && !firstBookableDate.isAfter(lastBookableDate); }
}
