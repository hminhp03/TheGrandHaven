package com.grandhaven.service.impl;

import com.grandhaven.dao.VillaDao;
import com.grandhaven.dao.impl.VillaDaoImpl;
import com.grandhaven.service.VillaLifecycleService;
import com.grandhaven.util.DbContext;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Triển khai VillaLifecycleService: job buổi sáng của villa, chạy theo giờ thật của hệ thống mỗi khi có người dùng
 * màn hình lễ tân hoặc scheduler gọi, thay vì chỉ ở một thời điểm cố định trong ngày.
 *
 * <p>Layer: Service
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú
 * <p>UC: UC09
 * <p>BR: Data BR #15 (Expected Arrival), Data BR #16 (Departure)
 *
 * @author Phan Hải Minh
 */
public class VillaLifecycleServiceImpl implements VillaLifecycleService {

    private static final Logger LOGGER = Logger.getLogger(VillaLifecycleServiceImpl.class.getName());

    /** Mặc định chạy lúc 05:00; có thể cấu hình giờ HH:mm bằng thuộc tính JVM để phục vụ demo. */
    private static final LocalTime MORNING = morningFromProperty();
    /** Khoảng cách tối thiểu giữa hai lần chạy để trang lễ tân tải liên tục không lặp công việc. */
    private static final long MIN_SECONDS_BETWEEN_RUNS = 30;

    /** Khóa và mốc lần chạy dùng chung để bảo đảm job chỉ chạy một lần cho toàn ứng dụng. */
    private static final Object LOCK = new Object();
    private static LocalDateTime lastRun;

    private final VillaDao villaDao = new VillaDaoImpl();

    private static LocalTime morningFromProperty() {
        try {
            // Cho phép đổi giờ job theo môi trường chạy; nếu không cấu hình thì dùng giờ vận hành mặc định 05:00.
            String configured = System.getProperty("grandhaven.villa.morningTime");
            return configured == null || configured.isBlank() ? LocalTime.of(5, 0) : LocalTime.parse(configured.trim());
        } catch (java.time.format.DateTimeParseException e) {
            return LocalTime.of(5, 0);
        }
    }

    @Override
    // Đọc hiểu: Cập nhật cờ khách đến và khách rời đi theo ngày trong cùng giao dịch.
    public int[] runMorningJob(LocalDate today) throws SQLException {
        // Ba bước dùng chung transaction vì cùng điều chỉnh trạng thái vận hành trên bảng villa cho một ngày.
        try (Connection conn = DbContext.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // Xóa cờ dự kiến đến cũ trước để villa vừa được giải phóng có thể được tính lại trong cùng lượt chạy.
                int released = villaDao.releaseExpectedArrivals(conn, today);
                int arrivals = villaDao.markExpectedArrivals(conn, today);
                // Đánh dấu villa của khách dự kiến trả phòng trong ngày theo Data BR #16.
                int departures = villaDao.markDepartures(conn, today);
                // Chỉ công bố số lượng đã thay đổi sau khi toàn bộ cờ villa được commit thành công.
                conn.commit();
                return new int[]{released, arrivals, departures};
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    @Override
    // Đọc hiểu: Sau giờ chạy buổi sáng, chỉ chạy lại khi đã cách lần gần nhất ít nhất 30 giây.
    public boolean runIfDue() {
        LocalDateTime now = LocalDateTime.now();
        if (now.toLocalTime().isBefore(MORNING)) {
            return false; // Trước giờ chạy buổi sáng, giữ nguyên trạng thái được tính từ ngày trước.
        }
        synchronized (LOCK) {
            // Khóa JVM bảo đảm nhiều request lễ tân đồng thời không chạy trùng job trong cùng ứng dụng.
            // Dùng trị tuyệt đối để đồng hồ hệ thống lùi (test/NTP) không khiến job bị khóa không chạy nữa.
            if (lastRun != null && lastRun.toLocalDate().equals(now.toLocalDate())
                    && Math.abs(Duration.between(lastRun, now).getSeconds()) < MIN_SECONDS_BETWEEN_RUNS) {
                return false;
            }
            try {
                int[] changed = runMorningJob(now.toLocalDate());
                lastRun = now;
                if (changed[0] + changed[1] + changed[2] > 0) {
                    LOGGER.log(Level.INFO, "Villa lifecycle job: {0} expected arrival, {1} released, {2} departure",
                            new Object[]{changed[1], changed[0], changed[2]});
                }
                return true;
            } catch (SQLException | RuntimeException e) {
                // Lỗi job chỉ được ghi log; không để trang lễ tân gọi job bị lỗi theo.
                LOGGER.log(Level.WARNING, "Villa lifecycle job failed", e);
                return false;
            }
        }
    }

    @Override
    public LocalTime morningTime() {
        return MORNING;
    }

    @Override
    public void reset() {
        synchronized (LOCK) {
            lastRun = null;
        }
    }

    @Override
    public LocalDateTime lastRunAt() {
        synchronized (LOCK) {
            return lastRun;
        }
    }
}
