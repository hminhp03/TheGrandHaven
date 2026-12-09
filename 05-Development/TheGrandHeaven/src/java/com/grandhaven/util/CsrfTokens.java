package com.grandhaven.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.UUID;

/**
 * The session CSRF token shared by the Module 1 and Module 2 forms: session attribute {@code csrfToken}
 * (created by {@code LoginServlet}) and form field {@code _csrf}.
 *
 * <p>Layer: Utility
 * <p>Module: 1 (cross-cutting)
 * <p>UC: Không có
 * <p>BR: Không có
 *
 * <p>The token is created once per session and never rotated, so several open tabs keep working. Module 3
 * ({@code SpaCsrf}), Module 5 ({@code CsrfFilter}) and Module 6 ({@code M6_CSRF_TOKEN}) keep their own mechanisms.
 *
 * @author TheGrandHaven Team
 */
public final class CsrfTokens {

    /** Session attribute holding the token (same name as {@code LoginServlet}). */
    public static final String SESSION_ATTRIBUTE = "csrfToken";
    /** Form field carrying the token. */
    public static final String PARAMETER = "_csrf";
    /** Header carrying the token for script requests. */
    public static final String HEADER = "X-CSRF-Token";

    private CsrfTokens() {
    }

    /** Returns the session's token, creating one (same format as {@code LoginServlet}) when the session has none. */
    public static String ensure(HttpSession session) {
        Object current = session.getAttribute(SESSION_ATTRIBUTE);
        if (current instanceof String token && !token.isBlank()) {
            return token;
        }
        String token = UUID.randomUUID().toString();
        session.setAttribute(SESSION_ATTRIBUTE, token);
        return token;
    }

    /** The token sent with the request: the {@code _csrf} form field, otherwise the {@code X-CSRF-Token} header. */
    public static String submitted(HttpServletRequest request) {
        String token = request.getParameter(PARAMETER);
        if (token == null || token.isBlank()) {
            token = request.getHeader(HEADER);
        }
        return token == null ? null : token.trim();
    }

    /** True when the request carries the token of its own session (constant-time comparison). */
    public static boolean isValid(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return false;
        }
        Object expected = session.getAttribute(SESSION_ATTRIBUTE);
        String sent = submitted(request);
        if (!(expected instanceof String token) || token.isBlank() || sent == null || sent.isEmpty()) {
            return false;
        }
        return MessageDigest.isEqual(token.getBytes(StandardCharsets.UTF_8), sent.getBytes(StandardCharsets.UTF_8));
    }
}
