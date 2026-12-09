package com.grandhaven.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * ExtraFbOrder — Entity ánh xạ 1:1 bảng {@code extra_fb_order}.
 *
 * <p>Layer:   Model
 * <p>Module:  4 — Dietary F&amp;B Management
 * <p>UC:      UC19, UC17
 * <p>BR:      BR-02, BR-07
 * <p>Actor:   Guest, Chef
 *
 * <p>Theo UC19 (tài liệu chung) đơn gọi thêm luôn cộng vào phòng: {@code payment_mode = 'ROOM'},
 * {@code gateway_txn_ref = NULL}. {@code order_time} lưu GIỜ PHỤC VỤ khách chọn
 * (ví dụ bữa tối 18:30) để bếp sắp hàng đợi.
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 */
public class ExtraFbOrder {

    private int extraFbOrderId;               // ← extra_fb_order_id (PK)
    private int roomBookingId;                // ← room_booking_id (FK → room_booking)
    private Integer orderedByGuestProfileId;  // ← ordered_by_guest_profile_id NULL
    private LocalDate orderDate;              // ← order_date DATE NOT NULL
    private LocalDateTime orderTime;          // ← order_time DATETIME2 NOT NULL — giờ phục vụ
    private BigDecimal totalAmount;           // ← total_amount DECIMAL(18,2) NOT NULL
    private String orderStatus;               // ← order_status (CK_extra_fb_status)
    private String paymentMode;               // ← payment_mode: ROOM | PAY_AT_USE (M4 chỉ dùng ROOM)
    private String gatewayTxnRef;             // ← gateway_txn_ref NULL — M4 không dùng

    public ExtraFbOrder() {}

    public int getExtraFbOrderId() { return extraFbOrderId; }
    public void setExtraFbOrderId(int extraFbOrderId) { this.extraFbOrderId = extraFbOrderId; }

    public int getRoomBookingId() { return roomBookingId; }
    public void setRoomBookingId(int roomBookingId) { this.roomBookingId = roomBookingId; }

    public Integer getOrderedByGuestProfileId() { return orderedByGuestProfileId; }
    public void setOrderedByGuestProfileId(Integer orderedByGuestProfileId) {
        this.orderedByGuestProfileId = orderedByGuestProfileId;
    }

    public LocalDate getOrderDate() { return orderDate; }
    public void setOrderDate(LocalDate orderDate) { this.orderDate = orderDate; }

    public LocalDateTime getOrderTime() { return orderTime; }
    public void setOrderTime(LocalDateTime orderTime) { this.orderTime = orderTime; }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

    public String getOrderStatus() { return orderStatus; }
    public void setOrderStatus(String orderStatus) { this.orderStatus = orderStatus; }

    public String getPaymentMode() { return paymentMode; }
    public void setPaymentMode(String paymentMode) { this.paymentMode = paymentMode; }

    public String getGatewayTxnRef() { return gatewayTxnRef; }
    public void setGatewayTxnRef(String gatewayTxnRef) { this.gatewayTxnRef = gatewayTxnRef; }
}
