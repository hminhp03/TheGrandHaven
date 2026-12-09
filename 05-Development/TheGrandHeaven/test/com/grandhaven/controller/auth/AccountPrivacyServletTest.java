package com.grandhaven.controller.auth;

import com.grandhaven.dto.response.AccountDataResponse;
import com.grandhaven.dto.response.AccountResponse;
import com.grandhaven.service.AccountPrivacyService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.io.ByteArrayOutputStream;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.WriteListener;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Request authorization and session-owned identity checks.
 * Layer: Controller test. Module: 1. UC: UC01, UC05. BR: BR-03, BR-04, BR-05.
 * @author TheGrandHaven Team
 */
class AccountPrivacyServletTest {
    @Test
    void forgedCsrfCannotInvokeService() throws Exception {
        Fixture f = new Fixture(); f.params.put("csrfToken", "forged");
        f.run(); assertEquals(403, f.status); assertEquals(0, f.calls);
    }

    @Test
    void anonymousUserIsRedirectedWithoutServiceCall() throws Exception {
        Fixture f = new Fixture(); f.attributes.remove("user");
        f.run(); assertEquals("/app/auth/login", f.redirect); assertEquals(0, f.calls);
    }

    @Test
    void submittedAccountIdIsIgnoredAndDownloadIsNotCached() throws Exception {
        Fixture f = new Fixture(); f.params.put("accountId", "999");
        f.run(); assertEquals(42, f.usedId); assertEquals(1, f.calls);
        assertEquals("no-store, private", f.headers.get("Cache-Control"));
        assertTrue(f.headers.get("Content-Disposition").startsWith("attachment;"));
        assertTrue(f.binary.toString(java.nio.charset.StandardCharsets.ISO_8859_1).startsWith("%PDF-"));
        assertTrue(f.headers.get("Content-Disposition").contains(".pdf"));
    }

    @Test
    void successfulDeletionInvalidatesSessionAndCreatesSuccessFlash() throws Exception {
        Fixture f = new Fixture(); f.params.put("action", "delete"); f.params.put("confirmed", "yes");
        f.run(); assertTrue(f.invalidated); assertTrue(f.confirmed);
        assertEquals(true, f.attributes.get("accountDeleted"));
        assertEquals("/app/auth/login", f.redirect);
    }

    @Test
    void unknownActionIsRejected() throws Exception {
        Fixture f = new Fixture(); f.params.put("action", "other");
        f.run(); assertEquals(400, f.status); assertEquals(0, f.calls);
    }

    private static class Fixture implements AccountPrivacyService {
        final Map<String,Object> attributes = new HashMap<>();
        final Map<String,String> params = new HashMap<>(), headers = new HashMap<>();
        final StringWriter output = new StringWriter();
        final ByteArrayOutputStream binary = new ByteArrayOutputStream();
        int calls, usedId, status;
        boolean invalidated, confirmed;
        String redirect;
        Fixture() {
            AccountResponse user = new AccountResponse(); user.setAccountId(42);
            attributes.put("user", user); attributes.put("lang", "en"); attributes.put("accountPrivacyCsrf", "real");
            params.put("csrfToken", "real"); params.put("action", "export"); params.put("password", "Correct123!");
        }
        void run() throws Exception {
            HttpSession session = (HttpSession) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[]{HttpSession.class},
                    (p,m,a) -> {
                        switch (m.getName()) {
                            case "getAttribute": return attributes.get(a[0]);
                            case "setAttribute": attributes.put((String)a[0], a[1]); return null;
                            case "removeAttribute": attributes.remove(a[0]); return null;
                            case "invalidate": invalidated = true; attributes.clear(); return null;
                            default: return null;
                        }
                    });
            HttpServletRequest req = (HttpServletRequest) Proxy.newProxyInstance(getClass().getClassLoader(),
                    new Class<?>[]{HttpServletRequest.class}, (p,m,a) -> {
                        switch (m.getName()) {
                            case "getSession": return session;
                            case "getParameter": return params.get(a[0]);
                            case "getContextPath": return "/app";
                            default: return null;
                        }
                    });
            HttpServletResponse res = (HttpServletResponse) Proxy.newProxyInstance(getClass().getClassLoader(),
                    new Class<?>[]{HttpServletResponse.class}, (p,m,a) -> {
                        switch (m.getName()) {
                            case "sendError": status = (Integer)a[0]; return null;
                            case "sendRedirect": redirect = (String)a[0]; return null;
                            case "setHeader": headers.put((String)a[0], (String)a[1]); return null;
                            case "getWriter": return new PrintWriter(output);
                            case "getOutputStream": return new ServletOutputStream() {
                                public boolean isReady() { return true; }
                                public void setWriteListener(WriteListener listener) { }
                                public void write(int value) { binary.write(value); }
                            };
                            default: return null;
                        }
                    });
            new AccountPrivacyServlet(this).doPost(req, res);
        }
        public AccountDataResponse exportData(int id, String password) {
            calls++; usedId = id; AccountDataResponse r = new AccountDataResponse(); r.setJson("{}"); return r;
        }
        public void deleteAccount(int id, String password, boolean consent) { calls++; usedId = id; confirmed = consent; }
    }
}
