package com.grandhaven.util;

import com.grandhaven.model.SpaService;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * SpaCouples — luật của liệu trình đôi (Couples Massage, hạng mục {@code Couples Therapy}).
 *
 * <p>Liệu trình đôi luôn đặt theo CẶP: hai người khác nhau của cùng một phòng villa, cùng giờ, mỗi người một therapist,
 * cùng vào một phòng trị liệu đôi ({@code capacity >= 2}). Mỗi người vẫn có một dòng {@code spa_session} riêng (hồ sơ
 * sức khoẻ, kết quả Completed / No-Show theo từng người); hai dòng nối với nhau bằng {@code couple_group_id}
 * (SYNC [S23]). Một lần đặt cặp trừ 2 buổi trong gói; buổi trả phí tính giá của dịch vụ cho CẢ CẶP, chia đôi cho hai
 * dòng.
 *
 * <p>Layer:   Utility
 * <p>Module:  3 — Spa &amp; Therapy Scheduling
 * <p>UC:      UC11, UC12, UC15
 * <p>BR:      BR-01, BR-07, Q14 (sửa 2026-11-15: liệu trình đôi bắt buộc đặt đủ 2 người)
 * <p>Actor:   System (lớp nội bộ)
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public final class SpaCouples {

    /** Hạng mục của liệu trình đôi ({@code spa_service.category}, khớp {@code treatment_room.room_type}). */
    public static final String CATEGORY = "Couples Therapy";
    /** Số người (và số buổi) của một lần đặt liệu trình đôi. */
    public static final int PARTY_SIZE = 2;

    private SpaCouples() {
    }

    /**
     * Hạng mục có phải liệu trình đôi không (không phân biệt hoa thường, bỏ khoảng trắng hai đầu).
     *
     * @param category {@code spa_service.category}
     * @return {@code true} với {@code Couples Therapy}
     */
    public static boolean isCouplesCategory(String category) {
        return category != null && CATEGORY.equalsIgnoreCase(category.trim());
    }

    /**
     * Dịch vụ có phải liệu trình đôi không.
     *
     * @param service dịch vụ spa (có thể {@code null})
     * @return {@code true} khi dịch vụ thuộc hạng mục {@code Couples Therapy}
     */
    public static boolean isCouples(SpaService service) {
        return service != null && isCouplesCategory(service.getCategory());
    }

    /**
     * Số buổi trong gói một lần đặt dịch vụ này tiêu tốn: liệu trình đôi 2, còn lại 1.
     *
     * @param category {@code spa_service.category}
     * @return 2 hoặc 1
     */
    public static int sessionsNeeded(String category) {
        return isCouplesCategory(category) ? PARTY_SIZE : 1;
    }

    /**
     * BR-07: chia giá của cả cặp cho hai dòng {@code spa_session} — tổng hai phần luôn bằng đúng giá (phần lẻ của xu
     * dồn vào dòng thứ nhất).
     *
     * @param price giá của liệu trình đôi cho cả cặp ({@code spa_service.price})
     * @return {@code [phần của người thứ nhất, phần của người thứ hai]}
     */
    public static BigDecimal[] splitPrice(BigDecimal price) {
        if (price == null) {
            return new BigDecimal[] {null, null};
        }
        BigDecimal second = price.divide(BigDecimal.valueOf(PARTY_SIZE), 2, RoundingMode.DOWN);
        BigDecimal first = price.subtract(second);
        return new BigDecimal[] {first, second};
    }
}
