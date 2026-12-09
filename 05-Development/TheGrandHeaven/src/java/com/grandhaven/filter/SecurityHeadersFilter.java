package com.grandhaven.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * Adds the HTTP security headers to every response (system test ST-M1-11).
 *
 * <p>Layer: Filter
 * <p>Module: 1 (cross-cutting)
 * <p>UC: Không có
 * <p>BR: Không có
 *
 * <ul>
 *   <li>{@code X-Content-Type-Options: nosniff} - the browser never runs a file as a script or stylesheet unless its
 *       content type says so. Static CSS/JS and the Google Fonts stylesheets already carry the right type.
 *   <li>{@code X-Frame-Options: SAMEORIGIN} - other sites cannot frame the application (clickjacking). It is not
 *       {@code DENY} because the admin staff-management page frames the reception, housekeeping, F&amp;B, chef and
 *       therapist workspaces from the same origin. {@code SpaAccessFilter} still tightens {@code /spa/*} to {@code DENY}.
 *   <li>{@code Referrer-Policy: strict-origin-when-cross-origin} - other sites receive only the origin, never the path
 *       and query string. Requests inside the application still carry the full URL.
 *   <li>{@code Content-Security-Policy: object-src 'none'; base-uri 'self'; frame-ancestors 'self'} - blocks plugins,
 *       a foreign {@code <base>} tag, and framing by other sites (the modern form of {@code X-Frame-Options}). It
 *       deliberately does not restrict scripts, styles, fonts or inline code, so no page changes; a stricter policy
 *       needs the inline scripts moved to files first (known gap).
 *   <li>{@code Permissions-Policy} - switches off camera, microphone, location, payment and USB for the page and any
 *       frame in it; the application uses none of them.
 *   <li>{@code Cache-Control: no-store} - only for the pages that show personal data (health profile, account,
 *       bookings, folio, staff workspaces, JSON API), so the browser keeps no copy and the Back button after sign-out
 *       does not show them. Public pages and static files keep their own caching.
 * </ul>
 *
 * <p>A header is only added when the response does not have it yet, and it is added before the request is handled,
 * so a later filter or servlet (for example {@code SpaAccessFilter}) can still set its own value.
 *
 * @author TheGrandHaven Team
 */
public class SecurityHeadersFilter implements Filter {

    static final String CONTENT_SECURITY_POLICY = "object-src 'none'; base-uri 'self'; frame-ancestors 'self'";
    static final String PERMISSIONS_POLICY = "camera=(), microphone=(), geolocation=(), payment=(), usb=()";

    /** These paths and everything below them show data of a signed-in user. {@code /spa} sets its own no-store. */
    static final List<String> PRIVATE_PREFIXES = List.of(
            "/health", "/api", "/account", "/profile", "/my-bookings", "/itinerary", "/booking", "/dashboard",
            "/reception", "/admin", "/housekeeping", "/fnb", "/checkout", "/guest");

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        if (res instanceof HttpServletResponse response) {
            apply(response);
            if (req instanceof HttpServletRequest request && isPrivatePage(request)) {
                setIfAbsent(response, "Cache-Control", "no-store");
            }
        }
        chain.doFilter(req, res);
    }

    static void apply(HttpServletResponse response) {
        setIfAbsent(response, "X-Content-Type-Options", "nosniff");
        setIfAbsent(response, "X-Frame-Options", "SAMEORIGIN");
        setIfAbsent(response, "Referrer-Policy", "strict-origin-when-cross-origin");
        setIfAbsent(response, "Content-Security-Policy", CONTENT_SECURITY_POLICY);
        setIfAbsent(response, "Permissions-Policy", PERMISSIONS_POLICY);
    }

    /** True for a normal request (not an error-page dispatch) to a path that shows a signed-in user's data. */
    static boolean isPrivatePage(HttpServletRequest request) {
        if (request.getDispatcherType() != jakarta.servlet.DispatcherType.REQUEST) {
            return false;
        }
        String servletPath = request.getServletPath() == null ? "" : request.getServletPath();
        String pathInfo = request.getPathInfo();
        String path = pathInfo == null ? servletPath : servletPath + pathInfo;
        for (String prefix : PRIVATE_PREFIXES) {
            if (path.equals(prefix) || path.startsWith(prefix + "/")) {
                return true;
            }
        }
        return false;
    }

    private static void setIfAbsent(HttpServletResponse response, String name, String value) {
        if (!response.containsHeader(name)) {
            response.setHeader(name, value);
        }
    }
}
