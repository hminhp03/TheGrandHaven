package com.grandhaven.filter;

import com.grandhaven.util.StaticResources;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;
import java.io.IOException;
import java.util.Set;

/**
 * Cache headers and WebP negotiation for static files.
 *
 * <p>Layer: Filter
 * <p>Module: 1 (cross-cutting)
 * <p>UC: Không có
 * <p>BR: Không có
 *
 * <ul>
 *   <li>Images and fonts are cached for a week; CSS/JS for a day when the URL carries a {@code ?v=} version, otherwise
 *       the browser must revalidate (cheap 304) so an edited file is never stale.
 *   <li>When a browser accepts WebP and a {@code .webp} twin of a PNG/JPEG exists (see
 *       {@code scripts/optimize-images.sh}), the twin is served under the original URL. The page markup and the stored
 *       image paths stay unchanged while a 1.7 MB hero image becomes ~140 KB.
 * </ul>
 *
 * @author TheGrandHaven Team
 */
public class StaticAssetFilter implements Filter {

    private static final long ONE_DAY = 24L * 60 * 60;
    private static final long ONE_WEEK = 7 * ONE_DAY;
    private static final Set<String> RASTER_EXTENSIONS = Set.of("png", "jpg", "jpeg");
    private static final Set<String> LONG_LIVED_EXTENSIONS =
            Set.of("png", "jpg", "jpeg", "gif", "webp", "svg", "ico", "woff", "woff2", "ttf", "otf", "eot");

    private ServletContext context;

    @Override
    public void init(FilterConfig filterConfig) {
        this.context = filterConfig.getServletContext();
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        String path = request.getServletPath();
        if (!"GET".equals(request.getMethod()) && !"HEAD".equals(request.getMethod())
                || !StaticResources.isStaticPath(path)) {
            chain.doFilter(req, res);
            return;
        }
        String extension = StaticResources.extensionOf(path);
        response.setHeader("Cache-Control", cacheControl(extension, request.getParameter("v") != null));
        // A missing file must never be cached for a week, or the browser keeps the 404 after the file is added.
        HttpServletResponse guarded = new NoCacheOnErrorResponse(response);

        if (RASTER_EXTENSIONS.contains(extension)) {
            response.addHeader("Vary", "Accept");
            String webp = webpTwin(path);
            if (acceptsWebp(request) && context.getResource(webp) != null) {
                request.getRequestDispatcher(webp).forward(req, guarded);
                return;
            }
        }
        chain.doFilter(req, guarded);
    }

    /** Replaces the long-lived Cache-Control with no-store as soon as the response becomes an error. */
    private static final class NoCacheOnErrorResponse extends HttpServletResponseWrapper {
        NoCacheOnErrorResponse(HttpServletResponse response) {
            super(response);
        }

        @Override
        public void setStatus(int sc) {
            if (sc >= 400) {
                setHeader("Cache-Control", "no-store");
            }
            super.setStatus(sc);
        }

        @Override
        public void sendError(int sc) throws IOException {
            setHeader("Cache-Control", "no-store");
            super.sendError(sc);
        }

        @Override
        public void sendError(int sc, String msg) throws IOException {
            setHeader("Cache-Control", "no-store");
            super.sendError(sc, msg);
        }
    }

    private static String cacheControl(String extension, boolean versioned) {
        if (LONG_LIVED_EXTENSIONS.contains(extension)) {
            return "public, max-age=" + ONE_WEEK;
        }
        return versioned ? "public, max-age=" + ONE_DAY : "no-cache";
    }

    private static boolean acceptsWebp(HttpServletRequest request) {
        String accept = request.getHeader("Accept");
        return accept != null && accept.contains("image/webp");
    }

    private static String webpTwin(String path) {
        return path.substring(0, path.lastIndexOf('.')) + ".webp";
    }
}
