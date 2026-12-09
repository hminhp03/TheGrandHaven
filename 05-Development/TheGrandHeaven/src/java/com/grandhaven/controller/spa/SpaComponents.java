package com.grandhaven.controller.spa;

import com.grandhaven.service.ReceptionSpaService;
import com.grandhaven.service.SpaAccountService;
import com.grandhaven.service.SpaCatalogService;
import com.grandhaven.service.SpaSessionService;
import com.grandhaven.service.TherapistSessionService;
import com.grandhaven.service.impl.SpaServiceFactory;
import com.grandhaven.util.SpaConnectionProvider;
import com.grandhaven.util.SpaSchedulingPolicy;
import jakarta.servlet.ServletContext;
import java.time.Clock;
import java.time.ZoneId;

/**
 * SpaComponents — nơi lắp ráp Module 3 cho tầng Controller (một instance / ứng dụng, lưu trong
 * {@code ServletContext}).
 *
 * <p>Servlet lấy Service ở đây — không tự {@code new} DAO (ADR-001 constraint 1). Đây là composition root của
 * Module 3.
 *
 * <p>Layer:   Controller
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11–UC15
 * <p>BR:      Không có
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   XxxServlet → [SpaComponents].guest() / therapist() / reception() / catalog() → XxxServiceImpl
 *   SpaStartupListener → [SpaComponents].get() → SpaServiceFactory.create() → DAO JDBC
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public final class SpaComponents {
    // Linked with SpaServiceFactory


    public static final String ATTRIBUTE = SpaComponents.class.getName();
    public static final ZoneId ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    private final SpaServiceFactory.Services services;
    private final SpaAccountService accountService;
    private final SpaSchedulingPolicy policy;
    private final boolean devLoginEnabled;
    private final Clock clock;

    /**
     * Tạo bộ thành phần từ các Service đã lắp sẵn (test truyền bản giả).
     *
     * @param services        các Service của Module 3
     * @param accountService  Service đọc tài khoản (tạm thay Module 1)
     * @param policy          tham số lịch spa đọc từ {@code web.xml}
     * @param devLoginEnabled bật trang đăng nhập thử của Module 3
     * @param clock           đồng hồ theo múi giờ khách sạn
     */
    public SpaComponents(SpaServiceFactory.Services services, SpaAccountService accountService, SpaSchedulingPolicy policy,
            boolean devLoginEnabled, Clock clock) {
        this.services = services;
        this.accountService = accountService;
        this.policy = policy;
        this.devLoginEnabled = devLoginEnabled;
        this.clock = clock;
    }

    /** Lấy (hoặc tạo lần đầu) bộ thành phần của ứng dụng. */
    public static SpaComponents get(ServletContext servletContext) {
        Object existing = servletContext.getAttribute(ATTRIBUTE);
        if (existing instanceof SpaComponents) {
            return (SpaComponents) existing;
        }
        synchronized (SpaComponents.class) {
            existing = servletContext.getAttribute(ATTRIBUTE);
            if (existing instanceof SpaComponents) {
                return (SpaComponents) existing;
            }
            SpaComponents created = createDefault(servletContext);
            servletContext.setAttribute(ATTRIBUTE, created);
            return created;
        }
    }

    private static SpaComponents createDefault(ServletContext servletContext) {
        SpaSchedulingPolicy policy = SpaSchedulingPolicy.fromServletContext(servletContext);
        Clock clock = Clock.system(ZONE);
        SpaServiceFactory.Services services = SpaServiceFactory.create(SpaServiceFactory.Daos.jdbc(), policy,
                SpaConnectionProvider.dbContext(), clock);
        boolean isDevLogin = "true".equalsIgnoreCase(servletContext.getInitParameter("spa.devLogin.enabled"));
        return new SpaComponents(services, SpaServiceFactory.jdbcAccountService(), policy, isDevLogin, clock);
    }

    /** Service phía khách (UC11, AF11-2, UC12). */
    public SpaSessionService guest() {
        return services.guest();
    }

    /** Service phía therapist (UC13, UC14). */
    public TherapistSessionService therapist() {
        return services.therapist();
    }

    /** Service phía lễ tân (UC15). */
    public ReceptionSpaService reception() {
        return services.reception();
    }

    /** Service danh mục dịch vụ spa công khai. */
    public SpaCatalogService catalog() {
        return services.catalog();
    }

    /** Service đọc tài khoản / hồ sơ khách (tạm thay Module 1). */
    public SpaAccountService accountService() {
        return accountService;
    }

    /** Tham số lịch spa (giờ mở cửa, hạn đổi / huỷ, độ dài ghi chú...). */
    public SpaSchedulingPolicy policy() {
        return policy;
    }

    /** Đồng hồ theo múi giờ {@link #ZONE}. */
    public Clock clock() {
        return clock;
    }

    /**
     * Trang đăng nhập thử của Module 3 có đang bật không.
     *
     * @return {@code true} khi bật dev login
     */
    public boolean isDevLoginEnabled() {
        return devLoginEnabled;
    }

    /** Trang đăng nhập: trang thử của Module 3 khi bật dev login, ngược lại trang của Module 1. */
    public String loginPath() {
        return devLoginEnabled ? "/spa-dev/login" : "/auth/login";
    }

    /** Đường dẫn đăng xuất: của Module 3 khi bật dev login, ngược lại của Module 1. */
    public String logoutPath() {
        return devLoginEnabled ? "/spa-dev/logout" : "/auth/logout";
    }
}
