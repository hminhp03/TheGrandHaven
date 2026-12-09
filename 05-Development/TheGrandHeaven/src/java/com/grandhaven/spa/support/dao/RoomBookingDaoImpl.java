package com.grandhaven.spa.support.dao;

import com.grandhaven.util.DbContext;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * RoomBookingDaoImpl — bản TẠM của {@code RoomBookingDao} (Module 2, DEP-M3-4), đọc thẳng {@code booking},
 * {@code room_booking}, {@code room_booking_member}.
 *
 * <p>Layer:   DAO
 * <p>Module:  3 — Spa & Therapy Scheduling (hạ tầng tạm thay Module 1, xoá khi merge)
 * <p>UC:      UC11, UC15
 * <p>BR:      Không có
 * <p>Actor:   Guest, Receptionist
 *
 * <p>Khi merge: gửi các câu SQL này cho chủ Module 2.
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaSessionServiceImpl / ReceptionSpaServiceImpl → [RoomBookingDaoImpl]
 *       → DB (room_booking, booking, villa, room_booking_member, guest_profile, account)
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public class RoomBookingDaoImpl implements RoomBookingDao {

    private static final String STAY_BODY =
            "rb.room_booking_id, rb.booking_id, b.package_id, "
            + "COALESCE(rb.assigned_villa_number, v.villa_number) AS villa_number, b.booking_code, "
            + "b.check_in_date, b.check_out_date, b.guest_profile_id, b.guest_count, "
            + "COALESCE(ga.covered_guests, 2) AS covered_guests "
            + "FROM room_booking rb "
            + "JOIN booking b ON b.booking_id = rb.booking_id "
            + "JOIN villa v ON v.villa_id = rb.villa_id "
            + "LEFT JOIN spa_villa_guest_allowance ga ON ga.villa_category_id = rb.villa_category_id ";

    private static final String STAY_COLUMNS = "SELECT TOP 1 " + STAY_BODY;

    /** Cùng cột với {@link #STAY_COLUMNS} nhưng KHÔNG giới hạn một dòng — dùng cho màn chọn phòng. */
    private static final String STAY_LIST_COLUMNS = "SELECT " + STAY_BODY;

    private static final String SQL_STAY_FOR_GUEST = STAY_COLUMNS
            + "WHERE rb.status = N'Checked-In' "
            + "AND (b.guest_profile_id = ? OR EXISTS (SELECT 1 FROM room_booking_member m "
            + "     WHERE m.room_booking_id = rb.room_booking_id AND m.guest_profile_id = ?)) "
            + "ORDER BY b.check_in_date DESC, rb.room_booking_id DESC";

    private static final String SQL_STAYS_FOR_GUEST = STAY_LIST_COLUMNS
            + "WHERE rb.status = N'Checked-In' "
            + "AND (b.guest_profile_id = ? OR EXISTS (SELECT 1 FROM room_booking_member m "
            + "     WHERE m.room_booking_id = rb.room_booking_id AND m.guest_profile_id = ?)) "
            + "ORDER BY b.check_in_date, rb.room_booking_id";

    private static final String SQL_STAY_BY_ID = STAY_COLUMNS
            + "WHERE rb.status = N'Checked-In' AND rb.room_booking_id = ?";

    private static final String SQL_MEMBERS =
            "SELECT gp.guest_profile_id, a.account_id, a.full_name, 1 AS is_booker "
            + "FROM room_booking rb "
            + "JOIN booking b ON b.booking_id = rb.booking_id "
            + "JOIN guest_profile gp ON gp.guest_profile_id = b.guest_profile_id "
            + "JOIN account a ON a.account_id = gp.account_id "
            + "WHERE rb.room_booking_id = ? "
            + "UNION ALL "
            + "SELECT gp.guest_profile_id, a.account_id, a.full_name, 0 AS is_booker "
            + "FROM room_booking_member m "
            + "JOIN room_booking rb ON rb.room_booking_id = m.room_booking_id "
            + "JOIN booking b ON b.booking_id = rb.booking_id "
            + "JOIN guest_profile gp ON gp.guest_profile_id = m.guest_profile_id "
            + "JOIN account a ON a.account_id = gp.account_id "
            + "WHERE m.room_booking_id = ? AND m.guest_profile_id <> b.guest_profile_id "
            + "ORDER BY is_booker DESC, full_name";

    private static final String SQL_IS_MEMBER =
            "SELECT CASE WHEN EXISTS ("
            + "  SELECT 1 FROM room_booking rb JOIN booking b ON b.booking_id = rb.booking_id "
            + "  WHERE rb.room_booking_id = ? AND b.guest_profile_id = ?) "
            + "OR EXISTS (SELECT 1 FROM room_booking_member m WHERE m.room_booking_id = ? AND m.guest_profile_id = ?) "
            + "THEN 1 ELSE 0 END";

    // Chỉ id + tên: KHÔNG chọn số giấy tờ / quốc tịch của bản khai (BR-03, dữ liệu của Module 2)
    private static final String SQL_DECLARED_GUESTS =
            "SELECT declaration_id, guest_name FROM residence_declaration WHERE room_booking_id = ? "
            + "ORDER BY declaration_id";

    private static final String SQL_SEARCH =
            "SELECT TOP 50 rb.room_booking_id, COALESCE(rb.assigned_villa_number, v.villa_number) AS villa_number, "
            + "b.booking_code, ba.full_name AS booker_name, "
            + "1 + (SELECT COUNT(*) FROM room_booking_member m WHERE m.room_booking_id = rb.room_booking_id "
            + "     AND m.guest_profile_id <> b.guest_profile_id) AS member_count, b.check_out_date "
            + "FROM room_booking rb "
            + "JOIN booking b ON b.booking_id = rb.booking_id "
            + "JOIN villa v ON v.villa_id = rb.villa_id "
            + "JOIN guest_profile bg ON bg.guest_profile_id = b.guest_profile_id "
            + "JOIN account ba ON ba.account_id = bg.account_id "
            + "WHERE rb.status = N'Checked-In' AND ("
            + "  ? = 1 "
            + "  OR COALESCE(rb.assigned_villa_number, v.villa_number) LIKE ? ESCAPE '\\' "
            + "  OR b.booking_code LIKE ? ESCAPE '\\' "
            + "  OR ba.full_name LIKE ? ESCAPE '\\' "
            + "  OR EXISTS (SELECT 1 FROM room_booking_member m "
            + "             JOIN guest_profile g ON g.guest_profile_id = m.guest_profile_id "
            + "             JOIN account ma ON ma.account_id = g.account_id "
            + "             WHERE m.room_booking_id = rb.room_booking_id AND ma.full_name LIKE ? ESCAPE '\\')) "
            + "ORDER BY villa_number";

    @Override
    public ActiveStay findActiveStayForGuest(int guestProfileId) throws SQLException {
        // UC11: chỉ phòng Checked-In mà khách là người đặt hoặc thành viên đã gắn (Q7)
        try (Connection conn = DbContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(SQL_STAY_FOR_GUEST)) {
            ps.setInt(1, guestProfileId);
            ps.setInt(2, guestProfileId);
            return readStay(ps);
        }
    }

    @Override
    public List<ActiveStay> findActiveStaysForGuest(int guestProfileId) throws SQLException {
        // UC11: mọi phòng Checked-In mà khách là người đặt hoặc thành viên đã gắn (Q7) — để khách chọn phòng
        List<ActiveStay> out = new ArrayList<>();
        try (Connection conn = DbContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(SQL_STAYS_FOR_GUEST)) {
            ps.setInt(1, guestProfileId);
            ps.setInt(2, guestProfileId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(mapStay(rs));
                }
            }
        }
        return out;
    }

    @Override
    public ActiveStay findActiveStayById(int roomBookingId) throws SQLException {
        // UC15: lễ tân chỉ thao tác trên phòng còn Checked-In
        try (Connection conn = DbContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(SQL_STAY_BY_ID)) {
            ps.setInt(1, roomBookingId);
            return readStay(ps);
        }
    }

    @Override
    public List<StayMember> findMembers(int roomBookingId) throws SQLException {
        List<StayMember> out = new ArrayList<>();
        try (Connection conn = DbContext.getConnection(); PreparedStatement ps = conn.prepareStatement(SQL_MEMBERS)) {
            ps.setInt(1, roomBookingId);
            ps.setInt(2, roomBookingId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(new StayMember(rs.getInt("guest_profile_id"), rs.getInt("account_id"),
                            rs.getString("full_name"), rs.getInt("is_booker") == 1));
                }
            }
        }
        return out;
    }

    @Override
    public List<DeclaredGuest> findDeclaredGuests(int roomBookingId) throws SQLException {
        List<DeclaredGuest> out = new ArrayList<>();
        try (Connection conn = DbContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(SQL_DECLARED_GUESTS)) {
            ps.setInt(1, roomBookingId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(new DeclaredGuest(rs.getInt("declaration_id"), rs.getString("guest_name")));
                }
            }
        }
        return out;
    }

    @Override
    public boolean isMemberOfStay(int roomBookingId, int guestProfileId) throws SQLException {
        // L16: người nhận buổi spa phải là người đặt phòng hoặc thành viên đã gắn phòng
        try (Connection conn = DbContext.getConnection(); PreparedStatement ps = conn.prepareStatement(SQL_IS_MEMBER)) {
            ps.setInt(1, roomBookingId);
            ps.setInt(2, guestProfileId);
            ps.setInt(3, roomBookingId);
            ps.setInt(4, guestProfileId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) == 1;
            }
        }
    }

    @Override
    public List<StaySearchRow> searchActiveStays(String keyword) throws SQLException {
        String trimmedKeyword = keyword == null ? "" : keyword.trim();
        // SECURITY: thoát ký tự đặc biệt của LIKE, từ khoá luôn truyền qua tham số PreparedStatement
        String pattern = "%" + escapeLike(trimmedKeyword) + "%";
        List<StaySearchRow> out = new ArrayList<>();
        // UC15: chỉ tìm trong các phòng Checked-In
        try (Connection conn = DbContext.getConnection(); PreparedStatement ps = conn.prepareStatement(SQL_SEARCH)) {
            ps.setInt(1, trimmedKeyword.isEmpty() ? 1 : 0);
            for (int i = 2; i <= 5; i++) {
                ps.setString(i, pattern);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(new StaySearchRow(rs.getInt("room_booking_id"), rs.getString("villa_number"),
                            rs.getString("booking_code"), rs.getString("booker_name"), rs.getInt("member_count"),
                            rs.getDate("check_out_date").toLocalDate()));
                }
            }
        }
        return out;
    }

    /** Thoát ký tự đặc biệt của LIKE để từ khoá luôn là chữ thường (chống "%" lấy hết danh sách). */
    static String escapeLike(String text) {
        return text.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_").replace("[", "\\[");
    }

    private static ActiveStay readStay(PreparedStatement ps) throws SQLException {
        try (ResultSet rs = ps.executeQuery()) {
            return rs.next() ? mapStay(rs) : null;
        }
    }

    private static ActiveStay mapStay(ResultSet rs) throws SQLException {
        return new ActiveStay(rs.getInt("room_booking_id"), rs.getInt("booking_id"), rs.getInt("package_id"),
                rs.getString("villa_number"), rs.getString("booking_code"),
                rs.getDate("check_in_date").toLocalDate(), rs.getDate("check_out_date").toLocalDate(),
                rs.getInt("guest_profile_id"), rs.getInt("guest_count"), rs.getInt("covered_guests"));
    }
}
