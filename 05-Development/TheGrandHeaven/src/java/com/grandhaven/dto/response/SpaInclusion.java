package com.grandhaven.dto.response;

/**
 * SpaInclusion — một dịch vụ trong gói nghỉ dưỡng, kết quả Q-INCL.
 *
 * <p>{@code quantity} là số buổi GỐC ghi trong {@code package_spa_inclusion}; cách nhân lên theo số khách và số đêm
 * nằm ở {@code scope} ({@code PER_STAY} / {@code PER_GUEST_STAY} / {@code PER_GUEST_NIGHT}). Các dòng cùng
 * {@code choiceGroup} là phương án thay thế của nhau, dùng chung một hạn mức (vd "một buổi 60 phút tuỳ chọn").
 * {@code PackageCredits} tính ra hạn mức thật cho từng phòng. {@code maxGuests} (có thể {@code null}) là số khách
 * tối đa được tính khi nhân theo khách: gói chỉ hứa cho một số khách nhất định dù villa chứa nhiều hơn; hạn mức vẫn
 * dùng chung cho cả phòng.
 *
 * <p>Layer:   DTO
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11, UC15
 * <p>BR:      Không có
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>Spec: TS §8.3
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   DB (package_spa_inclusion, spa_service) → RetreatPackageDaoImpl.findSpaInclusions() → [SpaInclusion]
 *     → SpaSessionServiceImpl / ReceptionSpaServiceImpl / SpaBookingEngine
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public record SpaInclusion(int spaServiceId, int quantity, String serviceName, int durationMinutes,
        java.math.BigDecimal price, String category, String scope, String choiceGroup, Integer maxGuests) {

    /** Phạm vi: số buổi cố định cho cả lần đặt phòng. */
    public static final String PER_STAY = "PER_STAY";
    /** Phạm vi: số buổi cho mỗi khách trong suốt kỳ lưu trú. */
    public static final String PER_GUEST_STAY = "PER_GUEST_STAY";
    /** Phạm vi: số buổi cho mỗi khách mỗi đêm. */
    public static final String PER_GUEST_NIGHT = "PER_GUEST_NIGHT";

    /** Dòng không giới hạn số khách được tính. */
    public SpaInclusion(int spaServiceId, int quantity, String serviceName, int durationMinutes,
            java.math.BigDecimal price, String category, String scope, String choiceGroup) {
        this(spaServiceId, quantity, serviceName, durationMinutes, price, category, scope, choiceGroup, null);
    }

    /** Dòng kiểu cũ: số buổi cố định ({@code PER_STAY}), không thuộc nhóm lựa chọn. */
    public SpaInclusion(int spaServiceId, int quantity, String serviceName, int durationMinutes,
            java.math.BigDecimal price, String category) {
        this(spaServiceId, quantity, serviceName, durationMinutes, price, category, PER_STAY, null);
    }

    /**
     * Bản sao với số buổi đã tính cho một phòng cụ thể.
     *
     * @param computedQuantity hạn mức của dịch vụ này sau khi nhân theo số khách / số đêm
     * @return bản sao có {@code quantity = computedQuantity}
     */
    public SpaInclusion withQuantity(int computedQuantity) {
        return new SpaInclusion(spaServiceId, computedQuantity, serviceName, durationMinutes, price, category, scope,
                choiceGroup, maxGuests);
    }
}
