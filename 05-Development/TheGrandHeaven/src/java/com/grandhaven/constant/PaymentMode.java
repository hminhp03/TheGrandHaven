package com.grandhaven.constant;

/**
 * PaymentMode — cách tính phí buổi trả phí (ADR-M3-006).
 *
 * <p>Layer:   Constant
 * <p>Module:  3 — Spa & Therapy Scheduling (dùng chung Module 4)
 * <p>UC:      UC11 (mở rộng — buổi trả phí), UC15
 * <p>BR:      BR-07 (phí buổi trả phí ghi vào folio của room_booking)
 * <p>Actor:   Guest, Receptionist
 *
 * <p>Khi merge: nếu Module 4 đã có enum cùng tên thì giữ một bản với đúng 2 giá trị này.
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   DB (spa_session.payment_mode) ↔ [PaymentMode] ↔ SpaSessionServiceImpl / ReceptionSpaServiceImpl / SpaMapper
 *   ScheduleSpaSessionServlet / ReceptionSpaServlet → PaymentMode.parse() → spa-booking.jsp / reception-spa.jsp
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public enum PaymentMode {
    /** Cộng vào phòng — Module 5 tính khi check-out (D4). */
    ROOM("Cộng vào phòng"),
    /** Trả tại quầy khi sử dụng dịch vụ — Module 5 thu (L17). */
    PAY_AT_USE("Thanh toán tại quầy khi sử dụng");

    private final String label;

    PaymentMode(String label) {
        this.label = label;
    }

    /** Nhãn theo ngôn ngữ đang chọn (khoá {@code payment.<NAME>}). */
    public String getLabel() {
        return com.grandhaven.util.SpaI18n.t("payment." + name());
    }

    /** Nhãn tiếng Việt cố định. */
    public String getViLabel() {
        return label;
    }

    /**
     * Đọc từ chuỗi (tham số form).
     *
     * @param value tên hằng, vd {@code "ROOM"}
     * @return hằng tương ứng; không hợp lệ / rỗng → {@code null}
     */
    public static PaymentMode parse(String value) {
        if (value == null) {
            return null;
        }
        for (PaymentMode mode : values()) {
            if (mode.name().equals(value.trim())) {
                return mode;
            }
        }
        return null;
    }

    /** Giá trị ghi vào cột payment_mode (trùng tên hằng). */
    public String toDbValue() {
        return name();
    }

    /**
     * Chuyển chuỗi từ database hoặc form về enum, không phân biệt hoa thường (M4).
     *
     * @param value {@code "ROOM"} hoặc {@code "PAY_AT_USE"}
     * @return enum tương ứng
     * @throws IllegalArgumentException nếu null hoặc không hợp lệ
     */
    public static PaymentMode fromDbValue(String value) {
        if (value != null) {
            String trimmed = value.trim();
            for (PaymentMode mode : values()) {
                if (mode.name().equalsIgnoreCase(trimmed)) {
                    return mode;
                }
            }
        }
        throw new IllegalArgumentException("Payment mode không hợp lệ: " + value);
    }
}
