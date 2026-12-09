package com.grandhaven.constant;

/**
 * MealOrderStatus — Trạng thái đơn ăn của bếp, dùng chung cho
 * {@code daily_meal_order} (UC16) và {@code extra_fb_order} (UC19).
 *
 * <p>Layer:   Constant
 * <p>Module:  4 — Dietary F&amp;B Management
 * <p>UC:      UC16, UC17, UC18, UC19
 * <p>BR:      Không có (máy trạng thái theo spec GRANDHAVEN-M4-IMP-002 §6.4)
 * <p>Actor:   Guest, Chef
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   [*] → Ordered            (UC16 lưu lựa chọn, UC19 chế độ ROOM)
 *   [*] → Pending Payment    (UC19 chế độ PAY_AT_USE)
 *   Pending Payment → Ordered | Cancelled
 *   Ordered         → Preparing | Cancelled
 *   Preparing       → Ready for Delivery
 *   Ready for Delivery → Delivered
 *   Delivered, Cancelled → (kết thúc)
 * </pre>
 *
 * <p>{@link #canTransitionTo(MealOrderStatus)} là NGUỒN SỰ THẬT DUY NHẤT cho chuyển tiếp
 * (spec §6.4 invariant 1). Chuỗi DB có dấu cách ({@code "Ready for Delivery"}) nên
 * KHÔNG được dùng {@code valueOf()} — luôn dùng {@link #fromDbValue(String)}.
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 */
public enum MealOrderStatus {
    PENDING_PAYMENT("Pending Payment"),
    ORDERED("Ordered"),
    PREPARING("Preparing"),
    READY_FOR_DELIVERY("Ready for Delivery"),
    DELIVERED("Delivered"),
    CANCELLED("Cancelled"),
    /** Khách trả lại món sau khi F&B Staff đã mang tới villa (v1.6). */
    RETURNED("Returned");

    private final String dbValue;

    MealOrderStatus(String dbValue) {
        this.dbValue = dbValue;
    }

    /** Giá trị ghi vào cột {@code order_status}. */
    public String toDbValue() {
        return dbValue;
    }

    /**
     * Chuyển chuỗi {@code order_status} từ database về enum, không phân biệt hoa thường.
     *
     * @param value chuỗi DB, ví dụ {@code "Ready for Delivery"}
     * @return enum tương ứng
     * @throws IllegalArgumentException nếu null hoặc không thuộc 6 giá trị hợp lệ
     *         (ví dụ {@code "Accepted"} của Figma đã bị loại — spec L4)
     */
    public static MealOrderStatus fromDbValue(String value) {
        if (value != null) {
            String trimmed = value.trim();
            for (MealOrderStatus status : values()) {
                if (status.dbValue.equalsIgnoreCase(trimmed)) {
                    return status;
                }
            }
        }
        throw new IllegalArgumentException(
                "order_status không hợp lệ: " + value
                + ". Giá trị cho phép: Pending Payment, Ordered, Preparing,"
                + " Ready for Delivery, Delivered, Cancelled, Returned");
    }

    /**
     * UC18 — Kiểm tra chuyển tiếp trạng thái có hợp lệ theo spec §6.4 không.
     *
     * <p>Sửa món (AF16-1) giữ nguyên {@code Ordered} nên không phải là chuyển tiếp.
     *
     * @param next trạng thái muốn chuyển sang
     * @return {@code true} nếu chuyển tiếp nằm trong sơ đồ; {@code false} với mọi cặp khác
     */
    public boolean canTransitionTo(MealOrderStatus next) {
        if (next == null) {
            return false;
        }
        return switch (this) {
            case PENDING_PAYMENT -> next == ORDERED || next == CANCELLED;
            case ORDERED -> next == PREPARING || next == CANCELLED;
            case PREPARING -> next == READY_FOR_DELIVERY;
            case READY_FOR_DELIVERY -> next == DELIVERED;
            case DELIVERED -> next == RETURNED;
            case CANCELLED, RETURNED -> false;
        };
    }
}
