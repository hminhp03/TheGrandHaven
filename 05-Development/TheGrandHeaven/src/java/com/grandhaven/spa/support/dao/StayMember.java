package com.grandhaven.spa.support.dao;

/**
 * StayMember — tài khoản đã gắn phòng: người đặt phòng + các dòng {@code room_booking_member}.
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
 *   RoomBookingDaoImpl ↔ [StayMember] ↔ DB (room_booking, booking, room_booking_member, guest_profile, account)
 *   [StayMember] → ReceptionSpaServiceImpl.getStayPage() → StayMemberDto
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public record StayMember(int guestProfileId, int accountId, String fullName, boolean booker) {
}
