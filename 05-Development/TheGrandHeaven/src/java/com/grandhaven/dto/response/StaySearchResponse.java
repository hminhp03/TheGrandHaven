package com.grandhaven.dto.response;

import com.grandhaven.util.SpaFormat;
import java.time.LocalDate;

/**
 * StaySearchResponse — một phòng đang lưu trú trong kết quả tìm của lễ tân. Không có dữ liệu sức khoẻ.
 *
 * <p>Layer:   DTO
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC15
 * <p>BR:      BR-03 (lễ tân không thấy dữ liệu sức khoẻ)
 * <p>Actor:   Receptionist
 *
 * <p>Spec: TS §8.3
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   ReceptionSpaServiceImpl.searchStays() → [StaySearchResponse] → ReceptionSpaServlet → reception-spa.jsp
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public final class StaySearchResponse {

    private final int roomBookingId;
    private final String villaNumber;
    private final String bookingCode;
    private final String bookerName;
    private final int memberCount;
    private final LocalDate checkOutDate;

    public StaySearchResponse(int roomBookingId, String villaNumber, String bookingCode, String bookerName,
            int memberCount, LocalDate checkOutDate) {
        this.roomBookingId = roomBookingId;
        this.villaNumber = villaNumber;
        this.bookingCode = bookingCode;
        this.bookerName = bookerName;
        this.memberCount = memberCount;
        this.checkOutDate = checkOutDate;
    }

    public int getRoomBookingId() { return roomBookingId; }
    public String getVillaNumber() { return villaNumber; }
    public String getBookingCode() { return bookingCode; }
    public String getBookerName() { return bookerName; }
    public int getMemberCount() { return memberCount; }
    public LocalDate getCheckOutDate() { return checkOutDate; }
    /** Ngày check-out dạng dd/MM/yyyy. */
    public String getCheckOutLabel() { return SpaFormat.date(checkOutDate); }
}
