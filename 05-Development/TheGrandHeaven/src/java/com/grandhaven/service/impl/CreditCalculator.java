package com.grandhaven.service.impl;

/**
 * CreditCalculator — tính hạn mức buổi spa dùng chung theo phòng (D3, L5, L6, Q6).
 *
 * <p>Lớp THUẦN — số đếm đến từ Q-CREDIT / Q-CREDIT-SVC (đã gồm mọi tài khoản của phòng; No-Show vẫn tính,
 * Cancelled không tính). Buổi trả phí đặt được bất cứ lúc nào trong kỳ lưu trú, trừ dịch vụ còn đặt được trong gói
 * (Q6, sửa 2026-10-14).
 *
 * <p>Layer:   Service (thuần)
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11 (EF11-2), UC15
 * <p>BR:      Không có
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>ADR: ADR-M3-007
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaSessionServiceImpl / ReceptionSpaServiceImpl / SpaBookingEngine → [CreditCalculator] → CreditStatus
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public final class CreditCalculator {

    /**
     * UC11 EF11-2, Q6 — tính số buổi trong gói còn lại và quyền đặt buổi trong gói / trả phí cho một dịch vụ.
     *
     * @param included        tổng số buổi spa trong gói của phòng ({@code included_spa_sessions})
     * @param used            số buổi trong gói cả phòng đã dùng
     * @param quotaForService số buổi của dịch vụ này trong gói ({@code 0} nếu dịch vụ ngoài gói)
     * @param usedForService  số buổi trong gói của dịch vụ này đã dùng
     * @return trạng thái hạn mức của phòng cho dịch vụ
     */
    public CreditStatus remaining(int included, int used, int quotaForService, int usedForService) {
        return remaining(included, used, quotaForService, usedForService, 1);
    }

    /**
     * Như {@link #remaining(int, int, int, int)} nhưng một lần đặt tiêu tốn {@code sessionsNeeded} buổi — liệu trình
     * đôi đặt theo cặp nên cần còn ít nhất 2 buổi (Q14, sửa 2026-11-15).
     *
     * @param included        tổng số buổi spa trong gói của phòng
     * @param used            số buổi trong gói cả phòng đã dùng
     * @param quotaForService số buổi của dịch vụ này trong gói ({@code 0} nếu dịch vụ ngoài gói)
     * @param usedForService  số buổi trong gói của dịch vụ này đã dùng
     * @param sessionsNeeded  số buổi một lần đặt tiêu tốn (1, liệu trình đôi 2)
     * @return trạng thái hạn mức của phòng cho dịch vụ
     */
    // [GIẢI THÍCH] NÓI GỌN: hàm thuần tính toán, không đụng DB: nhận số đã đếm, trả về còn bao nhiêu buổi và được đặt kiểu nào.
    // Quy tắc then chốt: được đặt trong gói khi cả tổng lẫn dịch vụ còn đủ; được trả phí CHỈ khi không đặt trong gói được.
    public CreditStatus remaining(int included, int used, int quotaForService, int usedForService,
            int sessionsNeeded) {
        // [GIẢI THÍCH] need = số buổi một lần đặt tiêu tốn: buổi thường 1, liệu trình đôi 2 (hai người).
        int need = Math.max(1, sessionsNeeded);
        // [GIẢI THÍCH] Còn lại của cả phòng = tổng buổi gói tặng - số buổi trong gói đã đặt (buổi huỷ không tính).
        int remainingTotal = included - used;
        // [GIẢI THÍCH] Còn lại của riêng dịch vụ này (gói có thể giới hạn từng dịch vụ). Dịch vụ ngoài gói: quota = 0.
        int remainingForService = quotaForService - usedForService;
        // [GIẢI THÍCH] Đặt TRONG GÓI được khi cả 2 hạn mức đều còn đủ need buổi.
        boolean includedBookable = remainingTotal >= need && remainingForService >= need;
        // Q6 (sửa 2026-10-14, TS-002 v2.1): chỉ chặn buổi trả phí khi dịch vụ vẫn còn đặt được trong gói
        // (tránh trả tiền cho buổi được miễn phí). Dịch vụ ngoài gói: quota = 0 → includedBookable = false → được đặt.
        // [GIẢI THÍCH] Đặt TRẢ PHÍ được khi KHÔNG còn đặt trong gói được -> khách không phải trả tiền cho buổi lẽ ra miễn phí (M3-018).
        boolean paidAllowed = !includedBookable;
        return new CreditStatus(remainingTotal, remainingForService, includedBookable, paidAllowed);
    }
}
