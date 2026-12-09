package com.grandhaven.dto.request;

import com.grandhaven.constant.SpaSessionStatus;

/**
 * OutcomeCorrectionRequest — Admin hiệu chỉnh kết quả của buổi đã đóng (gói A).
 *
 * <p>{@code newStatus}: {@code COMPLETED}, {@code NO_SHOW} hoặc {@code CANCELLED}; {@code reason} bắt buộc.
 *
 * <p>Layer:   DTO
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC14
 * <p>BR:      BR-07 (chuyển thành huỷ: buổi trả phí ghi dòng phí âm)
 * <p>Actor:   Admin
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   session-detail.jsp (embed=admin) → CorrectSessionOutcomeServlet → [OutcomeCorrectionRequest]
 *     → TherapistSessionServiceImpl.correctOutcomeForAdmin()
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public record OutcomeCorrectionRequest(int sessionId, SpaSessionStatus newStatus, String reason) {
}
