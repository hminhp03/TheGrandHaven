package com.grandhaven.dto.request;

import com.grandhaven.constant.MealTime;
import java.time.LocalDate;
import java.util.List;

/**
 * ExtraFbOrderRequest — Đơn gọi thêm à-la-carte (UC19).
 *
 * <p>Layer:   DTO (request)
 * <p>Module:  4 — Dietary F&amp;B Management
 * <p>UC:      UC19
 * <p>BR:      BR-07
 * <p>Actor:   Guest
 *
 * <p>Không có giá, tổng tiền, {@code roomBookingId}, chế độ thanh toán: UC19 luôn cộng vào phòng
 * của tài khoản đang đăng nhập.
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 */
public class ExtraFbOrderRequest {

    private final LocalDate serviceDate;
    private final MealTime serveWith;
    private final List<OrderItemLine> items;

    public ExtraFbOrderRequest(LocalDate serviceDate, MealTime serveWith, List<OrderItemLine> items) {
        this.serviceDate = serviceDate;
        this.serveWith = serveWith;
        this.items = items == null ? List.of() : List.copyOf(items);
    }

    public LocalDate getServiceDate() { return serviceDate; }
    public MealTime getServeWith() { return serveWith; }
    public List<OrderItemLine> getItems() { return items; }
}
