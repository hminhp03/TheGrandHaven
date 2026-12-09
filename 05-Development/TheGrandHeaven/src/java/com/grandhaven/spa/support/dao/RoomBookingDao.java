package com.grandhaven.spa.support.dao;

import java.sql.SQLException;
import java.util.List;

/**
 * RoomBookingDao — lưu trú và thành viên đã gắn phòng (TS §8.2, DEP-M3-4).
 *
 * <p>Layer:   DAO
 * <p>Module:  3 — Spa & Therapy Scheduling (hạ tầng tạm thay Module 1, xoá khi merge)
 * <p>UC:      UC11, UC15 (kỳ lưu trú Checked-In)
 * <p>BR:      Không có
 * <p>Actor:   Guest, Receptionist
 *
 * <p>Bản TẠM của Module 3 — Module 2 sở hữu. Khi merge dùng {@code com.grandhaven.dao.RoomBookingDao} của
 * Module 2 (thêm {@code findActiveStayById} vào yêu cầu gửi Module 2).
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaSessionServiceImpl → [RoomBookingDao].findActiveStayForGuest() → DB (room_booking, booking, villa)
 *   ReceptionSpaServiceImpl → [RoomBookingDao].searchActiveStays() / findActiveStayById() / findMembers()
 *       / isMemberOfStay() → DB (room_booking, booking, room_booking_member, guest_profile, account)
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public interface RoomBookingDao {


    /**
     * Phòng Checked-In mà tài khoản là người đặt HOẶC thành viên (UC11, Q7).
     *
     * @param guestProfileId hồ sơ khách đang đăng nhập
     * @return kỳ lưu trú đang Checked-In gần nhất, hoặc {@code null} nếu không có
     * @throws SQLException khi lỗi truy vấn database
     */
    ActiveStay findActiveStayForGuest(int guestProfileId) throws SQLException;

    /**
     * Mọi phòng Checked-In mà tài khoản là người đặt HOẶC thành viên (UC11, Q7) — một tài khoản có thể có nhiều đặt
     * phòng cùng lưu trú, khách phải chọn thao tác trên phòng nào (màn chọn phòng).
     *
     * <p>Mặc định bọc {@link #findActiveStayForGuest(int)} để bản giả trong test cũ vẫn chạy; bản thật ghi đè.
     *
     * @param guestProfileId hồ sơ khách đang đăng nhập
     * @return các kỳ lưu trú đang Checked-In, nhận phòng sớm trước; rỗng nếu không có
     * @throws SQLException khi lỗi truy vấn database
     */
    default List<ActiveStay> findActiveStaysForGuest(int guestProfileId) throws SQLException {
        ActiveStay stay = findActiveStayForGuest(guestProfileId);
        return stay == null ? List.of() : List.of(stay);
    }

    /**
     * Phòng Checked-In theo id — dùng cho trang lễ tân (UC15).
     *
     * @param roomBookingId mã {@code room_booking}
     * @return kỳ lưu trú, hoặc {@code null} nếu không còn Checked-In
     * @throws SQLException khi lỗi truy vấn database
     */
    ActiveStay findActiveStayById(int roomBookingId) throws SQLException;

    /**
     * Người đặt phòng + thành viên đã gắn (UC15).
     *
     * @param roomBookingId mã {@code room_booking}
     * @return người đặt phòng đứng đầu, sau đó thành viên theo tên; rỗng nếu không có
     * @throws SQLException khi lỗi truy vấn database
     */
    List<StayMember> findMembers(int roomBookingId) throws SQLException;

    /**
     * Kiểm tra hồ sơ khách có phải người đặt phòng hoặc thành viên đã gắn phòng không (UC15, L16).
     *
     * @param roomBookingId  mã {@code room_booking}
     * @param guestProfileId hồ sơ khách cần kiểm tra (người nhận buổi spa)
     * @return {@code true} nếu là người đặt phòng hoặc thành viên của phòng
     * @throws SQLException khi lỗi truy vấn database
     */
    boolean isMemberOfStay(int roomBookingId, int guestProfileId) throws SQLException;

    /**
     * Khách lưu trú đã khai báo lưu trú của phòng ({@code residence_declaration}) — gồm cả người KHÔNG có tài khoản
     * (UC11). Chỉ đọc id + tên; Module 2 chặn check-in tới khi khai đủ số khách nên phòng Checked-In luôn có đủ.
     *
     * <p>Mặc định rỗng để bản giả trong test cũ vẫn chạy; bản thật ghi đè.
     *
     * @param roomBookingId mã {@code room_booking}
     * @return các khách đã khai báo, theo thứ tự khai; rỗng nếu chưa có
     * @throws SQLException khi lỗi truy vấn database
     */
    default List<DeclaredGuest> findDeclaredGuests(int roomBookingId) throws SQLException {
        return List.of();
    }

    /**
     * Bản khai {@code declarationId} có thuộc đúng phòng {@code roomBookingId} không (chống đặt hộ cho khách của
     * phòng khác, M3-014).
     *
     * @param roomBookingId mã {@code room_booking}
     * @param declarationId mã bản khai lưu trú
     * @return {@code true} nếu bản khai thuộc phòng này
     * @throws SQLException khi lỗi truy vấn database
     */
    default boolean isDeclaredGuest(int roomBookingId, int declarationId) throws SQLException {
        for (DeclaredGuest guest : findDeclaredGuests(roomBookingId)) {
            if (guest.declarationId() == declarationId) {
                return true;
            }
        }
        return false;
    }

    /**
     * Tìm theo số villa / mã đặt phòng / tên tài khoản đã gắn; chỉ phòng Checked-In (UC15).
     *
     * @param keyword từ khoá lễ tân nhập; {@code null} hoặc rỗng → trả mọi phòng Checked-In (tối đa 50)
     * @return danh sách phòng khớp, sắp theo số villa; rỗng nếu không có
     * @throws SQLException khi lỗi truy vấn database
     */
    List<StaySearchRow> searchActiveStays(String keyword) throws SQLException;
}
