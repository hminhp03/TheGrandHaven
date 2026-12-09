package com.grandhaven.spa.support.dao;

import java.time.LocalDate;

/**
 * StaySearchRow — một dòng kết quả tìm phòng đang lưu trú (số villa / mã đặt phòng / tên).
 *
 * <p>Layer:   Model
 * <p>Module:  3 — Spa & Therapy Scheduling (hạ tầng tạm thay Module 1, xoá khi merge)
 * <p>UC:      UC15
 * <p>BR:      Không có
 * <p>Actor:   Receptionist
 *
 * <p>Bản TẠM của Module 3 — Module 2 sở hữu (DEP-M3-4). Khi merge đổi import sang DAO thật của module chủ.
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   RoomBookingDaoImpl ↔ [StaySearchRow] ↔ DB (room_booking, booking, villa, room_booking_member, account)
 *   [StaySearchRow] → ReceptionSpaServiceImpl.searchStays() → StaySearchResponse
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public record StaySearchRow(int roomBookingId, String villaNumber, String bookingCode, String bookerName,
        int memberCount, LocalDate checkOutDate) {
}
