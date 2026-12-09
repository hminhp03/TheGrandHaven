package com.grandhaven.dto.response;

/**
 * TherapistShift — một ca làm còn nhận khách, kết quả Q-SHIFT (đã lọc role Spa Therapist, account active).
 *
 * <p>Layer:   DTO
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC12
 * <p>BR:      Không có
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>Spec: TS §8.3
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   DB (therapist_schedule, account) → TherapistScheduleDaoImpl.findAvailableShiftsByDate() → [TherapistShift]
 *     → SlotFinderInput → SpaSlotFinder
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public record TherapistShift(int therapistAccountId, String therapistName, java.time.LocalDateTime start, java.time.LocalDateTime end) {
}
