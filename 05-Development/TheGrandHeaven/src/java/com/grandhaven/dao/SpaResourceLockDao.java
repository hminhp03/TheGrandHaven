package com.grandhaven.dao;

import com.grandhaven.dto.response.LockedStay;
import com.grandhaven.model.SpaSession;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * SpaResourceLockDao — khoá tài nguyên đặt lịch spa. Mỗi method là MỘT câu
 * {@code SELECT ... WITH (UPDLOCK, HOLDLOCK, ROWLOCK)} (ADR-M3-001). Gọi theo đúng thứ tự:
 * room_booking → spa_session → guest_profile → account → treatment_room (id tăng dần).
 *
 * <p>Layer:   DAO
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11, UC15
 * <p>BR:      BR-01
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>Spec: TS §8.2
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaBookingEngine → [SpaResourceLockDao] → DB (room_booking, spa_session, guest_profile, account,
 *       treatment_room)
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public interface SpaResourceLockDao {

    /** BR-01: Q-LOCK-RB (hạn mức phòng D3 + phạm vi folio); {@code null} nếu phòng không còn Checked-In. */
    LockedStay lockRoomBooking(Connection conn, int roomBookingId) throws SQLException;

    /** BR-01: Q-LOCK-SS (đổi lịch / huỷ); {@code null} nếu không có. */
    SpaSession lockSession(Connection conn, int sessionId) throws SQLException;

    /** BR-01: Q-LOCK-GP (người nhận — L16); trả account_id hoặc {@code null}. */
    Integer lockGuestProfile(Connection conn, int guestProfileId) throws SQLException;

    /** BR-01: Q-LOCK-TH; {@code false} nếu không phải therapist đang hoạt động (I8). */
    boolean lockTherapist(Connection conn, int therapistAccountId, String therapistRoleDbValue) throws SQLException;

    /** BR-01: Q-LOCK-TR; {@code false} nếu phòng Maintenance hoặc không có. */
    boolean lockTreatmentRoom(Connection conn, int treatmentRoomId) throws SQLException;
}
