package com.grandhaven.controller.spa;

import com.grandhaven.util.SpaI18n;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * SpaLanguageServlet — nút đổi ngôn ngữ VI / EN ở góc phải header của Module 3:
 * {@code GET /spa-lang?lang=en&back=/…}.
 *
 * <p>Lưu lựa chọn vào session + cookie (1 năm) rồi quay lại trang đang xem. {@code back} chỉ nhận đường dẫn nội bộ
 * của Module 3 (chặn open redirect).
 *
 * <p>Layer:   Controller
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      Không có
 * <p>BR:      Không có
 * <p>Actor:   Guest, Spa Therapist, Receptionist, Manager
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   Browser → [SpaLanguageServlet] → session + cookie spaLang → redirect về trang đang xem
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
@WebServlet("/spa-lang")
public class SpaLanguageServlet extends HttpServlet {

    private static final int ONE_YEAR = 60 * 60 * 24 * 365;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String lang = SpaI18n.normalize(req.getParameter(SpaLocaleFilter.LANG_PARAM));
        if (lang == null) {
            lang = SpaI18n.isEnglish() ? SpaI18n.VI : SpaI18n.EN;   // không truyền lang → đảo ngôn ngữ hiện tại
        }
        req.getSession().setAttribute(SpaLocaleFilter.SESSION_KEY, lang);
        // Keep the shared site preference aligned with the native Spa language link.
        req.getSession().setAttribute("lang", lang);
        req.getSession().setAttribute("currentLang", lang);
        for (String name : new String[] {"lang", "gh_lang"}) {
            Cookie sharedCookie = new Cookie(name, lang);
            sharedCookie.setMaxAge(ONE_YEAR);
            sharedCookie.setPath(req.getContextPath().isEmpty() ? "/" : req.getContextPath());
            sharedCookie.setAttribute("SameSite", "Lax");
            resp.addCookie(sharedCookie);
        }

        // SECURITY: cookie ngôn ngữ HttpOnly + SameSite=Lax
        Cookie cookie = new Cookie(SpaLocaleFilter.COOKIE_NAME, lang);
        cookie.setMaxAge(ONE_YEAR);
        cookie.setPath(req.getContextPath().isEmpty() ? "/" : req.getContextPath());
        cookie.setHttpOnly(true);
        cookie.setAttribute("SameSite", "Lax");
        resp.addCookie(cookie);

        String contextPath = req.getContextPath();
        String back = req.getParameter("back");
        resp.setHeader("Cache-Control", "no-store");
        // SECURITY: chỉ quay lại đường dẫn nội bộ của Module 3 (chặn open redirect)
        resp.sendRedirect(isSafeBack(contextPath, back) ? back : contextPath + "/spa-services");
    }

    /** Chỉ chấp nhận đường dẫn tương đối bắt đầu bằng {@code <context>/spa}; không cho "//", "\", xuống dòng. */
    static boolean isSafeBack(String contextPath, String back) {
        if (back == null || back.isEmpty() || back.startsWith("//")) {
            return false;
        }
        if (back.indexOf('\\') >= 0 || back.indexOf('\r') >= 0 || back.indexOf('\n') >= 0) {
            return false;
        }
        String relativePath = back.startsWith(contextPath) ? back.substring(contextPath.length()) : null;
        return relativePath != null && (relativePath.startsWith("/spa/") || relativePath.equals("/spa")
                || relativePath.startsWith("/spa-services") || relativePath.startsWith("/spa-dev/"));
    }
}
