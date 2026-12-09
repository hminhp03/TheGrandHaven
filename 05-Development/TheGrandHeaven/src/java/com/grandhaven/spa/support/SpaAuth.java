package com.grandhaven.spa.support;

import com.grandhaven.service.SpaAccountService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.lang.reflect.Method;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * SpaAuth — đọc người dùng hiện tại từ session cho Module 3.
 *
 * <p>Chấp nhận ba kiểu session:
 * <ol>
 *   <li>Module 1 bản cũ: {@code accountId}, {@code role} (tên trong DB), {@code user} ({@code AccountResponse}).</li>
 *   <li>Module 1 bản mới: {@code user} ({@code SessionUser}), {@code accountId}, {@code role} (tên enum),
 *       {@code guestProfileId}.</li>
 *   <li>Trang đăng nhập thử của Module 3 ({@code DevLoginServlet}).</li>
 * </ol>
 * Thiếu {@code guestProfileId} (bản cũ) → tra theo {@code account_id} một lần rồi lưu vào session.
 *
 * <p>Layer:   Utility
 * <p>Module:  3 — Spa & Therapy Scheduling (hạ tầng tạm thay Module 1, xoá khi merge)
 * <p>UC:      UC11–UC15
 * <p>BR:      BR-03
 * <p>Actor:   System (lớp nội bộ)
 *
 * <p>Khi merge: thay bằng {@code SessionUser.from(request)}.
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   SpaAccessFilter / SpaCatalogServlet → [SpaAuth].current() → session (cache spaCurrentUser)
 *           → SpaAccountService → SpaAccountDao → DB (account, guest_profile) khi session thiếu dữ liệu
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
public final class SpaAuth {

    public static final String ATTR_ACCOUNT_ID = "accountId";
    public static final String ATTR_ROLE = "role";
    public static final String ATTR_GUEST_PROFILE_ID = "guestProfileId";
    public static final String ATTR_FULL_NAME = "spaFullName";
    public static final String ATTR_USER = "user";
    /** Request attribute cho JSP. */
    public static final String REQUEST_USER = "spaUser";

    private static final String ATTR_CACHE = "spaCurrentUser";
    private static final Logger LOGGER = Logger.getLogger(SpaAuth.class.getName());

    private SpaAuth() {
    }

    /**
     * Người dùng hiện tại; chưa đăng nhập → {@code null}.
     *
     * @param request        request đang xử lý
     * @param accountService dùng để tra {@code guestProfileId} / họ tên khi session thiếu
     * @return người dùng hiện tại (đã cache trong session) hoặc {@code null}
     */
    // [GIẢI THÍCH] Đọc người dùng từ HttpSession do LoginServlet ghi khi đăng nhập (accountId, role, guestProfileId).
    // Kết quả được cache lại trong session (ATTR_CACHE) để các request sau không phải truy vấn DB lại.
    public static SpaCurrentUser current(HttpServletRequest request, SpaAccountService accountService) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        Object user = session.getAttribute(ATTR_USER);
        Integer accountId = asInteger(session.getAttribute(ATTR_ACCOUNT_ID));
        if (accountId == null) {
            accountId = asInteger(call(user, "getAccountId"));
        }
        if (accountId == null) {
            return null;
        }
        Object cached = session.getAttribute(ATTR_CACHE);
        if (cached instanceof SpaCurrentUser && ((SpaCurrentUser) cached).getAccountId() == accountId) {
            return (SpaCurrentUser) cached;
        }
        // BR-03: chuẩn hoá role về tên enum để SpaAccessFilter so khớp rule theo URL
        Object rawRole = session.getAttribute(ATTR_ROLE);
        if (rawRole == null) {
            rawRole = call(user, "getRole");
        }
        // [GIẢI THÍCH] Chuẩn hoá tên vai trò (vd "Spa Therapist" trong DB -> THERAPIST) để filter so được với bảng phân quyền.
        String role = SpaRoles.normalize(rawRole == null ? null : rawRole.toString());

        Integer guestProfileId = asInteger(session.getAttribute(ATTR_GUEST_PROFILE_ID));
        if (guestProfileId == null) {
            guestProfileId = asInteger(call(user, "getGuestProfileId"));
        }
        Object nameAttr = session.getAttribute(ATTR_FULL_NAME);
        String fullName = nameAttr instanceof String ? (String) nameAttr : null;
        if (fullName == null) {
            Object nameValue = call(user, "getFullName");
            fullName = nameValue == null ? null : nameValue.toString();
        }
        try {
            if (guestProfileId == null && SpaRoles.GUEST.equals(role)) {
                guestProfileId = accountService.getGuestProfileIdByAccountId(accountId);
            }
            if (fullName == null) {
                fullName = accountService.getFullNameByAccountId(accountId);
            }
        } catch (BusinessException e) {
            LOGGER.log(Level.WARNING, "M3 cannot resolve account details for session", e);
        }
        SpaCurrentUser current = new SpaCurrentUser(accountId, role, guestProfileId, fullName);
        session.setAttribute(ATTR_CACHE, current);
        return current;
    }

    private static Integer asInteger(Object value) {
        if (value instanceof Integer) {
            return (Integer) value;
        }
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        if (value instanceof String) {
            try {
                return Integer.valueOf(((String) value).trim());
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    /** Gọi getter không tham số nếu object có (đọc được cả AccountResponse cũ lẫn SessionUser mới). */
    private static Object call(Object target, String getter) {
        if (target == null) {
            return null;
        }
        try {
            Method method = target.getClass().getMethod(getter);
            return method.invoke(target);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }
}
