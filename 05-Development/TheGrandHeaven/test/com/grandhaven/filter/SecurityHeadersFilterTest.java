package com.grandhaven.filter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.lang.reflect.Proxy;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Security headers on every response (system test ST-M1-11) and {@code no-store} on pages with personal data.
 *
 * <p>Layer: Test · Module: 1 (cross-cutting) · UC: Không có · BR: Không có
 */
class SecurityHeadersFilterTest {

    private static Map<String, String> run(String servletPath, String pathInfo, DispatcherType type,
            Map<String, String> alreadySet) throws Exception {
        Map<String, String> headers = new LinkedHashMap<>(alreadySet);
        HttpServletRequest request = (HttpServletRequest) Proxy.newProxyInstance(
                SecurityHeadersFilterTest.class.getClassLoader(), new Class<?>[] {HttpServletRequest.class},
                (p, m, a) -> switch (m.getName()) {
                    case "getServletPath" -> servletPath;
                    case "getPathInfo" -> pathInfo;
                    case "getDispatcherType" -> type;
                    default -> null;
                });
        HttpServletResponse response = (HttpServletResponse) Proxy.newProxyInstance(
                SecurityHeadersFilterTest.class.getClassLoader(), new Class<?>[] {HttpServletResponse.class},
                (p, m, a) -> switch (m.getName()) {
                    case "containsHeader" -> headers.containsKey(a[0]);
                    case "setHeader" -> {
                        headers.put((String) a[0], (String) a[1]);
                        yield null;
                    }
                    default -> null;
                });
        FilterChain chain = (rq, rs) -> { };
        new SecurityHeadersFilter().doFilter(request, response, chain);
        return headers;
    }

    private static Map<String, String> get(String servletPath) throws Exception {
        return run(servletPath, null, DispatcherType.REQUEST, Map.of());
    }

    @Test
    @DisplayName("Mọi phản hồi có đủ 5 header bảo mật; CSP có frame-ancestors 'self'")
    void everyResponseGetsTheSecurityHeaders() throws Exception {
        for (String path : new String[] {"/", "/villas", "/auth/login", "/css/fnb.css", "/health/profile"}) {
            Map<String, String> h = get(path);
            assertEquals("nosniff", h.get("X-Content-Type-Options"), path);
            assertEquals("SAMEORIGIN", h.get("X-Frame-Options"), path);
            assertEquals("strict-origin-when-cross-origin", h.get("Referrer-Policy"), path);
            assertTrue(h.get("Content-Security-Policy").contains("frame-ancestors 'self'"), path);
            assertTrue(h.get("Content-Security-Policy").contains("object-src 'none'"), path);
            assertTrue(h.get("Permissions-Policy").contains("camera=()"), path);
            assertTrue(h.get("Permissions-Policy").contains("microphone=()"), path);
            assertTrue(h.get("Permissions-Policy").contains("geolocation=()"), path);
        }
    }

    @Test
    @DisplayName("Trang trả lỗi (ERROR dispatch) cũng có header bảo mật")
    void errorPagesGetTheHeadersToo() throws Exception {
        Map<String, String> h = run("/WEB-INF/views/errors/forbidden.jsp", null, DispatcherType.ERROR, Map.of());
        assertEquals("nosniff", h.get("X-Content-Type-Options"));
        assertTrue(h.containsKey("Permissions-Policy"));
        assertFalse(h.containsKey("Cache-Control"));
    }

    @Test
    @DisplayName("Trang có dữ liệu cá nhân → Cache-Control: no-store; trang công khai và file tĩnh thì không")
    void personalDataPagesAreNotCached() throws Exception {
        for (String path : new String[] {"/health/profile", "/health/profile/edit", "/api/health/profile", "/account",
                "/account/settings", "/profile", "/my-bookings", "/itinerary", "/booking/payment", "/dashboard",
                "/reception/arrivals", "/admin/master-data", "/housekeeping/tasks", "/fnb/meals", "/checkout",
                "/guest/folio"}) {
            assertEquals("no-store", get(path).get("Cache-Control"), path);
        }
        for (String path : new String[] {"/", "/villas", "/dining", "/spa", "/auth/login", "/css/fnb.css",
                "/images/uploads/a.jpg", "/assets/js/i18n.js", "/healthy", "/accounting", "/administrator"}) {
            assertFalse(get(path).containsKey("Cache-Control"), path);
        }
    }

    @Test
    @DisplayName("Tiền tố khớp theo cả đoạn đường dẫn: /health-check không bị tính là /health")
    void prefixMatchesWholeSegments() throws Exception {
        assertFalse(get("/health-check").containsKey("Cache-Control"));
        assertEquals("no-store", run("/admin", "/staff/save", DispatcherType.REQUEST, Map.of()).get("Cache-Control"));
    }

    @Test
    @DisplayName("Header đã có sẵn (vd. SpaAccessFilter đặt DENY, no-store riêng) không bị ghi đè")
    void existingHeadersAreKept() throws Exception {
        Map<String, String> h = run("/health/profile", null, DispatcherType.REQUEST,
                Map.of("X-Frame-Options", "DENY", "Cache-Control", "no-store, private"));
        assertEquals("DENY", h.get("X-Frame-Options"));
        assertEquals("no-store, private", h.get("Cache-Control"));
    }
}
