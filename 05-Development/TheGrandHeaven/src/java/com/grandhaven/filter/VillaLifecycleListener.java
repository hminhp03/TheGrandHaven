package com.grandhaven.filter;

import com.grandhaven.service.VillaLifecycleService;
import com.grandhaven.service.impl.VillaLifecycleServiceImpl;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Scheduler của job buổi sáng của villa (ADR-M2-006): mỗi phút hỏi {@link VillaLifecycleService#runIfDue()}, dịch vụ
 * này tự quyết có chạy hay không dựa trên GIỜ THẬT của hệ thống (từ 05:00, chưa chạy hôm nay). Job làm ba việc trong
 * một transaction:
 * <ol>
 *   <li>Expected Arrival → Vacant cho villa không còn booking Confirmed nào cần (cờ của ngày cũ, khách đã huỷ / no-show);</li>
 *   <li>Vacant → Expected Arrival (Data BR #15): mỗi loại villa có N booking Confirmed đến hôm nay chưa check-in thì
 *       N villa Vacant của loại đó (villa Clean trước) được đánh dấu để housekeeping dọn trước. Villa vật lý chỉ
 *       được gán lúc check-in nên villa được chọn theo LOẠI, không theo booking;</li>
 *   <li>Occupied → Departure cho villa có khách trả phòng hôm nay (Data BR #16).</li>
 * </ol>
 * Không dùng lịch "mỗi 24 giờ kể từ lúc khởi động" vì nó không nhận ra khi đồng hồ hệ thống bị đổi hay máy ngủ qua đêm;
 * các màn hình lễ tân cũng gọi {@code runIfDue()} nên trang luôn hiển thị trạng thái của ngày hiện tại. Mỗi UPDATE là idempotent.
 *
 * <p>Layer: Listener
 * <p>Module: 2
 * <p>UC: UC09
 * <p>BR: Data BR #15, #16
 *
 * @author Phan Hải Minh
 */
@WebListener
public class VillaLifecycleListener implements ServletContextListener {

    private static final long TICK_SECONDS = 60;

    private ScheduledExecutorService scheduler;
    private final VillaLifecycleService lifecycleService = new VillaLifecycleServiceImpl();

    @Override
    public void contextInitialized(ServletContextEvent event) {
        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "villa-lifecycle");
            t.setDaemon(true);
            return t;
        });
        // first check shortly after start-up (catches a day missed while the application was down), then every minute
        scheduler.scheduleWithFixedDelay(lifecycleService::runIfDue, 5, TICK_SECONDS, TimeUnit.SECONDS);
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        if (scheduler != null) {
            scheduler.shutdownNow();
        }
    }
}
