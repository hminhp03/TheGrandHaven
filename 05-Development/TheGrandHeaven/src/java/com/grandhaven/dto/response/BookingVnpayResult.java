package com.grandhaven.dto.response;

import java.util.List;

/**
 * Kết quả xử lý callback VNPay đã xác minh chữ ký cho giao dịch booking.
 *
 * <p>Layer: DTO Response
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú
 * <p>UC: UC07
 * <p>BR: Data BR #14
 *
 * @author TheGrandHaven Team
 */
public record BookingVnpayResult(int accountId, List<Integer> bookingIds, boolean successful,
                                 String message) {
}
