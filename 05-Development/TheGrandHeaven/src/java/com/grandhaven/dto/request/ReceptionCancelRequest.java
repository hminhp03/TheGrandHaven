package com.grandhaven.dto.request;

/**
 * ReceptionCancelRequest — lễ tân huỷ buổi kèm lý do (L21).
 *
 * <p>{@code reason} bắt buộc, ≤ spa.cancel.reasonMaxLength, không ghi thông tin sức khoẻ.
 *
 * <p>Layer:   DTO
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC15
 * <p>BR:      BR-07 (huỷ buổi trả phí → bù trừ dòng phí trên folio)
 * <p>Actor:   Receptionist
 *
 * <p>Spec: TS §8.3
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   reception-spa.jsp → ReceptionSpaServlet → [ReceptionCancelRequest] → ReceptionSpaServiceImpl.cancelSession()
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public record ReceptionCancelRequest(int sessionId, String reason, String reasonCode, boolean byAdmin) {

    /**
     * Như trước gói B: chỉ lý do tự nhập — mã lý do {@code OTHER}, người huỷ là lễ tân.
     */
    public ReceptionCancelRequest(int sessionId, String reason) {
        this(sessionId, reason, null, false);
    }
}
