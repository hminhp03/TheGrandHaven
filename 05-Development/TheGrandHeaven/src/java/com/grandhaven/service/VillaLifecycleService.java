package com.grandhaven.service;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Service Interface cho job buổi sáng của villa (ADR-M2-006): Expected Arrival (Data BR #15) và Departure (Data BR #16).
 *
 * <p>Layer: Service
 * <p>Module: 2
 * <p>UC: UC09
 * <p>BR: Data BR #15, #16
 *
 * @author Phan Hải Minh
 */
public interface VillaLifecycleService {

    /**
     * Chạy job ngay cho ngày {@code today} (không kiểm tra giờ, không throttle): gỡ cờ Expected Arrival thừa, đặt cờ
     * Expected Arrival theo các booking Confirmed đến hôm nay, rồi đặt Departure. Idempotent, một transaction.
     *
     * @return {released, arrivals, departures}: số villa mỗi bước đã đổi
     */
    int[] runMorningJob(LocalDate today) throws java.sql.SQLException;

    /**
     * Chạy job nếu đến hạn: từ 05:00 trở đi, khi chưa chạy cho ngày hôm nay, hoặc lần chạy trước đã quá 30 giây
     * (để thấy ngay booking mới / huỷ / no-show). Gọi từ scheduler mỗi phút và từ các màn hình lễ tân, nên không phụ
     * thuộc vào việc ứng dụng có đang chạy đúng 05:00 hay đồng hồ hệ thống bị đổi. Không bao giờ ném lỗi.
     *
     * @return true nếu job đã chạy lần này
     */
    boolean runIfDue();

    /** Giờ bắt đầu của job buổi sáng. */
    java.time.LocalTime morningTime();

    /** Dùng cho test: quên lần chạy trước. */
    void reset();

    /** Thời điểm lần chạy gần nhất (null nếu chưa chạy). */
    LocalDateTime lastRunAt();
}
