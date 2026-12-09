package com.grandhaven.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Layer: Controller Filter. Module: 5. UC: UC21, UC22, UC23, UC24, UC25. BR: BR-03.
 *
 * @author Module 5 Team
 */
public class CheckoutAuthFilter implements Filter {
  /** {@inheritDoc} */
  @Override
  public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
      throws IOException, ServletException {
    HttpServletRequest request = (HttpServletRequest) req;
    HttpServletResponse response = (HttpServletResponse) res;
    String path = request.getRequestURI().substring(request.getContextPath().length());
    response.setHeader("Cache-Control", "no-store");
    if (path.startsWith("/views/checkout/")) {
      response.sendError(404);
      return;
    }
    HttpSession session = request.getSession(false);
    // BR-03: Validate — Request Module 5 cần session có accountId đúng kiểu Integer. Không đạt
    // thì redirect tới /auth/login và return, nên chưa chuyển vào Servlet. Khi phiên hợp lệ,
    // phần dưới kiểm vai trò theo URL; sau filter, Service còn kiểm quyền tại
    // CheckoutDaoImpl.requireRole.
    if (session == null || !(session.getAttribute("accountId") instanceof Integer)) {
      response.sendRedirect(request.getContextPath() + "/auth/login");
      return;
    }
    String required =
        (path.equals("/guest/folio") || path.startsWith("/guest/reviews/") || path.equals("/checkout/review"))
            ? "Guest"
            : (path.startsWith("/admin/")
                    || path.equals("/checkout/dashboard")
                    || path.equals("/checkout/report"))
                ? "Admin"
                : "Receptionist";
    // BR-03: Both route aliases and canonical URLs have the same role restriction.
    Object role = session.getAttribute("role");
    // BR-03: Admin được mở nghiệp vụ lễ tân. Màn hình dành cho khách vẫn chịu kiểm tra quyền sở hữu booking ở tầng dữ liệu.
    // BR-03: Admin inherits staff operations; guest-owned routes keep their ownership checks.
    boolean adminStaffAccess = "Admin".equalsIgnoreCase(String.valueOf(role))
        && !"Guest".equals(required);
    if (!(role instanceof String)
        || (!required.equalsIgnoreCase((String) role) && !adminStaffAccess)) {
      request.setAttribute("requiredCheckoutRole", required);
      response.sendError(403);
      return;
    }
    chain.doFilter(request, response);
  }
}
