package com.grandhaven.spa.support;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Rule URL của Module 3 (L20, TS §9.1) — phần unit của TC-E2E-004. */
class SpaAccessFilterTest {

    @Test
    @DisplayName("BR-03: Admin inherits therapist/reception routes; ordinary roles remain restricted")
    void prefixRulesMostSpecificFirst() {
        assertEquals(Set.of("THERAPIST", "MANAGER"), SpaAccessFilter.requiredRoles("/spa/therapist/schedule"));
        assertEquals(Set.of("THERAPIST", "MANAGER"), SpaAccessFilter.requiredRoles("/spa/therapist"));
        assertFalse(SpaAccessFilter.requiredRoles("/spa/therapist/session-status").contains("GUEST"));
        assertFalse(SpaAccessFilter.requiredRoles("/spa/therapist/session").contains("RECEPTIONIST"));
        assertEquals(Set.of("RECEPTIONIST", "MANAGER"), SpaAccessFilter.requiredRoles("/spa/reception"));
        assertEquals(Set.of("RECEPTIONIST", "MANAGER"), SpaAccessFilter.requiredRoles("/spa/reception/book"));
        assertEquals(Set.of("GUEST"), SpaAccessFilter.requiredRoles("/spa/schedule"));
        assertEquals(Set.of("GUEST"), SpaAccessFilter.requiredRoles("/spa/receptionist-fake"));
        assertFalse(SpaAccessFilter.requiredRoles("/spa/schedule/paid").contains("MANAGER"));
    }

    @Test
    @DisplayName("Role từ session cũ (tên DB) và mới (tên enum) đều được nhận")
    void normalizeRoles() {
        assertEquals("THERAPIST", SpaRoles.normalize("Spa Therapist"));
        assertEquals("THERAPIST", SpaRoles.normalize("THERAPIST"));
        assertEquals("MANAGER", SpaRoles.normalize("Admin"));
        assertEquals("GUEST", SpaRoles.normalize("guest"));
        assertEquals("Admin", SpaRoles.toDbValue("MANAGER"));
    }

    @Test
    @DisplayName("Trang giới thiệu spa: chỉ đúng /spa là công khai, mọi URL con vẫn bắt buộc đăng nhập")
    void onlyExactSpaPathIsPublicLanding() {
        assertTrue(SpaAccessFilter.isPublicLanding("/spa", null));
        assertTrue(SpaAccessFilter.isPublicLanding("/spa", ""));
        assertFalse(SpaAccessFilter.isPublicLanding("/spa", "/schedule"));
        assertFalse(SpaAccessFilter.isPublicLanding("/spa", "/"));
        assertFalse(SpaAccessFilter.isPublicLanding("/spa/schedule", null));
        assertFalse(SpaAccessFilter.isPublicLanding("/spa-services", null));
    }
}
