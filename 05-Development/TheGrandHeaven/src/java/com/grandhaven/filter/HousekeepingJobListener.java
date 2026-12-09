package com.grandhaven.filter;

import com.grandhaven.service.impl.HousekeepingJobRuntime;
import com.grandhaven.util.HousekeepingPolicy;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import java.util.Properties;

/**
 * Starts and stops the Module 6 scheduled job runtime.
 * Layer: Listener
 * Module: 6
 * UC: Data BR #12
 * BR: BR-09, Data BR #12
 * @author Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 */
@WebListener
/**
 * ============================================================================
 * BỘ LẮNG NGHE SỰ KIỆN KHỞI ĐỘNG VÀ HỦY ỨNG DỤNG WEB (APPLICATION LISTENER)
 * ============================================================================
 * Layer   : Servlet Context Listener
 * Module  : 6 (Housekeeping & Maintenance - Buồng phòng & Bảo trì)
 * UC      : UC26–UC30
 * BR      : BR-08 (Khởi chạy Scheduler cho tác vụ kiểm toán đêm Night Audit)
 * @author : Ngô Thị Bích Thảo (MSSV: HE194726) - Module 6 Lead
 * 
 * Ý NGHĨA HỆ THỐNG THÔNG TIN:
 * - Lắng nghe vòng đời của ServletContext (contextInitialized và contextDestroyed).
 * - Khởi động an toàn các luồng background worker và giải phóng tài nguyên khi máy chủ tắt.
 * ============================================================================
 */
public class HousekeepingJobListener implements ServletContextListener {
    private static final String RUNTIME_ATTRIBUTE = "housekeepingJobRuntime";

    @Override
    public void contextInitialized(ServletContextEvent event) {
        ServletContext context = event.getServletContext();
        HousekeepingPolicy policy = HousekeepingPolicy.load(loadPolicyProperties(context));
        context.setAttribute("housekeepingPolicy", policy);
        HousekeepingJobRuntime runtime = HousekeepingJobRuntime.start(policy);
        context.setAttribute(RUNTIME_ATTRIBUTE, runtime);
        if (runtime.getCapabilities() != null) {
            context.setAttribute("housekeepingCapabilities", runtime.getCapabilities());
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        Object value = event.getServletContext().getAttribute(RUNTIME_ATTRIBUTE);
        if (value instanceof HousekeepingJobRuntime) {
            ((HousekeepingJobRuntime) value).shutdown();
            event.getServletContext().removeAttribute(RUNTIME_ATTRIBUTE);
        }
    }

    private Properties loadPolicyProperties(ServletContext context) {
        String[] keys = {
            "housekeeping.dashboard.refreshSeconds",
            "housekeeping.lock.timeoutMs",
            "housekeeping.job.lockSweepMinutes",
            "housekeeping.job.enabled",
            "housekeeping.job.nightAuditTime",
            "housekeeping.zone",
            "housekeeping.minibar.maxLines",
            "housekeeping.minibar.maxQuantityPerLine",
            "housekeeping.laundry.maxItems"
        };
        Properties properties = new Properties();
        for (String key : keys) {
            String value = context.getInitParameter(key);
            if (value != null) {
                properties.setProperty(key, value);
            }
        }
        return properties;
    }
}
