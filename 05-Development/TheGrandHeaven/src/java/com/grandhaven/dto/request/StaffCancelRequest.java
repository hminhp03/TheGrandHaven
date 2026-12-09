package com.grandhaven.dto.request;

/**
 * StaffCancelRequest — therapist / Admin huỷ một buổi từ trang chi tiết buổi (gói B).
 *
 * <p>{@code reasonCode} bắt buộc, chọn từ danh sách cố định ({@code SpaCancelInfo.THERAPIST_CODES} cho therapist,
 * {@code STAFF_CODES} cho Admin). {@code note}: ghi chú riêng của therapist (tuỳ chọn) — được MÃ HOÁ, chỉ therapist /
 * Admin xem; Admin dùng {@code note} làm lý do tự nhập (bắt buộc với Admin).
 *
 * <p>Layer:   DTO
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC14
 * <p>BR:      BR-03 (không lộ ghi chú riêng cho khách / lễ tân), BR-07 (buổi trả phí: dòng phí âm)
 * <p>Actor:   Spa Therapist, Admin
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   session-detail.jsp → CancelSessionByStaffServlet → [StaffCancelRequest]
 *     → TherapistSessionServiceImpl.cancelByTherapist() / cancelForAdmin() → SpaBookingEngine.cancel()
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public record StaffCancelRequest(int sessionId, String reasonCode, String note) {
}
