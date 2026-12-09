package com.grandhaven.controller.spa;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import java.util.logging.Logger;

/**
 * SpaStartupListener — tạo {@link SpaComponents} khi ứng dụng khởi động để cấu hình sai trong {@code web.xml} báo
 * lỗi ngay.
 *
 * <p>TS §11.1: giá trị không hợp lệ → {@code IllegalStateException} khi khởi động.
 *
 * <p>Layer:   Controller
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      Không có
 * <p>BR:      Không có
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   Servlet container (khởi động) → [SpaStartupListener] → SpaComponents.get() → SpaServiceFactory.create()
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
@WebListener
public class SpaStartupListener implements ServletContextListener {

    private static final Logger LOGGER = Logger.getLogger(SpaStartupListener.class.getName());

    @Override
    public void contextInitialized(ServletContextEvent event) {
        SpaComponents components = SpaComponents.get(event.getServletContext());
        // SECURITY: cảnh báo khi trang đăng nhập thử đang bật — phải tắt trước khi deploy
        if (components.isDevLoginEnabled()) {
            LOGGER.warning("Module 3: spa.devLogin.enabled = true — trang /spa-dev/login dang mo. TAT truoc khi deploy.");
        }
    }
}
