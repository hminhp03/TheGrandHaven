package com.grandhaven.spa.support;

import com.grandhaven.controller.spa.SpaComponents;
import com.grandhaven.controller.spa.SpaLocaleFilter;
import com.grandhaven.controller.spa.SpaMessages;
import com.grandhaven.util.SpaI18n;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Set;

/**
 * SpaAccessFilter — lớp bảo vệ thứ nhất cho mọi URL {@code /spa/*} (BR-03 tầng 1, L20).
 *
 * <pre>
 *   /spa/therapist, /spa/therapist/... → THERAPIST, MANAGER (includes Admin)
 *   /spa/reception, /spa/reception/... → RECEPTIONIST, MANAGER
 *   /spa/...                           → GUEST only (Admin xem danh mục qua /spa-services, không đặt lịch thay khách)
 * </pre>
 * Ngoại lệ duy nhất: đúng {@code /spa} là trang giới thiệu công khai ({@code SpaIntroServlet}), không cần đăng nhập.
 * Rule so khớp theo thứ tự trên (cụ thể trước, chung sau). Mọi {@code POST} phải có token CSRF hợp lệ.
 * Trang Module 3 có dữ liệu sức khoẻ nên gắn {@code Cache-Control: no-store}.
 *
 * <p>Layer:   Filter
 * <p>Module:  3 — Spa & Therapy Scheduling (hạ tầng tạm thay Module 1, xoá khi merge)
 * <p>UC:      UC11–UC15
 * <p>BR:      BR-03
 * <p>Actor:   Guest, Spa Therapist, Receptionist, Manager
 *
 * <p>Spec: TS §9.1, §16. Khi merge: xoá filter này và thêm đúng các rule trên vào {@code AuthorizationRules} /
 * {@code AuthFilter} + {@code CsrfFilter} của Module 1.
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   Browser → [SpaAccessFilter] → SpaAuth.current() → kiểm tra role theo URL + CSRF → XxxServlet
 * </pre>
 *
 * @author Võ Quang Trường
 * @since v1.0
 */
// [GIẢI THÍCH] Filter chạy TRƯỚC mọi servlet /spa/*: (1) chưa đăng nhập -> redirect login; (2) sai vai trò -> 403 M3-004;
// (3) POST thiếu/sai token _csrf -> 403. Qua đủ 3 bước mới chain.doFilter() cho request tới servlet.
public class SpaAccessFilter implements Filter {

