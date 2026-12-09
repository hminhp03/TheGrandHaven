// ST-M1-11 — Header bảo mật HTTP (SecurityHeadersFilter).
// Chỉ gửi GET, không đăng nhập, không thay đổi dữ liệu.
// Chạy trên máy đang bật Tomcat (sau Clean and Build + deploy):
//   set GH_BASE_URL=http://localhost:8080/TheGrandHaven
//   npx playwright test st-m1-11-security-headers.spec.js
const { test, expect } = require('@playwright/test');

const BASE = (process.env.GH_BASE_URL || 'http://localhost:8080/TheGrandHaven').replace(/\/$/, '');

// Giá trị SecurityHeadersFilter đặt cho mọi phản hồi.
const EXPECTED = {
  'x-content-type-options': 'nosniff',
  'x-frame-options': 'SAMEORIGIN',
  'referrer-policy': 'strict-origin-when-cross-origin',
  'content-security-policy': "object-src 'none'; base-uri 'self'",
};

function expectSecurityHeaders(headers, path) {
  for (const [name, value] of Object.entries(EXPECTED)) {
    expect(headers[name], `${path} -> ${name}`).toBe(value);
  }
}

test.describe('ST-M1-11 Security headers', () => {
  test('/auth/login carries the 4 security headers', async ({ request }) => {
    const r = await request.get(`${BASE}/auth/login`);
    expect(r.status()).toBe(200);
    expectSecurityHeaders(r.headers(), '/auth/login');
  });

  for (const p of ['/', '/villas', '/spa', '/assets/css/styles.css']) {
    test(`${p} carries the 4 security headers`, async ({ request }) => {
      const r = await request.get(BASE + p);
      expect(r.status()).toBe(200);
      expectSecurityHeaders(r.headers(), p);
    });
  }

  test('error page (404) carries the 4 security headers', async ({ request }) => {
    const r = await request.get(`${BASE}/nonexistent-page`);
    expect(r.status()).toBe(404);
    expectSecurityHeaders(r.headers(), '/nonexistent-page');
  });

  test('/spa/* keeps its stricter X-Frame-Options: DENY', async ({ request }) => {
    // SpaAccessFilter tightens staff spa pages; the new filter must not loosen it.
    const r = await request.get(`${BASE}/spa/therapist/schedule`, { maxRedirects: 0 });
    expect(r.status()).toBe(302);
    expect(r.headers()['x-frame-options']).toBe('DENY');
  });

  test('login page renders with no CSP violation', async ({ page }) => {
    const violations = [];
    page.on('console', (m) => {
      if (/Content Security Policy|Refused to (load|execute|apply|frame)/i.test(m.text())) violations.push(m.text());
    });
    await page.goto(`${BASE}/auth/login`);
    await expect(page.locator('input[name=email]')).toBeVisible();
    await expect(page.locator('input[name=password]')).toBeVisible();
    expect(violations).toEqual([]);
  });
});
