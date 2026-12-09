package com.grandhaven.spa.support.dao;

import java.time.LocalDate;

/**
 * ActiveStay — phòng đang lưu trú ({@code room_booking.status = 'Checked-In'}), read model của {@code RoomBookingDao}.
 *
 * <p>Layer:   Model
 * <p>Module:  3 — Spa & Therapy Scheduling (hạ tầng tạm thay Module 1, xoá khi merge)
 * <p>UC:      UC11, UC15
 * <p>BR:      Không có
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>Bản TẠM của Module 3 — Module 2 sở hữu (DEP-M3-4); Module 3 cần {@code packageId}.
 * Khi merge đổi import sang DAO thật của module chủ.
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   RoomBookingDaoImpl ↔ [ActiveStay] ↔ DB (room_booking, booking, villa)
 *   [ActiveStay] → SpaSessionServiceImpl / ReceptionSpaServiceImpl → SpaBookingEngine (packageId → hạn mức gói)
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public record ActiveStay(int roomBookingId, int bookingId, int packageId, String villaNumber, String bookingCode,
        LocalDate checkInDate, LocalDate checkOutDate, int bookerGuestProfileId, int guestCount,
        int coveredGuests) {

    /** Không biết số khách được gói bao phủ → không giới hạn. */
    public ActiveStay(int roomBookingId, int bookingId, int packageId, String villaNumber, String bookingCode,
            LocalDate checkInDate, LocalDate checkOutDate, int bookerGuestProfileId, int guestCount) {
        this(roomBookingId, bookingId, packageId, villaNumber, bookingCode, checkInDate, checkOutDate,
                bookerGuestProfileId, guestCount, Integer.MAX_VALUE);
    }

    /** Không biết số khách → tính 1 khách. */
    public ActiveStay(int roomBookingId, int bookingId, int packageId, String villaNumber, String bookingCode,
            LocalDate checkInDate, LocalDate checkOutDate, int bookerGuestProfileId) {
        this(roomBookingId, bookingId, packageId, villaNumber, bookingCode, checkInDate, checkOutDate,
                bookerGuestProfileId, 1);
    }

    /**
     * Ngày cuối cùng khách còn đặt được buổi spa: ngày trước ngày check-out (ngày check-out không có đêm lưu trú nào,
     * hạn mức buổi spa tính theo đêm). Kỳ lưu trú 1 đêm thì chính là ngày check-in.
     *
     * @return ngày cuối được đặt, không sớm hơn ngày check-in
     */
    public LocalDate lastSpaDay() {
        LocalDate lastNight = checkOutDate.minusDays(1);
        return lastNight.isBefore(checkInDate) ? checkInDate : lastNight;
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
