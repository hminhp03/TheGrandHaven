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
import java.util.UUID;

/**
 * Layer: Controller Filter. Module: 5. UC: UC21, UC22, UC23, UC24, UC25. BR: BR-03.
 *
 * @author Module 5 Team
 */
public class CsrfFilter implements Filter {
  /** Applies the configured request filter and delegates accepted requests. */
  @Override
  public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
      throws IOException, ServletException {
    HttpServletRequest httpRequest = (HttpServletRequest) request;
    HttpServletResponse httpResponse = (HttpServletResponse) response;
    HttpSession session = httpRequest.getSession(false);
    if (session == null) {
      httpResponse.sendError(403);
      return;
    }
    Object token = session.getAttribute("checkoutCsrf");
    if (token == null) {
      token = UUID.randomUUID().toString();
      session.setAttribute("checkoutCsrf", token);
    }
    // BR-03: Form POST phải gửi token khớp với phiên hiện tại trước khi servlet nhận thao tác thay đổi dữ liệu.
    if ("POST".equals(httpRequest.getMethod())
        && !token.equals(httpRequest.getParameter("csrfToken"))) {
      httpResponse.sendError(403, "Phiên xác nhận đã hết hạn. Vui lòng tải lại trang.");
      return;
    }
    chain.doFilter(request, response);
  }
}
