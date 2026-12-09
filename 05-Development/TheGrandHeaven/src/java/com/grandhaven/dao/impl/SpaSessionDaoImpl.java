package com.grandhaven.dao.impl;

import com.grandhaven.dao.SpaSessionDao;
import com.grandhaven.dto.response.GuestSessionRow;
import com.grandhaven.dto.response.OccupiedInterval;
import com.grandhaven.dto.response.OverdueSessionRow;
import com.grandhaven.dto.response.SpaBookedBy;
import com.grandhaven.dto.response.SpaCancelInfo;
import com.grandhaven.dto.response.SpaOutcome;
import com.grandhaven.dto.response.StaySessionRow;
import com.grandhaven.dto.response.TherapistSessionRow;
import com.grandhaven.model.SpaSession;
import com.grandhaven.model.TreatmentRoom;
import com.grandhaven.util.DbContext;
import com.grandhaven.util.RoomSharing;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * SpaSessionDaoImpl — DAO bảng {@code spa_session}. Câu SQL dùng nguyên văn TS §5.2.3; tham số {@code now} luôn do
 * Service truyền (không dùng {@code SYSDATETIME()}) để test lặp lại được. Chỉ PreparedStatement.
 *
 * <p>Layer:   DAO
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11–UC15
 * <p>BR:      BR-01, BR-02, BR-03, Data BR #6 (kèm Q6 — hạn mức phòng D3)
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaBookingEngine / SpaSessionServiceImpl / ReceptionSpaServiceImpl / TherapistSessionServiceImpl
 *       / SpaAvailabilityServiceImpl → [SpaSessionDaoImpl] → DB (spa_session)
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public class SpaSessionDaoImpl implements SpaSessionDao {

    /** {@inheritDoc} */
    @Override
    public void requireAdminAccess(Connection conn, int accountId) throws SQLException {
        // BR-03: Administrative access is confirmed by SQL, independently of session and embed parameters.
        String sql = "SELECT 1 FROM account a JOIN account_role ar ON ar.account_id=a.account_id "
                + "JOIN role r ON r.role_id=ar.role_id WHERE a.account_id=? AND a.is_active=1 "
                + "AND r.role_name IN (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            ps.setString(2, "Admin");
            ps.setString(3, "Manager");
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new com.grandhaven.spa.support.BusinessException("M3-004");
                }
            }
        }
    }

    // ===== CHỒNG LẤN — BR-01, Data BR #6, L4 =====
    private static final String OVL_TAIL =
            "  AND start_time < ? "
            + "  AND end_time   > ? "
            + "  AND session_status = N'Scheduled' "
            + "  AND (? IS NULL OR session_id <> ?)"
            + ") THEN 1 ELSE 0 END AS has_overlap";

    private static final String Q_OVL_T =
            "SELECT CASE WHEN EXISTS (SELECT 1 FROM spa_session WHERE therapist_account_id = ? " + OVL_TAIL;
    private static final String Q_OVL_R =
            "SELECT CASE WHEN EXISTS (SELECT 1 FROM spa_session WHERE treatment_room_id = ? " + OVL_TAIL;
    private static final String Q_OVL_G =
            "SELECT CASE WHEN EXISTS (SELECT 1 FROM spa_session WHERE recipient_guest_profile_id = ? " + OVL_TAIL;

    // Khoá người nhận (RecipientKey): tài khoản → guest_profile_id (>0), khách chỉ có bản khai → -declaration_id (<0)
    private static final String Q_OVL_D =
            "SELECT CASE WHEN EXISTS (SELECT 1 FROM spa_session WHERE recipient_declaration_id = ? " + OVL_TAIL;

    private static final String Q_BLOCKING =
            "SELECT session_id, COALESCE(recipient_guest_profile_id, -recipient_declaration_id) AS recipient_guest_profile_id, "
            + "therapist_account_id, treatment_room_id, "
            + "start_time, end_time, room_booking_id, spa_service_id "
            + "FROM spa_session "
            + "WHERE session_date = ? AND session_status = N'Scheduled' "
            + "  AND (? IS NULL OR session_id <> ?)";

    // BR-01: các buổi đang chiếm một phòng trong khung giờ mới (để đếm chỗ của phòng nhiều chỗ)
    private static final String Q_ROOM_OVERLAPS =
            "SELECT session_id, COALESCE(recipient_guest_profile_id, -recipient_declaration_id) AS recipient_guest_profile_id, "
            + "therapist_account_id, treatment_room_id, "
            + "start_time, end_time, room_booking_id, spa_service_id "
            + "FROM spa_session WHERE treatment_room_id = ? "
            + "  AND start_time < ? AND end_time > ? AND session_status = N'Scheduled' "
            + "  AND (? IS NULL OR session_id <> ?)";

    // ===== HẠN MỨC PHÒNG — Q6, D3, L5, L6 =====
    private static final String Q_CREDIT =
            "SELECT COUNT(*) AS used_count FROM spa_session "
            + "WHERE room_booking_id = ? AND is_extra = 0 AND session_status <> N'Cancelled'";
    private static final String Q_CREDIT_SVC =
            "SELECT COUNT(*) AS used_count FROM spa_session "
            + "WHERE room_booking_id = ? AND is_extra = 0 AND session_status <> N'Cancelled' AND spa_service_id = ?";

    // ===== GIỚI HẠN KHÁCH TỰ ĐẶT / TỰ HUỶ — RR-LH-1 =====
    private static final String DAY_TAIL =
            " AND session_date = ? AND session_status <> N'Cancelled' AND (? IS NULL OR session_id <> ?)";
    // [GIẢI THÍCH] Câu SQL viết sẵn dạng hằng số, giá trị để dấu ? — không bao giờ cộng chuỗi dữ liệu người dùng vào SQL.
    private static final String Q_DAY_COUNT_G =
            "SELECT COUNT(*) FROM spa_session WHERE recipient_guest_profile_id = ?" + DAY_TAIL;
    private static final String Q_DAY_COUNT_D =
            "SELECT COUNT(*) FROM spa_session WHERE recipient_declaration_id = ?" + DAY_TAIL;
    private static final String Q_GUEST_CANCELS =
            "SELECT COUNT(DISTINCT COALESCE(couple_group_id, -session_id)) FROM spa_session "
            + "WHERE room_booking_id = ? AND session_status = N'Cancelled' "
            + "AND cancelled_by_role = N'GUEST' AND cancelled_at >= ? AND cancelled_at < ?";

    // ===== GHI — chỉ gọi từ SpaBookingEngine =====
    private static final String Q_INSERT =
            "INSERT INTO spa_session (room_booking_id, recipient_guest_profile_id, spa_service_id, "
            + "therapist_account_id, treatment_room_id, session_date, start_time, end_time, session_status, "
            + "is_extra, payment_mode, charge_amount, notes, recipient_declaration_id, "
            + "booked_by_guest_profile_id, booked_by_declaration_id, booked_by_account_id, couple_group_id) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, N'Scheduled', ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    // Liệu trình đôi — SYNC [S23]
    private static final String Q_SET_COUPLE =
            "UPDATE spa_session SET couple_group_id = ? WHERE session_id = ?";
    private static final String Q_COUPLE_PARTNER =
            "SELECT p.session_id FROM spa_session s "
            + "JOIN spa_session p ON p.couple_group_id = s.couple_group_id AND p.session_id <> s.session_id "
            + "WHERE s.session_id = ? AND s.couple_group_id IS NOT NULL";
    private static final String Q_ROOM_OVERLAP_IDS =
            "SELECT session_id FROM spa_session WHERE treatment_room_id = ? "
            + "  AND start_time < ? AND end_time > ? AND session_status = N'Scheduled'";
    private static final String Q_RESCHEDULE =
            "UPDATE spa_session "
            + "SET therapist_account_id = ?, treatment_room_id = ?, session_date = ?, start_time = ?, end_time = ? "
            + "WHERE session_id = ? AND session_status = N'Scheduled'";
    // Gói A — mọi lần đóng buổi đều ghi người đóng (outcome_*), SYNC [S22]
    private static final String Q_STATUS =
            "UPDATE spa_session SET session_status = ?, completed_at = ?, "
            + "outcome_recorded_at = ?, outcome_by_account_id = ?, outcome_source = N'THERAPIST', "
            + "outcome_correction_reason = NULL "
            + "WHERE session_id = ? AND therapist_account_id = ? AND session_status = N'Scheduled'";
    private static final String Q_CLOSE_STAFF =
            "UPDATE spa_session SET session_status = ?, completed_at = ?, "
            + "outcome_recorded_at = ?, outcome_by_account_id = ?, outcome_source = ?, outcome_correction_reason = NULL "
            + "WHERE session_id = ? AND session_status = N'Scheduled'";
    private static final String Q_CORRECT =
            "UPDATE spa_session SET session_status = ?, completed_at = ?, "
            + "outcome_recorded_at = ?, outcome_by_account_id = ?, outcome_source = N'ADMIN', "
            + "outcome_correction_reason = ? "
            + "WHERE session_id = ? AND session_status = ?";
    private static final String Q_CORRECT_CANCEL =
            "UPDATE spa_session SET session_status = N'Cancelled', completed_at = NULL, "
            + "outcome_recorded_at = NULL, outcome_by_account_id = NULL, outcome_source = NULL, "
            + "outcome_correction_reason = NULL, "
            + "cancelled_at = ?, cancelled_by_account_id = ?, cancelled_by_role = N'ADMIN', "
            + "cancel_reason_code = N'OUTCOME_CORRECTION', cancel_reason_text = ?, cancel_note = NULL "
            + "WHERE session_id = ? AND session_status = ?";
    // Gói B — mọi lần huỷ ghi người huỷ, vai trò, lý do (SYNC [S22])
    // [GIẢI THÍCH] Điều kiện "AND session_status = Scheduled" chính là CAS: chỉ huỷ được buổi CÒN Scheduled.
    // executeUpdate trả số dòng bị đổi: 1 = thành công, 0 = buổi đã đổi trạng thái trước đó -> M3-009.
    private static final String Q_CANCEL =
            "UPDATE spa_session SET session_status = N'Cancelled', "
            + "cancelled_at = ?, cancelled_by_account_id = ?, cancelled_by_role = ?, cancel_reason_code = ?, "
            + "cancel_reason_text = ?, cancel_note = ? "
            + "WHERE session_id = ? AND session_status = N'Scheduled'";
    // [GIẢI THÍCH] Đổi therapist cũng dùng CAS: chỉ đổi khi buổi còn Scheduled VÀ therapist vẫn là người cũ lúc lễ tân mở trang.
    private static final String Q_REASSIGN =
            "UPDATE spa_session SET therapist_account_id = ? "
            + "WHERE session_id = ? AND session_status = N'Scheduled' AND therapist_account_id = ?";

    private static final String Q_SESSION =
            "SELECT session_id, room_booking_id, recipient_guest_profile_id, recipient_declaration_id, "
            + "spa_service_id, therapist_account_id, "
            + "treatment_room_id, session_date, start_time, end_time, session_status, is_extra, payment_mode, "
            + "charge_amount "
            + "FROM spa_session WHERE session_id = ?";

    // ===== ĐỌC CHO MÀN HÌNH =====
    // Q25 — người đặt lịch: người ở phòng (tài khoản / khách chỉ có tên) + tài khoản đã bấm đặt (khách hoặc lễ tân).
    // Chỉ lấy TÊN và loại tài khoản — không có dữ liệu sức khoẻ (BR-03).
    private static final String BOOKER_COLUMNS =
            ", COALESCE(bka.full_name, bkd.guest_name) AS booked_by_name, bya.full_name AS booked_by_account_name, "
            + "bya.account_type AS booked_by_account_type, "
            + "CASE WHEN ss.booked_by_account_id IS NOT NULL AND (bkp.account_id IS NULL "
            + "OR bkp.account_id <> ss.booked_by_account_id) THEN 1 ELSE 0 END AS booked_via_other ";
    private static final String BOOKER_JOINS =
            "LEFT JOIN guest_profile bkp ON bkp.guest_profile_id = ss.booked_by_guest_profile_id "
            + "LEFT JOIN account bka       ON bka.account_id       = bkp.account_id "
            + "LEFT JOIN residence_declaration bkd ON bkd.declaration_id = ss.booked_by_declaration_id "
            + "LEFT JOIN account bya       ON bya.account_id       = ss.booked_by_account_id ";
    // Gói A — người đã đóng buổi (therapist / lễ tân / Admin) — chỉ tên, không có dữ liệu sức khoẻ
    private static final String OUTCOME_COLUMNS =
            ", ss.outcome_source, ss.outcome_recorded_at, ss.outcome_correction_reason, oa.full_name AS outcome_by_name ";
    private static final String OUTCOME_JOINS =
            "LEFT JOIN account oa        ON oa.account_id        = ss.outcome_by_account_id ";
    private static final String THERAPIST_COLUMNS =
            "SELECT ss.session_id, ss.session_date, ss.start_time, ss.end_time, ss.session_status, ss.is_extra, "
            + "COALESCE(a.full_name, rd.guest_name) AS guest_name, ta.full_name AS therapist_name, sv.service_name, tr.room_name, rb.assigned_villa_number "
            + BOOKER_COLUMNS + OUTCOME_COLUMNS;
    private static final String THERAPIST_FROM =
            "FROM spa_session ss "
            + "LEFT JOIN guest_profile gp  ON gp.guest_profile_id  = ss.recipient_guest_profile_id "
            + "LEFT JOIN account a         ON a.account_id         = gp.account_id "
            + "JOIN account ta        ON ta.account_id        = ss.therapist_account_id "
            + "LEFT JOIN residence_declaration rd ON rd.declaration_id = ss.recipient_declaration_id "
            + "JOIN spa_service sv    ON sv.spa_service_id    = ss.spa_service_id "
            + "JOIN treatment_room tr ON tr.treatment_room_id = ss.treatment_room_id "
            + "JOIN room_booking rb   ON rb.room_booking_id   = ss.room_booking_id "
            + BOOKER_JOINS + OUTCOME_JOINS;
    private static final String Q_DAILY = THERAPIST_COLUMNS + THERAPIST_FROM
            + "WHERE ss.therapist_account_id = ? AND ss.session_date = ? "
            + "  AND ss.session_status IN (N'Scheduled', N'Completed', N'No-Show') "
            + "ORDER BY ss.start_time";
    private static final String Q_DAILY_ADMIN = THERAPIST_COLUMNS + THERAPIST_FROM
            + "WHERE ss.session_date = ? "
            + "  AND ss.session_status IN (N'Scheduled', N'Completed', N'No-Show') "
            + "ORDER BY ss.start_time, ss.session_id";
    private static final String Q_DETAIL = THERAPIST_COLUMNS + ", ss.notes " + THERAPIST_FROM
            + "WHERE ss.session_id = ? AND ss.therapist_account_id = ? "
            + "  AND ss.session_status IN (N'Scheduled', N'Completed', N'No-Show')";
    private static final String Q_DETAIL_ADMIN = THERAPIST_COLUMNS + ", ss.notes " + THERAPIST_FROM
            + "WHERE ss.session_id = ? "
            + "  AND ss.session_status IN (N'Scheduled', N'Completed', N'No-Show')";

    // Gói B — người huỷ + lý do (KHÔNG đọc cancel_note: ghi chú riêng của therapist không ra màn khách / lễ tân)
    private static final String CANCEL_COLUMNS =
            ", ss.cancelled_by_role, ss.cancel_reason_code, ss.cancel_reason_text, ss.cancelled_at, "
            + "cxa.full_name AS cancelled_by_name ";
    private static final String CANCEL_JOINS =
            "LEFT JOIN account cxa       ON cxa.account_id       = ss.cancelled_by_account_id ";
    private static final String GUEST_COLUMNS =
            "SELECT ss.session_id, ss.room_booking_id, ss.recipient_guest_profile_id, ss.recipient_declaration_id, "
            + "ss.spa_service_id, ss.session_date, ss.start_time, ss.end_time, ss.session_status, ss.is_extra, ss.payment_mode, "
            + "ss.charge_amount, sv.service_name, tr.room_name, a.full_name AS therapist_name, "
            + "ss.therapist_account_id " + BOOKER_COLUMNS + CANCEL_COLUMNS
            + "FROM spa_session ss "
            + "JOIN spa_service sv    ON sv.spa_service_id    = ss.spa_service_id "
            + "JOIN treatment_room tr ON tr.treatment_room_id = ss.treatment_room_id "
            + "JOIN account a         ON a.account_id         = ss.therapist_account_id "
            + BOOKER_JOINS + CANCEL_JOINS;
    private static final String Q_MY = GUEST_COLUMNS
            + "WHERE ss.recipient_guest_profile_id = ? AND ss.end_time > ? AND ss.session_status = N'Scheduled' "
            + "ORDER BY ss.start_time";
    private static final String Q_MY_DECL = GUEST_COLUMNS
            + "WHERE ss.recipient_declaration_id = ? AND ss.end_time > ? AND ss.session_status = N'Scheduled' "
            + "ORDER BY ss.start_time";
    // Gói B: lịch trình có thêm buổi bị PHÍA SPA huỷ (therapist / lễ tân / Admin) để khách biết; buổi khách tự huỷ vẫn ẩn
    private static final String Q_ROOM = GUEST_COLUMNS
            + "WHERE ss.room_booking_id = ? AND (ss.session_status <> N'Cancelled' "
            + "  OR ss.cancelled_by_role IN (N'THERAPIST', N'RECEPTION', N'ADMIN')) "
            + "ORDER BY ss.start_time, ss.session_id";
    private static final String Q_OWNER = GUEST_COLUMNS
            + "WHERE ss.session_id = ? AND ss.recipient_guest_profile_id = ?";
    private static final String Q_ROW = GUEST_COLUMNS + "WHERE ss.session_id = ?";

    private static final String Q_STAY_SESSIONS =
            "SELECT ss.session_id, ss.start_time, ss.end_time, ss.is_extra, ss.payment_mode, ss.charge_amount, "
            + "sv.service_name, tr.room_name, COALESCE(ga.full_name, rd.guest_name) AS guest_name, "
            + "ta.full_name AS therapist_name, ss.therapist_account_id " + BOOKER_COLUMNS
            + "FROM spa_session ss "
            + "JOIN spa_service sv    ON sv.spa_service_id    = ss.spa_service_id "
            + "JOIN treatment_room tr ON tr.treatment_room_id = ss.treatment_room_id "
            + "LEFT JOIN guest_profile gp ON gp.guest_profile_id = ss.recipient_guest_profile_id "
            + "LEFT JOIN account ga       ON ga.account_id       = gp.account_id "
            + "LEFT JOIN residence_declaration rd ON rd.declaration_id = ss.recipient_declaration_id "
            + "JOIN account ta        ON ta.account_id        = ss.therapist_account_id "
            + BOOKER_JOINS
            + "WHERE ss.room_booking_id = ? AND ss.session_status = N'Scheduled' AND ss.start_time > ? "
            + "ORDER BY ss.start_time";

    // Gói A — buổi đã bắt đầu của phòng (đang diễn ra / quá giờ chưa đóng / đã đóng), mới nhất trước
    private static final String Q_STAY_STARTED =
            "SELECT ss.session_id, ss.start_time, ss.end_time, ss.is_extra, ss.payment_mode, ss.charge_amount, "
            + "ss.session_status, sv.service_name, tr.room_name, COALESCE(ga.full_name, rd.guest_name) AS guest_name, "
            + "ta.full_name AS therapist_name " + BOOKER_COLUMNS + OUTCOME_COLUMNS
            + "FROM spa_session ss "
            + "JOIN spa_service sv    ON sv.spa_service_id    = ss.spa_service_id "
            + "JOIN treatment_room tr ON tr.treatment_room_id = ss.treatment_room_id "
            + "LEFT JOIN guest_profile gp ON gp.guest_profile_id = ss.recipient_guest_profile_id "
            + "LEFT JOIN account ga       ON ga.account_id       = gp.account_id "
            + "LEFT JOIN residence_declaration rd ON rd.declaration_id = ss.recipient_declaration_id "
            + "JOIN account ta        ON ta.account_id        = ss.therapist_account_id "
            + BOOKER_JOINS + OUTCOME_JOINS
            + "WHERE ss.room_booking_id = ? AND ss.session_status IN (N'Scheduled', N'Completed', N'No-Show') "
            + "  AND ss.start_time <= ? "
            + "ORDER BY ss.start_time DESC, ss.session_id DESC";

    // Gói A — buổi Scheduled đã qua giờ kết thúc mà chưa ai đóng (danh sách nhắc của lễ tân)
    private static final String Q_OVERDUE =
            "SELECT ss.session_id, ss.room_booking_id, rb.assigned_villa_number, ss.start_time, ss.end_time, "
            + "COALESCE(ga.full_name, rd.guest_name) AS guest_name, ta.full_name AS therapist_name, sv.service_name "
            + "FROM spa_session ss "
            + "JOIN room_booking rb   ON rb.room_booking_id   = ss.room_booking_id "
            + "JOIN spa_service sv    ON sv.spa_service_id    = ss.spa_service_id "
            + "JOIN account ta        ON ta.account_id        = ss.therapist_account_id "
            + "LEFT JOIN guest_profile gp ON gp.guest_profile_id = ss.recipient_guest_profile_id "
            + "LEFT JOIN account ga       ON ga.account_id       = gp.account_id "
            + "LEFT JOIN residence_declaration rd ON rd.declaration_id = ss.recipient_declaration_id "
            + "WHERE ss.session_status = N'Scheduled' AND ss.end_time <= ? "
            + "ORDER BY ss.end_time, ss.session_id";

    // Gói B — buổi chưa kết thúc của một therapist (cảnh báo khi khoá tài khoản)
    private static final String Q_THERAPIST_UPCOMING = THERAPIST_COLUMNS + THERAPIST_FROM
            + "WHERE ss.therapist_account_id = ? AND ss.session_status = N'Scheduled' AND ss.end_time > ? "
            + "ORDER BY ss.start_time, ss.session_id";

    // ===== CHO MODULE 5 (BR-02) =====
    private static final String Q_UNFINISHED =
            "SELECT COUNT(*) FROM spa_session WHERE room_booking_id = ? AND session_status = N'Scheduled'";

    @Override
    public boolean existsOverlapForTherapist(Connection conn, int therapistAccountId, LocalDateTime start,
            LocalDateTime end, Integer excludeSessionId) throws SQLException {
        // BR-01: chồng lấn therapist — caller đã khoá account therapist
        return overlap(conn, Q_OVL_T, therapistAccountId, start, end, excludeSessionId);
    }

    @Override
    public boolean existsOverlapForRoom(Connection conn, int treatmentRoomId, LocalDateTime start, LocalDateTime end,
            Integer excludeSessionId) throws SQLException {
        // BR-01: chồng lấn phòng trị liệu — caller đã khoá treatment_room
        return overlap(conn, Q_OVL_R, treatmentRoomId, start, end, excludeSessionId);
    }

    @Override
    public boolean existsOverlapForRecipient(Connection conn, int recipientGuestProfileId, LocalDateTime start,
            LocalDateTime end, Integer excludeSessionId) throws SQLException {
        // BR-01: chồng lấn người nhận (I5) — caller đã khoá guest_profile
        return overlap(conn, Q_OVL_G, recipientGuestProfileId, start, end, excludeSessionId);
    }

    @Override
    public boolean existsOverlapForDeclaration(Connection conn, int declarationId, LocalDateTime start,
            LocalDateTime end, Integer excludeSessionId) throws SQLException {
        // BR-01: chồng lấn khách chỉ có bản khai lưu trú — caller đã khoá room_booking của người này
        return overlap(conn, Q_OVL_D, declarationId, start, end, excludeSessionId);
    }

    @Override
    public List<OccupiedInterval> findOccupyingByDate(LocalDate date, Integer excludeSessionId) throws SQLException {
        List<OccupiedInterval> intervals = new ArrayList<>();
        try (Connection conn = DbContext.getConnection(); PreparedStatement ps = conn.prepareStatement(Q_BLOCKING)) {
            ps.setDate(1, Date.valueOf(date));
            setNullableInt(ps, 2, excludeSessionId);
            setNullableInt(ps, 3, excludeSessionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    intervals.add(new OccupiedInterval(rs.getInt("session_id"),
                            rs.getInt("recipient_guest_profile_id"),
                            rs.getInt("therapist_account_id"), rs.getInt("treatment_room_id"),
                            rs.getTimestamp("start_time").toLocalDateTime(),
                            rs.getTimestamp("end_time").toLocalDateTime(),
                            rs.getInt("room_booking_id"), rs.getInt("spa_service_id")));
                }
            }
        }
        return intervals;
    }

    @Override
    public boolean isRoomAvailable(Connection conn, TreatmentRoom room, LocalDateTime start, LocalDateTime end,
            Integer excludeSessionId, int roomBookingId, int spaServiceId) throws SQLException {
        // BR-01: phòng 1 chỗ giữ nguyên luật I4; phòng nhiều chỗ đếm chỗ + kiểm tra cùng buổi đôi (RoomSharing)
        if (room.getCapacity() <= 1) {
            return !existsOverlapForRoom(conn, room.getTreatmentRoomId(), start, end, excludeSessionId);
        }
        List<OccupiedInterval> overlapping = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(Q_ROOM_OVERLAPS)) {
            ps.setInt(1, room.getTreatmentRoomId());
            ps.setTimestamp(2, Timestamp.valueOf(end));
            ps.setTimestamp(3, Timestamp.valueOf(start));
            setNullableInt(ps, 4, excludeSessionId);
            setNullableInt(ps, 5, excludeSessionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    overlapping.add(new OccupiedInterval(rs.getInt("session_id"),
                            rs.getInt("recipient_guest_profile_id"), rs.getInt("therapist_account_id"),
                            rs.getInt("treatment_room_id"), rs.getTimestamp("start_time").toLocalDateTime(),
                            rs.getTimestamp("end_time").toLocalDateTime(), rs.getInt("room_booking_id"),
                            rs.getInt("spa_service_id")));
                }
            }
        }
        return RoomSharing.fits(room.getCapacity(), overlapping, roomBookingId, spaServiceId, start, end);
    }

    @Override
    public int countIncludedUsed(Connection conn, int roomBookingId) throws SQLException {
        // Q6: đếm buổi trong gói đã dùng của phòng (D3) — khi đặt, SpaBookingEngine gọi dưới khoá room_booking
        try (PreparedStatement ps = conn.prepareStatement(Q_CREDIT)) {
            ps.setInt(1, roomBookingId);
            return singleInt(ps);
        }
    }

    // [GIẢI THÍCH] Ví dụ tầng DAO: chạy SQL bằng PreparedStatement, điền giá trị vào từng dấu ? (chống SQL Injection).
    // Dùng chung "conn" của transaction mà Service đã mở, nên đếm được ngay dưới khoá. Phục vụ luật 3 buổi/ngày.
    // [GIẢI THÍCH] NÓI GỌN: đếm số buổi (không tính buổi huỷ) của một người trong một ngày; khi đổi giờ thì không đếm chính buổi đang đổi.
    // Kết quả dùng cho luật 3 buổi/ngày; vì chạy trên conn của transaction đang giữ khoá nên con số không bị lệch.
    @Override
    public int countRecipientSessionsOnDate(Connection conn, int recipientKey, LocalDate date,
            Integer excludeSessionId) throws SQLException {
        // RR-LH-1: khoá người nhận > 0 là guest_profile_id, < 0 là −declaration_id (RecipientKey)
        // [GIẢI THÍCH] Người có tài khoản (key > 0) đếm theo guest_profile_id; người chỉ có tên khai báo (key < 0) đếm theo declaration_id.
        String sql = recipientKey > 0 ? Q_DAY_COUNT_G : Q_DAY_COUNT_D;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            // [GIẢI THÍCH] try-with-resources: PreparedStatement tự đóng khi ra khỏi khối. setInt / setDate điền giá trị theo thứ tự dấu ?.
            ps.setInt(1, Math.abs(recipientKey));
            ps.setDate(2, Date.valueOf(date));
            setNullableInt(ps, 3, excludeSessionId);
            setNullableInt(ps, 4, excludeSessionId);
            // [GIẢI THÍCH] singleInt: chạy executeQuery() và đọc cột đầu tiên của dòng đầu tiên (kết quả COUNT(*)).
            return singleInt(ps);
        }
    }

    @Override
    public int countGuestCancelsBetween(Connection conn, int roomBookingId, LocalDateTime from, LocalDateTime to)
            throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(Q_GUEST_CANCELS)) {
            ps.setInt(1, roomBookingId);
            ps.setTimestamp(2, Timestamp.valueOf(from));
            ps.setTimestamp(3, Timestamp.valueOf(to));
            return singleInt(ps);
        }
    }

    @Override
    public int countIncludedUsedByService(Connection conn, int roomBookingId, int spaServiceId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(Q_CREDIT_SVC)) {
            ps.setInt(1, roomBookingId);
            ps.setInt(2, spaServiceId);
            return singleInt(ps);
        }
    }

    @Override
    public int insert(Connection conn, SpaSession session) throws SQLException {
        // BR-01: chỉ gọi sau khi SpaBookingEngine đã khoá và kiểm tra chồng lấn trong cùng transaction
        try (PreparedStatement ps = conn.prepareStatement(Q_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, session.getRoomBookingId());
            // Người nhận là tài khoản → ghi guest_profile; khách chỉ có bản khai lưu trú → ghi declaration (cột kia NULL)
            if (session.getRecipientGuestProfileId() > 0) {
                ps.setInt(2, session.getRecipientGuestProfileId());
            } else {
                ps.setNull(2, Types.INTEGER);
            }
            ps.setInt(3, session.getSpaServiceId());
            ps.setInt(4, session.getTherapistAccountId());
            ps.setInt(5, session.getTreatmentRoomId());
            ps.setDate(6, Date.valueOf(session.getSessionDate()));
            ps.setTimestamp(7, Timestamp.valueOf(session.getStartTime()));
            ps.setTimestamp(8, Timestamp.valueOf(session.getEndTime()));
            ps.setBoolean(9, session.isExtra());
            if (session.getPaymentMode() == null) {
                ps.setNull(10, Types.NVARCHAR);
            } else {
                ps.setString(10, session.getPaymentMode());
            }
            if (session.getChargeAmount() == null) {
                ps.setNull(11, Types.DECIMAL);
            } else {
                ps.setBigDecimal(11, session.getChargeAmount());
            }
            // Data BR #5: notes đã được Service mã hoá trước khi xuống DAO
            if (session.getNotes() == null) {
                ps.setNull(12, Types.NVARCHAR);
            } else {
                ps.setString(12, session.getNotes());
            }
            if (session.getRecipientDeclarationId() > 0) {
                ps.setInt(13, session.getRecipientDeclarationId());
            } else {
                ps.setNull(13, Types.INTEGER);
            }
            // Q25: người đặt lịch (tối đa một trong hai cột) + tài khoản đã bấm đặt
            setOptionalId(ps, 14, session.getBookedByGuestProfileId());
            setOptionalId(ps, 15, session.getBookedByDeclarationId());
            setOptionalId(ps, 16, session.getBookedByAccountId());
            // SYNC [S23]: buổi thứ hai của cặp mang mã cặp ngay khi ghi; buổi đơn → NULL
            setOptionalId(ps, 17, session.getCoupleGroupId());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("No generated key for spa_session");
                }
                return keys.getInt(1);
            }
        }
    }

    @Override
    public int setCoupleGroup(Connection conn, int sessionId, int coupleGroupId) throws SQLException {
        // SYNC [S23]: chỉ gọi từ SpaBookingEngine, cùng transaction với lúc ghi cặp
        try (PreparedStatement ps = conn.prepareStatement(Q_SET_COUPLE)) {
            ps.setInt(1, coupleGroupId);
            ps.setInt(2, sessionId);
            return ps.executeUpdate();
        }
    }

    @Override
    public Integer findCouplePartnerId(Connection conn, int sessionId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(Q_COUPLE_PARTNER)) {
            ps.setInt(1, sessionId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : null;
            }
        }
    }

    @Override
    public List<Integer> findRoomOverlapSessionIds(Connection conn, int treatmentRoomId, LocalDateTime start,
            LocalDateTime end) throws SQLException {
        // BR-01: gọi dưới khoá phòng (SpaBookingEngine) — Data BR #6: nửa mở [start, end)
        List<Integer> ids = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(Q_ROOM_OVERLAP_IDS)) {
            ps.setInt(1, treatmentRoomId);
            ps.setTimestamp(2, Timestamp.valueOf(end));
            ps.setTimestamp(3, Timestamp.valueOf(start));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getInt(1));
                }
            }
        }
        return ids;
    }

    @Override
    public int updateSchedule(Connection conn, SpaSession session) throws SQLException {
        // AF11-2: CAS — chỉ cập nhật khi buổi vẫn Scheduled
        try (PreparedStatement ps = conn.prepareStatement(Q_RESCHEDULE)) {
            ps.setInt(1, session.getTherapistAccountId());
            ps.setInt(2, session.getTreatmentRoomId());
            ps.setDate(3, Date.valueOf(session.getSessionDate()));
            ps.setTimestamp(4, Timestamp.valueOf(session.getStartTime()));
            ps.setTimestamp(5, Timestamp.valueOf(session.getEndTime()));
            ps.setInt(6, session.getSessionId());
            return ps.executeUpdate();
        }
    }

    @Override
    public int updateStatusByTherapist(Connection conn, int sessionId, int therapistAccountId, String toDbValue,
            LocalDateTime completedAt, LocalDateTime recordedAt) throws SQLException {
        // UC14 / BR-03: CAS Scheduled → Completed / No-Show, chỉ khi đúng therapist của buổi; gói A: ghi người đóng
        try (PreparedStatement ps = conn.prepareStatement(Q_STATUS)) {
            ps.setString(1, toDbValue);
            setNullableTime(ps, 2, completedAt);
            ps.setTimestamp(3, Timestamp.valueOf(recordedAt));
            ps.setInt(4, therapistAccountId);
            ps.setInt(5, sessionId);
            ps.setInt(6, therapistAccountId);
            return ps.executeUpdate();
        }
    }

    @Override
    public int closeScheduledByStaff(Connection conn, int sessionId, String toDbValue, LocalDateTime completedAt,
            LocalDateTime recordedAt, int byAccountId, String source) throws SQLException {
        // Gói A: lễ tân / Admin đóng buổi (quyền + giờ kết thúc đã kiểm ở Service); CAS ngăn ghi đè trạng thái
        try (PreparedStatement ps = conn.prepareStatement(Q_CLOSE_STAFF)) {
            ps.setString(1, toDbValue);
            setNullableTime(ps, 2, completedAt);
            ps.setTimestamp(3, Timestamp.valueOf(recordedAt));
            ps.setInt(4, byAccountId);
            ps.setString(5, source);
            ps.setInt(6, sessionId);
            return ps.executeUpdate();
        }
    }

    @Override
    public int correctClosedOutcome(Connection conn, int sessionId, String fromDbValue, String toDbValue,
            LocalDateTime completedAt, LocalDateTime recordedAt, int adminAccountId, String reason)
            throws SQLException {
        // Gói A: Admin hiệu chỉnh Completed ↔ No-Show — CAS theo trạng thái cũ để không ghi đè thao tác đồng thời
        try (PreparedStatement ps = conn.prepareStatement(Q_CORRECT)) {
            ps.setString(1, toDbValue);
            setNullableTime(ps, 2, completedAt);
            ps.setTimestamp(3, Timestamp.valueOf(recordedAt));
            ps.setInt(4, adminAccountId);
            ps.setString(5, reason);
            ps.setInt(6, sessionId);
            ps.setString(7, fromDbValue);
            return ps.executeUpdate();
        }
    }

    @Override
    public int cancelClosedByAdmin(Connection conn, int sessionId, String fromDbValue, LocalDateTime cancelledAt,
            int adminAccountId, String reason) throws SQLException {
        // Gói A: Admin chuyển buổi đã đóng thành huỷ (hoàn credit; dòng phí âm do SpaBookingEngine ghi cùng transaction)
        try (PreparedStatement ps = conn.prepareStatement(Q_CORRECT_CANCEL)) {
            ps.setTimestamp(1, Timestamp.valueOf(cancelledAt));
            ps.setInt(2, adminAccountId);
            ps.setString(3, reason);
            ps.setInt(4, sessionId);
            ps.setString(5, fromDbValue);
            return ps.executeUpdate();
        }
    }

    @Override
    public List<OverdueSessionRow> findOverdueScheduled(LocalDateTime endedAtOrBefore) throws SQLException {
        List<OverdueSessionRow> rows = new ArrayList<>();
        try (Connection conn = DbContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(Q_OVERDUE)) {
            ps.setTimestamp(1, Timestamp.valueOf(endedAtOrBefore));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new OverdueSessionRow(rs.getInt("session_id"), rs.getInt("room_booking_id"),
                            rs.getString("assigned_villa_number"), rs.getTimestamp("start_time").toLocalDateTime(),
                            rs.getTimestamp("end_time").toLocalDateTime(), rs.getString("guest_name"),
                            rs.getString("therapist_name"), rs.getString("service_name")));
                }
            }
        }
        return rows;
    }

    @Override
    public List<StaySessionRow> findStartedByRoomBooking(int roomBookingId, LocalDateTime now) throws SQLException {
        List<StaySessionRow> rows = new ArrayList<>();
        try (Connection conn = DbContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(Q_STAY_STARTED)) {
            ps.setInt(1, roomBookingId);
            ps.setTimestamp(2, Timestamp.valueOf(now));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new StaySessionRow(rs.getInt("session_id"),
                            rs.getTimestamp("start_time").toLocalDateTime(),
                            rs.getTimestamp("end_time").toLocalDateTime(), rs.getBoolean("is_extra"),
                            rs.getString("payment_mode"), rs.getBigDecimal("charge_amount"),
                            rs.getString("service_name"), rs.getString("room_name"), rs.getString("guest_name"),
                            rs.getString("therapist_name"), bookedBy(rs), rs.getString("session_status"),
                            outcome(rs)));
                }
            }
        }
        return rows;
    }

    private static void setNullableTime(PreparedStatement ps, int index, LocalDateTime value) throws SQLException {
        if (value == null) {
            ps.setNull(index, Types.TIMESTAMP);
        } else {
            ps.setTimestamp(index, Timestamp.valueOf(value));
        }
    }

    @Override
    public int cancelScheduled(Connection conn, int sessionId, LocalDateTime cancelledAt, int byAccountId,
            String role, String reasonCode, String reasonText, String noteEncrypted) throws SQLException {
        // L21 / gói B: CAS Scheduled → Cancelled (không xoá dòng), ghi người huỷ + lý do
        try (PreparedStatement ps = conn.prepareStatement(Q_CANCEL)) {
            ps.setTimestamp(1, Timestamp.valueOf(cancelledAt));
            ps.setInt(2, byAccountId);
            ps.setString(3, role);
            ps.setString(4, reasonCode);
            setNullableString(ps, 5, reasonText);
            setNullableString(ps, 6, noteEncrypted);
            ps.setInt(7, sessionId);
            return ps.executeUpdate();
        }
    }

    @Override
    public int updateTherapist(Connection conn, int sessionId, int fromTherapistAccountId,
            int toTherapistAccountId) throws SQLException {
        // Gói B: đổi therapist, giữ giờ + phòng — CAS theo therapist cũ để không ghi đè thao tác đồng thời
        try (PreparedStatement ps = conn.prepareStatement(Q_REASSIGN)) {
            ps.setInt(1, toTherapistAccountId);
            ps.setInt(2, sessionId);
            ps.setInt(3, fromTherapistAccountId);
            return ps.executeUpdate();
        }
    }

    @Override
    public List<TherapistSessionRow> findUpcomingForTherapist(int therapistAccountId, LocalDateTime now)
            throws SQLException {
        List<TherapistSessionRow> rows = new ArrayList<>();
        try (Connection conn = DbContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(Q_THERAPIST_UPCOMING)) {
            ps.setInt(1, therapistAccountId);
            ps.setTimestamp(2, Timestamp.valueOf(now));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(mapTherapistRow(rs, false));
                }
            }
        }
        return rows;
    }

    private static void setNullableString(PreparedStatement ps, int index, String value) throws SQLException {
        if (value == null) {
            ps.setNull(index, Types.NVARCHAR);
        } else {
            ps.setString(index, value);
        }
    }

    @Override
    public SpaSession findSessionById(Connection conn, int sessionId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(Q_SESSION)) {
            ps.setInt(1, sessionId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapSession(rs) : null;
            }
        }
    }

    @Override
    public List<TherapistSessionRow> findDailyForTherapist(int therapistAccountId, LocalDate date)
            throws SQLException {
        List<TherapistSessionRow> rows = new ArrayList<>();
        // BR-03: lọc therapist_account_id trong SQL — therapist chỉ thấy lịch của mình
        try (Connection conn = DbContext.getConnection(); PreparedStatement ps = conn.prepareStatement(Q_DAILY)) {
            ps.setInt(1, therapistAccountId);
            ps.setDate(2, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(mapTherapistRow(rs, false));
                }
            }
        }
        return rows;
    }

    @Override
    public List<TherapistSessionRow> findDailyForAdmin(LocalDate date) throws SQLException {
        List<TherapistSessionRow> rows = new ArrayList<>();
        // BR-03: chỉ dùng trong Admin oversight; Q_DAILY_ADMIN tuyệt đối không chọn ss.notes.
        try (Connection conn = DbContext.getConnection(); PreparedStatement ps = conn.prepareStatement(Q_DAILY_ADMIN)) {
            ps.setDate(1, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(mapTherapistRow(rs, false));
                }
            }
        }
        return rows;
    }

    @Override
    public TherapistSessionRow findByIdAndTherapist(int sessionId, int therapistAccountId) throws SQLException {
        // BR-03: lọc theo therapist_account_id trong SQL — không trả phiên của therapist khác
        try (Connection conn = DbContext.getConnection(); PreparedStatement ps = conn.prepareStatement(Q_DETAIL)) {
            ps.setInt(1, sessionId);
            ps.setInt(2, therapistAccountId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapTherapistRow(rs, true) : null;
            }
        }
    }

    @Override
    public TherapistSessionRow findByIdForAdmin(int sessionId) throws SQLException {
        // BR-03: chỉ được gọi từ luồng Admin therapist đã được AuthFilter cho phép; không chọn health_profile.
        try (Connection conn = DbContext.getConnection(); PreparedStatement ps = conn.prepareStatement(Q_DETAIL_ADMIN)) {
            ps.setInt(1, sessionId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapTherapistRow(rs, true) : null;
            }
        }
    }

    @Override
    public List<GuestSessionRow> findUpcomingByRecipient(int recipientGuestProfileId, LocalDateTime now)
            throws SQLException {
        List<GuestSessionRow> rows = new ArrayList<>();
        try (Connection conn = DbContext.getConnection(); PreparedStatement ps = conn.prepareStatement(Q_MY)) {
            ps.setInt(1, recipientGuestProfileId);
            ps.setTimestamp(2, Timestamp.valueOf(now));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(mapGuestRow(rs));
                }
            }
        }
        return rows;
    }

    @Override
    public List<GuestSessionRow> findUpcomingByDeclaration(int declarationId, LocalDateTime now)
            throws SQLException {
        List<GuestSessionRow> rows = new ArrayList<>();
        try (Connection conn = DbContext.getConnection(); PreparedStatement ps = conn.prepareStatement(Q_MY_DECL)) {
            ps.setInt(1, declarationId);
            ps.setTimestamp(2, Timestamp.valueOf(now));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(mapGuestRow(rs));
                }
            }
        }
        return rows;
    }

    @Override
    public List<GuestSessionRow> findByRoomBooking(int roomBookingId) throws SQLException {
        List<GuestSessionRow> rows = new ArrayList<>();
        try (Connection conn = DbContext.getConnection(); PreparedStatement ps = conn.prepareStatement(Q_ROOM)) {
            ps.setInt(1, roomBookingId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(mapGuestRow(rs));
                }
            }
        }
        return rows;
    }

    @Override
    public GuestSessionRow findByIdForRecipient(int sessionId, int recipientGuestProfileId) throws SQLException {
        // BR-03: lọc theo người nhận trong SQL — khách chỉ thấy buổi của mình
        try (Connection conn = DbContext.getConnection(); PreparedStatement ps = conn.prepareStatement(Q_OWNER)) {
            ps.setInt(1, sessionId);
            ps.setInt(2, recipientGuestProfileId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapGuestRow(rs) : null;
            }
        }
    }

    @Override
    public GuestSessionRow findRowById(int sessionId) throws SQLException {
        try (Connection conn = DbContext.getConnection(); PreparedStatement ps = conn.prepareStatement(Q_ROW)) {
            ps.setInt(1, sessionId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapGuestRow(rs) : null;
            }
        }
    }

    @Override
    public List<StaySessionRow> findUpcomingByRoomBooking(int roomBookingId, LocalDateTime now) throws SQLException {
        List<StaySessionRow> rows = new ArrayList<>();
        try (Connection conn = DbContext.getConnection();
                PreparedStatement ps = conn.prepareStatement(Q_STAY_SESSIONS)) {
            ps.setInt(1, roomBookingId);
            ps.setTimestamp(2, Timestamp.valueOf(now));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new StaySessionRow(rs.getInt("session_id"),
                            rs.getTimestamp("start_time").toLocalDateTime(),
                            rs.getTimestamp("end_time").toLocalDateTime(), rs.getBoolean("is_extra"),
                            rs.getString("payment_mode"), rs.getBigDecimal("charge_amount"),
                            rs.getString("service_name"), rs.getString("room_name"), rs.getString("guest_name"),
                            rs.getString("therapist_name"), bookedBy(rs), null, null,
                            rs.getInt("therapist_account_id")));
                }
            }
        }
        return rows;
    }

    @Override
    public int countUnfinishedByRoomBooking(Connection conn, int roomBookingId) throws SQLException {
        // BR-02: còn buổi Scheduled thì Module 5 không cho check-out
        try (PreparedStatement ps = conn.prepareStatement(Q_UNFINISHED)) {
            ps.setInt(1, roomBookingId);
            return singleInt(ps);
        }
    }

    // ----------------------------------------------------------------- helpers

    /** BR-01: kiểm tra chồng lấn khoảng thời gian (chỉ tính buổi Scheduled, loại trừ buổi đang đổi lịch). */
    private static boolean overlap(Connection conn, String sql, int resourceId, LocalDateTime start, LocalDateTime end,
            Integer excludeSessionId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, resourceId);
            ps.setTimestamp(2, Timestamp.valueOf(end));     // start phiên cũ < end phiên mới
            ps.setTimestamp(3, Timestamp.valueOf(start));   // end phiên cũ   > start phiên mới
            setNullableInt(ps, 4, excludeSessionId);
            setNullableInt(ps, 5, excludeSessionId);
            return singleInt(ps) == 1;
        }
    }

    private static void setNullableInt(PreparedStatement ps, int index, Integer value) throws SQLException {
        if (value == null) {
            ps.setNull(index, Types.INTEGER);
        } else {
            ps.setInt(index, value);
        }
    }

    private static int singleInt(PreparedStatement ps) throws SQLException {
        try (ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    static SpaSession mapSession(ResultSet rs) throws SQLException {
        SpaSession session = new SpaSession();
        session.setSessionId(rs.getInt("session_id"));
        session.setRoomBookingId(rs.getInt("room_booking_id"));
        session.setRecipientGuestProfileId(rs.getInt("recipient_guest_profile_id"));
        session.setRecipientDeclarationId(rs.getInt("recipient_declaration_id"));
        session.setSpaServiceId(rs.getInt("spa_service_id"));
        session.setTherapistAccountId(rs.getInt("therapist_account_id"));
        session.setTreatmentRoomId(rs.getInt("treatment_room_id"));
        session.setSessionDate(rs.getDate("session_date").toLocalDate());
        session.setStartTime(rs.getTimestamp("start_time").toLocalDateTime());
        session.setEndTime(rs.getTimestamp("end_time").toLocalDateTime());
        session.setSessionStatus(rs.getString("session_status"));
        session.setExtra(rs.getBoolean("is_extra"));
        session.setPaymentMode(rs.getString("payment_mode"));
        session.setChargeAmount(rs.getBigDecimal("charge_amount"));
        return session;
    }

    /** BR-03: cột {@code notes} (ghi chú khách, đã mã hoá) chỉ đọc cho Session Details của chính therapist. */
    private static TherapistSessionRow mapTherapistRow(ResultSet rs, boolean withNotes) throws SQLException {
        return new TherapistSessionRow(rs.getInt("session_id"), rs.getDate("session_date").toLocalDate(),
                rs.getTimestamp("start_time").toLocalDateTime(), rs.getTimestamp("end_time").toLocalDateTime(),
                rs.getString("session_status"), rs.getBoolean("is_extra"), rs.getString("guest_name"),
                rs.getString("therapist_name"), rs.getString("service_name"), rs.getString("room_name"), rs.getString("assigned_villa_number"),
                withNotes ? rs.getString("notes") : null, bookedBy(rs), outcome(rs));
    }

    /** Gói A: người đã đóng buổi của dòng đang đọc (các cột của {@link #OUTCOME_COLUMNS}). */
    private static SpaOutcome outcome(ResultSet rs) throws SQLException {
        Timestamp recordedAt = rs.getTimestamp("outcome_recorded_at");
        return SpaOutcome.of(rs.getString("outcome_source"), rs.getString("outcome_by_name"),
                recordedAt == null ? null : recordedAt.toLocalDateTime(), rs.getString("outcome_correction_reason"));
    }

    /** Q25: người đặt lịch của dòng đang đọc (các cột của {@link #BOOKER_COLUMNS}). */
    private static SpaBookedBy bookedBy(ResultSet rs) throws SQLException {
        return SpaBookedBy.of(rs.getString("booked_by_name"), rs.getString("booked_by_account_name"),
                "Staff".equals(rs.getString("booked_by_account_type")), rs.getInt("booked_via_other") == 1);
    }

    private static void setOptionalId(PreparedStatement ps, int index, int id) throws SQLException {
        if (id > 0) {
            ps.setInt(index, id);
        } else {
            ps.setNull(index, Types.INTEGER);
        }
    }

    private static GuestSessionRow mapGuestRow(ResultSet rs) throws SQLException {
        return new GuestSessionRow(rs.getInt("session_id"), rs.getInt("room_booking_id"),
                rs.getInt("recipient_guest_profile_id"), rs.getInt("spa_service_id"),
                rs.getDate("session_date").toLocalDate(), rs.getTimestamp("start_time").toLocalDateTime(),
                rs.getTimestamp("end_time").toLocalDateTime(), rs.getString("session_status"),
                rs.getBoolean("is_extra"), rs.getString("payment_mode"), rs.getBigDecimal("charge_amount"),
                rs.getString("service_name"), rs.getString("room_name"), rs.getString("therapist_name"),
                rs.getInt("therapist_account_id"), rs.getInt("recipient_declaration_id"), bookedBy(rs),
                cancelInfo(rs));
    }

    /** Gói B: người huỷ + lý do của dòng đang đọc (các cột của {@link #CANCEL_COLUMNS}). */
    private static SpaCancelInfo cancelInfo(ResultSet rs) throws SQLException {
        Timestamp at = rs.getTimestamp("cancelled_at");
        return SpaCancelInfo.of(rs.getString("cancelled_by_role"), rs.getString("cancel_reason_code"),
                rs.getString("cancel_reason_text"), rs.getString("cancelled_by_name"),
                at == null ? null : at.toLocalDateTime());
    }
}
