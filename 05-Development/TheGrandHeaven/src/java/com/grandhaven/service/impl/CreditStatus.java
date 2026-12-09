package com.grandhaven.service.impl;

/**
 * CreditStatus — số buổi trong gói còn lại của phòng (D3) và của một dịch vụ (L5).
 *
 * <p>Layer:   DTO (nội bộ Service)
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11 (EF11-2), UC15
 * <p>BR:      Không có
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>ADR: ADR-M3-007
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   CreditCalculator → [CreditStatus] → SpaSessionServiceImpl / ReceptionSpaServiceImpl / SpaBookingEngine
 * </pre>
 *
 * @param remainingTotal      {@code included_spa_sessions − đã dùng của cả phòng}
 * @param remainingForService {@code quantity − đã dùng của dịch vụ}
 * @param includedBookable    đặt được buổi trong gói (cả hai &gt; 0)
 * @param paidAllowed         đặt được buổi trả phí cho dịch vụ này = {@code !includedBookable} (Q6 sửa 2026-10-14:
 *                            buổi trả phí đặt được bất cứ lúc nào trong kỳ lưu trú, chỉ chặn dịch vụ còn đặt được
 *                            trong gói; dịch vụ ngoài gói có {@code quota = 0} nên luôn đặt được)
 * @author Võ Quang Trường
 * @since v1.0
 */
public record CreditStatus(int remainingTotal, int remainingForService, boolean includedBookable,
        boolean paidAllowed) {
}
