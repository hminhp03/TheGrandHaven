// System test (read-only + validation) cho The Grand Haven.
// KHÔNG gửi POST có hiệu ứng thật (không night-audit, không tạo booking).
const { test, expect } = require('@playwright/test');

const BASE = (process.env.GH_BASE_URL || 'http://localhost:8080/TheGrandHaven').replace(/\/$/, '');
const PW = process.env.GH_TEST_PASSWORD;
const ROLES = {
  guest:       { email: 'lily@guest.com',   landing: /\/dashboard$/ },
  reception:   { email: 'robert@staff.com', landing: /\/reception\/dashboard$/ },
  housekeeper: { email: 'elena@staff.com',  landing: /\/housekeeping\/dashboard$/ },
  admin:       { email: 'admin@staff.com',  landing: /\/admin\/dashboard$/ },
  chef:        { email: 'marco@staff.com',  landing: /\/fnb\/chef\/dashboard$/ },
  therapist:   { email: 'sarah@staff.com',  landing: /\/spa\/therapist\/schedule$/ },
};
const BAD = /\bException\b|java\.lang\.|org\.apache\.jasper|SQLServerException/;

async function login(page, email, password = PW) {
  await page.goto(`${BASE}/auth/login`);
  await page.fill('input[name=email]', email);
  await page.fill('input[name=password]', password);
  await Promise.all([page.waitForLoadState('load'), page.click('button[type=submit], input[type=submit]')]);
}

test.describe('Public & validation', () => {
  for (const p of ['/', '/villas', '/dining', '/spa', '/packages', '/auth/login', '/auth/register', '/booking/new', '/villas/detail?id=1']) {
    test(`public ${p} -> 200`, async ({ request }) => {
      const r = await request.get(BASE + p);
      expect(r.status()).toBe(200);
      expect(await r.text()).not.toMatch(BAD);
    });
  }
  test('unknown page -> 404', async ({ request }) => {
    expect((await request.get(`${BASE}/nonexistent-page`)).status()).toBe(404);
  });
  test('booking: check-in in the past is rejected', async ({ request }) => {
    const r = await request.get(`${BASE}/booking/rooms?villaCategoryId=1&checkIn=2020-01-01&checkOut=2020-01-03&roomGuests=2&roomChildren=0`);
    expect(r.status()).toBe(409);
  });
  test('booking: capacity exceeded is rejected', async ({ request }) => {
    const r = await request.get(`${BASE}/booking/summary?checkIn=2099-01-01&checkOut=2099-01-03&room=${encodeURIComponent('1:2:5:0')}`);
    expect([400, 409]).toContain(r.status());
  });
  test('booking: unknown villa/package -> 404', async ({ request }) => {
    const r = await request.get(`${BASE}/booking/summary?checkIn=2099-01-01&checkOut=2099-01-03&room=${encodeURIComponent('999:2:2:0')}`);
    expect(r.status()).toBe(404);
  });
});

test.describe('Authentication & access control', () => {
  test.skip(!PW, 'Cần GH_TEST_PASSWORD');
  test('wrong password stays on login page', async ({ page }) => {
    await login(page, 'lily@guest.com', 'wrong-password-x');
    await expect(page).toHaveURL(/\/auth\/login/);
  });
  test('SQL injection in login is rejected', async ({ page }) => {
    await login(page, "' OR 1=1 --", 'x');
    await expect(page).toHaveURL(/\/auth\/login/);
  });
  for (const [role, cfg] of Object.entries(ROLES)) {
    test(`${role} lands on its dashboard`, async ({ page }) => {
      await login(page, cfg.email);
      await expect(page).toHaveURL(cfg.landing);
    });
  }
  for (const p of ['/admin/dashboard', '/reception/dashboard', '/housekeeping/dashboard', '/spa/therapist/schedule', '/fnb/chef/dashboard', '/guest/folio', '/my-bookings']) {
    test(`anonymous ${p} -> login`, async ({ page }) => {
      await page.goto(BASE + p);
      await expect(page).toHaveURL(/\/auth\/login/);
    });
  }
  for (const [role, paths] of Object.entries({
    guest: ['/admin/dashboard', '/reception/dashboard', '/housekeeping/dashboard', '/spa/therapist/schedule', '/fnb/chef/dashboard'],
    housekeeper: ['/admin/dashboard', '/reception/dashboard', '/guest/folio', '/my-bookings'],
    therapist: ['/admin/dashboard', '/reception/dashboard', '/guest/folio', '/my-bookings'],
    chef: ['/admin/dashboard', '/reception/dashboard', '/housekeeping/dashboard'],
  })) {
    test(`${role} cannot open other roles' pages`, async ({ page }) => {
      await login(page, ROLES[role].email);
      for (const p of paths) {
        const resp = await page.goto(BASE + p);
        const ok = resp.status() === 403 || !page.url().endsWith(p);
        expect(ok, `${role} reached ${p} (HTTP ${resp.status()})`).toBeTruthy();
      }
    });
  }
});

