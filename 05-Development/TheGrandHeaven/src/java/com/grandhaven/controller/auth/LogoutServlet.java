package com.grandhaven.controller.auth;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.net.URI;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * UC01A — Đăng xuất và đổi ngôn ngữ giao diện.
 *
 * Layer: Controller
 * Module: 1
 * UC: UC01A
 * BR: Khong co
 * @author TheGrandHaven Team
 */
@WebServlet(urlPatterns = {"/auth/logout", "/lang"})
public class LogoutServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(LogoutServlet.class.getName());

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String uri = request.getRequestURI();

        if (uri != null && uri.endsWith("/lang")) {

            String langParam = request.getParameter("lang");
            String normLang = normaliseLang(langParam);


            HttpSession session = request.getSession(false);
            if (session == null) {
                session = request.getSession(true);
            }
            session.setAttribute("lang", normLang);
            session.setAttribute("currentLang", normLang);

            jakarta.servlet.http.Cookie c1 = new jakarta.servlet.http.Cookie("lang", normLang);
            c1.setPath(request.getContextPath().isEmpty() ? "/" : request.getContextPath());
            c1.setMaxAge(30 * 24 * 60 * 60);
            response.addCookie(c1);

            jakarta.servlet.http.Cookie c2 = new jakarta.servlet.http.Cookie("gh_lang", normLang);
            c2.setPath(request.getContextPath().isEmpty() ? "/" : request.getContextPath());
            c2.setMaxAge(30 * 24 * 60 * 60);
            response.addCookie(c2);


            String referer = request.getHeader("Referer");
            if (referer != null && !referer.isBlank()) {

                String clean = referer
                        .replaceAll("[?&]lang=[^&]*", "")
                        .replaceAll("[?]$", "");
                response.sendRedirect(clean);
            } else {
                response.sendRedirect(request.getContextPath() + "/dashboard");
            }
            return;
        }


        doPost(request, response);
    }

    @Override
    // Đọc hiểu: Hủy phiên đăng nhập để các yêu cầu tiếp theo không dùng được danh tính cũ.
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {



        if (isCrossSiteRequest(request)) {
            LOGGER.log(Level.WARNING, "Cross-site logout request ignored; the session was kept.");
            response.sendRedirect(request.getContextPath() + "/dashboard");
            return;
        }

        HttpSession session = request.getSession(false);
        if (session != null) {
            // BR-01: Giữ tùy chọn ngôn ngữ khi đăng xuất.
            String lang = (String) session.getAttribute("lang");
            session.invalidate();
            if (lang != null) {
                HttpSession newSession = request.getSession(true);
                newSession.setAttribute("lang", lang);
            }
        }

        response.sendRedirect(request.getContextPath() + "/auth/login");
    }

    /** Kiểm tra yêu cầu từ nguồn khác qua {@code Sec-Fetch-Site}, hoặc đối chiếu {@code Referer} với {@code Host} nếu thiếu tiêu đề đó. Cho qua nếu cả hai nguồn kiểm tra đều vắng mặt. */
    static boolean isCrossSiteRequest(HttpServletRequest request) {
        String fetchSite = request.getHeader("Sec-Fetch-Site");
        if (fetchSite != null && !fetchSite.isBlank()) {
            String value = fetchSite.trim().toLowerCase();
            return !("same-origin".equals(value) || "none".equals(value));
        }
        String referer = request.getHeader("Referer");
        if (referer == null || referer.isBlank()) {
            return false;
        }
        try {
            String refererHost = URI.create(referer.trim()).getAuthority();
            String host = request.getHeader("Host");
            return refererHost == null || host == null || !refererHost.equalsIgnoreCase(host.trim());
        } catch (IllegalArgumentException e) {
            return true;
        }
    }

    private String normaliseLang(String raw) {
        if (raw == null || raw.isBlank()) return "en";
        String lower = raw.trim().toLowerCase();
        return lower.startsWith("vi") ? "vi" : "en";
    }
}
