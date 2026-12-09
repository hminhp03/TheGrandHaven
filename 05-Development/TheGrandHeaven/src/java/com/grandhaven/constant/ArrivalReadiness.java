package com.grandhaven.constant;

/**
 * Mức độ sẵn sàng check-in của khách dự kiến đến, hiển thị cho lễ tân theo UC08.
 * Đánh giá theo thứ tự: thanh toán, tờ khai lưu trú, villa còn chỗ và số dư.
 *
 * <p>Layer: Constant
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú
 * <p>UC: UC08 (EF08-1, EF08-2)
 * <p>BR: BR-06, BR-11
 *
 * @author Phan Hải Minh
 */
public enum ArrivalReadiness {
    /** Đã đủ điều kiện để nhận phòng. */
    READY("Ready", "ok"),
    /** Một số khách vẫn chưa hoàn tất khai báo lưu trú. */
    IN_REVIEW("In review", "info"),
    /** Chưa nhận được tiền cọc (EF08-2). */
    DEPOSIT_DUE("Deposit due", "warn"),
    /** Đã trả cọc nhưng còn số dư phải thu tại quầy khi check-in. */
    BALANCE_DUE("Balance due", "warn"),
    /** Hiện không có villa Vacant, Clean thuộc loại đã đặt (EF08-1). */
    VILLA_HOLD("Villa hold", "hold"),
    /** Khách đã nhận phòng và đang ở villa. */
    CHECKED_IN("Checked in", "done"),
    /** Khách không đến và lễ tân đã xác nhận; booking được giải phóng, tiền cọc được giữ lại. */
    NO_SHOW("No-show", "urgent");

    private final String label;
    private final String tone;

    ArrivalReadiness(String label, String tone) {
        this.label = label;
        this.tone = tone;
    }

    /** Nhãn chữ hiển thị trên chip trạng thái. */
    public String getLabel() {
        return label;
    }

    /** Nhóm màu chip: ok, info, warn, hold hoặc done. */
    public String getTone() {
        return tone;
    }
}
