package com.grandhaven.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Map;
import com.grandhaven.util.I18n;
import com.grandhaven.util.StaticResources;

/**
 * LocaleFilter - Bộ lọc xử lý ngôn ngữ toàn cục (EN / VIE).
 * Áp dụng cho toàn bộ các trang và controller trong hệ thống; đồng thời đặt UTF-8 cho request
 * nên được khai báo ĐẦU TIÊN trong {@code web.xml} (Coding-Convention §6.7).
 *
 * Layer: Filter
 * Module: 1 (Áp dụng toàn bộ hệ thống)
 * UC: UC01A (Language Preference)
 * BR: Không có
 * @author TheGrandHaven Team
 */
public class LocaleFilter implements Filter {

    public static final String SESSION_KEY = "lang";
    public static final String DEFAULT_LANG = "en";

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        // File tĩnh (css/js/ảnh) không cần ngôn ngữ: tránh tạo session và nạp bundle cho hàng chục request mỗi trang
        if (StaticResources.isStatic(request)) {
            chain.doFilter(request, response);
            return;
        }

        // Phải đặt encoding TRƯỚC khi đọc bất kỳ parameter nào, nếu không form POST tiếng Việt bị lỗi font
        if (request.getCharacterEncoding() == null) {
            request.setCharacterEncoding("UTF-8");
        }
        // KHÔNG gọi response.setCharacterEncoding("UTF-8") ở đây: filter này chạy cho cả file tĩnh (.js, .css), và khi charset
        // được đặt rõ ràng, DefaultServlet của Tomcat đọc file bằng charset mặc định của JVM rồi ghi lại bằng UTF-8, nên máy
        // dùng JDK 17 trên Windows (windows-1252) bị lỗi font i18n.js. Charset phản hồi mặc định UTF-8 được khai báo trong
        // web.xml bằng <response-character-encoding>.

        // 1. Đọc param lang/language từ request nếu có
        String langParam = request.getParameter(SESSION_KEY);
        if (langParam == null || langParam.isBlank()) {
            langParam = request.getParameter("language");
        }

        HttpSession session = request.getSession(true);
        String currentLang = null;

        if (langParam != null && !langParam.isBlank()) {
            currentLang = normaliseLang(langParam);
            session.setAttribute(SESSION_KEY, currentLang);
            session.setAttribute("currentLang", currentLang);

            // Lưu Cookie để mọi trang (kể cả mở tab mới hoặc trang mới) đều nhận
            Cookie cookie = new Cookie(SESSION_KEY, currentLang);
            cookie.setPath(request.getContextPath().isEmpty() ? "/" : request.getContextPath());
            cookie.setMaxAge(30 * 24 * 60 * 60); // 30 ngày
            response.addCookie(cookie);

            Cookie ghCookie = new Cookie("gh_lang", currentLang);
            ghCookie.setPath(request.getContextPath().isEmpty() ? "/" : request.getContextPath());
            ghCookie.setMaxAge(30 * 24 * 60 * 60);
            response.addCookie(ghCookie);

            // Đồng bộ thêm cookie path=/ để các trang hoặc context khác nhau không bị lệch
            if (!request.getContextPath().isEmpty()) {
                Cookie rootCookie = new Cookie(SESSION_KEY, currentLang);
                rootCookie.setPath("/");
                rootCookie.setMaxAge(30 * 24 * 60 * 60);
                response.addCookie(rootCookie);

                Cookie rootGhCookie = new Cookie("gh_lang", currentLang);
                rootGhCookie.setPath("/");
                rootGhCookie.setMaxAge(30 * 24 * 60 * 60);
                response.addCookie(rootGhCookie);
            }
        } else {
            // The browser updates both cookies immediately when EN/VIE is clicked.
            // Prefer that choice over a session value whose AJAX update may still be in flight.
            Cookie[] cookies = request.getCookies();
            if (cookies != null) {
                for (Cookie cookie : cookies) {
                    if (SESSION_KEY.equals(cookie.getName()) || "gh_lang".equals(cookie.getName())) {
                        currentLang = normaliseLang(cookie.getValue());
                        break;
                    }
                }
            }
            // Fall back to the saved session when no language cookie exists.
            Object stored = session.getAttribute(SESSION_KEY);
            if (currentLang == null && stored instanceof String && !((String) stored).isBlank()) {
                currentLang = (String) stored;
            }
        }

        if (currentLang == null || currentLang.isBlank()) {
            currentLang = DEFAULT_LANG;
        }

        // Đảm bảo đồng bộ session & request attribute
        session.setAttribute(SESSION_KEY, currentLang);
        session.setAttribute("currentLang", currentLang);
        session.setAttribute("isVi", "vi".equals(currentLang));

        request.setAttribute(SESSION_KEY, currentLang);
        request.setAttribute("currentLang", currentLang);
        request.setAttribute("isVi", "vi".equals(currentLang));
        Map<String, String> bundleMap = I18n.getBundleMap(currentLang);
        request.setAttribute("msg", bundleMap);
        session.setAttribute("msg", bundleMap);

        chain.doFilter(request, response);
    }

    /**
     * Chuẩn hóa giá trị ngôn ngữ sang "en" hoặc "vi".
     */
    public static String normaliseLang(String raw) {
        if (raw == null) return DEFAULT_LANG;
        String lower = raw.trim().toLowerCase();
        if (lower.startsWith("vi") || "vie".equals(lower) || "vn".equals(lower)) {
            return "vi";
        }
        return "en";
    }
}
