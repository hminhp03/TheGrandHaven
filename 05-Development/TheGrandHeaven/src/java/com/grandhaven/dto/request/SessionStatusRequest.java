package com.grandhaven.dto.request;

import com.grandhaven.constant.SpaSessionStatus;

/**
 * SessionStatusRequest — therapist đánh dấu buổi (UC14).
 *
 * <p>Chỉ nhận {@code COMPLETED} / {@code NO_SHOW}.
 *
 * <p>Layer:   DTO
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC14
 * <p>BR:      BR-03 (therapist chỉ đánh dấu buổi của mình)
 * <p>Actor:   Spa Therapist
 *
 * <p>Spec: TS §8.3
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   session-detail.jsp → MarkSessionStatusServlet → [SessionStatusRequest]
 *     → TherapistSessionServiceImpl.markSessionStatus()
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public record SessionStatusRequest(int sessionId, SpaSessionStatus newStatus) {
}
