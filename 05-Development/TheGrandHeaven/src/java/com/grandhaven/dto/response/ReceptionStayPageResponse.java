package com.grandhaven.dto.response;

import com.grandhaven.util.SpaFormat;
import java.time.LocalDate;
import java.util.List;

/**
 * ReceptionStayPageResponse — trang lễ tân của một phòng đang lưu trú (UC15, L21).
 *
 * <p>{@code folioOpen = false} → JSP ẩn nút đặt. Dịch vụ còn đặt được trong gói có {@code includedAvailable = true},
 * không chọn được để đặt trả phí (Q6 sửa 2026-10-14 — bỏ {@code extraAllowed}).
 *
 * <p>Layer:   DTO
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC15
 * <p>BR:      BR-07 (chỉ đặt buổi trả phí khi phòng có folio Open)
 * <p>Actor:   Receptionist
 *
 * <p>Spec: TS §8.3
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   ReceptionSpaServiceImpl.getStayPage() → [ReceptionStayPageResponse] → ReceptionSpaServlet → reception-spa.jsp
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public final class ReceptionStayPageResponse {

    private final int roomBookingId;
    private final String villaNumber;
    private final String bookingCode;
    private final LocalDate checkInDate;
    private final LocalDate checkOutDate;
    private final List<StayMemberDto> members;
    private final int includedTotal;
    private final int remainingTotal;
    private final List<PaidServiceDto> services;
    private final List<StaySessionDto> upcomingSessions;
    private final boolean folioOpen;
    private final LocalDate lastBookableDate;
    /** Người đang ở phòng — người lễ tân chọn được làm người nhận buổi (khoá RecipientKey, gồm cả khách chỉ có tên). */
    private final List<StayMemberDto> recipients;
    /** Các kỳ lưu trú Checked-In cùng người đặt (ô "Gói lưu trú"), có cả phòng đang xem. */
    private final List<StayChoiceDto> stayChoices;
    /** Gói A: buổi đã bắt đầu của phòng (đang diễn ra / quá giờ chưa đóng / đã đóng), mới nhất trước. */
    private final List<StaySessionDto> startedSessions;

    /**
     * Như constructor đầy đủ, kèm buổi đã bắt đầu của phòng (gói A).
     *
     * @param startedSessions buổi đã bắt đầu (đang diễn ra / quá giờ chưa đóng / đã đóng)
     */
    public ReceptionStayPageResponse(int roomBookingId, String villaNumber, String bookingCode, LocalDate checkInDate,
            LocalDate checkOutDate, List<StayMemberDto> members, int includedTotal, int remainingTotal,
            List<PaidServiceDto> services, List<StaySessionDto> upcomingSessions,
            boolean folioOpen, LocalDate lastBookableDate, List<StayMemberDto> recipients,
            List<StayChoiceDto> stayChoices, List<StaySessionDto> startedSessions) {
        this.roomBookingId = roomBookingId;
        this.villaNumber = villaNumber;
        this.bookingCode = bookingCode;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.members = List.copyOf(members);
        this.includedTotal = includedTotal;
        this.remainingTotal = remainingTotal;
        this.services = List.copyOf(services);
        this.upcomingSessions = List.copyOf(upcomingSessions);
        this.folioOpen = folioOpen;
        this.lastBookableDate = lastBookableDate;
        this.recipients = List.copyOf(recipients);
        this.stayChoices = List.copyOf(stayChoices);
        this.startedSessions = List.copyOf(startedSessions);
    }

    public ReceptionStayPageResponse(int roomBookingId, String villaNumber, String bookingCode, LocalDate checkInDate,
            LocalDate checkOutDate, List<StayMemberDto> members, int includedTotal, int remainingTotal,
            List<PaidServiceDto> services, List<StaySessionDto> upcomingSessions,
            boolean folioOpen, LocalDate lastBookableDate) {
        this(roomBookingId, villaNumber, bookingCode, checkInDate, checkOutDate, members, includedTotal,
                remainingTotal, services, upcomingSessions, folioOpen, lastBookableDate, members, List.of());
    }

    public ReceptionStayPageResponse(int roomBookingId, String villaNumber, String bookingCode, LocalDate checkInDate,
            LocalDate checkOutDate, List<StayMemberDto> members, int includedTotal, int remainingTotal,
            List<PaidServiceDto> services, List<StaySessionDto> upcomingSessions,
            boolean folioOpen, LocalDate lastBookableDate, List<StayMemberDto> recipients,
            List<StayChoiceDto> stayChoices) {
        this(roomBookingId, villaNumber, bookingCode, checkInDate, checkOutDate, members, includedTotal,
                remainingTotal, services, upcomingSessions, folioOpen, lastBookableDate, recipients, stayChoices,
                List.of());
    }

    /** Buổi đã bắt đầu của phòng (gói A), mới nhất trước. */
    public List<StaySessionDto> getStartedSessions() { return startedSessions; }

    /** Số buổi đã qua giờ mà chưa đóng (chặn check-out — BR-02). */
    public long getUnclosedCount() {
        return startedSessions.stream().filter(StaySessionDto::isCanClose).count();
    }

    public int getRoomBookingId() { return roomBookingId; }
    public String getVillaNumber() { return villaNumber; }
    public String getBookingCode() { return bookingCode; }
    public LocalDate getCheckInDate() { return checkInDate; }
    public LocalDate getCheckOutDate() { return checkOutDate; }
    /** Ngày cuối đặt được buổi spa: ngày trước ngày check-out. */
    public LocalDate getLastBookableDate() { return lastBookableDate; }
    public List<StayMemberDto> getMembers() { return members; }
    public List<StayMemberDto> getRecipients() { return recipients; }
    public List<StayChoiceDto> getStayChoices() { return stayChoices; }
    public int getIncludedTotal() { return includedTotal; }
    public int getRemainingTotal() { return remainingTotal; }
    public List<PaidServiceDto> getServices() { return services; }
    public List<StaySessionDto> getUpcomingSessions() { return upcomingSessions; }
    public boolean isFolioOpen() { return folioOpen; }
    /** Được đặt buổi mới hay không (folio đang Open). */
    public boolean isCanBook() { return folioOpen; }
    /** Kỳ lưu trú, vd "20/10/2026 – 24/10/2026". */
    public String getStayLabel() { return SpaFormat.date(checkInDate) + " – " + SpaFormat.date(checkOutDate); }
}
