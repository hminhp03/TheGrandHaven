package com.grandhaven.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Xác định khi nào lễ tân được phép đánh dấu booking Confirmed là no-show.
 * Hệ thống không tự động đổi trạng thái; lễ tân quyết định khi khách khó còn có thể đến (ngày nhận phòng đã qua
 * hoặc gần kết thúc ca trực).
 *
 * <p>Layer: Utility
 * <p>Module: 2
 * <p>UC: UC08 (no-show of an expected arrival)
 * <p>BR: Không có
 *
 * @author Phan Hải Minh
 */
public final class NoShowPolicy {

    /** Trong ngày đến, chỉ được xác nhận no-show từ giờ này trở đi (thời điểm gần kết thúc ca). */
    public static final LocalTime CONFIRMABLE_FROM = LocalTime.of(20, 0);

    private NoShowPolicy() {
    }

    /** True nếu booking Confirmed có ngày đến {@code checkIn} đủ điều kiện được xác nhận no-show tại {@code now}. */
    // Đọc hiểu: Cho xác nhận khách không đến từ 20 giờ ngày nhận phòng hoặc khi ngày đó đã qua.
    public static boolean canConfirm(LocalDate checkIn, LocalDateTime now) {
        if (checkIn == null || now == null) {
            return false;
        }
        LocalDate today = now.toLocalDate();
        return checkIn.isBefore(today) || (checkIn.equals(today) && !now.toLocalTime().isBefore(CONFIRMABLE_FROM));
    }

    /** True nếu ngày đến đã qua mà booking vẫn chưa được xử lý. */
    public static boolean isOverdue(LocalDate checkIn, LocalDate today) {
        return checkIn != null && today != null && checkIn.isBefore(today);
    }
}
