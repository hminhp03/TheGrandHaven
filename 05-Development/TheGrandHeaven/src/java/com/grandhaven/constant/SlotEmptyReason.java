package com.grandhaven.constant;

/**
 * SlotEmptyReason — lý do danh sách slot rỗng (UC12 EF12-1, EF12-2, EF12-3).
 *
 * <p>Layer:   Constant
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC12 (EF12-1, EF12-2, EF12-3)
 * <p>BR:      Không có
 * <p>Actor:   Guest, Receptionist
 *
 * <p>ADR: ADR-M3-002
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaSlotFinder → SlotFinderResult → [SlotEmptyReason] → SlotSearchResponse → spa-time-slot.jsp / reception-spa.jsp
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public enum SlotEmptyReason {
    NONE(""),
    NO_THERAPIST("Không có chuyên viên trị liệu nào rảnh trong ngày này."),
    NO_ROOM("Không có phòng trị liệu phù hợp còn trống trong ngày này."),
    NO_PAIR("Không có khung giờ nào mà chuyên viên và phòng trị liệu cùng rảnh.");

    private final String message;

    SlotEmptyReason(String message) {
        this.message = message;
    }

    /** Lời giải thích theo ngôn ngữ đang chọn (khoá {@code slotEmpty.<NAME>}). */
    public String getMessage() {
        return this == NONE ? "" : com.grandhaven.util.SpaI18n.t("slotEmpty." + name());
    }

    /** Bản tiếng Việt cố định. */
    public String getViMessage() {
        return message;
    }
}
