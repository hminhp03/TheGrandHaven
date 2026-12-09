package com.grandhaven.filter;

import com.grandhaven.util.CsrfTokens;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URI;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Kiểm tra mã CSRF cho các biểu mẫu được cấu hình của Module 1 và 2 (ST-SEC-01). Ở chế độ enforce, yêu cầu không hợp lệ bị chặn và chuyển hướng về ứng dụng.
 *
 * Layer: Filter
 * Module: 1 (cross-cutting)
 * UC: Không có
 * BR: Không có
 * @author TheGrandHaven Team
 */
public class CsrfProtectionFilter implements Filter {

    enum Mode { OFF, LOG, ENFORCE }

    static final String MODE_PARAMETER = "csrf.mode";
    static final String EXPIRED_MESSAGE =
            "Your page has expired or was opened from another site. Please reload the page and try again.";

    private static final Logger LOGGER = Logger.getLogger(CsrfProtectionFilter.class.getName());
    private static final Set<String> STATE_CHANGING = Set.of("POST", "PUT", "PATCH", "DELETE");
    /** Áp dụng cho cả đường dẫn được liệt kê và đường dẫn con. */
    private static final List<String> PROTECTED_PREFIXES = List.of("/reception/arrivals", "/reception/villas");
    /** Chỉ áp dụng cho các đường dẫn khớp chính xác. */
    private static final Set<String> PROTECTED_PATHS = Set.of(

            "/reception/night-audit", "/my-bookings/cancel", "/booking/pay", "/booking/payment",
            "/account/settings", "/account", "/profile",

            "/health/profile", "/health/profile/edit", "/health/delete", "/api/health/profile",

            "/health/profile/delete-item");

    private Mode mode = Mode.LOG;

    @Override
    public void init(FilterConfig filterConfig) {
        mode = parseMode(filterConfig.getServletContext().getInitParameter(MODE_PARAMETER));
        LOGGER.info("CSRF protection mode: " + mode.name().toLowerCase(Locale.ROOT));
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        HttpSession session = request.getSession(false);
        if (session == null) {

            chain.doFilter(req, res);
            return;
        }
        CsrfTokens.ensure(session);
        String path = pathOf(request);
        if (mode == Mode.OFF || !STATE_CHANGING.contains(request.getMethod()) || !isProtected(path)
                || CsrfTokens.isValid(request)) {
            chain.doFilter(req, res);
            return;
        }
        String reason = CsrfTokens.submitted(request) == null ? "missing" : "wrong";
        LOGGER.log(Level.WARNING, "CSRF token {0} on {1} {2} (mode {3})",
                new Object[] {reason, request.getMethod(), path, mode.name().toLowerCase(Locale.ROOT)});
        if (mode == Mode.LOG) {
            chain.doFilter(req, res);
            return;
        }
        session.setAttribute("flashKind", "error");
        session.setAttribute("flashMessage", EXPIRED_MESSAGE);
        response.sendRedirect(backUrl(request));
    }

    static Mode parseMode(String raw) {
        if (raw == null) {
            return Mode.LOG;
        }
        return switch (raw.trim().toLowerCase(Locale.ROOT)) {
            case "off" -> Mode.OFF;
            case "enforce" -> Mode.ENFORCE;
            default -> Mode.LOG;
        };
    }

    static boolean isProtected(String path) {
        if (PROTECTED_PATHS.contains(path)) {
            return true;
        }
        for (String prefix : PROTECTED_PREFIXES) {
            if (path.equals(prefix) || path.startsWith(prefix + "/")) {
                return true;
            }
        }
        return false;
    }

    static String pathOf(HttpServletRequest request) {
        String servletPath = request.getServletPath() == null ? "" : request.getServletPath();
        String pathInfo = request.getPathInfo();
        return pathInfo == null ? servletPath : servletPath + pathInfo;
    }

    static String backUrl(HttpServletRequest request) {
        String fallback = request.getContextPath() + "/dashboard";
        String referer = request.getHeader("Referer");
        String host = request.getHeader("Host");
        if (referer == null || referer.isBlank() || host == null) {
            return fallback;
        }
        try {
            URI uri = URI.create(referer.trim());
            if (!host.trim().equalsIgnoreCase(uri.getAuthority())) {
                return fallback;
            }
            String back = uri.getRawPath() == null ? "" : uri.getRawPath();
            if (!back.startsWith(request.getContextPath() + "/")) {
                return fallback;
            }
            return uri.getRawQuery() == null ? back : back + "?" + uri.getRawQuery();
        } catch (IllegalArgumentException e) {
            return fallback;
        }
    }
}
