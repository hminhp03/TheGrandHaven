package com.grandhaven.spa.support;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * SpaCsrf — token CSRF cho form POST của Module 3.
 *
 * <p>Cùng tên attribute ({@code csrfToken}) và tên tham số ({@code _csrf}) với {@code CsrfTokens} của Module 1 bản
 * mới, nên khi merge JSP không phải sửa.
 *
 * <p>Layer:   Utility
 * <p>Module:  3 — Spa & Therapy Scheduling (hạ tầng tạm thay Module 1, xoá khi merge)
 * <p>UC:      UC11–UC15
 * <p>BR:      Không có
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>Spec: TS §4.3, §9 ("Mọi POST phải có CSRF token"). Khi merge: thay bằng {@code CsrfTokens} của Module 1.
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaAccessFilter / DevLoginServlet → [SpaCsrf].ensure() → session → xxx.jsp (input _csrf)
 *   Browser (POST) → SpaAccessFilter → [SpaCsrf].isValid()
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public final class SpaCsrf {

    public static final String SESSION_ATTRIBUTE = "csrfToken";
    public static final String PARAMETER = "_csrf";

    private static final SecureRandom RANDOM = new SecureRandom();

    private SpaCsrf() {
    }

    /**
     * Lấy token của session, tạo mới nếu chưa có.
     *
     * @param session session hiện tại
     * @return token CSRF (Base64 URL-safe của 32 byte ngẫu nhiên)
     */
    public static String ensure(HttpSession session) {
        Object existing = session.getAttribute(SESSION_ATTRIBUTE);
        if (existing instanceof String && !((String) existing).isEmpty()) {
            return (String) existing;
        }
        // SECURITY: token 32 byte từ SecureRandom
        // [GIẢI THÍCH] Token = 32 byte ngẫu nhiên an toàn (SecureRandom), mã hoá Base64 cho gọn. Tạo một lần cho mỗi session.
        byte[] randomBytes = new byte[32];
        RANDOM.nextBytes(randomBytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
        session.setAttribute(SESSION_ATTRIBUTE, token);
        return token;
    }

    /**
     * So token gửi lên với token trong session (so sánh thời gian hằng).
     *
     * @param request request POST cần kiểm tra
     * @return {@code true} nếu token khớp
     */
    // [GIẢI THÍCH] NÓI GỌN: trang web lạ có thể giả form POST tới /spa/schedule/cancel và trình duyệt vẫn gửi kèm cookie đăng nhập của khách.
    // Nhưng trang lạ không biết token bí mật trong session, nên không điền được _csrf đúng -> bị chặn 403.
    public static boolean isValid(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return false;
        }
        Object expected = session.getAttribute(SESSION_ATTRIBUTE);
        String provided = request.getParameter(PARAMETER);
        if (!(expected instanceof String) || provided == null) {
            return false;
        }
        // SECURITY: so sánh thời gian hằng, tránh dò token qua thời gian phản hồi
        // [GIẢI THÍCH] So token trong session với _csrf gửi lên. MessageDigest.isEqual so hết chuỗi trong thời gian như nhau,
        // không dừng sớm ở ký tự sai đầu tiên -> kẻ tấn công không đoán dần token qua thời gian phản hồi.
        return MessageDigest.isEqual(((String) expected).getBytes(StandardCharsets.UTF_8),
                provided.getBytes(StandardCharsets.UTF_8));
    }
}
