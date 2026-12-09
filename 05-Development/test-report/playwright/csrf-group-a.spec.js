// ST-SEC-01 (CSRF) — nhóm A: các form của lễ tân, hủy booking, thanh toán booking và cài đặt tài khoản
// phải mang token _csrf (CsrfProtectionFilter). Spec này CHỈ ĐỌC: mở trang, đọc form, không gửi form nào,
// nên không thay đổi dữ liệu.
// Chạy trên máy đang bật Tomcat:
//   set GH_BASE_URL=http://localhost:8080/TheGrandHaven
//   set GH_TEST_PASSWORD=<mật khẩu seed trong README>
//   npx playwright test csrf-group-a.spec.js
const { test, expect } = require('@playwright/test');

const BASE = (process.env.GH_BASE_URL || 'http://localhost:8080/TheGrandHaven').replace(/\/$/, '');
const PW = process.env.GH_TEST_PASSWORD;
const CTX = new URL(BASE).pathname.replace(/\/$/, '');

// Đường dẫn nhóm A mà CsrfProtectionFilter kiểm tra (/account/privacy không thuộc nhóm này: nó có token riêng).
const GROUP_A = /^\/(reception\/arrivals|reception\/villas|reception\/night-audit|my-bookings\/cancel|booking\/pay|booking\/payment|account\/settings|account|profile)(\/[^/]*)*$/;
const isGroupA = (action) => GROUP_A.test(action) && !action.startsWith('/account/privacy');

async function login(page, email) {
  await page.goto(`${BASE}/auth/login`);
  await page.fill('input[name=email]', email);
  await page.fill('input[name=password]', PW);
  await Promise.all([page.waitForLoadState('load'), page.click('button[type=submit]')]);
  await expect(page).not.toHaveURL(/\/auth\/login/);
}

// Đọc mọi form POST nhóm A trên trang: action và giá trị _csrf.
async function groupAForms(page, path) {
  await page.goto(BASE + path);
  const forms = await page.$$eval('form', (els) => els
    .filter((f) => (f.getAttribute('method') || 'get').toLowerCase() === 'post')
    .map((f) => ({
      action: (f.getAttribute('action') || '').split('?')[0],
      token: (f.querySelector('input[name=_csrf]') || {}).value ?? null,
    })));
  return forms
    .map((f) => ({ ...f, action: f.action.startsWith(CTX) ? f.action.slice(CTX.length) : f.action }))
    .filter((f) => isGroupA(f.action));
}

function expectAllTokens(forms, label) {
  for (const f of forms) {
    expect(f.token, `${label}: ${f.action} thiếu _csrf`).toBeTruthy();
  }
  expect(new Set(forms.map((f) => f.token)).size, `${label}: mọi form cùng một token`).toBeLessThanOrEqual(1);
}

test.describe('CSRF group A — tokens are rendered', () => {
  test.skip(!PW, 'Cần GH_TEST_PASSWORD');

  test('reception pages: every group A form carries the session token', async ({ page }) => {
    await login(page, 'robert@staff.com');
    const all = [];
    const paths = ['/reception/arrivals', '/reception/villas', '/reception/bookings'];
    for (let id = 1; id <= 9; id++) paths.push(`/reception/arrivals/booking?id=${id}`);
    for (const v of [1, 2, 4]) paths.push(`/reception/villas?villa=${v}`);
    for (const p of paths) {
      const forms = await groupAForms(page, p);
      expectAllTokens(forms, p);
      all.push(...forms);
    }
    expect(all.length, 'có ít nhất một form nhóm A').toBeGreaterThan(0);
    expect(new Set(all.map((f) => f.token)).size, 'một token cho cả phiên').toBe(1);
    const actions = new Set(all.map((f) => f.action));
    for (const a of ['/reception/arrivals/walk-in', '/reception/night-audit', '/reception/villas/bulk-available']) {
      expect(actions.has(a), `thấy form ${a}`).toBe(true);
    }
  });

  test('guest pages: cancel booking and account settings carry the token', async ({ page }) => {
    await login(page, 'lily@guest.com');
    const all = [];
    for (const p of ['/my-bookings', '/account/settings']) {
      const forms = await groupAForms(page, p);
      expectAllTokens(forms, p);
      all.push(...forms);
    }
    const actions = all.map((f) => f.action);
    expect(actions).toContain('/my-bookings/cancel');
    expect(actions.filter((a) => a === '/account/settings').length, 'đổi liên hệ + đổi mật khẩu').toBe(2);
  });

  test('two different sessions get different tokens', async ({ browser }) => {
    // browser.newPage() opens each page in its own context, so the two logins are separate sessions.
    const pa = await browser.newPage();
    const pb = await browser.newPage();
    await login(pa, 'robert@staff.com');
    await login(pb, 'lily@guest.com');
    const ta = (await groupAForms(pa, '/reception/arrivals'))[0].token;
    const tb = (await groupAForms(pb, '/my-bookings'))[0].token;
    expect(ta).toBeTruthy();
    expect(tb).toBeTruthy();
    expect(ta).not.toBe(tb);
    await pa.close();
    await pb.close();
  });
});
