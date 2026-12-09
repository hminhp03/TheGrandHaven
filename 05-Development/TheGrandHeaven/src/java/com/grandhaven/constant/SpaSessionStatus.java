package com.grandhaven.constant;

/**
 * SpaSessionStatus — trạng thái {@code spa_session.session_status}, nguồn sự thật duy nhất cho chuyển trạng thái
 * (TS §6.8). Bản 002 không còn {@code Pending Payment} (Q4).
 *
 * <p>Layer:   Constant
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11–UC15
 * <p>BR:      BR-01 (chỉ phiên Scheduled chiếm khung giờ của therapist và phòng)
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>Spec: TS §6.8
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   DB (spa_session.session_status) ↔ [SpaSessionStatus] ↔ SpaBookingEngine / TherapistSessionServiceImpl / SpaMapper
 *     → SpaSessionResponse / TherapistSessionResponse → JSP
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public enum SpaSessionStatus {
    SCHEDULED("Scheduled", "Đã đặt"),
    COMPLETED("Completed", "Đã hoàn thành"),
    NO_SHOW("No-Show", "Khách không đến"),
    CANCELLED("Cancelled", "Đã huỷ");

    private final String dbValue;
    private final String label;

    SpaSessionStatus(String dbValue, String label) {
        this.dbValue = dbValue;
        this.label = label;
    }

    /**
     * Giá trị lưu trong cột {@code spa_session.session_status}.
     *
     * @return chuỗi DB, vd {@code "No-Show"}
     */
    public String toDbValue() {
        return dbValue;
    }

    /** Nhãn cho màn hình theo ngôn ngữ đang chọn (khoá {@code status.<NAME>}); {@code label} là bản tiếng Việt gốc. */
    public String getLabel() {
        return com.grandhaven.util.SpaI18n.t("status." + name());
    }

    /** Nhãn tiếng Việt cố định (log / dữ liệu). */
    public String getViLabel() {
        return label;
    }

    /**
     * Đọc trạng thái từ giá trị DB.
     *
     * @param value giá trị cột {@code spa_session.session_status}
     * @return hằng tương ứng
     * @throws IllegalArgumentException khi giá trị không thuộc 4 trạng thái của bản 002
     */
    public static SpaSessionStatus fromDbValue(String value) {
        for (SpaSessionStatus status : values()) {
            if (status.dbValue.equals(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown spa session status: " + value);
    }

    /**
     * Bảng chuyển tiếp (TS §6.8): chỉ từ {@code SCHEDULED} → SCHEDULED (đổi lịch) / COMPLETED / NO_SHOW / CANCELLED.
     * Ba trạng thái còn lại là kết thúc.
     *
     * @param next trạng thái đích
     * @return {@code true} nếu được chuyển
     */
    public boolean canTransitionTo(SpaSessionStatus next) {
        return this == SCHEDULED && next != null;
    }

    /**
     * NGOẠI LỆ của bảng chuyển tiếp (gói A, 2026-11-02): chỉ Admin, bắt buộc lý do, có audit — hiệu chỉnh kết quả của
     * buổi đã đóng: {@code COMPLETED} ↔ {@code NO_SHOW}, hoặc chuyển thành {@code CANCELLED} (hoàn credit / dòng phí âm).
     * {@code CANCELLED} và {@code SCHEDULED} không hiệu chỉnh được.
     *
     * @param next trạng thái đích
     * @return {@code true} nếu Admin được hiệu chỉnh sang {@code next}
     */
    public boolean canCorrectTo(SpaSessionStatus next) {
        return (this == COMPLETED || this == NO_SHOW)
                && (next == COMPLETED || next == NO_SHOW || next == CANCELLED) && next != this;
    }

    /** Chỉ phiên {@code Scheduled} mới chiếm khung giờ của therapist, phòng và người nhận (L4). */
    public boolean occupiesSlot() {
        return this == SCHEDULED;
    }
}
