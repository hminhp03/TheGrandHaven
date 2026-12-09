package com.grandhaven.dao;

import com.grandhaven.dto.response.TherapistShift;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * TherapistScheduleDao — ca làm của therapist, chỉ đọc (ca do {@code resort.sql} sinh — Q11).
 *
 * <p>Layer:   DAO
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11, UC12, UC15
 * <p>BR:      BR-01 (kiểm tra ca làm dưới khoá)
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>Spec: TS §8.2
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaAvailabilityServiceImpl / SpaBookingEngine → [TherapistScheduleDao] → DB (therapist_schedule)
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public interface TherapistScheduleDao {

    /** UC12: Q-SHIFT — ca làm còn mở trong ngày của các therapist hợp lệ. */
    List<TherapistShift> findAvailableShiftsByDate(LocalDate date, String therapistRoleDbValue) throws SQLException;

    /** Q11: Q-SHIFT-COVER (I12) — kiểm tra lại dưới khoá. */
    boolean existsShiftCovering(Connection conn, int therapistAccountId, LocalDate date, LocalDateTime start,
            LocalDateTime end) throws SQLException;
}
