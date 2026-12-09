package com.grandhaven.controller.pages;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Language Switcher Controller
 * Layer: Controller
 * Module: 1 (Public)
 * UC: UC-01 (Language preference)
 * BR: Không có
 *
 * <p>Nhận param ?lang=en hoặc ?lang=vi, lưu vào session, redirect về referer.
 * Với {@code ajax=1} (nút EN/VIE gọi bằng fetch) chỉ lưu rồi trả 204, không redirect.</p>
 *
 * @author TheGrandHaven Team
 */
@WebServlet("/language")
public class LanguageServlet extends HttpServlet {

    private static final String DEFAULT_LANG = "en";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String lang = request.getParameter("lang");
        if (lang == null || lang.isBlank()) {
            lang = DEFAULT_LANG;
        } else {
            String lower = lang.trim().toLowerCase();
            if (lower.startsWith("vi") || "vie".equals(lower) || "vn".equals(lower)) {
                lang = "vi";
            } else {
                lang = "en";
            }
        }

        request.getSession().setAttribute("lang", lang);
        request.getSession().setAttribute("currentLang", lang);

        jakarta.servlet.http.Cookie c1 = new jakarta.servlet.http.Cookie("lang", lang);
        c1.setPath(request.getContextPath().isEmpty() ? "/" : request.getContextPath());
        c1.setMaxAge(30 * 24 * 60 * 60);
        response.addCookie(c1);

        jakarta.servlet.http.Cookie c2 = new jakarta.servlet.http.Cookie("gh_lang", lang);
        c2.setPath(request.getContextPath().isEmpty() ? "/" : request.getContextPath());
        c2.setMaxAge(30 * 24 * 60 * 60);
        response.addCookie(c2);

        if ("1".equals(request.getParameter("ajax"))) {
            response.setStatus(HttpServletResponse.SC_NO_CONTENT);
            return;
        }

        // Redirect về trang trước (referer), nếu không có thì về trang chủ
        String referer = request.getHeader("Referer");
        if (referer == null || referer.isEmpty()) {
            referer = request.getContextPath() + "/";
        } else {
            // Loại bỏ param lang cũ nếu có để tránh vòng lặp
            referer = referer.replaceAll("[?&]lang=[^&]*", "").replaceAll("[?]$", "");
        }

        response.sendRedirect(referer);
    }
}
