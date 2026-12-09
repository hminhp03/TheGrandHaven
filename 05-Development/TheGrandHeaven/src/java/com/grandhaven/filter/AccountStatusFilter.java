package com.grandhaven.filter;

import com.grandhaven.dto.response.AccountResponse;
import com.grandhaven.service.AccountService;
import com.grandhaven.service.impl.AccountServiceImpl;
import com.grandhaven.util.StaticResources;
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
 * Thu hồi phiên còn mở khi tài khoản bị xóa hoặc vô hiệu hóa.
 *
 * Layer: Controller Filter. Module: 1. UC: UC01, UC05. BR: BR-03, BR-05.
 * @author TheGrandHaven Team
 */
public class AccountStatusFilter implements Filter {
    private final AccountService accounts;
    public AccountStatusFilter() { this(new AccountServiceImpl()); }
    public AccountStatusFilter(AccountService accounts) { this.accounts = accounts; }

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        if (StaticResources.isStatic(request)) {
            chain.doFilter(req, res);
            return;
        }
        HttpSession session = request.getSession(false);
        Integer accountId = null;
        if (session != null) {
            Object user = session.getAttribute("user");
            if (user instanceof AccountResponse) {
                accountId = ((AccountResponse) user).getAccountId();
            } else if (session.getAttribute("accountId") instanceof Integer) {
                accountId = (Integer) session.getAttribute("accountId");
            }
        }
        // BR-03: Thu hồi phiên đã xác thực của tài khoản bị xóa.
        if (accountId != null) {
            try {
                if (!accounts.isAccountActive(accountId)) {
                    session.invalidate();
                    response.sendRedirect(request.getContextPath() + "/auth/login");
                    return;
                }
            } catch (Exception e) {
                response.sendError(503);
                return;
            }
        }
        chain.doFilter(req, res);
    }
}
