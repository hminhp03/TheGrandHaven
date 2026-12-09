/*
 * --------------------------------------------------------------------------
 * ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
 * --------------------------------------------------------------------------
 *
 * [M5 1 - LUỒNG CHÍNH]
 *
 * ĐIỂM TRÌNH BÀY VIEW ↔ DB — BẢO VỆ LẦN 2
 * FILE: src/java/com/grandhaven/filter/AuthFilter.java
 * VAI TRÒ: Thành phần dùng chung; chỉ giải thích đúng hàm mà Module 5 gọi.
 *
 * [M5 3 - GIẢI THÍCH CODE]
 *
 * CÁCH NÓI: dữ liệu vào -> kiểm/xử lý -> dữ liệu ra/ghi DB -> kết quả màn hình. Ctrl+F ĐIỂM TRÌNH
 * BÀY VIEW để đọc khối bổ sung gần hàm, rồi chỉ câu lệnh thật. M5 3 cũ vẫn giải thích từng dòng.
 *
 * [M5 4 - FILE VÀ HÀM MỞ TIẾP]
 *
 * CÁCH ĐI: theo nút đang demo và đúng nhánh; sau DAO/Model quay lại hàm gọi. setAttribute/forward
 * dẫn sang JSP; redirect tạo GET mới và đọc dữ liệu lại.
 *
 * --------------------------------------------------------------------------
 */
package com.grandhaven.filter;

import com.grandhaven.util.BookingContinuation;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Unified AuthFilter — bảo vệ tất cả URL yêu cầu xác thực / phân quyền:
 * <ul>
 *   <li>/admin/*       — chỉ ADMIN hoặc MANAGER (Module 1 - BR-03)</li>
 *   <li>/reception/*   — chỉ receptionist hoặc admin (Module 2 - UC08)</li>
 *   <li>/my-bookings/* — chỉ guest (Module 2 - UC09)</li>
 * </ul>
 *
 * <p>Layer: Filter
 * <p>Module: 1 + 2 (merged)
 * <p>UC: UC03, UC08, UC09, UC10
 * <p>BR: BR-03
 *
 * <p>Khai báo trong {@code web.xml} để cố định thứ tự filter (Coding-Convention §6.7 / ADR-001 rule 10).
 *
 * @author TheGrandHaven Team (merged: Module 1 + Module 2)
 */
public class AuthFilter implements Filter {

    private static final Logger LOGGER = Logger.getLogger(AuthFilter.class.getName());

    private static final Set<String> STAFF_ROLES       = Set.of("receptionist", "admin");
    private static final Set<String> ADMIN_MGR_ROLES   = Set.of("admin", "manager");

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
      // --------------------------------------------------------------------------
      // ĐỌC KHI DEMO — mở đúng nút / hàm đang trình bày
      // --------------------------------------------------------------------------
      //
      // [M5 1 - LUỒNG CHÍNH]
      //
      // ĐIỂM TRÌNH BÀY VIEW ↔ DB: Trước Servlet ở các URL được map qua filter.
      //
      // [M5 2 - LUỒNG PHỤ]
      //
      // KIỂM TRA: Không nói mọi /checkout đều được filter này kiểm role cụ thể; xem mapping và
      // prefix thực tế.
      //
      // [M5 3 - GIẢI THÍCH CODE]
      //
      // DỮ LIỆU VÀO / XỬ LÝ: Kiểm session accountId, tài khoản active và role theo prefix /admin,
      // /reception, /my-bookings. chain.doFilter mới đi tiếp tới Servlet.
      // DỮ LIỆU RA / MÀN HÌNH: Chưa đăng nhập redirect login; sai quyền khu vực 403. Service/DAO M5
      // còn kiểm requireRole riêng.
      //
      // [M5 4 - FILE VÀ HÀM MỞ TIẾP]
      //
      // ĐANG XEM: src/java/com/grandhaven/filter/AuthFilter.java — doFilter(ServletRequest req,ServletResponse res,FilterChain chain)
      //
      // --------------------------------------------------------------------------


        HttpServletRequest  request  = (HttpServletRequest)  req;
        HttpServletResponse response = (HttpServletResponse) res;

        HttpSession session = request.getSession(false);
        boolean isLoggedIn  = session != null
                && session.getAttribute("accountId") instanceof Integer;

        if (!isLoggedIn) {
            String loginUrl = request.getContextPath() + "/auth/login";
            String continueTo = BookingContinuation.sanitize(request.getServletPath());
            if (continueTo != null) {
                loginUrl += "?continue=" + URLEncoder.encode(continueTo, StandardCharsets.UTF_8);
            }
            response.sendRedirect(loginUrl);
            return;
        }

        Integer accId = (Integer) session.getAttribute("accountId");
        // Bọc try: nếu DB lỗi thì không chặn cả hệ thống (xem khối catch).
        try {
            com.grandhaven.dao.AccountDao accDao = new com.grandhaven.dao.impl.AccountDaoImpl();
            com.grandhaven.model.Account  acc    = accDao.findById(accId);
            if (acc == null || !acc.isActive()) {
                session.invalidate();
                response.sendRedirect(request.getContextPath() + "/auth/login?error=deactivated");
                return;
            }
        } catch (Exception ex) {
            LOGGER.log(Level.WARNING, "BR-03: account status check skipped, database unavailable", ex);
        }

        String  role        = String.valueOf(session.getAttribute("role")).trim().toLowerCase();
        String  servletPath = request.getServletPath();

        if (servletPath.startsWith("/admin")) {
            if (!ADMIN_MGR_ROLES.contains(role)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN,
                        "Bạn không có quyền truy cập khu vực quản trị hệ thống.");
                return;
            }
            chain.doFilter(req, res);
            return;
        }

        if (servletPath.startsWith("/reception")) {
            if (!STAFF_ROLES.contains(role)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN,
                        "You do not have access to this page.");
                return;
            }
            chain.doFilter(req, res);
            return;
        }

        if (servletPath.startsWith("/my-bookings")) {
            if (!"guest".equals(role)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN,
                        "You do not have access to this page.");
                return;
            }
            chain.doFilter(req, res);
            return;
        }

        chain.doFilter(req, res);
    }

    @Override
    public void destroy() {
    }
}