test.describe('Security hygiene (ghi nhận hiện trạng)', () => {
  test('security headers present', async ({ request }) => {
    const h = (await request.get(`${BASE}/auth/login`)).headers();
    for (const n of ['x-frame-options', 'x-content-type-options', 'content-security-policy', 'referrer-policy'])
      expect.soft(h[n], `thiếu header ${n}`).toBeTruthy();
  });
  test('GET /auth/logout must not end the session (logout is POST + CSRF)', async ({ page }) => {
    test.skip(!PW);
    await login(page, ROLES.reception.email);
    await page.request.get(`${BASE}/auth/logout`);
    await page.goto(`${BASE}/reception/dashboard`);
    expect.soft(page.url(), 'GET /auth/logout đã đăng xuất phiên').toMatch(/reception\/dashboard$/);
  });
  test('state-changing reception forms carry a CSRF token', async ({ page }) => {
    test.skip(!PW);
    await login(page, ROLES.reception.email);
    for (const p of ['/reception/arrivals?walkin=1', '/reception/villas']) {
      await page.goto(BASE + p);
      const forms = await page.$$eval('form[method=post i]', fs => fs
        .filter(f => !/logout/.test(f.getAttribute('action') || ''))
        .map(f => ({ action: f.getAttribute('action'), csrf: !!f.querySelector('input[name*=csrf i]') })));
      for (const f of forms) expect.soft(f.csrf, `form ${f.action} thiếu _csrf`).toBeTruthy();
    }
  });
});

test.describe('Per-module smoke (đăng nhập, mở trang chính)', () => {
  test.skip(!PW, 'Cần GH_TEST_PASSWORD');
  const MAP = {
    guest: ['/my-bookings', '/itinerary', '/spa/schedule', '/spa-services', '/fnb/meals', '/guest/folio', '/health/profile', '/account/settings'],
    reception: ['/reception/arrivals', '/reception/bookings', '/reception/villas', '/spa/reception', '/reception/checkout/invoice'],
    admin: ['/admin/staff', '/admin/master-data', '/admin/report', '/admin/revenue-dashboard', '/admin/dashboard?view=audit'],
    housekeeper: ['/housekeeping/tasks', '/housekeeping/minibar', '/housekeeping/laundry', '/housekeeping/maintenance'],
    therapist: ['/spa/therapist/schedule', '/spa-services'],
    chef: ['/fnb/chef/dashboard'],
  };
  for (const [role, paths] of Object.entries(MAP)) {
    test(`${role}: ${paths.length} pages load without server errors`, async ({ page }) => {
      await login(page, ROLES[role].email);
      for (const p of paths) {
        const r = await page.goto(BASE + p);
        expect.soft(r.status(), p).toBe(200);
        expect.soft(await page.content(), p).not.toMatch(BAD);
      }
    });
  }
  test('therapist page: no `position: fixed !important` regression in gh-spa-staff.css', async ({ request }) => {
    const css = await (await request.get(`${BASE}/assets/css/gh-spa-staff.css`)).text();
    expect(css).not.toMatch(/position:\s*fixed\s*!important/);
  });
});
