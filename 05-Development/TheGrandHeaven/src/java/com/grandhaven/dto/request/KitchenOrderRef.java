package com.grandhaven.dto.request;

/**
 * KitchenOrderRef — Mã đơn bếp hiển thị: {@code MO-57} (đơn bữa ăn) hoặc {@code EX-12} (đơn gọi thêm).
 *
 * <p>Layer:   DTO (request)
 * <p>Module:  4 — Dietary F&amp;B Management
 * <p>UC:      UC17, UC18
 * <p>BR:      BR-03 (ADR-M4-008: bếp nhận diện đơn bằng mã, không bằng tên khách)
 * <p>Actor:   Chef
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 */
public final class KitchenOrderRef {

    /** Loại đơn trên dashboard bếp. */
    public enum OrderType { MEAL, EXTRA }

    private final OrderType type;
    private final int id;

    public KitchenOrderRef(OrderType type, int id) {
        this.type = type;
        this.id = id;
    }

    /**
     * Đọc mã từ request.
     *
     * @param code {@code "MO-57"} hoặc {@code "EX-12"}
     * @return ref, hoặc {@code null} nếu sai định dạng
     */
    public static KitchenOrderRef parse(String code) {
        if (code == null) {
            return null;
        }
        String value = code.trim().toUpperCase();
        OrderType type;
        if (value.startsWith("MO-")) {
            type = OrderType.MEAL;
        } else if (value.startsWith("EX-")) {
            type = OrderType.EXTRA;
        } else {
            return null;
        }
        try {
            int id = Integer.parseInt(value.substring(3));
            return id > 0 ? new KitchenOrderRef(type, id) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Mã hiển thị, ví dụ {@code "MO-57"}. */
    public String code() {
        return (type == OrderType.MEAL ? "MO-" : "EX-") + id;
    }

    public OrderType getType() { return type; }
    public int getId() { return id; }
}
