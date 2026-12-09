package com.grandhaven.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Static-file detection used by the locale / account filters.
 * Layer: Utility test. Module: 1 (cross-cutting). UC: Không có. BR: Không có.
 * @author TheGrandHaven Team
 */
class StaticResourcesTest {
    @Test
    void assetFoldersAndFileTypesAreStatic() {
        assertTrue(StaticResources.isStaticPath("/assets/css/styles.css"));
        assertTrue(StaticResources.isStaticPath("/images/villas/hero.png"));
        assertTrue(StaticResources.isStaticPath("/js/fnb.js"));
        assertTrue(StaticResources.isStaticPath("/staff-session.js"));
        assertTrue(StaticResources.isStaticPath("/favicon.ico"));
        assertTrue(StaticResources.isStaticPath("/fonts/Inter.WOFF2"));
    }

    @Test
    void pagesAndServletsAreNotStatic() {
        assertFalse(StaticResources.isStaticPath("/villas"));
        assertFalse(StaticResources.isStaticPath("/admin/master-data"));
        assertFalse(StaticResources.isStaticPath("/views/pages/spa.jsp"));
        assertFalse(StaticResources.isStaticPath("/packages/detail"));
        assertFalse(StaticResources.isStaticPath("/admin/export-report"));
        assertFalse(StaticResources.isStaticPath("/"));
        assertFalse(StaticResources.isStaticPath(null));
    }

    @Test
    void extensionIgnoresDotsInFolderNames() {
        assertEquals("", StaticResources.extensionOf("/v1.2/readme"));
        assertEquals("css", StaticResources.extensionOf("/a.b/c.CSS"));
    }
}
