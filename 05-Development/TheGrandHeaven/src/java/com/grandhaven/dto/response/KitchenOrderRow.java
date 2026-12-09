package com.grandhaven.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * KitchenOrderRow — Read model của DAO cho bếp (Q-KROWS, Q-KROWS-EX): 1 dòng = 1 món trong 1 đơn.
 *
 * <p>Layer:   DTO (response)
 * <p>Module:  4 — Dietary F&amp;B Management
 * <p>UC:      UC17
 * <p>BR:      BR-03 (ADR-M4-008: không có cột tên khách)
 * <p>Actor:   Chef
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 */
public class KitchenOrderRow {

    private final int orderId;
    private final String orderType;          // MEAL | EXTRA
    private final String mealTime;           // Breakfast | Lunch | Dinner; null với EXTRA
    private final LocalDateTime serveTime;   // EXTRA: extra_fb_order.order_time; MEAL: null
    private final String status;
    private final String villaNumber;
    private final String itemName;
    private final int quantity;
    private final String specialInstructions;
    private final boolean isPackageIncluded;
    private final LocalDate serviceDate;     // MEAL: daily_meal_order.order_date; EXTRA: null (lấy từ serveTime)

    public KitchenOrderRow(int orderId, String orderType, String mealTime, LocalDateTime serveTime,
                           String status, String villaNumber, String itemName, int quantity,
                           String specialInstructions, boolean packageIncluded) {
        this.orderId = orderId;
        this.orderType = orderType;
        this.mealTime = mealTime;
        this.serveTime = serveTime;
        this.status = status;
        this.villaNumber = villaNumber;
        this.itemName = itemName;
        this.quantity = quantity;
        this.specialInstructions = specialInstructions;
        this.isPackageIncluded = packageIncluded;
        this.serviceDate = null;
    }

    /**
     * Dòng món của đơn MEAL kèm ngày phục vụ ({@code daily_meal_order.order_date}).
     *
     * @param serviceDate ngày phục vụ của đơn; dùng để màn chi tiết quay về đúng ngày trên bảng bếp
     */
    public KitchenOrderRow(int orderId, String orderType, String mealTime, LocalDateTime serveTime,
                           String status, String villaNumber, String itemName, int quantity,
                           String specialInstructions, boolean packageIncluded, LocalDate serviceDate) {
        this.orderId = orderId;
        this.orderType = orderType;
        this.mealTime = mealTime;
        this.serveTime = serveTime;
        this.status = status;
        this.villaNumber = villaNumber;
        this.itemName = itemName;
        this.quantity = quantity;
        this.specialInstructions = specialInstructions;
        this.isPackageIncluded = packageIncluded;
        this.serviceDate = serviceDate;
    }

    /**
     * Khoá gom các dòng món của cùng một đơn; trùng định dạng khoá của
     * {@code HealthProfileDao.findKitchenSafeByOrderDate()} ("MEAL:12", "EXTRA:3").
     *
     * @return {@code orderType + ":" + orderId}
     */
    public String key() { return orderType + ":" + orderId; }

    public int getOrderId() { return orderId; }
    public String getOrderType() { return orderType; }
    public String getMealTime() { return mealTime; }
    public LocalDateTime getServeTime() { return serveTime; }
    public String getStatus() { return status; }
    public String getVillaNumber() { return villaNumber; }
    public String getItemName() { return itemName; }
    public int getQuantity() { return quantity; }
    public String getSpecialInstructions() { return specialInstructions; }
    public boolean isPackageIncluded() { return isPackageIncluded; }

    /**
     * Ngày phục vụ của đơn.
     *
     * @return {@code order_date} với MEAL, ngày của {@code order_time} với EXTRA; {@code null} nếu không biết
     */
    public LocalDate getServiceDate() {
        if (serviceDate != null) {
            return serviceDate;
        }
        return serveTime == null ? null : serveTime.toLocalDate();
    }
}
