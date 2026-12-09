package com.grandhaven.controller.fnb;

// Enum KitchenRole: CHEF / FNB_STAFF / ADMIN kèm quyền canCook, canDeliver, seesHealth.
import com.grandhaven.constant.KitchenRole;
import com.grandhaven.constant.RoleName;
import com.grandhaven.dto.response.ActiveStay;
import com.grandhaven.service.MealOrderService;
import com.grandhaven.util.FnbI18nUtil;
import com.grandhaven.util.KitchenCutoffUtil;
import jakarta.servlet.ServletContext;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Base64;
import java.util.List;

/**
 * FnbGuard — Kiểm tra đăng nhập, vai trò (BR-03) và CSRF cho các Servlet Module 4.
 *
 * <p>Layer:   Controller (helper nội bộ package)
 * <p>Module:  4 — Dietary F&amp;B Management
 * <p>UC:      UC16, UC17, UC18, UC19
 * <p>BR:      BR-03 (RBAC ở Controller)
 * <p>Actor:   Guest, Chef
 *
 * <p>Tạm thay cho {@code AuthFilter} / {@code CsrfFilter} của Module 1 (issue #1) — khi hai filter
 * đó có trong web.xml thì các kiểm tra ở đây vẫn đúng và chỉ còn là lớp phòng thủ thứ hai.
 * Token CSRF dùng đúng tên thuộc tính session {@code csrfToken} và tham số {@code _csrf}
 * mà các JSP của Module 1 đang dùng.
 *
 * @author Nguyễn Đức Cảnh
 * @since v1.0
 */
// Lớp tiện ích dùng chung cho các Servlet M4: kiểm tra đăng nhập, vai trò, CSRF, ngôn ngữ, flash, đọc tham số.
final class FnbGuard {

    // Tên attribute session chứa mã CSRF (JSP in vào input ẩn _csrf).
    static final String CSRF_ATTR = "csrfToken";
    // Tên tham số form chứa mã CSRF.
    static final String CSRF_PARAM = "_csrf";
    // Tên attribute session lưu guestProfileId (đỡ phải tra DB mỗi request).
    static final String GUEST_PROFILE_ATTR = "guestProfileId";
    // Tên attribute lời nhắn thành công (flash).
    static final String FLASH_MESSAGE = "fnbFlash";
    // Tên attribute lời nhắn lỗi (flash).
    static final String FLASH_ERROR = "fnbError";
    /** Ngôn ngữ hiển thị của trang khách: request attribute {@code fnbLang} = {@code en} | {@code vi}. */
    // Tên attribute request chứa ngôn ngữ đang dùng ("vi"/"en") cho JSP.
    static final String LANG_ATTR = "fnbLang";
    /** Cookie ghi nhớ lựa chọn EN/VI (nút trượt trên header, đặt bằng JS hoặc {@code ?lang=}). */
    // Tên cookie lưu ngôn ngữ khách chọn.
    static final String LANG_COOKIE = "gh_lang";
    // Cookie ngôn ngữ sống 1 năm (tính bằng giây).
    private static final int LANG_COOKIE_MAX_AGE = 365 * 24 * 60 * 60;

    // Bộ sinh số ngẫu nhiên an toàn để tạo mã CSRF.
    private static final SecureRandom RANDOM = new SecureRandom();

    // Constructor private: không cho tạo đối tượng (chỉ dùng hàm static).
    private FnbGuard() {}

