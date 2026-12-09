package com.grandhaven.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DailyMealOrder — Entity ánh xạ 1:1 bảng {@code daily_meal_order} trong {@code resort (3).sql}.
 *
 * <p>Layer:   Model
 * <p>Module:  4 — Dietary F&amp;B Management
 * <p>UC:      UC16, UC17, UC18
 * <p>BR:      BR-03 (bếp đọc qua DTO, không thấy tên khách — ADR-M4-008)
 * <p>Actor:   Guest, Chef
 *
 * <p>Mỗi tài khoản có tối đa 1 đơn khác {@code Cancelled} cho mỗi cặp
 * {@code (order_date, meal_time)} — chỉ mục {@code UX_daily_meal_guest_slot}.
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   daily_meal_order → DailyMealOrderDao → DailyMealOrder → MealOrderServiceImpl → MealOrderResponse
 * </pre>
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 */
public class DailyMealOrder {

    private int mealOrderId;                  // ← meal_order_id (PK)
    private int roomBookingId;                // ← room_booking_id (FK → room_booking)
    private Integer orderedByGuestProfileId;  // ← ordered_by_guest_profile_id NULL (FK → guest_profile)
    private LocalDate orderDate;              // ← order_date DATE NOT NULL
    private String mealTime;                  // ← meal_time: Breakfast | Lunch | Dinner
    private String orderStatus;               // ← order_status (CK_daily_meal_status)
    private boolean isPackageIncluded;        // ← is_package_included BIT NOT NULL
    private String specialInstructions;       // ← special_instructions NVARCHAR(MAX) NULL
    private LocalDateTime orderedAt;          // ← ordered_at DATETIME2(0) NULL — lúc khách đặt, tính 5 phút chỉnh sửa

    public DailyMealOrder() {}

    public int getMealOrderId() { return mealOrderId; }
    public void setMealOrderId(int mealOrderId) { this.mealOrderId = mealOrderId; }

    public int getRoomBookingId() { return roomBookingId; }
    public void setRoomBookingId(int roomBookingId) { this.roomBookingId = roomBookingId; }

    public Integer getOrderedByGuestProfileId() { return orderedByGuestProfileId; }
    public void setOrderedByGuestProfileId(Integer orderedByGuestProfileId) {
        this.orderedByGuestProfileId = orderedByGuestProfileId;
    }

    public LocalDate getOrderDate() { return orderDate; }
    public void setOrderDate(LocalDate orderDate) { this.orderDate = orderDate; }

    public String getMealTime() { return mealTime; }
    public void setMealTime(String mealTime) { this.mealTime = mealTime; }

    public String getOrderStatus() { return orderStatus; }
    public void setOrderStatus(String orderStatus) { this.orderStatus = orderStatus; }

    public boolean isPackageIncluded() { return isPackageIncluded; }
    public void setPackageIncluded(boolean packageIncluded) { this.isPackageIncluded = packageIncluded; }

    public LocalDateTime getOrderedAt() { return orderedAt; }
    public void setOrderedAt(LocalDateTime orderedAt) { this.orderedAt = orderedAt; }

    public String getSpecialInstructions() { return specialInstructions; }
    public void setSpecialInstructions(String specialInstructions) {
        this.specialInstructions = specialInstructions;
    }
}
