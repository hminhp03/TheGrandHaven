package com.grandhaven.filter;

import static org.junit.jupiter.api.Assertions.assertEquals;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * Language preference regression checks for pages and Admin workspaces.
 * Layer: Controller test
 * Module: 1–6
 * UC: UC01–UC30 (shared language preference)
 * BR: Không có
 * @author TheGrandHaven Team
 */
class LocaleFilterLanguageTest {

    @Test
    void explicitVietnameseOverridesOldSessionAndCookie() throws Exception {
        assertEquals("vi", resolve("VIE", "en", "en"));
    }

    @Test
    void browserChoiceWinsWhileSessionUpdateIsStillInFlight() throws Exception {
        assertEquals("vi", resolve(null, "vi", "en"));
    }

    @Test
    void explicitEnglishOverridesVietnameseCookie() throws Exception {
        assertEquals("en", resolve("en", "vi", "vi"));
    }

    @Test
    void savedSessionIsUsedWhenNoCookieExists() throws Exception {
        assertEquals("vi", resolve(null, null, "vi"));
    }

    private String resolve(String parameter, String cookieLanguage, String sessionLanguage) throws Exception {
        Map<String, Object> sessionValues = new HashMap<>();
        Map<String, Object> requestValues = new HashMap<>();
        sessionValues.put("lang", sessionLanguage);
        HttpSession session = (HttpSession) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[] {HttpSession.class}, (proxy, method, args) -> {
                    if (method.getName().equals("getAttribute")) return sessionValues.get(args[0]);
                    if (method.getName().equals("setAttribute")) sessionValues.put((String) args[0], args[1]);
                    return null;
                });
        HttpServletRequest request = (HttpServletRequest) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[] {HttpServletRequest.class}, (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "getCharacterEncoding": return "UTF-8";
                        case "getParameter": return "lang".equals(args[0]) ? parameter : null;
                        case "getSession": return session;
                        case "getContextPath": return "/grandhaven";
                        case "getCookies": return cookieLanguage == null ? null
                                : new Cookie[] {new Cookie("gh_lang", cookieLanguage)};
                        case "getAttribute": return requestValues.get(args[0]);
                        case "setAttribute": requestValues.put((String) args[0], args[1]); return null;
                        default: return null;
                    }
                });
        HttpServletResponse response = (HttpServletResponse) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[] {HttpServletResponse.class}, (proxy, method, args) -> null);
        new LocaleFilter().doFilter(request, response, (req, res) -> { });
        assertEquals(requestValues.get("currentLang"), sessionValues.get("lang"));
        return (String) requestValues.get("currentLang");
    }
}