    /**
     * Bắt buộc đăng nhập với một trong các vai trò cho phép.
     *
     * @return {@code accountId}; {@code null} nếu đã chuyển hướng tới trang đăng nhập hoặc trả 403
     */
    // kiểm tra đăng nhập + vai trò; sai thì sang trang đăng nhập hoặc lỗi 403
    // LUỒNG Xác nhận món · 4a → 4b: PreselectMealServlet.java dòng 168 (chống form giả mạo)
    static Integer requireRole(HttpServletRequest request, HttpServletResponse response, RoleName... allowed)
            throws IOException {
        // Xác định ngôn ngữ trước (để trang lỗi đúng ngôn ngữ).
        resolveLanguage(request, response);
        // Lấy session hiện có (không tạo mới).
        HttpSession session = request.getSession(false);   // lấy session hiện có (không tạo mới)
        // accountId = attribute "accountId" do LoginServlet đặt khi đăng nhập.
        // ← Lấy từ Module 1: LoginServlet.java dòng 71 (đăng nhập) lưu accountId vào session, truyền vào đây
        // [DB] account (Module 1): account_id, account_type = vai trò; session lấy từ bảng này lúc đăng nhập
        // [DB] Xem trong SSMS: SELECT account_id, email, account_type FROM account;
        Object accountId = session == null ? null : session.getAttribute("accountId");
        // Chưa đăng nhập →
        if (!(accountId instanceof Integer)) {
            // chuyển tới trang đăng nhập,
            response.sendRedirect(request.getContextPath() + "/auth/login");   // chưa đăng nhập → sang trang đăng nhập
            // trả null.
            return null;
        }
        // role = attribute "role" trong session (vd "Guest").
        // ← Lấy từ Module 1: LoginServlet.java dòng 72 lưu role (vai trò) vào session; tài khoản Chef / F&B Staff do
        //   Admin tạo ở StaffManagementServlet (Module 1)
        // [DB] account (Module 1): account_id, account_type = vai trò; session lấy từ bảng này lúc đăng nhập
        // [DB] Xem trong SSMS: SELECT account_id, email, account_type FROM account;
        Object role = session.getAttribute("role");
        // permitted: có được vào không.
        boolean permitted = false;
        // Duyệt các vai trò được phép,
        for (RoleName roleName : allowed) {
            // trùng tên vai trò trong DB →
            if (roleName.getDbName().equals(role)) {
                // cho phép,
                permitted = true;
                // thoát vòng lặp.
                break;
            }
        }
        // Không đúng vai trò →
        if (!permitted) {
            // trả 403 kèm mã M4-004,
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "M4-004");   // sai vai trò → lỗi 403
            // trả null.
            return null;
        }
        // Bảo đảm session có mã CSRF.
        ensureCsrf(session);
        // Trả accountId (ép kiểu Integer) cho Servlet.
        return (Integer) accountId;
    }

    /** Tài khoản và vai trò đang dùng màn bếp. */
    // record KitchenAccess: gói accountId + vai trò bếp, trả về cho các Servlet bếp.
    record KitchenAccess(int accountId, KitchenRole role) {
    }

    /**
     * Màn bếp: cho Chef, F&amp;B Staff và Admin vào; đặt sẵn quyền cho JSP
     * ({@code kitchenRole}, {@code canCook}, {@code canDeliver}, {@code seesHealth}, {@code canUpdate}).
     *
     * @return {@code null} nếu đã redirect sang đăng nhập hoặc trả 403 (M4-004)
     */
    // Kiểm tra là nhân viên bếp; trả KitchenAccess hoặc null.
    static KitchenAccess requireKitchen(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        // Xác định ngôn ngữ.
        resolveLanguage(request, response);
        // Lấy session hiện có.
        HttpSession session = request.getSession(false);   // lấy session hiện có
        // accountId từ session.
        // ← Lấy từ Module 1: LoginServlet.java dòng 71 (đăng nhập) lưu accountId vào session, truyền vào đây
        // [DB] account (Module 1): account_id, account_type = vai trò; session lấy từ bảng này lúc đăng nhập
        // [DB] Xem trong SSMS: SELECT account_id, email, account_type FROM account;
        Object accountId = session == null ? null : session.getAttribute("accountId");
        // Chưa đăng nhập →
        if (!(accountId instanceof Integer)) {
            // chuyển tới trang đăng nhập,
            response.sendRedirect(request.getContextPath() + "/auth/login");   // chưa đăng nhập → sang trang đăng nhập
            // trả null.
            return null;
        }
        // role = đổi vai trò session ("Chef", "F&B Staff", "Admin") thành KitchenRole; vai trò khác → null.
        // ← Lấy từ Module 1: LoginServlet.java dòng 72 lưu role (vai trò) vào session; tài khoản Chef / F&B Staff do
        //   Admin tạo ở StaffManagementServlet (Module 1)
        // [DB] account (Module 1): account_id, account_type = vai trò; session lấy từ bảng này lúc đăng nhập
        // [DB] Xem trong SSMS: SELECT account_id, email, account_type FROM account;
        KitchenRole role = KitchenRole.fromSessionRole(session.getAttribute("role"));
        // Không phải nhân viên bếp →
        if (role == null) {
            // 403 M4-004,
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "M4-004");   // không phải nhân viên bếp → lỗi 403
            // trả null.
            return null;
        }
        // Bảo đảm có mã CSRF.
        ensureCsrf(session);
        // Đặt tên vai trò cho JSP.
        request.setAttribute("kitchenRole", role.name());   // JSP biết vai trò bếp
        // JSP: có hiện nút "Bắt đầu nấu / Nấu xong" không (Chef).
        request.setAttribute("canCook", role.canCook());   // được nấu không
        // JSP: có hiện nút "Đã mang tới" không (F&B Staff).
        request.setAttribute("canDeliver", role.canDeliver());   // được mang món không
        // JSP: có hiện cờ dị ứng không (F&B Staff không được xem — BR-03).
        request.setAttribute("seesHealth", role.seesHealth());   // được xem dị ứng không
        // JSP: có được đổi trạng thái không.
        request.setAttribute("canUpdate", role.canCook() || role.canDeliver());   // được đổi trạng thái không
        // Trả KitchenAccess(accountId, role).
        return new KitchenAccess((Integer) accountId, role);
    }

    // Tạo mã CSRF nếu session chưa có.
    private static void ensureCsrf(HttpSession session) {
        // Chưa có mã →
        if (session.getAttribute(CSRF_ATTR) == null) {
            // mảng 32 byte,
            byte[] bytes = new byte[32];
            // điền byte ngẫu nhiên,
            RANDOM.nextBytes(bytes);
            // mã hoá Base64 URL-safe rồi lưu vào session (attribute csrfToken).
            session.setAttribute(CSRF_ATTR, Base64.getUrlEncoder().withoutPadding().encodeToString(bytes));
        }
    }

    /**
     * Chọn ngôn ngữ: tham số {@code ?lang=en|vi} (ghi lại vào cookie) → cookie {@code gh_lang} → mặc định EN.
     * Kết quả đặt vào request attribute {@link #LANG_ATTR} để JSP dùng với {@code fmt:setLocale}.
     */
    // Xác định ngôn ngữ: ?lang= → cookie → ngôn ngữ Admin → currentLang của filter chung → mặc định EN.
    static String resolveLanguage(HttpServletRequest request, HttpServletResponse response) {
        // lang: kết quả.
        String lang = null;
        // param = tham số ?lang= trên URL.
        String param = request.getParameter("lang");   // ngôn ngữ trên URL (?lang=)
        // Có ?lang= →
        if (param != null && !param.isBlank()) {
            // chuẩn hoá thành "vi" hoặc "en",
            lang = FnbI18nUtil.normalize(param);   // chuẩn hoá vi/en
            // tạo cookie gh_lang để nhớ lựa chọn,
            Cookie cookie = new Cookie(LANG_COOKIE, lang);
            // lấy context path (/TheGrandHaven),
            String path = request.getContextPath();
            // cookie áp dụng cho cả ứng dụng,
            cookie.setPath(path == null || path.isEmpty() ? "/" : path);
            // sống 1 năm,
            cookie.setMaxAge(LANG_COOKIE_MAX_AGE);
            // gửi cookie về trình duyệt.
            response.addCookie(cookie);
        // Không có ?lang= mà có cookie →
        } else if (request.getCookies() != null) {
            // duyệt các cookie,
            for (Cookie cookie : request.getCookies()) {
                // tìm cookie gh_lang,
                if (LANG_COOKIE.equals(cookie.getName())) {
                    // lấy ngôn ngữ từ cookie.
                    lang = FnbI18nUtil.normalize(cookie.getValue());   // ngôn ngữ từ cookie
                }
            }
        }
        // Màn bếp nhúng trong Admin (?embed=admin) theo ngôn ngữ Admin đang chọn (session "lang")
        // Màn bếp nhúng trong Admin (?embed=admin) và không có ?lang= →
        if ("admin".equals(request.getParameter("embed")) && (param == null || param.isBlank())) {   // mở trong khung Admin
            // lấy session,
            HttpSession adminSession = request.getSession(false);   // session của Admin
            // sessionLang = ngôn ngữ Admin đang dùng,
            Object sessionLang = adminSession == null ? null : adminSession.getAttribute("lang");
            // có thì
            if (sessionLang != null) {
                // dùng ngôn ngữ đó.
                lang = FnbI18nUtil.normalize(sessionLang.toString());   // ngôn ngữ của Admin
            }
        }
        // currentLang do filter ngôn ngữ chung đặt (nếu có) được ưu tiên cuối cùng.
        Object resolvedLanguage = request.getAttribute("currentLang");
        // Là chuỗi →
        if (resolvedLanguage instanceof String) {
            // dùng nó.
            lang = FnbI18nUtil.normalize((String) resolvedLanguage);   // ngôn ngữ đã chọn trước
        }
        // Vẫn chưa có → mặc định "en".
        lang = lang == null ? FnbI18nUtil.EN : lang;   // mặc định tiếng Anh
        // Đặt ngôn ngữ vào request attribute fnbLang cho JSP.
        request.setAttribute(LANG_ATTR, lang);   // JSP đọc ngôn ngữ
        // Trả ngôn ngữ.
        return lang;
    }

    /** Ngôn ngữ đã chọn cho request này ({@code en} nếu chưa gọi {@link #resolveLanguage}). */
    // Đọc ngôn ngữ đã xác định của request.
    static String lang(HttpServletRequest request) {
        // value = attribute fnbLang.
        Object value = request.getAttribute(LANG_ATTR);
        // Là chuỗi thì trả, không thì "en".
        return value instanceof String ? (String) value : FnbI18nUtil.EN;   // trả ngôn ngữ đang dùng
    }

    /** So sánh token CSRF của form với session (thời gian hằng). */
    // so mã _csrf của form với mã trong session
    // LUỒNG Xác nhận món · 4b → 4c: PreselectMealServlet.java dòng 174 (ngày đặt món)
    static boolean validCsrf(HttpServletRequest request) {
        // Lấy session hiện có.
        HttpSession session = request.getSession(false);   // lấy session để so mã
        // expected = mã trong session.
        Object expected = session == null ? null : session.getAttribute(CSRF_ATTR);
        // actual = mã gửi lên trong tham số _csrf.
        String actual = request.getParameter(CSRF_PARAM);   // mã _csrf form gửi lên
        // Thiếu một trong hai →
        if (!(expected instanceof String) || actual == null) {
            // không hợp lệ.
            return false;
        }
        // So sánh 2 mã theo thời gian cố định (chống đoán dần từng ký tự).
        return MessageDigest.isEqual(((String) expected).getBytes(StandardCharsets.UTF_8),
                actual.getBytes(StandardCharsets.UTF_8));
    }

    /** {@code guest_profile_id} của tài khoản, lấy từ session; lần đầu tra DB rồi lưu vào session. */
    // đổi accountId thành guestProfileId (nhớ trong session)
    // LUỒNG Xác nhận món · 4d → 4e: PreselectMealServlet.java dòng 195 (chọn đúng villa)
    static int guestProfileId(HttpServletRequest request, MealOrderService service, int accountId) {
        // Lấy session hiện có.
        HttpSession session = request.getSession(false);   // lấy session
        // cached = guestProfileId đã lưu trước đó.
        Object cached = session.getAttribute(GUEST_PROFILE_ATTR);
        // Có rồi →
        if (cached instanceof Integer) {
            // trả luôn.
            return (Integer) cached;
        }
        // Chưa có → hỏi Service (GuestProfileDao.findIdByAccountId).
        // → Đi tới MealOrderServiceImpl.resolveGuestProfileId(): đổi accountId thành guestProfileId.
        int guestProfileId = service.resolveGuestProfileId(accountId);
        // Lưu vào session cho các request sau.
        session.setAttribute(GUEST_PROFILE_ATTR, guestProfileId);   // nhớ guestProfileId trong session
        // Trả guestProfileId.
        return guestProfileId;
    }

    /** Chuyển thông báo một-lần từ session sang request (mẫu Post/Redirect/Get). */
    // Chuyển lời nhắn từ session sang request (hiện đúng 1 lần sau chuyển hướng).
    static void moveFlash(HttpServletRequest request) {
        // Lấy session hiện có.
        HttpSession session = request.getSession(false);   // lấy session
        // Không có session →
        if (session == null) {
            // thôi.
            return;
        }
        // Duyệt 2 khoá: lời nhắn thành công và lỗi.
        for (String key : new String[] {FLASH_MESSAGE, FLASH_ERROR}) {
            // value = lời nhắn trong session.
            Object value = session.getAttribute(key);
            // Có →
            if (value != null) {
                // đặt vào request cho JSP,
                request.setAttribute(key, value);   // đưa lời nhắn sang JSP
                // xoá khỏi session.
                session.removeAttribute(key);
            }
        }
    }

    // lưu lời nhắn vào session để trang sau hiện
    // LUỒNG Xác nhận món · 9 → 10: PreselectMealServlet.java dòng 108 (GET: mở trang chọn món hoặc trang xác nhận),
    //   trình duyệt gửi GET mới
    static void flash(HttpServletRequest request, String key, String message) {
        // session.setAttribute(key, message).
        request.getSession().setAttribute(key, message);   // lưu lời nhắn cho trang sau
    }

    /** {@code yyyy-MM-dd} → ngày; sai định dạng → {@code null}. */
    // Đổi chuỗi "yyyy-MM-dd" thành LocalDate; thiếu hoặc sai → null.
    static LocalDate parseDate(String value) {
        // Thiếu →
        if (value == null || value.isBlank()) {
            // null.
            return null;
        }
        try {
            // Đổi chuỗi thành LocalDate.
            return LocalDate.parse(value.trim());
        // Sai định dạng →
        } catch (DateTimeParseException e) {
            // null.
            return null;
        }
    }

    /** Số nguyên không âm từ form; sai định dạng → {@code -1} để Service trả M4-001. */
    // Đổi chuỗi số lượng thành int; thiếu → 0, sai → -1 (Service báo M4-001).
    static int parseQuantity(String value) {
        // Thiếu →
        if (value == null || value.isBlank()) {
            // 0.
            return 0;
        }
        try {
            // Đổi chuỗi thành số.
            return Integer.parseInt(value.trim());
        // Không phải số →
        } catch (NumberFormatException e) {
            // -1.
            return -1;
        }
    }

    /** Tham số / session ghi phòng khách đang đặt món (khách ở nhiều villa — màn Chọn phòng /fnb/stays). */
    // Tên tham số URL chọn phòng (?stay=).
    static final String STAY_PARAM = "stay";
    // Tên attribute session nhớ phòng đã chọn.
    static final String STAY_SESSION = "fnbStayId";

    /**
     * Phòng khách đang đặt món. Chỉ một phòng → phòng đó. Nhiều phòng → {@code ?stay=} (vừa chọn trên màn
     * Chọn phòng hoặc gửi kèm form) rồi tới phòng đã chọn lưu trong session (chỉ là trạng thái giao diện).
     * BR-03: chỉ nhận phòng có trong danh sách phòng của chính khách; Service vẫn kiểm tra lại.
     *
     * @param request request hiện tại
     * @param stays   các phòng Checked-In của khách (MealOrderService.listStays)
     * @return {@code room_booking_id} đang chọn; {@code null} nếu không có phòng hoặc khách cần chọn phòng
     */
    // chọn villa: theo ?stay=, theo session hoặc villa duy nhất
    // LUỒNG Xác nhận món · 4e → 4f: PreselectMealServlet.java dòng 200 (lưu các món vào DB)
    static Integer selectedStay(HttpServletRequest request, List<ActiveStay> stays) {
        // Không có phòng →
        if (stays == null || stays.isEmpty()) {
            // null.
            return null;
        }
        // Chỉ 1 phòng →
        if (stays.size() == 1) {
            // trả luôn phòng đó.
            return stays.get(0).getRoomBookingId();
        }
        // Lấy (hoặc tạo) session.
        HttpSession session = request.getSession();   // lấy/tạo session
        // wanted: phòng khách muốn.
        Integer wanted = null;
        // param = ?stay= trên URL.
        String param = request.getParameter(STAY_PARAM);   // villa chọn trên URL (?stay=)
        // Có ?stay= →
        if (param != null && !param.isBlank()) {
            // đổi thành số,
            int parsed = parseQuantity(param);
            // số dương thì nhận, không thì null.
            wanted = parsed > 0 ? parsed : null;
        // Không có ?stay= nhưng session có phòng đã chọn →
        } else if (session.getAttribute(STAY_SESSION) instanceof Integer) {
            // dùng phòng đó.
            wanted = (Integer) session.getAttribute(STAY_SESSION);
        }
        // Có phòng muốn →
        if (wanted != null) {
            // duyệt các phòng của khách,
            for (ActiveStay stay : stays) {
                // phòng muốn thuộc danh sách →
                if (stay.getRoomBookingId() == wanted) {
                    // nhớ vào session,
                    session.setAttribute(STAY_SESSION, wanted);   // nhớ villa đã chọn
                    // trả phòng đó.
                    return wanted;
                }
            }
        }
        // Không hợp lệ → xoá lựa chọn cũ trong session,
        session.removeAttribute(STAY_SESSION);
        // trả null (Servlet sẽ chuyển sang trang Chọn phòng).
        return null;
    }

    /** Đường dẫn tới màn Chọn phòng, quay lại {@code to} (meals | alacarte) và giữ ngày đang xem. */
    // Tạo URL trang Chọn phòng kèm trang đích và ngày.
    static String staysUrl(HttpServletRequest request, String to, LocalDate date) {
        // Vd /TheGrandHaven/fnb/stays?to=meals&date=2026-11-10.
        return request.getContextPath() + "/fnb/stays?to=" + to + (date == null ? "" : "&date=" + date);
    }

    /** ADR-M4-003: giờ phục vụ và cutoff đọc từ context-param trong web.xml. */
    // Tạo chính sách giờ chốt từ context-param trong web.xml.
    static KitchenCutoffUtil cutoffFrom(ServletContext context) {
        // Không có ServletContext (test) → mặc định; có → đọc qua context::getInitParameter.
        return context == null ? KitchenCutoffUtil.defaults() : KitchenCutoffUtil.fromConfig(context::getInitParameter);
    }
}
