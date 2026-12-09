package com.grandhaven.dto.response;

/**
 * LockedStay — phòng đang lưu trú đã khoá UPDLOCK, kết quả Q-LOCK-RB.
 *
 * <p>Layer:   DTO
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11, UC15
 * <p>BR:      BR-01 (khoá room_booking đầu tiên trong transaction đặt buổi); số khách + số đêm để tính hạn mức gói
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>Spec: TS §8.3
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   DB (room_booking, booking) → SpaResourceLockDaoImpl.lockRoomBooking() → [LockedStay] → SpaBookingEngine
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public record LockedStay(int roomBookingId, int bookingId, int packageId, java.time.LocalDate checkInDate,
        java.time.LocalDate checkOutDate, int guestCount, int coveredGuests) {

    /** Không biết số khách được gói bao phủ → không giới hạn. */
    public LockedStay(int roomBookingId, int bookingId, int packageId, java.time.LocalDate checkInDate,
            java.time.LocalDate checkOutDate, int guestCount) {
        this(roomBookingId, bookingId, packageId, checkInDate, checkOutDate, guestCount, Integer.MAX_VALUE);
    }

    /** Không biết số khách → tính 1 khách. */
    public LockedStay(int roomBookingId, int bookingId, int packageId, java.time.LocalDate checkInDate,
            java.time.LocalDate checkOutDate) {
        this(roomBookingId, bookingId, packageId, checkInDate, checkOutDate, 1);
    }

    /**
     * Số đêm lưu trú, dùng nhân hạn mức spa theo đêm.
     *
     * @return số đêm, tối thiểu 1
     */
    public int nights() {
        return (int) Math.max(1, java.time.temporal.ChronoUnit.DAYS.between(checkInDate, checkOutDate));
    }
}
