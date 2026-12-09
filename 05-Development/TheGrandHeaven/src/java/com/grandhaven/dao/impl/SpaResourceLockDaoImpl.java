package com.grandhaven.dao.impl;

import com.grandhaven.dao.SpaResourceLockDao;
import com.grandhaven.dto.response.LockedStay;
import com.grandhaven.model.SpaSession;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * SpaResourceLockDaoImpl — khoá tài nguyên bằng UPDLOCK trên dòng cha (ADR-M3-001). Câu SQL dùng nguyên văn
 * TS §5.2.3.
 *
 * <p>Layer:   DAO
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11, UC15
 * <p>BR:      BR-01
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaBookingEngine → [SpaResourceLockDaoImpl] → DB (room_booking, spa_session, guest_profile, account,
 *       treatment_room) WITH (UPDLOCK, HOLDLOCK, ROWLOCK)
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public class SpaResourceLockDaoImpl implements SpaResourceLockDao {

    // [GIẢI THÍCH] WITH (UPDLOCK, HOLDLOCK, ROWLOCK): khoá đúng một dòng để chuẩn bị cập nhật, giữ khoá tới khi transaction
    // commit / rollback. Transaction khác muốn khoá cùng dòng phải CHỜ -> các lần đặt cùng phòng chạy lần lượt.
    // Điều kiện status = Checked-In: phòng đã trả / chưa nhận thì không trả dòng nào -> engine báo M3-002.
    private static final String Q_LOCK_RB =
            "SELECT rb.room_booking_id, rb.booking_id, rb.status, b.package_id, b.check_in_date, b.check_out_date, "
            + "b.guest_count, COALESCE(ga.covered_guests, 2) AS covered_guests "
            + "FROM room_booking rb WITH (UPDLOCK, HOLDLOCK, ROWLOCK) "
            + "JOIN booking b ON b.booking_id = rb.booking_id "
            + "LEFT JOIN spa_villa_guest_allowance ga ON ga.villa_category_id = rb.villa_category_id "
            + "WHERE rb.room_booking_id = ? AND rb.status = N'Checked-In'";

    private static final String Q_LOCK_SS =
            "SELECT session_id, room_booking_id, recipient_guest_profile_id, recipient_declaration_id, spa_service_id, therapist_account_id, "
            + "treatment_room_id, session_date, start_time, end_time, session_status, is_extra, payment_mode, "
            + "charge_amount "
            + "FROM spa_session WITH (UPDLOCK, HOLDLOCK, ROWLOCK) "
            + "WHERE session_id = ?";

    private static final String Q_LOCK_GP =
            "SELECT gp.guest_profile_id, gp.account_id "
            + "FROM guest_profile gp WITH (UPDLOCK, HOLDLOCK, ROWLOCK) "
            + "WHERE gp.guest_profile_id = ?";

    // [GIẢI THÍCH] Khoá therapist + kiểm luôn tài khoản còn hoạt động và có vai trò Spa Therapist.
    private static final String Q_LOCK_TH =
            "SELECT a.account_id "
            + "FROM account a WITH (UPDLOCK, HOLDLOCK, ROWLOCK) "
            + "WHERE a.account_id = ? AND a.account_type = N'Staff' AND a.is_active = 1 "
            + "  AND EXISTS (SELECT 1 FROM account_role ar JOIN role r ON r.role_id = ar.role_id "
            + "              WHERE ar.account_id = a.account_id AND r.role_name = ?)";

    // [GIẢI THÍCH] Khoá phòng trị liệu; phòng đang Maintenance (vd Lavender Room) không khoá được -> bị bỏ qua khi chọn phòng.
    private static final String Q_LOCK_TR =
            "SELECT tr.treatment_room_id, tr.room_type, tr.status "
            + "FROM treatment_room tr WITH (UPDLOCK, HOLDLOCK, ROWLOCK) "
            + "WHERE tr.treatment_room_id = ? AND tr.status <> N'Maintenance'";

    // [GIẢI THÍCH] NÓI GỌN: vừa KHOÁ vừa ĐỌC: một câu SELECT ... UPDLOCK trả luôn thông tin cần cho bước sau (gói, ngày ở, số khách,
    // số khách được hưởng quyền lợi). Không trả dòng nào nghĩa là phòng không còn Checked-In.
    @Override
    public LockedStay lockRoomBooking(Connection conn, int roomBookingId) throws SQLException {
        // BR-01: UPDLOCK room_booking (bước 1) — giữ tới hết transaction của caller
        try (PreparedStatement ps = conn.prepareStatement(Q_LOCK_RB)) {
            ps.setInt(1, roomBookingId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new LockedStay(rs.getInt("room_booking_id"), rs.getInt("booking_id"), rs.getInt("package_id"),
                        rs.getDate("check_in_date").toLocalDate(), rs.getDate("check_out_date").toLocalDate(),
                        rs.getInt("guest_count"), rs.getInt("covered_guests"));
            }
        }
    }

    @Override
    public SpaSession lockSession(Connection conn, int sessionId) throws SQLException {
        // BR-01: UPDLOCK spa_session (bước 2 — chỉ khi đổi lịch / huỷ)
        try (PreparedStatement ps = conn.prepareStatement(Q_LOCK_SS)) {
            ps.setInt(1, sessionId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? SpaSessionDaoImpl.mapSession(rs) : null;
            }
        }
    }

    @Override
    public Integer lockGuestProfile(Connection conn, int guestProfileId) throws SQLException {
        // BR-01: UPDLOCK guest_profile của người nhận (bước 3)
        try (PreparedStatement ps = conn.prepareStatement(Q_LOCK_GP)) {
            ps.setInt(1, guestProfileId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("account_id") : null;
            }
        }
    }

    @Override
    public boolean lockTherapist(Connection conn, int therapistAccountId, String therapistRoleDbValue)
            throws SQLException {
        // BR-01: UPDLOCK account của therapist (bước 4) + kiểm tra role Spa Therapist
        try (PreparedStatement ps = conn.prepareStatement(Q_LOCK_TH)) {
            ps.setInt(1, therapistAccountId);
            ps.setString(2, therapistRoleDbValue);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    @Override
    public boolean lockTreatmentRoom(Connection conn, int treatmentRoomId) throws SQLException {
        // BR-01: UPDLOCK treatment_room (bước 5 — caller thử theo id tăng dần)
        try (PreparedStatement ps = conn.prepareStatement(Q_LOCK_TR)) {
            ps.setInt(1, treatmentRoomId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
