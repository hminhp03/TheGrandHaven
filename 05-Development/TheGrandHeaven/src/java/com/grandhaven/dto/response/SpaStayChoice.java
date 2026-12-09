package com.grandhaven.dto.response;

import com.grandhaven.util.SpaFormat;
import java.time.LocalDate;
import java.util.List;

/**
 * SpaStayChoice — một thẻ ở màn "Chọn phòng để đặt spa" khi tài khoản có từ hai phòng Checked-In trở lên.
 *
 * <p>Đủ thông tin để khách so sánh và không nhầm phòng: tên gói, villa, mã booking, kỳ lưu trú, số khách, số buổi
 * trong gói còn lại của CHÍNH phòng đó và những liệu trình còn đặt được bằng buổi trong gói. Hạn mức, buổi đã dùng và
 * dòng phí đều tính riêng theo {@code room_booking}, nên các thẻ không chồng chéo nhau (ADR-M3-007).
 *
 * <p>Layer:   DTO
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11
 * <p>BR:      Không có
 * <p>Actor:   Guest
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaSessionServiceImpl.listStays() → [SpaStayChoice] → SpaStaySelectServlet → spa-stays.jsp
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public final class SpaStayChoice {

    private final int roomBookingId;
    private final String villaNumber;
    private final String bookingCode;
    private final String packageName;
    private final LocalDate checkInDate;
    private final LocalDate checkOutDate;
    private final int guestCount;
    private final int nights;
    private final int includedTotal;
    private final int remainingTotal;
    private final List<SpaIncludedServiceDto> includedServices;
    private final int upcomingSessions;
    private final boolean stayOpen;

    public SpaStayChoice(int roomBookingId, String villaNumber, String bookingCode, String packageName,
            LocalDate checkInDate, LocalDate checkOutDate, int guestCount, int nights, int includedTotal,
            int remainingTotal, List<SpaIncludedServiceDto> includedServices, int upcomingSessions,
            boolean stayOpen) {
        this.roomBookingId = roomBookingId;
        this.villaNumber = villaNumber;
        this.bookingCode = bookingCode;
        this.packageName = packageName;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.guestCount = guestCount;
        this.nights = nights;
        this.includedTotal = includedTotal;
        this.remainingTotal = remainingTotal;
        this.includedServices = List.copyOf(includedServices);
        this.upcomingSessions = upcomingSessions;
        this.stayOpen = stayOpen;
    }

    public int getRoomBookingId() { return roomBookingId; }
    public String getVillaNumber() { return villaNumber; }
    public String getBookingCode() { return bookingCode; }
    /** Tên gói; {@code null} nếu không đọc được. */
    public String getPackageName() { return packageName; }
    public LocalDate getCheckInDate() { return checkInDate; }
    public LocalDate getCheckOutDate() { return checkOutDate; }
    public int getGuestCount() { return guestCount; }
    public int getNights() { return nights; }
    public int getIncludedTotal() { return includedTotal; }
    public int getRemainingTotal() { return remainingTotal; }
    /** Số buổi trong gói đã dùng = tổng − còn lại. */
    public int getUsedTotal() { return includedTotal - remainingTotal; }
    /** Liệu trình trong gói kèm số buổi còn lại của từng liệu trình. */
    public List<SpaIncludedServiceDto> getIncludedServices() { return includedServices; }
    /** Số buổi spa sắp tới đã đặt cho phòng này. */
    public int getUpcomingSessions() { return upcomingSessions; }
    /** Kỳ lưu trú còn ngày đặt được (từ hôm nay tới ngày trước ngày check-out). */
    public boolean isStayOpen() { return stayOpen; }
    /** Kỳ lưu trú, vd "20/10/2026 – 24/10/2026". */
    public String getStayLabel() { return SpaFormat.date(checkInDate) + " – " + SpaFormat.date(checkOutDate); }
}
