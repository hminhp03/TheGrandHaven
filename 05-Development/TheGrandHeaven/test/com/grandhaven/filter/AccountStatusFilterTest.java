package com.grandhaven.filter;

import com.grandhaven.service.AccountService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.lang.reflect.Proxy;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Remaining-session revocation checks after account erasure.
 * Layer: Controller test. Module: 1. UC: UC01, UC05. BR: BR-03, BR-05.
 * @author TheGrandHaven Team
 */
class AccountStatusFilterTest {
    @Test
    void deletedAccountCannotUseOldBrowserSession() throws Exception {
        Fixture f = new Fixture(); f.active = false; f.run();
        assertTrue(f.invalidated); assertFalse(f.passed); assertEquals("/app/auth/login", f.redirect);
    }
    @Test
    void activeAccountContinues() throws Exception {
        Fixture f = new Fixture(); f.run(); assertTrue(f.passed); assertFalse(f.invalidated);
    }
    @Test
    void unavailableDatabaseDoesNotTrustOldSession() throws Exception {
        Fixture f = new Fixture(); f.unavailable = true; f.run();
        assertEquals(503, f.status); assertFalse(f.passed);
    }
    @Test
    void anonymousVisitorsCanViewPublicPages() throws Exception {
        Fixture f = new Fixture(); f.anonymous = true; f.run();
        assertTrue(f.passed); assertEquals(0, f.lookups);
    }
    @Test
    void staticFilesSkipTheDatabaseLookup() throws Exception {
        Fixture f = new Fixture(); f.path = "/assets/js/i18n.js"; f.run();
        assertTrue(f.passed); assertEquals(0, f.lookups);
        Fixture root = new Fixture(); root.path = "/staff-session.js"; root.run();
        assertTrue(root.passed); assertEquals(0, root.lookups);
    }
    private static class Fixture {
        String path = "/booking/stay";
        boolean active = true, unavailable, anonymous, invalidated, passed;
        int status, lookups;
        String redirect;
        void run() throws Exception {
            AccountService service = (AccountService) Proxy.newProxyInstance(getClass().getClassLoader(),
                    new Class<?>[]{AccountService.class}, (p,m,a) -> {
                        lookups++;
                        if (unavailable) { throw new java.sql.SQLException("test outage"); }
                        return active;
                    });
            HttpSession session = (HttpSession) Proxy.newProxyInstance(getClass().getClassLoader(),
                    new Class<?>[]{HttpSession.class}, (p,m,a) -> {
                        if (m.getName().equals("invalidate")) { invalidated = true; }
                        return m.getName().equals("getAttribute") && "accountId".equals(a[0]) ? 42 : null;
                    });
            HttpServletRequest req = (HttpServletRequest) Proxy.newProxyInstance(getClass().getClassLoader(),
                    new Class<?>[]{HttpServletRequest.class}, (p,m,a) -> {
                        switch (m.getName()) {
                            case "getSession": return anonymous ? null : session;
                            case "getServletPath": return path;
                            case "getContextPath": return "/app";
                            default: return null;
                        }
                    });
            HttpServletResponse res = (HttpServletResponse) Proxy.newProxyInstance(getClass().getClassLoader(),
                    new Class<?>[]{HttpServletResponse.class}, (p,m,a) -> {
                        if (m.getName().equals("sendError")) { status = (Integer)a[0]; }
                        if (m.getName().equals("sendRedirect")) { redirect = (String)a[0]; }
                        return null;
                    });
            FilterChain chain = (r,s) -> passed = true;
            new AccountStatusFilter(service).doFilter(req, res, chain);
        }
    }
}
