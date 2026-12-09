package com.grandhaven.constant;

/**
 * HealthInfoStatus — tình trạng hồ sơ thể chất của người nhận trên màn hình Session Details (UC13, EF13-1).
 *
 * <p>Layer:   Constant
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC13 (EF13-1)
 * <p>BR:      BR-03 (therapist chỉ thấy PHYSICAL_CONDITION đã đồng ý)
 * <p>Actor:   Spa Therapist
 *
 * <p>ADR: ADR-M3-003
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   DB (health_profile.consent_given) → TherapistSessionServiceImpl.getSessionDetail() → [HealthInfoStatus]
 *     → SessionDetailResponse → session-detail.jsp
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public enum HealthInfoStatus {
    PROVIDED,
    NOT_CONSENTED,
    /** Khách chưa khai báo (EF13-1). */
    NONE
}
