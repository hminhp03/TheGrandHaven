package com.grandhaven.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import java.io.IOException;

/**
 * Layer: Controller Filter. Module: 5. UC: UC21, UC22, UC23, UC24, UC25. BR: BR-03.
 *
 * @author Module 5 Team
 */
public class EncodingFilter implements Filter {
  /** Applies the configured request filter and delegates accepted requests. */
  @Override
  public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
      throws IOException, ServletException {
    request.setCharacterEncoding("UTF-8");
    response.setCharacterEncoding("UTF-8");
    chain.doFilter(request, response);
  }
}
