package com.grandhaven.dto.request;

import java.math.BigDecimal;

/**
 * DTO ánh xạ payload webhook SePay để Service đối chiếu giao dịch chuyển khoản với booking.
 *
 * <p>Layer: DTO Request
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú
 * <p>UC: UC07
 * <p>BR: BR-03, Data BR #14
 *
 * @author TheGrandHaven Team
 */
public record SepayTransferRequest(long id, String accountNumber, String transferType,
        BigDecimal transferAmount, String content) { }
