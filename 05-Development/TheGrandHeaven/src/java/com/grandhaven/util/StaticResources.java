package com.grandhaven.util;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Locale;
import java.util.Set;

/**
 * Recognises requests for static files (CSS, JS, images, fonts).
 *
 * <p>Layer: Utility
 * <p>Module: 1 (cross-cutting)
 * <p>UC: Không có
 * <p>BR: Không có
 *
 * <p>Filters that read the session or the database (language, account status) must not run for static files: a page
 * pulls dozens of them and each would otherwise create a session / run a query for nothing.
 *
 * @author TheGrandHaven Team
 */
public final class StaticResources {

    private static final Set<String> EXTENSIONS = Set.of(
            "css", "js", "map", "png", "jpg", "jpeg", "gif", "webp", "svg", "ico", "woff", "woff2", "ttf", "otf", "eot");

    private StaticResources() {}

    /** True when the request targets a static file served by Tomcat's default servlet. */
    public static boolean isStatic(HttpServletRequest request) {
        return isStaticPath(request.getServletPath());
    }

    /** Same test on a servlet path such as {@code /assets/css/portal.css}. */
    public static boolean isStaticPath(String servletPath) {
        if (servletPath == null) {
            return false;
        }
        if (servletPath.startsWith("/assets/") || servletPath.startsWith("/images/")
                || servletPath.startsWith("/css/") || servletPath.startsWith("/js/")) {
            return true;
        }
        return EXTENSIONS.contains(extensionOf(servletPath));
    }

    /** Lower-case file extension without the dot, or an empty string. */
    public static String extensionOf(String path) {
        int slash = path.lastIndexOf('/');
        int dot = path.lastIndexOf('.');
        return dot > slash ? path.substring(dot + 1).toLowerCase(Locale.ROOT) : "";
    }
}
