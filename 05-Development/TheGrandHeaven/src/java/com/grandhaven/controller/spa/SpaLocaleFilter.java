package com.grandhaven.controller.spa;

import com.grandhaven.util.SpaI18n;
import com.grandhaven.util.SpaSchedulingPolicy;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.StringJoiner;

/**
 * SpaLocaleFilter — chọn ngôn ngữ (vi / en) cho mọi trang của Module 3.
 *
 * <p>Thứ tự đọc: session {@code spaLang} → cookie {@code spaLang} → tiếng Việt. Đặt cho JSP:
 * {@code L} (bảng chuỗi), {@code spaLang} ("vi" / "en"), {@code spaLangViHref} / {@code spaLangEnHref} (link của nút
 * đổi ngôn ngữ, quay lại đúng trang đang xem), {@code spaOpenLabel} / {@code spaCloseLabel} (giờ mở / đóng cửa lấy từ
 * web.xml, dùng cho footer và trang chi tiết dịch vụ).
 *
 * <p>{@code SpaAccessFilter} cũng gọi {@link #begin(HttpServletRequest)} vì thứ tự chạy giữa các filter khai báo bằng
 * annotation không cố định — trang lỗi 403 do filter đó trả về vẫn cần đúng ngôn ngữ. Gọi nhiều lần không sao.
 *
 * <p>Layer:   Filter
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11–UC15
 * <p>BR:      Không có
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>Khi merge: thay bằng cơ chế đa ngôn ngữ chung của site (nếu có), giữ nguyên file chuỗi.
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   Browser → [SpaLocaleFilter] → SpaI18n.set() → XxxServlet → xxx.jsp (đọc L, spaLang)
 *   SpaAccessFilter → [SpaLocaleFilter].begin()
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public class SpaLocaleFilter implements Filter {

    public static final String SESSION_KEY = "spaLang";
    public static final String COOKIE_NAME = "spaLang";
    static final String LANG_PARAM = "lang";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        boolean hasBegun = begin((HttpServletRequest) request);
        try {
            chain.doFilter(request, response);
        } finally {
            if (hasBegun) {
                SpaI18n.clear();
            }
        }
    }

    /**
     * Đặt ngôn ngữ cho request; trả {@code true} nếu lần gọi này là lần đặt (người gọi phải {@link SpaI18n#clear()}
     * trong {@code finally}).
     */
    public static boolean begin(HttpServletRequest req) {
        boolean hasBegun = false;
        if (!SpaI18n.isSet()) {
            SpaI18n.set(resolve(req));
            hasBegun = true;
        }
        if (req.getAttribute("L") == null) {
            String returnUrl = backUrl(req);
            req.setAttribute("L", SpaI18n.messages());
            req.setAttribute("spaLang", SpaI18n.lang());
            req.setAttribute("spaLangViHref", switchHref(req, SpaI18n.VI, returnUrl));
            req.setAttribute("spaLangEnHref", switchHref(req, SpaI18n.EN, returnUrl));
            SpaSchedulingPolicy policy = SpaComponents.get(req.getServletContext()).policy();
            req.setAttribute("spaOpenLabel", policy.openTime().toString());
            req.setAttribute("spaCloseLabel", policy.closeTime().toString());
        }
        return hasBegun;
    }

    static String resolve(HttpServletRequest req) {
        // Use the language already resolved by the site's first filter, including Admin embeds.
        String explicit = SpaI18n.normalize(req.getParameter(LANG_PARAM));
        if (explicit != null) return explicit;
        Object siteLanguage = req.getAttribute("currentLang");
        if (siteLanguage instanceof String && SpaI18n.normalize((String) siteLanguage) != null) {
            return SpaI18n.normalize((String) siteLanguage);
        }
        HttpSession session = req.getSession(false);
        if (session != null) {
            String shared = SpaI18n.normalize(String.valueOf(session.getAttribute("lang")));
            if (shared != null) return shared;
            String fromSession = SpaI18n.normalize(String.valueOf(session.getAttribute(SESSION_KEY)));
            if (fromSession != null) {
                return fromSession;
            }
        }
        Cookie[] cookies = req.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (COOKIE_NAME.equals(cookie.getName()) && SpaI18n.normalize(cookie.getValue()) != null) {
                    return SpaI18n.normalize(cookie.getValue());
                }
            }
        }
        return SpaI18n.VI;
    }

    private static String switchHref(HttpServletRequest req, String lang, String returnUrl) {
        return req.getContextPath() + "/spa-lang?" + LANG_PARAM + "=" + lang
                + "&back=" + URLEncoder.encode(returnUrl, StandardCharsets.UTF_8);
    }

    /**
     * Trang để quay lại sau khi đổi ngôn ngữ. GET → chính URL đang xem (bỏ tham số {@code lang}); POST (trang báo lỗi
     * của form) → trang trước đó theo Referer nếu cùng site; còn lại → trang dịch vụ spa.
     */
    static String backUrl(HttpServletRequest req) {
        String contextPath = req.getContextPath();
        if ("GET".equalsIgnoreCase(req.getMethod())) {
            String strippedQuery = stripLang(req.getQueryString());
            return strippedQuery.isEmpty() ? req.getRequestURI() : req.getRequestURI() + "?" + strippedQuery;
        }
        String referer = req.getHeader("Referer");
        if (referer != null) {
            try {
                URI refererUri = new URI(referer);
                // SECURITY: chỉ dùng Referer cùng host và là đường dẫn nội bộ của Module 3 (chặn open redirect)
                if (req.getServerName().equalsIgnoreCase(refererUri.getHost()) && refererUri.getRawPath() != null
                        && SpaLanguageServlet.isSafeBack(contextPath, refererUri.getRawPath())) {
                    String strippedQuery = stripLang(refererUri.getRawQuery());
                    return strippedQuery.isEmpty() ? refererUri.getRawPath()
                            : refererUri.getRawPath() + "?" + strippedQuery;
                }
            } catch (URISyntaxException ignored) {
                // Referer hỏng → dùng trang mặc định
            }
        }
        return contextPath + "/spa-services";
    }

    private static String stripLang(String query) {
        if (query == null || query.isEmpty()) {
            return "";
        }
        StringJoiner joiner = new StringJoiner("&");
        for (String part : query.split("&")) {
            if (!part.isEmpty() && !part.equals(LANG_PARAM) && !part.startsWith(LANG_PARAM + "=")) {
                joiner.add(part);
            }
        }
        return joiner.toString();
    }
}
