package com.grandhaven.controller.spa;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Nút đổi ngôn ngữ chỉ quay lại trang nội bộ của Module 3 (chặn open redirect). */
class SpaLanguageServletTest {

    @Test
    @DisplayName("back hợp lệ: đường dẫn Module 3 trong cùng context")
    void acceptsModulePaths() {
        assertTrue(SpaLanguageServlet.isSafeBack("/TheGrandHeaven_Old", "/TheGrandHeaven_Old/spa/schedule"));
        assertTrue(SpaLanguageServlet.isSafeBack("/TheGrandHeaven_Old",
                "/TheGrandHeaven_Old/spa/schedule/slots?spaServiceId=2&mode=PAID&date=2026-10-22"));
        assertTrue(SpaLanguageServlet.isSafeBack("", "/spa-services/detail?id=3"));
        assertTrue(SpaLanguageServlet.isSafeBack("/gh", "/gh/spa-dev/login"));
    }

    @Test
    @DisplayName("back bị chặn: site khác, //host, ngoài Module 3, xuống dòng, rỗng")
    void rejectsOthers() {
        assertFalse(SpaLanguageServlet.isSafeBack("", "//evil.example/spa"));
        assertFalse(SpaLanguageServlet.isSafeBack("", "https://evil.example/spa"));
        assertFalse(SpaLanguageServlet.isSafeBack("/gh", "/other/spa/schedule"));
        assertFalse(SpaLanguageServlet.isSafeBack("/gh", "/gh/auth/login"));
        assertFalse(SpaLanguageServlet.isSafeBack("/gh", "/gh/spa\r\nSet-Cookie: x=1"));
        assertFalse(SpaLanguageServlet.isSafeBack("/gh", "/gh\\spa"));
        assertFalse(SpaLanguageServlet.isSafeBack("/gh", ""));
        assertFalse(SpaLanguageServlet.isSafeBack("/gh", null));
    }
}
