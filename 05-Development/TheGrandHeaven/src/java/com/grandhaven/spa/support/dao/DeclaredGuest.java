package com.grandhaven.spa.support.dao;

/**
 * DeclaredGuest — một khách lưu trú đã được lễ tân khai báo lưu trú ({@code residence_declaration}) cho phòng.
 *
 * <p>Chỉ mang {@code declarationId} và tên: khách này KHÔNG có tài khoản, KHÔNG có {@code guest_profile}. Không đọc
 * số giấy tờ, quốc tịch hay bất kỳ cột nhạy cảm nào của bản khai.
 *
 * <p>Layer:   DAO (read model)
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11
 * <p>BR:      BR-03
 * <p>Actor:   Guest
 *
 * <p>Dữ liệu thuộc Module 2 (check-in chặn tới khi khai đủ {@code guest_count} người) — Module 3 chỉ ĐỌC.
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   RoomBookingDaoImpl.findDeclaredGuests() → [DeclaredGuest] → SpaSessionServiceImpl.listMembers()
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public record DeclaredGuest(int declarationId, String guestName) {
}
