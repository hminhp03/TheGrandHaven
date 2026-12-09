package com.grandhaven.util;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Optional local demonstration configuration for recording today's Spa outcomes early.
 *
 * <p>Layer: Utility. Module: 3. UC: UC13, UC14. BR: Không có.
 *
 * <p>Gói A (2026-11-02): therapist ghi "Khách không đến" từ giờ BẮT ĐẦU ({@link #canRecordOutcome}); lễ tân / Admin đóng
 * từ giờ KẾT THÚC ({@link #canStaffClose}). Chế độ demo (Q23) cho cả hai đóng sớm các buổi trong ngày hôm nay.
 *
 * <p>Q30 (2026-11-08): therapist chỉ bấm "Hoàn thành" khi buổi đã diễn ra QUÁ 50% thời lượng ({@link #canComplete}).
 * "Khách không đến" không bị giới hạn này. Chế độ demo vẫn đóng sớm được trong ngày hôm nay.
 *
 * @author TheGrandHaven Team
 */
public final class SpaDemoConfig {
    private SpaDemoConfig() {
    }

    /**
     * Checks the normal start-time condition (therapist recording No-Show; Completed also needs {@link #canComplete}),
     * with an opt-in exception for today's demo sessions.
     * The JVM property takes precedence over GH_SPA_DEMO_MODE; both default to false.
     *
     * @param now current application time
     * @param startTime scheduled start time
     * @return whether an outcome may be recorded at this time
     */
    // [GIẢI THÍCH] Điều kiện chính: !now.isBefore(startTime) = bây giờ đã tới hoặc qua giờ bắt đầu -> therapist được ghi kết quả.
    public static boolean canRecordOutcome(LocalDateTime now, LocalDateTime startTime) {
        return !now.isBefore(startTime) || isDemoToday(now, startTime);
    }

    /**
     * Gói A: lễ tân / Admin chỉ đóng buổi từ giờ kết thúc (đề phòng therapist vắng), trừ chế độ demo trong ngày.
     *
     * @param now       thời điểm hiện tại
     * @param startTime giờ bắt đầu của buổi
     * @param endTime   giờ kết thúc của buổi
     * @return {@code true} nếu lễ tân / Admin được đóng buổi lúc này
     */
    // [GIẢI THÍCH] Lễ tân / Admin chỉ đóng buổi khi đã tới giờ KẾT THÚC (phòng khi therapist quên đóng) — M3-021.
    public static boolean canStaffClose(LocalDateTime now, LocalDateTime startTime, LocalDateTime endTime) {
        return !now.isBefore(endTime) || isDemoToday(now, startTime);
    }

    /**
     * Q30: buổi đã diễn ra QUÁ 50% thời lượng chưa (nghiêm ngặt: đúng 50% là chưa). Không tính chế độ demo.
     *
     * @param now       thời điểm hiện tại
     * @param startTime giờ bắt đầu của buổi
     * @param endTime   giờ kết thúc của buổi
     * @return {@code true} nếu thời gian đã trôi qua lớn hơn một nửa thời lượng
     */
    public static boolean isHalfElapsed(LocalDateTime now, LocalDateTime startTime, LocalDateTime endTime) {
        // [GIẢI THÍCH] Quá 50%: thời gian đã trôi x 2 > tổng thời lượng. Nhân 2 thay vì chia 2 để khỏi sai số khi chia.
        // Ví dụ buổi 60 phút bắt đầu 10:00: 10:30 là đúng 50% -> chưa được; 10:31 -> được bấm Completed (M3-023).
        long totalMillis = Duration.between(startTime, endTime).toMillis();
        long elapsedMillis = Duration.between(startTime, now).toMillis();
        return elapsedMillis * 2 > totalMillis;
    }

    /**
     * Q30: therapist được bấm "Hoàn thành" khi buổi đã qua 50% thời lượng, trừ chế độ demo trong ngày.
     *
     * @param now       thời điểm hiện tại
     * @param startTime giờ bắt đầu của buổi
     * @param endTime   giờ kết thúc của buổi
     * @return {@code true} nếu therapist được ghi "Hoàn thành" lúc này
     */
    public static boolean canComplete(LocalDateTime now, LocalDateTime startTime, LocalDateTime endTime) {
        return isHalfElapsed(now, startTime, endTime) || isDemoToday(now, startTime);
    }

    /**
     * Q30: mốc 50% thời lượng — therapist bấm "Hoàn thành" được SAU mốc này (dùng cho dòng gợi ý).
     *
     * @param startTime giờ bắt đầu của buổi
     * @param endTime   giờ kết thúc của buổi
     * @return thời điểm bằng giờ bắt đầu cộng một nửa thời lượng
     */
    public static LocalDateTime completeAfter(LocalDateTime startTime, LocalDateTime endTime) {
        return startTime.plus(Duration.between(startTime, endTime).dividedBy(2));
    }

    private static boolean isDemoToday(LocalDateTime now, LocalDateTime startTime) {
        String enabled = System.getProperty("gh.spa.demoMode");
        if (enabled == null) {
            enabled = System.getenv("GH_SPA_DEMO_MODE");
        }
        return "true".equalsIgnoreCase(enabled == null ? "" : enabled.trim())
                && now.toLocalDate().equals(startTime.toLocalDate());
    }
}