    private static final Set<String> THERAPIST_ADMIN_OVERSIGHT = Set.of(SpaRoles.THERAPIST, SpaRoles.MANAGER);
    private static final Set<String> RECEPTION = Set.of(SpaRoles.RECEPTIONIST, SpaRoles.MANAGER);
    private static final Set<String> GUEST_AREA = Set.of(SpaRoles.GUEST);

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        // Trang giới thiệu spa công khai: mẫu /spa/* cũng khớp đúng /spa nên phải cho qua tại đây, không đòi đăng nhập
        // [GIẢI THÍCH] Ngoại lệ: đúng URL /spa (trang giới thiệu) là công khai -> cho qua luôn, không bắt đăng nhập.
        if (isPublicLanding(req.getServletPath(), req.getPathInfo())) {
            chain.doFilter(request, response);
            return;
        }
        if (req.getCharacterEncoding() == null) {
            req.setCharacterEncoding("UTF-8");
        }
        // [GIẢI THÍCH] Đặt ngôn ngữ (vi / en) cho request này để cả trang lỗi 403 cũng hiện đúng ngôn ngữ; finally bên dưới dọn lại.
        boolean hasLangBegun = SpaLocaleFilter.begin(req);   // trang lỗi 403 / CSRF dưới đây cũng cần đúng ngôn ngữ
        try {
            filter(req, resp, chain);
        } finally {
            if (hasLangBegun) {
                SpaI18n.clear();
            }
        }
    }

    // [GIẢI THÍCH] NÓI GỌN: cổng gác của mọi URL /spa/*. Đi qua 3 cửa theo thứ tự: (1) có đăng nhập chưa -> chưa thì sang login;
    // (2) vai trò có khớp khu vực không (therapist / lễ tân / khách) -> sai thì 403 M3-004; (3) nếu là POST thì token _csrf
    // phải đúng -> sai thì 403. Qua hết mới chain.doFilter() cho servlet chạy. Nhờ vậy servlet không phải tự kiểm lại quyền URL.
    private void filter(HttpServletRequest req, HttpServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        // SECURITY: trang có dữ liệu sức khoẻ → không cache và chặn sniff MIME.
        // Admin oversees the Reception Spa desk in a same-origin iframe only.
        // [GIẢI THÍCH] Header bảo mật: không cho trình duyệt lưu cache (trang có thể chứa dữ liệu sức khoẻ), chặn nhúng iframe lạ.
        resp.setHeader("Cache-Control", "no-store");
        resp.setHeader("X-Content-Type-Options", "nosniff");
        boolean adminEmbed = "admin".equals(req.getParameter("embed"));
        resp.setHeader("X-Frame-Options", adminEmbed ? "SAMEORIGIN" : "DENY");
        if (adminEmbed) {
            resp.setHeader("Content-Security-Policy", "frame-ancestors 'self'");
        }

        SpaComponents components = SpaComponents.get(req.getServletContext());
        // [GIẢI THÍCH] Bước 1 — ĐĂNG NHẬP: đọc người dùng từ HttpSession. null = chưa đăng nhập -> redirect sang trang login.
        SpaCurrentUser user = SpaAuth.current(req, components.accountService());
        // BR-03: mọi URL /spa/* bắt buộc đăng nhập (L20)
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + components.loginPath());
            return;
        }
        req.setAttribute(SpaAuth.REQUEST_USER, user);
        req.setAttribute("spaDevLogin", components.isDevLoginEnabled());
        // [GIẢI THÍCH] Bước 2 — VAI TRÒ: cắt bỏ context path (/TheGrandHaven) để lấy đường dẫn /spa/... rồi tra vai trò được phép.
        String path = req.getRequestURI().substring(req.getContextPath().length());
        // BR-03 (tầng 1): role không khớp rule của URL → 403 M3-004
        Set<String> allowedRoles = requiredRoles(path);
        if (!allowedRoles.contains(user.getRole())) {
            SpaMessages.forwardError(req, resp, HttpServletResponse.SC_FORBIDDEN, "M3-004");
            return;
        }
        // BR-03: authenticated therapists keep their own same-origin staff shell;
        // external framing remains blocked and the existing role/CSRF checks still apply.
        if (THERAPIST_ADMIN_OVERSIGHT.contains(user.getRole())
                && (path.startsWith("/spa/therapist") || path.startsWith("/spa/session"))) {
            resp.setHeader("X-Frame-Options", "SAMEORIGIN");
            resp.setHeader("Content-Security-Policy", "frame-ancestors 'self'");
        }
        // [GIẢI THÍCH] Bước 3 — CSRF: mỗi session có một token ngẫu nhiên. Mọi POST phải gửi kèm _csrf trùng token này,
        // nên trang web khác không thể giả form gửi thay khách. Sai / thiếu -> 403.
        String token = SpaCsrf.ensure(req.getSession());
        // SECURITY: mọi POST phải có token CSRF hợp lệ
        if ("POST".equalsIgnoreCase(req.getMethod()) && !SpaCsrf.isValid(req)) {
            SpaMessages.forwardError(req, resp, HttpServletResponse.SC_FORBIDDEN, "CSRF");
            return;
        }
        // [GIẢI THÍCH] Gửi token sang JSP: mọi form POST có <input type="hidden" name="_csrf" value="${csrfToken}">.
        req.setAttribute("csrfToken", token);
        // [GIẢI THÍCH] Cho request đi tiếp tới servlet. Thiếu dòng này thì servlet không bao giờ chạy.
        chain.doFilter(req, resp);
    }

    /**
     * BR-03 — rule theo tiền tố, cụ thể trước chung sau (L20). Public để test.
     *
     * @param path đường dẫn sau context path, vd {@code /spa/therapist/schedule}
     * @return tập role được phép truy cập
     */
    // [GIẢI THÍCH] Bảng phân quyền theo URL: /spa/therapist/* -> Therapist + Admin; /spa/reception/* -> Lễ tân + Admin;
    // còn lại (/spa/schedule, /spa/stays...) -> chỉ Guest.
    public static Set<String> requiredRoles(String path) {
        if (matches(path, "/spa/therapist")) {
            return THERAPIST_ADMIN_OVERSIGHT;
        }
        if (matches(path, "/spa/reception")) {
            return RECEPTION;
        }
        return GUEST_AREA;
    }

    /**
     * Có phải trang giới thiệu spa công khai ({@code GET /spa}) hay không. Mẫu {@code /spa/*} khớp cả đúng đường dẫn
     * {@code /spa} (pathInfo rỗng), nên trang này phải được loại khỏi BR-03; mọi URL con vẫn bắt buộc đăng nhập.
     *
     * @param servletPath {@code HttpServletRequest.getServletPath()}
     * @param pathInfo    {@code HttpServletRequest.getPathInfo()} ({@code null} khi URL chính xác là {@code /spa})
     * @return {@code true} nếu là trang giới thiệu công khai
     */
    public static boolean isPublicLanding(String servletPath, String pathInfo) {
        return "/spa".equals(servletPath) && (pathInfo == null || pathInfo.isEmpty());
    }

    private static boolean matches(String path, String prefix) {
        return path.equals(prefix) || path.startsWith(prefix + "/");
    }
}
