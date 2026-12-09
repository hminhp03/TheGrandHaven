package com.grandhaven.dto.request;

import java.time.LocalDateTime;

/**
 * SpaBookingRequest — khách đặt buổi trong gói (UC11 bước 6–7).
 *
 * <p>KHÔNG có {@code guestProfileId} hay giá — Service lấy từ session và DB (ADR-M3-007, ADR-M3-006).

 * <p>{@code roomBookingId} chỉ là LỰA CHỌN của khách khi tài khoản có nhiều phòng Checked-In (màn chọn phòng); Service
 * luôn kiểm tra khách là người đặt hoặc thành viên của phòng đó — không bao giờ tin giá trị này (ADR-M3-007).
 * {@code null} = tài khoản chỉ có một phòng, Service tự lấy.
 *
 * <p>Layer:   DTO
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11
 * <p>BR:      BR-01, Data BR #5 (notes được Service mã hoá)
 * <p>Actor:   Guest
 *
 * <p>Spec: TS §8.3
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   spa-time-slot.jsp → ScheduleSpaSessionServlet → [SpaBookingRequest] → SpaSessionServiceImpl.bookIncludedSession()
 * </pre>
 *
 * @param spaServiceId       dịch vụ
 * @param startTime          giờ bắt đầu (slot khách chọn)
 * @param therapistAccountId therapist gắn với slot
 * @param notes              ghi chú của khách (≤ spa.notes.maxLength), bản rõ — Service mã hoá
 * @param roomBookingId      phòng khách chọn (nhiều phòng Checked-In), hoặc {@code null}
 * @param recipientGuestProfileId người dùng liệu trình (một thành viên của phòng); {@code null} = chính khách đang
 *                           đăng nhập. Chỉ là LỰA CHỌN — Service kiểm tra người đó thuộc đúng phòng (M3-014)
 * @param bookedByKey        NGƯỜI ĐẶT LỊCH (Q25) chọn trong danh sách người ở phòng (khoá như người dùng liệu trình,
 *                           âm = khách đi cùng chỉ có tên); {@code null} = chính khách đang đăng nhập nếu họ ở phòng.
 *                           Chỉ là LỰA CHỌN — Service kiểm tra người đó thuộc đúng phòng (M3-020)
 * @param partnerGuestProfileId liệu trình đôi (Q14): người thứ hai của cặp, khác người dùng liệu trình, cùng phòng
 *                           (M3-026); bỏ qua với dịch vụ khác
 * @param partnerTherapistAccountId liệu trình đôi: therapist của người thứ hai (phần thứ ba của slot)
 * @author Võ Quang Trường
 * @since v1.0
 */
public record SpaBookingRequest(int spaServiceId, LocalDateTime startTime, int therapistAccountId, String notes,
        Integer roomBookingId, Integer recipientGuestProfileId, Integer bookedByKey, Integer partnerGuestProfileId,
        int partnerTherapistAccountId) {

    /** Buổi một người (không phải liệu trình đôi). */
    public SpaBookingRequest(int spaServiceId, LocalDateTime startTime, int therapistAccountId, String notes,
            Integer roomBookingId, Integer recipientGuestProfileId, Integer bookedByKey) {
        this(spaServiceId, startTime, therapistAccountId, notes, roomBookingId, recipientGuestProfileId, bookedByKey,
                null, 0);
    }

    /** Không chọn người đặt lịch: mặc định là chính khách đang đăng nhập (nếu họ ở trong phòng). */
    public SpaBookingRequest(int spaServiceId, LocalDateTime startTime, int therapistAccountId, String notes,
            Integer roomBookingId, Integer recipientGuestProfileId) {
        this(spaServiceId, startTime, therapistAccountId, notes, roomBookingId, recipientGuestProfileId, null);
    }

    /** Không chọn phòng: tài khoản chỉ có một phòng Checked-In. */
    public SpaBookingRequest(int spaServiceId, LocalDateTime startTime, int therapistAccountId, String notes) {
        this(spaServiceId, startTime, therapistAccountId, notes, null, null, null);
    }

    /** Có chọn phòng nhưng không chọn người dùng liệu trình: người nhận là chính khách đang đăng nhập. */
    public SpaBookingRequest(int spaServiceId, LocalDateTime startTime, int therapistAccountId, String notes,
            Integer roomBookingId) {
        this(spaServiceId, startTime, therapistAccountId, notes, roomBookingId, null, null);
    }
}
