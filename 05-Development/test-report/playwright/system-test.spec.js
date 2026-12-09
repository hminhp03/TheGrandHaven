// System test (Playwright) cho The Grand Haven - 50 test case của Report5_System_Tests.xlsx.
// Mã test case ([AUTH-FLOW-01]...) nằm ở đầu tên mỗi test; reporter (tc-reporter.js) dựa vào đó để ghi kết quả.
//
// CHẾ ĐỘ MẶC ĐỊNH LÀ "CHỈ ĐỌC + KIỂM TRA VALIDATION": không tạo booking, không night-audit, không đổi dữ liệu.
// Test case cần dữ liệu thật (thanh toán, nhận phòng, ...) được ghi Pending kèm lý do, không bị tính là đạt.
//
// Biến môi trường:
//   GH_BASE_URL       mặc định http://localhost:8080/TheGrandHaven
//   GH_TEST_PASSWORD  mật khẩu dùng chung cho tài khoản demo (mặc định Staff@123, theo README)
//   GH_PW_<ROLE>      mật khẩu riêng cho một vai trò: GUEST, RECEPTION, HOUSEKEEPER, ADMIN, CHEF, THERAPIST
//   GH_ALLOW_WRITES=1 cho phép các bước có ghi dữ liệu: tạo 1 booking giữ chỗ 30 phút của khách lily (rồi cố hủy), thử đăng ký email sai định dạng
//                     và, khi lily đã có lưu trú Checked-In (lễ tân nhận phòng tay): đặt rồi hủy 1 buổi spa trả phí, chọn 1 bữa + gọi thêm 1 món F&B, ghi 1 minibar + 1 đồ giặt (các phí này nằm lại trên folio của lưu trú)
//   GH_ALLOW_NIGHT_AUDIT=1 cho phép POST night-audit không token (mặc định tắt vì nếu server chấp nhận sẽ chạy night audit thật)
const { test, expect } = require('@playwright/test');
const fs = require('fs');
const path = require('path');

const BASE = (process.env.GH_BASE_URL || 'http://localhost:8080/TheGrandHaven').replace(/\/$/, '');
const BASE_PATH = new URL(BASE).pathname.replace(/\/$/, '');
const WRITES = process.env.GH_ALLOW_WRITES === '1';
const NIGHT_AUDIT = process.env.GH_ALLOW_NIGHT_AUDIT === '1';
const SHOT_DIR = path.join(__dirname, '..', 'screenshots');
const BAD = /\bException\b|java\.lang\.|org\.apache\.jasper|SQLServerException/;

const ACCOUNTS = {
  guest: { email: 'lily@guest.com', landing: /\/dashboard$/ },
  reception: { email: 'robert@staff.com', landing: /\/reception\/dashboard$/ },
  housekeeper: { email: 'elena@staff.com', landing: /\/housekeeping\/dashboard$/ },
  admin: { email: 'admin@staff.com', landing: /\/admin\/dashboard$/ },
  chef: { email: 'marco@staff.com', landing: /\/fnb\/chef\/dashboard$/ },
  therapist: { email: 'sarah@staff.com', landing: /\/spa\/therapist\/schedule/ },
};

// ---------------------------------------------------------------- helpers
const U = (p) => BASE + p;
const rel = (u) => u.replace(new URL(BASE).origin + BASE_PATH, '') || '/';
const iso = (n) => { const d = new Date(); d.setDate(d.getDate() + n); return d.toISOString().slice(0, 10); };
const ev = (m) => test.info().annotations.push({ type: 'evidence', description: String(m) });
const pending = (m) => test.info().annotations.push({ type: 'pending', description: String(m) });
const pwFor = (role) => process.env['GH_PW_' + role.toUpperCase()] || process.env.GH_TEST_PASSWORD || 'Staff@123';
const textOf = (html) => html.replace(/<script[\s\S]*?<\/script>/gi, ' ').replace(/<style[\s\S]*?<\/style>/gi, ' ')
  .replace(/<[^>]+>/g, ' ').replace(/&nbsp;/g, ' ').replace(/\s+/g, ' ').trim();
const HAS_CSRF = /name\s*=\s*["']?(_csrf|csrfToken)\b/i;
function csrfOf(html) {
  const tag = (/<input\b[^>]*name\s*=\s*["']?_csrf["']?[^>]*>/i.exec(html) || [''])[0];
  return (/value\s*=\s*["']?([^"'\s>]+)/i.exec(tag) || [])[1];
}
const blocked = (r) => r.status() === 403 || (r.status() >= 300 && r.status() < 400);

const sessions = {};
async function session(browser, role) {
  if (role in sessions) return sessions[role];
  sessions[role] = await freshLogin(browser, role);
  return sessions[role];
}
async function freshLogin(browser, role, password) {
  const ctx = await browser.newContext({ locale: 'en-US', viewport: { width: 1366, height: 900 } });
  const page = await ctx.newPage();
  await page.goto(U('/auth/login'));
  await page.fill('input[name=email]', ACCOUNTS[role].email);
  await page.fill('input[name=password]', password ?? pwFor(role));
  await Promise.all([page.waitForNavigation({ waitUntil: 'load' }), page.click('button[type=submit], input[type=submit]')]);
  const landing = new URL(page.url()).pathname.replace(BASE_PATH, '');
  const ok = !/\/auth\/login/.test(landing);
  await page.close();
  if (!ok) { await ctx.close(); return null; }
  return { ctx, req: ctx.request, landing };
}
async function need(browser, ...roles) {
  const out = {}; const miss = [];
  for (const r of roles) { out[r] = await session(browser, r); if (!out[r]) miss.push(r); }
  if (miss.length) pending(`Không đăng nhập được vai trò: ${miss.join(', ')} (kiểm tra mật khẩu, GH_TEST_PASSWORD hoặc GH_PW_<ROLE>)`);
  return out;
}
test.afterAll(async () => { for (const s of Object.values(sessions)) if (s) await s.ctx.close().catch(() => {}); });

const STATIC = /\.(css|js|png|jpe?g|gif|svg|ico|webp|woff2?|ttf|map|pdf)(\?|$)/i;
const SKIP_LINK = /logout|delete|cancel|night-audit|remove|toggle|lang=|locale|download|export/i;
function linksOf(html, from) {
  const out = new Set();
  for (const m of html.matchAll(/<a\b[^>]*\bhref\s*=\s*["']([^"'#]+)["']/gi)) {
    let u; try { u = new URL(m[1].replace(/&amp;/g, '&'), from); } catch { continue; }
    if (u.origin !== new URL(BASE).origin || !u.pathname.startsWith(BASE_PATH + '/') && u.pathname !== BASE_PATH) continue;
    if (STATIC.test(u.pathname + u.search) || SKIP_LINK.test(u.pathname + u.search)) continue;
    out.add(u.origin + u.pathname + u.search);
  }
  return [...out];
}
async function crawl(req, starts, { depth = 2, max = 80 } = {}) {
  const seen = new Set(); const results = []; const from = new Map();
  let frontier = starts.map(U);
  for (let d = 0; d <= depth && frontier.length; d++) {
    const next = [];
    for (const url of frontier) {
      if (seen.has(url) || results.length >= max) continue;
      seen.add(url);
      let r;
      try { r = await req.get(url, { timeout: 20000 }); } catch (e) { results.push({ url: rel(url), final: '', status: 0, bad: false, err: e.message }); continue; }
      const html = /html/.test(r.headers()['content-type'] || '') ? await r.text() : '';
      results.push({ url: rel(url), final: rel(r.url()), status: r.status(), bad: BAD.test(html), from: from.get(url) });
      if (d < depth && r.status() === 200) for (const h of linksOf(html, r.url())) if (!seen.has(h)) { next.push(h); if (!from.has(h)) from.set(h, rel(url)); }
    }
    frontier = [...new Set(next)];
  }
  return results;
}
function checkCrawl(results, label, { allow = [] } = {}) {
  ev(`${label}: ${results.length} URL đã mở`);
  for (const r of results) {
    if (allow.includes(r.status)) continue;
    expect.soft(r.status, `${label} ${r.url}${r.from ? ' (liên kết từ ' + r.from + ')' : ''}${r.err ? ' (' + r.err + ')' : ''}`).toBe(200);
    expect.soft(r.bad, `${label} ${r.url} lộ nội dung lỗi server`).toBe(false);
    expect.soft(/\/auth\/login/.test(r.final) && !/\/auth\/login/.test(r.url), `${label} ${r.url} bị đẩy về trang đăng nhập (mất phiên)`).toBe(false);
  }
}

// ---------------------------------------------------------------- lưu trú đang ở (dùng chung cho BKG-FLOW-05, SPA-FLOW-05, FNB-FLOW-02, HK-FLOW-02, CHK-FLOW-04)
// Lưu trú Checked-In của khách lily do lễ tân tạo thủ công (walk-in -> khai báo cư trú -> chọn villa -> check-in); test chỉ dùng lại, không tự check-in.
const NO_STAY = 'Khách lily chưa có lưu trú Checked-In: làm bước nhận phòng ở BKG-FLOW-05 (lễ tân: Walk-in -> khai báo cư trú -> chọn villa -> Check in) rồi chạy lại.';
let stayCache;
async function stayOf(guest) {
  if (stayCache) return stayCache;
  const r = await guest.req.get(U('/spa/schedule'));
  const html = await r.text();
  // Khách có nhiều lưu trú Checked-In thì /spa/schedule chuyển sang trang chọn phòng (liệt kê mọi stay=...): lấy hết, dùng lưu trú mới nhất
  // (mã lớn nhất) hoặc GH_STAY_ID nếu được đặt. Mọi trang theo phòng (/fnb/meals, /spa-services/detail...) phải gửi kèm ?stay=.
  const ids = new Set();
  for (const m of `${html} ${r.url()}`.matchAll(/[?&;]stay=(\d+)/g)) ids.add(m[1]);
  for (const m of html.matchAll(/name\s*=\s*["']stay["'][^>]*value\s*=\s*["'](\d+)/gi)) ids.add(m[1]);
  const all = [...ids].sort((a, b) => Number(a) - Number(b));
  if (!all.length) return (stayCache = { error: `/spa/schedule -> HTTP ${r.status()} ở ${rel(r.url())}, không tìm thấy mã lưu trú` });
  const id = process.env.GH_STAY_ID && all.includes(process.env.GH_STAY_ID) ? process.env.GH_STAY_ID : all[all.length - 1];
  return (stayCache = { id, all });
}
const folioText = async (guest) => textOf(await (await guest.req.get(U('/guest/folio'))).text());
const hiddenOf = (html, name) => {
  const tag = (new RegExp(`<input\\b[^>]*name\\s*=\\s*["']${name}["'][^>]*>`, 'i').exec(html) || [''])[0];
  return (/value\s*=\s*["']([^"']*)["']/i.exec(tag) || [])[1];
};
const errText = async (r) => `HTTP ${r.status()}${r.headers()['location'] ? ' -> ' + rel(r.headers()['location']) : ': ' + textOf(await r.text()).slice(0, 200)}`;

// ====================================================================== M1 - AuthAccessSecurity
test.describe('AuthAccessSecurity', () => {
  test('[AUTH-FLOW-01] Public pages are reachable without login and expose no server errors', async ({ request }) => {
    const pages = ['/', '/villas', '/dining', '/spa', '/packages', '/auth/login', '/auth/register', '/booking/new', '/villas/detail?id=1', '/villas/detail?id=6'];
    for (const p of pages) {
      const r = await request.get(U(p));
      expect.soft(r.status(), p).toBe(200);
      expect.soft(BAD.test(await r.text()), `${p} lộ lỗi server`).toBe(false);
    }
    ev(`${pages.length} trang công khai đã mở`);
    const nf = await request.get(U('/nonexistent-page-xyz'));
    ev(`URL không tồn tại -> HTTP ${nf.status()}`);
    expect(nf.status()).toBe(404);
  });

  test('[AUTH-FLOW-02] Each of the 6 roles logs in and lands on its own start page', async ({ browser }) => {
    const roles = Object.keys(ACCOUNTS);
    const s = await need(browser, ...roles);
    for (const role of roles) {
      if (!s[role]) continue;
      ev(`${role} (${ACCOUNTS[role].email}) -> ${s[role].landing}`);
      expect.soft(s[role].landing, `${role} landing`).toMatch(ACCOUNTS[role].landing);
    }
  });

  test('[AUTH-NEG-01] Wrong password is rejected', async ({ browser }) => {
    const ctx = await browser.newContext(); const page = await ctx.newPage();
    await page.goto(U('/auth/login'));
    await page.fill('input[name=email]', ACCOUNTS.guest.email);
    await page.fill('input[name=password]', 'wrong-password-x');
    const [resp] = await Promise.all([page.waitForNavigation({ waitUntil: 'load' }), page.click('button[type=submit], input[type=submit]')]);
    ev(`HTTP ${resp ? resp.status() : '?'} -> ${rel(page.url())}`);
    expect(page.url()).toMatch(/\/auth\/login/);
    const body = textOf(await page.content());
    const hasMsg = (await page.locator('.error, .alert, .alert-error, .alert-banner, .login-error, #formAlert, [role=alert]').count()) > 0
      || /invalid|incorrect|wrong|sai|không đúng|failed/i.test(body);
    expect.soft(hasMsg, 'không thấy thông báo lỗi đăng nhập').toBe(true);
    const after = await ctx.request.get(U('/dashboard'));
    expect.soft(/\/auth\/login/.test(after.url()), 'phiên đã được tạo dù sai mật khẩu').toBe(true);
    await ctx.close();
  });

  test('[AUTH-NEG-02] SQL injection in the login form is rejected', async ({ browser }) => {
    for (const email of ["' OR 1=1 --", "admin@staff.com' --"]) {
      const ctx = await browser.newContext(); const page = await ctx.newPage();
      await page.goto(U('/auth/login'));
      await page.fill('input[name=email]', email);
      await page.fill('input[name=password]', 'x');
      const [resp] = await Promise.all([page.waitForNavigation({ waitUntil: 'load' }), page.click('button[type=submit], input[type=submit]')]);
      ev(`"${email}" -> HTTP ${resp ? resp.status() : '?'} ${rel(page.url())}`);
      expect.soft(resp ? resp.status() : 0, `${email} không được gây lỗi 500`).toBeLessThan(500);
      expect.soft(page.url(), `${email} không được đăng nhập`).toMatch(/\/auth\/login/);
      await ctx.close();
    }
  });

  test('[AUTH-NEG-03] Repeated failed logins are throttled or the account is locked', async ({ browser, request }) => {
    // alex@guest.com chỉ dùng cho test này (không có test nào khác đăng nhập bằng tài khoản này).
    const email = 'alex@guest.com';
    let lockedMsg = null;
    for (let i = 1; i <= 8; i++) {
      const r = await request.post(U('/auth/login'), { form: { email, password: 'wrong-pass-' + i, continue: '', staffRole: '' } });
      const t = textOf(await r.text());
      const m = /locked|khóa|too many|thử lại sau|try again later/i.exec(t);
      if (m) { lockedMsg = `lần ${i}, khớp "${m[0]}": …${t.slice(Math.max(0, m.index - 70), m.index + 90)}…`; break; }
    }
    ev(lockedMsg ? `Bị khóa/chặn: ${lockedMsg}` : '8 lần sai liên tiếp: không có thông báo khóa hay trì hoãn');
    const ctx = await browser.newContext(); const page = await ctx.newPage();
    await page.goto(U('/auth/login'));
    await page.fill('input[name=email]', email);
    await page.fill('input[name=password]', process.env.GH_TEST_PASSWORD || 'Staff@123');
    await Promise.all([page.waitForNavigation({ waitUntil: 'load' }), page.click('button[type=submit], input[type=submit]')]);
    const loggedIn = !/\/auth\/login/.test(page.url());
    await ctx.close();
    ev(`${email}: mật khẩu đúng sau đó ${loggedIn ? 'đăng nhập được' : 'KHÔNG đăng nhập được'}`);
    // BR-02: khóa từ lần sai thứ 5, 15 phút, áp dụng cả tài khoản demo (AuthServiceImpl). Tài khoản này tự bị khóa 15 phút sau mỗi lần chạy.
    if (lockedMsg && /^lần 1,/.test(lockedMsg)) {
      pending('Tài khoản đang bị khóa sẵn từ lần chạy trước (thông báo xuất hiện ngay lần sai đầu tiên); chờ hết 15 phút rồi chạy lại để kiểm khóa ở lần sai thứ 5.');
      return;
    }
    if (lockedMsg) {
      expect.soft(/^lần 5,/.test(lockedMsg), 'khóa phải xuất hiện ở lần sai thứ 5 (BR-02)').toBe(true);
      expect(loggedIn, 'tài khoản bị khóa nhưng mật khẩu đúng vẫn đăng nhập được').toBe(false);
      return;
    }
    expect(lockedMsg, '8 lần sai liên tiếp mà tài khoản không bị khóa (BR-02: khóa từ lần thứ 5)').toBeTruthy();
  });

  test('[AUTH-NEG-04] Registration form validation (POST /auth/register)', async ({ request }) => {
    // BR-04: đăng ký bắt buộc đồng ý Điều khoản + Chính sách riêng tư; các ca dưới đây đã đồng ý để lỗi cần kiểm là lỗi của chính trường đó.
    // Thông báo được so với đúng câu của server (trước đây so với cả trang nên "Password"/"Already have an account?" của form làm test đạt oan).
    const base = { firstName: 'Sys', lastName: 'Test', phoneCode: '+84', phone: '0901234567', country: 'VN', password: 'Str0ng!Pass#99', confirmPassword: 'Str0ng!Pass#99', termsAccepted: 'true', privacyAccepted: 'true' };
    const cases = [
      ['mật khẩu yếu', { ...base, email: 'weak.systest@gh-systest.local', password: 'abc', confirmPassword: 'abc' }, /Password must be at least 8/i],
      ['mật khẩu nhập lại không khớp', { ...base, email: 'mm.systest@gh-systest.local', confirmPassword: 'Different!Pass#1' }, /Passwords do not match|không khớp/i],
      ['email đã tồn tại', { ...base, email: ACCOUNTS.guest.email }, /already registered|đã (được )?(đăng ký|tồn tại)/i],
      ['chưa đồng ý Điều khoản và Chính sách riêng tư', { ...base, email: 'terms.systest@gh-systest.local', termsAccepted: undefined, privacyAccepted: undefined }, /accept the Terms/i],
    ];
    for (const [name, form, msg] of cases) {
      const t = textOf(await (await request.post(U('/auth/register'), { form })).text());
      const created = /Đăng ký thành công|Kiểm tra email/i.test(t);
      ev(`${name}: ${created ? 'BỊ CHẤP NHẬN' : 'bị từ chối'}`);
      expect.soft(created, `${name}: server chấp nhận dữ liệu không hợp lệ`).toBe(false);
      expect.soft(msg.test(t), `${name}: thiếu thông báo lỗi phù hợp`).toBe(true);
    }
    if (WRITES) {
      const t = textOf(await (await request.post(U('/auth/register'), { form: { ...base, email: 'not-an-email' } })).text());
      const created = /Đăng ký thành công|Kiểm tra email/i.test(t);
      ev(`email sai định dạng: ${created ? 'BỊ CHẤP NHẬN (tạo tài khoản rác)' : 'bị từ chối'}`);
      expect.soft(created, 'email sai định dạng được server chấp nhận').toBe(false);
      expect.soft(/valid email/i.test(t), 'email sai định dạng: thiếu thông báo "valid email"').toBe(true);
    } else {
      pending('Trường hợp email sai định dạng không chạy ở chế độ chỉ-đọc (nếu server chấp nhận sẽ tạo tài khoản). Đặt GH_ALLOW_WRITES=1 để chạy.');
    }
  });

  test('[AUTH-SEC-01] Anonymous users cannot reach protected pages', async ({ request }) => {
    const urls = ['/admin/dashboard', '/admin/staff', '/admin/master-data', '/admin/report', '/admin/revenue-dashboard', '/admin/dashboard?view=audit',
      '/reception/dashboard', '/reception/arrivals', '/reception/arrivals?walkin=1', '/reception/bookings', '/reception/villas', '/reception/checkout/invoice',
      '/housekeeping/dashboard', '/housekeeping/tasks', '/housekeeping/minibar', '/housekeeping/laundry', '/housekeeping/maintenance',
      '/spa/therapist/schedule', '/spa/reception', '/fnb/chef/dashboard', '/guest/folio', '/my-bookings', '/dashboard', '/health/profile', '/account/settings'];
    for (const p of urls) {
      const r = await request.get(U(p));
      expect.soft(/\/auth\/login/.test(r.url()), `${p} không chuyển về trang đăng nhập (HTTP ${r.status()}, ${rel(r.url())})`).toBe(true);
    }
    ev(`${urls.length} URL được bảo vệ đã thử khi chưa đăng nhập`);
  });

  test("[AUTH-SEC-02] Role isolation: Guest, Housekeeper, Chef and Therapist cannot open other roles' pages", async ({ browser }) => {
    const deny = {
      guest: ['/admin/dashboard', '/reception/dashboard', '/housekeeping/dashboard', '/spa/therapist/schedule', '/fnb/chef/dashboard'],
      housekeeper: ['/admin/dashboard', '/reception/dashboard', '/guest/folio', '/my-bookings', '/fnb/meals'],
      therapist: ['/admin/dashboard', '/reception/dashboard', '/guest/folio', '/my-bookings', '/fnb/meals'],
      chef: ['/admin/dashboard', '/reception/dashboard', '/housekeeping/dashboard'],
    };
    const s = await need(browser, ...Object.keys(deny));
    for (const [role, paths] of Object.entries(deny)) {
      if (!s[role]) continue;
      for (const p of paths) {
        const r = await s[role].req.get(U(p));
        const okBlocked = r.status() === 403 || new URL(r.url()).pathname.replace(BASE_PATH, '') !== p.split('?')[0];
        expect.soft(okBlocked, `${role} vào được ${p} (HTTP ${r.status()})`).toBe(true);
      }
      ev(`${role}: ${paths.length} URL của vai trò khác đã thử`);
    }
  });

  test('[AUTH-SEC-03] Page scope of Receptionist and Admin matches the team-confirmed permission rules', async ({ browser }) => {
    // Phạm vi đã được nhóm chốt (11/11/2026): Lễ tân không ghi minibar/giặt là; trang đặt spa của khách chỉ dành cho Khách,
    // Admin chỉ xem danh mục spa và chi tiết. Các điểm chưa chốt xem ở 05-Development/test-report/permission-matrix.md.
    const s = await need(browser, 'reception', 'admin');
    const isBlocked = (r, p) => r.status() === 403 || new URL(r.url()).pathname.replace(BASE_PATH, '') !== p.split('?')[0];
    const rules = {
      reception: { blocked: ['/housekeeping/dashboard', '/housekeeping/minibar', '/housekeeping/laundry', '/spa/therapist/schedule', '/fnb/chef/dashboard', '/admin/dashboard', '/spa/schedule'], open: [] },
      admin: { blocked: ['/spa/schedule', '/my-bookings', '/guest/folio'], open: ['/housekeeping/dashboard', '/spa/therapist/schedule', '/fnb/chef/dashboard', '/spa-services'] },
    };
    for (const [role, rule] of Object.entries(rules)) {
      if (!s[role]) continue;
      const res = [];
      for (const p of rule.blocked) {
        const r = await s[role].req.get(U(p));
        res.push(`${p}=${r.status()}${isBlocked(r, p) ? ' (chặn)' : ' (MỞ)'}`);
        expect.soft(isBlocked(r, p), `${role} phải bị chặn ở ${p} nhưng HTTP ${r.status()}`).toBe(true);
      }
      for (const p of rule.open) {
        const r = await s[role].req.get(U(p));
        res.push(`${p}=${r.status()}${isBlocked(r, p) ? ' (chặn)' : ' (mở)'}`);
        expect.soft(!isBlocked(r, p), `${role} phải mở được ${p} nhưng HTTP ${r.status()}`).toBe(true);
      }
      ev(`${role}: ${res.join(', ')}`);
    }
  });

  test('[AUTH-SEC-04] Session cookie is HttpOnly', async ({ browser }) => {
    const s = await need(browser, 'guest');
    if (!s.guest) return;
    const cookies = await s.guest.ctx.cookies();
    const sid = cookies.find((c) => /JSESSIONID/i.test(c.name));
    ev(`Cookie: ${cookies.map((c) => c.name + (c.httpOnly ? '(HttpOnly)' : '')).join(', ')}`);
    expect(sid, 'không thấy cookie JSESSIONID').toBeTruthy();
    expect(sid.httpOnly, 'JSESSIONID không có cờ HttpOnly').toBe(true);
    const page = await s.guest.ctx.newPage();
    await page.goto(U('/dashboard'));
    const js = await page.evaluate(() => document.cookie);
    await page.close();
    expect(js).not.toMatch(/JSESSIONID/);
  });

  test('[AUTH-SEC-05] Security headers are sent', async ({ request, browser }) => {
    const need4 = ['x-frame-options', 'x-content-type-options', 'content-security-policy', 'referrer-policy'];
    const check = (h, label) => { for (const n of need4) expect.soft(h[n], `${label}: thiếu ${n}`).toBeTruthy(); };
    for (const p of ['/auth/login', '/', '/nonexistent-page-xyz']) {
      const r = await request.get(U(p)); const h = r.headers();
      check(h, p);
      ev(`${p} -> HTTP ${r.status()}; XFO=${h['x-frame-options']}; CSP=${h['content-security-policy']}; PP=${h['permissions-policy'] ? 'có' : 'không'}; XCTO=${h['x-content-type-options']}; RP=${h['referrer-policy']}`);
      if (p === '/auth/login') {
        expect.soft(h['permissions-policy'], 'thiếu Permissions-Policy').toBeTruthy();
        expect.soft(h['content-security-policy'] || '', 'CSP thiếu frame-ancestors').toMatch(/frame-ancestors/);
      }
    }
    const s = await need(browser, 'guest');
    if (s.guest) {
      const r = await s.guest.req.get(U('/health/profile'));
      ev(`/health/profile -> Cache-Control: ${r.headers()['cache-control']}`);
      expect.soft(r.headers()['cache-control'] || '', 'trang dữ liệu cá nhân phải no-store').toMatch(/no-store/);
    }
  });

  test('[AUTH-SEC-06] Logout started from another site is ignored', async ({ browser }) => {
    // ST-M1-12: LogoutServlet.isCrossSiteRequest() bỏ qua yêu cầu xuất phát từ site khác (Sec-Fetch-Site / Referer).
    // Liên kết Log Out trong app là GET cùng origin nên vẫn phải hoạt động.
    const s = await freshLogin(browser, 'reception');
    if (!s) { pending('Không đăng nhập được vai trò reception (kiểm tra mật khẩu)'); return; }
    const stillIn = async () => !/\/auth\/login/.test((await s.req.get(U('/reception/dashboard'))).url());
    const x1 = await s.req.get(U('/auth/logout'), { headers: { 'Sec-Fetch-Site': 'cross-site' }, maxRedirects: 0 });
    ev(`GET /auth/logout (Sec-Fetch-Site: cross-site) -> HTTP ${x1.status()}; phiên ${await stillIn() ? 'còn' : 'MẤT'}`);
    expect.soft(await stillIn(), 'logout từ site khác (Sec-Fetch-Site: cross-site) đã kết thúc phiên').toBe(true);
    const x2 = await s.req.get(U('/auth/logout'), { headers: { Referer: 'https://evil.example/page' }, maxRedirects: 0 });
    ev(`GET /auth/logout (Referer: https://evil.example) -> HTTP ${x2.status()}; phiên ${await stillIn() ? 'còn' : 'MẤT'}`);
    expect.soft(await stillIn(), 'logout có Referer của site khác đã kết thúc phiên').toBe(true);
    const x3 = await s.req.get(U('/auth/logout'), { headers: { 'Sec-Fetch-Site': 'same-origin' }, maxRedirects: 0 });
    const out = !(await stillIn());
    ev(`GET /auth/logout (Sec-Fetch-Site: same-origin) -> HTTP ${x3.status()}; phiên ${out ? 'đã kết thúc' : 'vẫn còn'}`);
    expect.soft(out, 'liên kết Log Out cùng origin phải kết thúc phiên').toBe(true);
    await s.ctx.close();
  });

  test('[AUTH-SEC-07] State-changing POST forms are protected by a CSRF token', async ({ browser }) => {
    const s = await need(browser, 'reception', 'guest', 'admin');
    // 1) Mọi form POST (trừ logout) trên các trang chính phải có trường _csrf.
    const pages = {
      reception: ['/reception/dashboard', '/reception/arrivals', '/reception/arrivals?walkin=1', '/reception/bookings', '/reception/villas', '/reception/checkout/invoice'],
      guest: ['/my-bookings', '/account/settings', '/health/profile', '/health/profile/edit', '/spa/schedule', '/fnb/meals'],
      admin: ['/admin/staff', '/admin/master-data'],
    };
    let formCount = 0; const finalize = [];
    for (const [role, list] of Object.entries(pages)) {
      if (!s[role]) continue;
      for (const p of list) {
        const html = await (await s[role].req.get(U(p))).text();
        for (const m of html.matchAll(/<form\b([^>]*)>([\s\S]*?)<\/form>/gi)) {
          if (!/method\s*=\s*["']?post/i.test(m[1])) continue;
          const action = (/action\s*=\s*["']([^"']*)["']/i.exec(m[1]) || [])[1] || '';
          if (/logout|lang/i.test(action)) continue;
          formCount++;
          if (/finalize/i.test(action)) finalize.push(action);
          expect.soft(HAS_CSRF.test(m[2]), `${role} ${p}: form ${action || '(cùng trang)'} thiếu _csrf`).toBe(true);
        }
      }
    }
    ev(`${formCount} form POST đã kiểm tra trường _csrf`);
    // 2) POST không token phải bị chặn (chỉ dùng tham số rỗng, không có tác dụng thật).
    const targets = [];
    if (s.reception) targets.push(['reception', '/reception/arrivals/walk-in'], ['reception', '/reception/arrivals/no-show'], ['reception', '/reception/villas/bulk-available']);
    if (s.guest) targets.push(['guest', '/my-bookings/cancel'], ['guest', '/account/settings'], ['guest', '/health/profile/delete-item'], ['guest', '/account/privacy']);
    if (s.reception) targets.push(['reception', '/checkout/invoice'], ['reception', '/checkout/payment']);
    if (s.reception && NIGHT_AUDIT) targets.push(['reception', '/reception/night-audit']);
    for (const [role, p] of targets) {
      const r = await s[role].req.post(U(p), { form: {}, maxRedirects: 0 });
      ev(`POST không token ${p} (${role}) -> HTTP ${r.status()}`);
      expect.soft(blocked(r), `${p} chấp nhận POST không có token (HTTP ${r.status()})`).toBe(true);
    }
    if (!NIGHT_AUDIT) ev('/reception/night-audit: chỉ kiểm tra form có _csrf (không gửi POST; đặt GH_ALLOW_NIGHT_AUDIT=1 để gửi)');
  });

  test('[AUTH-SEC-08] Reflected XSS payloads in query parameters are not echoed raw', async ({ request }) => {
    const payloads = [
      ['/booking/new?checkIn=' + encodeURIComponent('<script>alert(1)</script>'), '<script>alert(1)</script>'],
      ['/packages?x=' + encodeURIComponent('<img src=x onerror=alert(1)>'), '<img src=x onerror=alert(1)>'],
      ['/villas/detail?id=' + encodeURIComponent('"><script>alert(1)</script>'), '<script>alert(1)</script>'],
    ];
    for (const [p, raw] of payloads) {
      const r = await request.get(U(p)); const t = await r.text();
      ev(`${p.slice(0, 40)}... -> HTTP ${r.status()}`);
      expect.soft(t.includes(raw), `${p}: payload được in lại nguyên văn`).toBe(false);
    }
  });
});

// ====================================================================== M1 - GuestAdminProfile
test.describe('GuestAdminProfile', () => {
  test('[PROF-FLOW-01] Guest portal pages open for a signed-in guest', async ({ browser }) => {
    const s = await need(browser, 'guest'); if (!s.guest) return;
    checkCrawl(await crawl(s.guest.req, ['/dashboard'], { depth: 2, max: 90 }), 'guest');
  });

  test("[PROF-FLOW-02] Health profile page opens and shows the guest's recorded entries", async ({ browser }) => {
    const s = await need(browser, 'guest'); if (!s.guest) return;
    const r = await s.guest.req.get(U('/health/profile')); const html = await r.text(); const t = textOf(html);
    expect(r.status()).toBe(200);
    expect.soft(BAD.test(html)).toBe(false);
    expect.soft(/physical|health/i.test(t), 'thiếu phần hồ sơ thể chất').toBe(true);
    expect.soft(/dietary|diet/i.test(t), 'thiếu phần ăn uống').toBe(true);
    expect.soft(/privacy|consent|riêng tư|đồng ý/i.test(t), 'thiếu nội dung quyền riêng tư/đồng ý').toBe(true);
    ev(`/health/profile 200, ${t.length} ký tự văn bản`);
  });

  test('[PROF-FLOW-03] Health profile: explicit consent, note encryption, per-entry and full deletion', async ({ browser }) => {
    const s = await need(browser, 'guest'); if (!s.guest) return;
    // Phần chỉ-đọc (tài khoản Lily): trang sửa hồ sơ có _csrf + ô đồng ý, GET không xóa được gì
    const r = await s.guest.req.get(U('/health/profile/edit')); const html = await r.text();
    ev(`/health/profile/edit -> HTTP ${r.status()}; ${HAS_CSRF.test(html) ? 'có' : 'THIẾU'} _csrf; ${/type\s*=\s*["']checkbox["']/.test(html) ? 'có' : 'không có'} ô đồng ý`);
    expect.soft(r.status()).toBe(200);
    expect.soft(HAS_CSRF.test(html), 'form sửa hồ sơ thiếu _csrf').toBe(true);
    const g = await s.guest.req.get(U('/health/profile/delete-item?type=PHYSICAL&index=0'), { maxRedirects: 0 });
    ev(`GET /health/profile/delete-item -> HTTP ${g.status()} (GET không được xóa)`);
    expect.soft(g.status() >= 300 && g.status() < 400, 'GET delete-item phải chỉ chuyển hướng').toBe(true);

    // Phần ghi: dùng một tài khoản khách RIÊNG (không có đặt phòng đang hoạt động) vì test thêm, xóa từng mục và xóa toàn bộ hồ sơ sức khỏe.
    const email = process.env.GH_HEALTH_EMAIL; const pw = process.env.GH_HEALTH_PASSWORD;
    if (!WRITES) { pending('Không chạy phần thêm/xóa hồ sơ sức khỏe ở chế độ chỉ-đọc; chạy với -AllowWrites.'); return; }
    if (!email || !pw) { pending('Chưa có tài khoản khách riêng cho test hồ sơ sức khỏe: đặt GH_HEALTH_EMAIL và GH_HEALTH_PASSWORD (tài khoản đã xác minh, không có đặt phòng đang hoạt động). Test xóa toàn bộ dữ liệu sức khỏe của tài khoản đó.'); return; }
    const ctx = await browser.newContext({ locale: 'en-US' });
    try {
      const page = await ctx.newPage();
      await page.goto(U('/auth/login'));
      await page.fill('input[name=email]', email);
      await page.fill('input[name=password]', pw);
      await Promise.all([page.waitForNavigation({ waitUntil: 'load' }), page.click('button[type=submit], input[type=submit]')]);
      const okLogin = !/\/auth\/login/.test(new URL(page.url()).pathname);
      await page.close();
      if (!okLogin) { pending('Không đăng nhập được tài khoản test hồ sơ sức khỏe (GH_HEALTH_EMAIL / GH_HEALTH_PASSWORD).'); return; }
      const req = ctx.request;
      const stamp = Date.now().toString().slice(-6);
      const COND = `SysTest back pain ${stamp}`; const NOTE = `systest-note-${stamp}`; const DIET = `systest-diet-${stamp}`;
      const editHtml = async () => (await req.get(U('/health/profile/edit'))).text();
      const idsOf = (h) => new Set([...h.matchAll(/name\s*=\s*["']itemId["']\s+value\s*=\s*["'](\d+)["']/gi)].map((m) => m[1]));
      let h = await editHtml(); const csrf = csrfOf(h);
      expect(csrf, 'trang sửa hồ sơ thiếu _csrf').toBeTruthy();
      const base = idsOf(h);
      ev(`Tài khoản test: ${base.size} mục có sẵn trước khi chạy`);
      const form = { _csrf: csrf, isBatch: 'true', physicalCondition: COND, physicalSeverity: 'Moderate', physicalNotes: NOTE, dietaryNotes: DIET };

      // 1. Không đồng ý -> không lưu
      const noC = await req.post(U('/health/profile'), { form, maxRedirects: 0 });
      ev(`Lưu khi KHÔNG tích đồng ý -> ${await errText(noC)}`);
      expect.soft(/message=saved/.test(noC.headers()['location'] || ''), 'không tích đồng ý nhưng vẫn lưu').toBe(false);
      h = await editHtml();
      expect.soft(h.includes(COND), 'dữ liệu đã bị lưu dù chưa đồng ý').toBe(false);

      // 2. Có đồng ý -> lưu và hiện ra
      const yes = await req.post(U('/health/profile'), { form: { ...form, consentGiven: 'true' }, maxRedirects: 0 });
      ev(`Lưu khi tích đồng ý -> ${await errText(yes)}`);
      expect(rel(yes.headers()['location'] || ''), 'lưu có đồng ý phải chuyển tới ?message=saved').toMatch(/message=saved/);
      h = await editHtml();
      expect.soft(h.includes(COND), 'mục vừa lưu không hiện trên trang sửa hồ sơ').toBe(true);
      const added = [...idsOf(h)].filter((i) => !base.has(i));
      ev(`Đã lưu ${added.length} mục mới (mã ${added.join(', ')}); ghi chú hiển thị cho chủ hồ sơ: ${h.includes(NOTE) ? 'có' : 'không'}`);
      expect(added.length, 'phải có ít nhất 2 mục mới (thể chất + ăn uống)').toBeGreaterThanOrEqual(2);

      // 3. Xóa MỘT mục (POST + _csrf), các mục khác còn nguyên
      const del = await req.post(U('/health/profile/delete-item'), { form: { _csrf: csrf, itemId: added[0] }, maxRedirects: 0 });
      ev(`Xóa mục ${added[0]} -> ${await errText(del)}`);
      expect.soft(rel(del.headers()['location'] || ''), 'xóa một mục phải chuyển tới ?message=deleted').toMatch(/message=deleted/);
      h = await editHtml();
      const left = [...idsOf(h)].filter((i) => !base.has(i));
      ev(`Sau khi xóa một mục còn ${left.length}/${added.length} mục mới`);
      expect.soft(left.includes(added[0]), `mục ${added[0]} vẫn còn sau khi xóa`).toBe(false);
      expect.soft(left.length, 'xóa một mục không được xóa luôn các mục khác').toBe(added.length - 1);

      // 4. Xóa toàn bộ (cũng là cách rút đồng ý: service ghi bản ghi đồng ý = false) cần mật khẩu xác nhận
      const wrong = await req.post(U('/health/delete'), { form: { _csrf: csrf, password: pw + 'x', returnTo: 'edit' }, maxRedirects: 0 });
      ev(`Xóa toàn bộ với mật khẩu SAI -> ${await errText(wrong)}`);
      expect.soft(/xóa vĩnh viễn thành công|permanently deleted/i.test(await wrong.text()), 'mật khẩu sai nhưng vẫn xóa toàn bộ').toBe(false);
      h = await editHtml();
      expect.soft([...idsOf(h)].filter((i) => !base.has(i)).length, 'mật khẩu sai: dữ liệu không được bị xóa').toBe(added.length - 1);
      const all = await req.post(U('/health/delete'), { form: { _csrf: csrf, password: pw, returnTo: 'edit' }, maxRedirects: 0 });
      const allText = textOf(await all.text());
      const allLoc = rel(all.headers()['location'] || '');
      ev(`Xóa toàn bộ với mật khẩu đúng -> HTTP ${all.status()}${allLoc ? ' -> ' + allLoc : ''}; ${/xóa vĩnh viễn|permanently/i.test(allText) ? 'có thông báo xóa thành công' : allText.slice(0, 160)}`);
      if (/hcErr=hc\.err\.(selfStay|selfPending)/.test(allLoc)) {
        // Ứng dụng chặn đúng quy tắc EF05-1: chủ tài khoản còn đặt phòng Pending/Confirmed/Checked-In thì chưa được xóa hồ sơ sức khỏe
        pending(`Không kiểm được "xóa toàn bộ": tài khoản ${email} đang có đặt phòng hoạt động (Pending/Confirmed/Checked-In) nên ứng dụng chặn xóa đúng quy tắc EF05-1 (${allLoc.split('?')[1]}). Dùng tài khoản khách không có đặt phòng hoạt động.`);
        return;
      }
      expect.soft(/xóa vĩnh viễn|permanently/i.test(allText), 'không có thông báo xóa toàn bộ thành công (tài khoản có thể đang có đặt phòng hoạt động)').toBe(true);
      h = await editHtml();
      expect.soft(idsOf(h).size, 'còn mục sức khỏe sau khi xóa toàn bộ').toBe(0);
      expect.soft(h.includes(DIET) || h.includes(COND), 'nội dung đã xóa vẫn còn trên trang').toBe(false);
      ev('Chưa kiểm bằng test này (không thấy được qua giao diện web): ghi chú được mã hóa trong cơ sở dữ liệu và chỉ Therapist được phân công mới đọc được; cần truy vấn DB hoặc unit test của module.');
    } finally {
      await ctx.close().catch(() => {});
    }
  });

  test('[ADM-FLOW-01] Admin console pages open', async ({ browser }) => {
    const s = await need(browser, 'admin'); if (!s.admin) return;
    checkCrawl(await crawl(s.admin.req, ['/admin/dashboard', '/admin/staff', '/admin/master-data', '/admin/report', '/admin/revenue-dashboard'], { depth: 2, max: 90 }), 'admin');
  });

  test('[ADM-FLOW-02] Audit trail view opens for Admin only (demo data; scope narrowed)', async ({ browser }) => {
    // Phạm vi đã thu hẹp theo quyết định của nhóm (11/11/2026): audit trail là tính năng phụ hiển thị dữ liệu mẫu, chưa nối audit_log,
    // nên test chỉ kiểm trang mở được cho Admin và bị đóng với vai trò khác; KHÔNG kiểm nội dung có đọc từ audit_log hay không.
    const s = await need(browser, 'admin', 'reception', 'guest'); if (!s.admin || !s.reception || !s.guest) return;
    const path = '/admin/dashboard?view=audit';
    const r = await s.admin.req.get(U(path));
    const html = await r.text();
    const t = textOf(html);
    ev(`Admin: ${path} -> HTTP ${r.status()}`);
    expect.soft(r.status(), 'Admin phải mở được trang audit trail').toBe(200);
    expect.soft(BAD.test(html), 'trang audit trail lộ nội dung lỗi server').toBe(false);
    for (const role of ['reception', 'guest']) {
      const o = await s[role].req.get(U(path));
      const closed = o.status() === 403 || !/\/admin\/dashboard/.test(new URL(o.url()).pathname);
      ev(`${role}: ${path} -> HTTP ${o.status()}${closed ? ' (đóng)' : ' (MỞ)'}`);
      expect.soft(closed, `${role} không được mở trang audit trail của Admin`).toBe(true);
    }
    const fixtures = ['hk.elena', 'chef.temp', 'reception.jane'].filter((x) => t.includes(x));
    ev(`Ngoài phạm vi test (quyết định nhóm 11/11/2026): dữ liệu hiển thị là sự kiện mẫu viết cứng${fixtures.length ? ' (' + fixtures.join(', ') + ')' : ''}, chưa nối audit_log; không kiểm nội dung audit.`);
  });
});

// ====================================================================== M2 - BookingPaymentFlow
test.describe('BookingPaymentFlow', () => {
  const ci = iso(10), co = iso(12);
  const room = encodeURIComponent('1:2:2:0');

  // Booking giữ chỗ dùng chung cho BKG-FLOW-02 / NEG-04 / NEG-05 (chỉ tạo khi GH_ALLOW_WRITES=1, tạo đúng 1 lần).
  let hold;
  async function createHold(guest) {
    if (hold) return hold;
    const sum = await (await guest.req.get(U(`/booking/summary?checkIn=${ci}&checkOut=${co}&room=${room}`))).text();
    const csrf = csrfOf(sum);
    if (!csrf) return (hold = { error: 'không lấy được _csrf từ trang tóm tắt' });
    const form = { _csrf: csrf, checkIn: ci, checkOut: co, room: '1:2:2:0', title: 'Mr.', firstName: 'Sys', surname: 'Test', phoneCode: '+84', phone: '0901234567', email: 'sys@gh-systest.local', country: 'VN',
      guestTitle_0_0: 'Mr.', guestFirst_0_0: 'Sys', guestSurname_0_0: 'Test', guestType_0_0: 'adult', guestTitle_0_1: 'Mr.', guestFirst_0_1: 'Sys2', guestSurname_0_1: 'Test', guestType_0_1: 'adult', acceptTerms: 'on' };
    const r = await guest.req.post(U('/booking/pay'), { form, maxRedirects: 0 });
    const loc = r.headers()['location'] || '';
    const m = /\/booking\/payment\?ids=([\d,]+)/.exec(loc);
    if (!m) return (hold = { error: `POST /booking/pay -> HTTP ${r.status()} ${loc ? 'Location ' + rel(loc) : textOf(await r.text()).slice(0, 300)}` });
    return (hold = { ids: m[1], status: r.status() });
  }
  const payPage = async (guest, ids) => guest.req.get(U(`/booking/payment?ids=${ids}`), { maxRedirects: 0 });
  test.afterAll(async () => {
    // Cố hủy booking giữ chỗ do test tạo; nếu không hủy được thì nó tự hết hạn sau 30 phút.
    if (!hold || !hold.ids || !sessions.guest) return;
    try {
      const csrf = csrfOf(await (await sessions.guest.req.get(U('/my-bookings'))).text());
      for (const id of hold.ids.split(',')) {
        const r = await sessions.guest.req.post(U('/my-bookings/cancel'), { form: { _csrf: csrf, bookingId: id, acknowledge: 'on', confirmEmail: ACCOUNTS.guest.email }, maxRedirects: 0 });
        console.log(`[cleanup] hủy booking giữ chỗ #${id} -> HTTP ${r.status()}${r.headers()['location'] ? ' ' + rel(r.headers()['location']) : ''} (nếu chưa hủy được, booking tự hết hạn sau 30 phút)`);
      }
    } catch (e) { console.log('[cleanup] không hủy được booking giữ chỗ: ' + e.message); }
  });

  test('[BKG-FLOW-01] Search villas for a date range', async ({ browser, request }) => {
    const s = await session(browser, 'guest'); const req = s ? s.req : request;
    const r = await req.get(U(`/booking/rooms?villaCategoryId=1&checkIn=${ci}&checkOut=${co}&roomGuests=2&roomChildren=0`));
    const t = textOf(await r.text());
    expect(r.status()).toBe(200);
    const prices = (t.match(/[\d.,]{6,}\s*(VNĐ|VND)/gi) || []).length;
    ev(`HTTP 200; ${prices} mức giá hiển thị`);
    expect.soft(prices, 'không thấy mức giá nào').toBeGreaterThan(0);
  });

  test('[BKG-FLOW-02] Create a booking hold with correct amounts', async ({ browser }) => {
    const s = await need(browser, 'guest'); if (!s.guest) return;
    const r = await s.guest.req.get(U(`/booking/summary?checkIn=${ci}&checkOut=${co}&room=${room}`));
    const html = await r.text();
    ev(`/booking/summary -> HTTP ${r.status()}; form POST /booking/pay ${/action\s*=\s*["'][^"']*\/booking\/pay/.test(html) ? 'có' : 'THIẾU'}`);
    expect.soft(r.status()).toBe(200);
    if (!WRITES) { pending('Không tạo booking giữ chỗ ở chế độ chỉ-đọc (tạo bản ghi thật, tự hết hạn sau 30 phút). Chạy với -AllowWrites để kiểm. Trang tóm tắt đã mở được.'); return; }
    const h = await createHold(s.guest);
    if (h.error) { ev(h.error); expect(false, `không tạo được booking giữ chỗ — ${h.error}`).toBe(true); return; }
    ev(`POST /booking/pay -> HTTP ${h.status}, chuyển tới /booking/payment?ids=${h.ids}`);
    const pr = await payPage(s.guest, h.ids); const ph = await pr.text();
    expect(pr.status(), 'trang thanh toán của booking vừa tạo').toBe(200);
    const num = (re) => { const m = re.exec(ph); return m ? parseFloat(m[1].replace(/,/g, '')) : NaN; };
    const total = num(/data-total\s*=\s*["']([\d.,]+)/), deposit = num(/data-deposit\s*=\s*["']([\d.,]+)/), secs = num(/data-hold-seconds\s*=\s*["'](\d+)/);
    ev(`booking #${h.ids}: tổng ${total}, đặt cọc ${deposit}, giữ chỗ còn ${secs}s`);
    expect.soft(total, 'không đọc được tổng tiền').toBeGreaterThan(0);
    expect.soft(Math.abs(deposit * 2 - total) <= 1, `đặt cọc phải bằng 50% tổng (tổng ${total}, cọc ${deposit})`).toBe(true);
    expect.soft(secs > 0 && secs <= 1800, `thời gian giữ chỗ phải trong (0, 30 phút] (đọc được ${secs}s)`).toBe(true);
  });

  test('[BKG-FLOW-03] Reception pages open', async ({ browser }) => {
    const s = await need(browser, 'reception'); if (!s.reception) return;
    checkCrawl(await crawl(s.reception.req, ['/reception/dashboard', '/reception/arrivals', '/reception/arrivals?walkin=1', '/reception/bookings', '/reception/villas', '/spa/reception', '/reception/checkout/invoice'], { depth: 2, max: 90 }), 'reception');
  });

  test('[BKG-FLOW-04] Credit-card payment through VNPay sandbox', async () => {
    pending('Không chạy: server chuyển hướng sang cổng bên thứ ba (khác origin) và test không nhập thông tin thẻ.');
  });

  test('[BKG-FLOW-05] Reception check-in: residence declaration, villa assignment, folio opened', async ({ browser }) => {
    // Thao tác nhận phòng (walk-in, khai báo cư trú, chọn villa, Check in) do người kiểm thử làm tay trên giao diện lễ tân (có ảnh chụp);
    // test này kiểm KẾT QUẢ của thao tác đó: khách có lưu trú Checked-In, folio mở được, lễ tân thấy khách trong danh sách.
    const s = await need(browser, 'guest', 'reception'); if (!s.guest || !s.reception) return;
    const st = await stayOf(s.guest);
    if (st.error) { pending(NO_STAY); ev(st.error); return; }
    ev(`lily có ${st.all.length} lưu trú Checked-In (mã ${st.all.join(', ')}); các test dùng lưu trú ${st.id}${st.all.length > 1 ? ' (mới nhất; tài khoản nhiều lưu trú nên mọi trang theo phòng gửi kèm ?stay=)' : ''}`);
    const folio = await s.guest.req.get(U('/guest/folio'));
    ev(`/guest/folio -> HTTP ${folio.status()}`);
    expect(folio.status()).toBe(200);
    const arr = await s.reception.req.get(U('/reception/arrivals')); const t = textOf(await arr.text());
    ev(`/reception/arrivals -> HTTP ${arr.status()}; thấy lily@guest.com: ${/lily@guest\.com/i.test(t) ? 'có' : 'không'}`);
    expect(arr.status()).toBe(200);
    expect.soft(BAD.test(t)).toBe(false);
    ev('Các bước nhập liệu trên màn hình lễ tân (thanh toán tiền mặt, khai báo cư trú đủ khách, chọn villa, Check in) do người kiểm thử thực hiện tay; ảnh chụp lưu kèm báo cáo.');
  });

  test('[BKG-NEG-01] Check-in date in the past is rejected', async ({ request }) => {
    const r = await request.get(U('/booking/rooms?villaCategoryId=1&checkIn=2020-01-01&checkOut=2020-01-03&roomGuests=2&roomChildren=0'));
    const t = textOf(await r.text());
    ev(`HTTP ${r.status()}: ${t.slice(0, 100)}`);
    expect(r.status()).toBe(409);
    expect.soft(/past|quá khứ/i.test(t), 'thiếu thông báo ngày quá khứ').toBe(true);
  });

  test('[BKG-NEG-02] Capacity and malformed parameters are rejected', async ({ browser }) => {
    const s = await need(browser, 'guest'); if (!s.guest) return;
    const request = s.guest.req;
    const cases = [['1:2:3:0', 409], ['1:2:5:0', 409], ['1:2:6:0', 409], ['1:2:0:3', 400], ['999:2:2:0', 404], ['1:999:2:0', 404], ['x', 400]];
    for (const [rm, code] of cases) {
      const r = await request.get(U(`/booking/summary?checkIn=${ci}&checkOut=${co}&room=${encodeURIComponent(rm)}`));
      ev(`room=${rm} -> HTTP ${r.status()} (mong đợi ${code})`);
      expect.soft(r.status(), `room=${rm}`).toBe(code);
    }
  });

  test('[BKG-NEG-03] Guest-detail form validation', async ({ browser }) => {
    const s = await need(browser, 'guest'); if (!s.guest) return;
    const sumUrl = U(`/booking/summary?checkIn=${ci}&checkOut=${co}&room=${room}`);
    const html = await (await s.guest.req.get(sumUrl)).text();
    const csrf = csrfOf(html);
    expect(csrf, 'không lấy được _csrf từ trang tóm tắt').toBeTruthy();
    const base = { _csrf: csrf, checkIn: ci, checkOut: co, room: '1:2:2:0', title: 'Mr.', firstName: 'Sys', surname: 'Test', phoneCode: '+84', phone: '0901234567', email: 'sys@gh-systest.local', country: 'VN',
      guestTitle_0_0: 'Mr.', guestFirst_0_0: 'Sys', guestSurname_0_0: 'Test', guestType_0_0: 'adult', guestTitle_0_1: 'Mr.', guestFirst_0_1: 'Sys2', guestSurname_0_1: 'Test', guestType_0_1: 'adult' };
    const cases = [
      ['(a) chưa chấp nhận điều khoản', { ...base }, 200, /accept the booking terms/i],
      ['(b) email sai', { ...base, email: 'bad', acceptTerms: 'on' }, 200, /valid e-?mail/i],
      ['(c) bỏ trống tên', { ...base, firstName: '', acceptTerms: 'on' }, 200, /first name and surname/i],
      ['(d) 9 người lớn', { ...base, room: '1:2:9:0', acceptTerms: 'on' }, 400, null],
    ];
    for (const [name, form, code, msg] of cases) {
      const r = await s.guest.req.post(U('/booking/pay'), { form, maxRedirects: 0 });
      const t = textOf(await r.text());
      ev(`${name} -> HTTP ${r.status()}${msg ? ': ' + (msg.exec(t) || ['(không thấy thông báo)'])[0] : ''}`);
      expect.soft(r.status(), name).toBe(code);
      if (msg) expect.soft(msg.test(t), `${name}: thiếu thông báo`).toBe(true);
    }
  });

  // NEG-04/05 cần một booking đang giữ chỗ: với GH_ALLOW_WRITES=1 test tự tạo (xem createHold); nếu không chỉ dùng booking có sẵn của khách.
  async function heldBooking(guest) {
    if (WRITES) {
      const h = await createHold(guest);
      return h.ids ? { ids: h.ids, error: null } : { ids: null, error: h.error };
    }
    const html = await (await guest.req.get(U('/my-bookings'))).text();
    const m = /href\s*=\s*["']([^"']*\/booking\/payment\?ids=([\d,]+)[^"']*)["']/i.exec(html);
    return m ? { ids: m[2], error: null } : { ids: null, error: null };
  }
  const NO_HOLD = 'Không có booking đang giữ chỗ để gửi POST /booking/payment (chế độ chỉ-đọc không tạo booking; chạy với -AllowWrites).';
  test('[BKG-NEG-04] Payment method must be chosen', async ({ browser }) => {
    const s = await need(browser, 'guest'); if (!s.guest) return;
    const h = await heldBooking(s.guest);
    if (h.error) { ev(h.error); expect(false, `không tạo được booking giữ chỗ — ${h.error}`).toBe(true); return; }
    if (!h.ids) { pending(NO_HOLD); return; }
    const csrf = csrfOf(await (await payPage(s.guest, h.ids)).text());
    expect(csrf, 'không lấy được _csrf từ trang thanh toán').toBeTruthy();
    const r = await s.guest.req.post(U('/booking/payment'), { form: { _csrf: csrf, ids: h.ids, option: 'DEPOSIT' }, maxRedirects: 0 });
    const t = textOf(await r.text());
    ev(`booking #${h.ids}: POST không chọn phương thức -> HTTP ${r.status()}: ${(/payment method[^.]*/i.exec(t) || [t.slice(0, 80)])[0]}`);
    expect(r.status()).toBe(400);
    expect.soft(/payment method/i.test(t), 'thiếu thông báo "Please choose a payment method"').toBe(true);
    const after = await payPage(s.guest, h.ids);
    ev(`Sau đó trang thanh toán -> HTTP ${after.status()} (200 = booking chưa bị đánh dấu đã thanh toán)`);
    expect.soft(after.status(), 'booking không được chuyển sang đã thanh toán').toBe(200);
  });
  test('[BKG-NEG-05] VietQR without configuration never fakes a payment', async ({ browser }) => {
    const s = await need(browser, 'guest'); if (!s.guest) return;
    const h = await heldBooking(s.guest);
    if (h.error) { ev(h.error); expect(false, `không tạo được booking giữ chỗ — ${h.error}`).toBe(true); return; }
    if (!h.ids) { pending(NO_HOLD); return; }
    const csrf = csrfOf(await (await payPage(s.guest, h.ids)).text());
    expect(csrf, 'không lấy được _csrf từ trang thanh toán').toBeTruthy();
    const r = await s.guest.req.post(U('/booking/payment'), { form: { _csrf: csrf, ids: h.ids, option: 'DEPOSIT', method: 'BANK_TRANSFER' }, maxRedirects: 0 });
    const t = textOf(await r.text());
    ev(`booking #${h.ids}: POST BANK_TRANSFER -> HTTP ${r.status()}: ${t.slice(0, 120)}`);
    const after = await payPage(s.guest, h.ids);
    ev(`Sau đó trang thanh toán -> HTTP ${after.status()} (200 = booking chưa bị đánh dấu đã thanh toán)`);
    expect.soft(after.status(), 'booking không được chuyển sang đã thanh toán').toBe(200);
    if (r.status() === 200 && /VietQR|QR|chuyển khoản|transfer/i.test(t) && !/VIETQR_BANK_CODE|cấu hình|configur/i.test(t)) {
      pending('VietQR đã được cấu hình trên server này (hiện mã QR chuyển khoản), nên trường hợp "chưa cấu hình" không áp dụng; booking vẫn chưa bị đánh dấu đã thanh toán.');
      return;
    }
    expect(r.status()).toBe(400);
    expect.soft(/VIETQR|cấu hình|configur/i.test(t), 'thiếu thông báo cấu hình VietQR').toBe(true);
  });

  test('[BKG-DATA-01] Villa prices in the catalogue are plausible', async ({ request }) => {
    const t = textOf(await (await request.get(U('/villas'))).text());
    const nums = [...t.matchAll(/From\s+([\d.,]+)\s*(?:VNĐ|VND)/gi)].map((m) => Number(m[1].replace(/[.,]/g, '')));
    ev(`Giá "From" của ${nums.length} villa: ${nums.join(', ')}`);
    expect(nums.length, 'không đọc được giá villa').toBeGreaterThanOrEqual(2);
    const ratio = Math.max(...nums) / Math.min(...nums);
    ev(`Tỷ lệ giá cao nhất / thấp nhất = ${ratio.toFixed(2)}`);
    expect(ratio, 'chênh lệch giá bất thường (nghi lỗi dữ liệu quy đổi tiền tệ)').toBeLessThanOrEqual(20);
  });
});

// ====================================================================== M3 - SpaTherapyFlow
test.describe('SpaTherapyFlow', () => {
  test('[SPA-FLOW-01] Spa catalogue: all 11 treatments open', async ({ browser }) => {
    const s = await need(browser, 'guest', 'therapist');
    for (const role of ['guest', 'therapist']) {
      if (!s[role]) continue;
      const titles = new Set(); const redirected = new Set();
      // Khách nhiều lưu trú phải chọn phòng trước (M3-019): gửi kèm ?stay= để vào thẳng trang chi tiết
      const stq = role === 'guest' ? ((await stayOf(s.guest)).id ? `&stay=${(await stayOf(s.guest)).id}` : '') : '';
      const listTitle = (/<title>([^<]*)/i.exec(await (await s[role].req.get(U(`/spa-services${stq ? '?' + stq.slice(1) : ''}`))).text()) || [])[1];
      for (let id = 1; id <= 11; id++) {
        const r = await s[role].req.get(U(`/spa-services/detail?id=${id}${stq}`)); const html = await r.text();
        if (!/\/spa-services\/detail/.test(r.url())) { redirected.add(rel(r.url())); continue; }
        expect.soft(r.status(), `${role} id=${id}`).toBe(200);
        expect.soft(BAD.test(html)).toBe(false);
        titles.add((/<title>([^<]*)/i.exec(html) || [])[1]);
      }
      if (redirected.size) { pending(`${role}: trang chi tiết bị chuyển hướng sang ${[...redirected].join(', ')} (tài khoản cần chọn lưu trú / chưa có lưu trú nhận phòng), không kiểm được tiêu đề từng dịch vụ.`); continue; }
      ev(`${role}: 11 trang chi tiết, ${titles.size} tiêu đề khác nhau`);
      if (titles.size === 1 && titles.has(listTitle)) {
        // SpaCatalogServlet.isCatalogLocked: khách chưa có lưu trú Checked-In bị khóa danh mục, mọi ?id đều forward về trang danh sách.
        pending(`${role}: danh mục spa đang bị khóa (khách chưa có lưu trú Checked-In), cả 11 URL chi tiết trả về trang danh sách "${listTitle}"; đúng quy tắc của SPA-FLOW-02. Cần tài khoản đang ở (BKG-FLOW-05) để kiểm tiêu đề từng liệu trình.`);
        continue;
      }
      expect.soft(titles.size, `${role}: các trang chi tiết phải có tiêu đề riêng`).toBe(11);
    }
  });

  test('[SPA-FLOW-02] Guest without a checked-in stay cannot book spa', async ({ browser }) => {
    const s = await need(browser, 'guest'); if (!s.guest) return;
    for (const p of ['/spa/schedule', '/spa-services']) {
      const html = await (await s.guest.req.get(U(p))).text();
      const forms = [...html.matchAll(/<form\b([^>]*)>/gi)].filter((m) => /post/i.test(m[1]) && !/logout|lang/i.test(m[1]));
      const t = textOf(html);
      ev(`${p}: ${forms.length} form POST; ${/check-in|check in|stay/i.test(t) ? 'có' : 'không có'} thông báo về lưu trú`);
      if (forms.length) { pending(`${p} có form đặt lịch: khách lily có thể đã có lưu trú nhận phòng, không còn đúng điều kiện của test case.`); return; }
      expect.soft(/check-in|check in|stay/i.test(t), `${p}: thiếu thông báo "mở sau khi nhận phòng"`).toBe(true);
    }
  });

  test('[SPA-FLOW-03] Therapist schedule for a date range', async ({ browser }) => {
    const s = await need(browser, 'therapist'); if (!s.therapist) return;
    for (let n = -2; n <= 2; n++) {
      const r = await s.therapist.req.get(U(`/spa/therapist/schedule?date=${iso(n)}`)); const html = await r.text();
      expect.soft(r.status(), iso(n)).toBe(200);
      expect.soft(BAD.test(html), iso(n)).toBe(false);
    }
    ev('5 ngày liên tiếp quanh hôm nay đã mở');
  });

  test('[SPA-FLOW-04] Therapist layout regression (gh-spa-staff.css) is fixed', async ({ browser }) => {
    const s = await need(browser, 'therapist'); if (!s.therapist) return;
    const css = await (await s.therapist.req.get(U('/assets/css/gh-spa-staff.css'))).text();
    expect.soft(/position:\s*fixed\s*!important/.test(css), 'còn quy tắc position: fixed !important').toBe(false);
    const html = await (await s.therapist.req.get(U('/spa/therapist/schedule'))).text();
    ev(`CSS liên kết: ${(/gh-spa-staff\.css[^"']*/.exec(html) || ['(không thấy)'])[0]}`);
    expect.soft(/gh-spa-staff\.css/.test(html), 'trang không nạp gh-spa-staff.css').toBe(true);
    fs.mkdirSync(SHOT_DIR, { recursive: true });
    const page = await s.therapist.ctx.newPage();
    for (const w of [1366, 765]) {
      await page.setViewportSize({ width: w, height: 900 });
      await page.goto(U('/spa/therapist/schedule'));
      await page.screenshot({ path: path.join(SHOT_DIR, `spa-therapist-${w}.png`) });
      const rects = await page.evaluate(() => {
        const q = (sel) => { const e = document.querySelector(sel); if (!e) return null; const r = e.getBoundingClientRect(); return { x: r.x, y: r.y, w: r.width, h: r.height }; };
        return { side: q('aside, .staff-sidebar, .sidebar, nav.staff-nav'), main: q('main, .staff-main, .staff-content, .content') };
      });
      if (rects.side && rects.main) {
        const ox = Math.min(rects.side.x + rects.side.w, rects.main.x + rects.main.w) - Math.max(rects.side.x, rects.main.x);
        const oy = Math.min(rects.side.y + rects.side.h, rects.main.y + rects.main.h) - Math.max(rects.side.y, rects.main.y);
        const overlap = ox > 4 && oy > 4;
        ev(`${w}px: thanh bên và nội dung ${overlap ? 'CHỒNG LẤN' : 'không chồng lấn'}`);
        expect.soft(overlap, `${w}px: thanh bên chồng lên nội dung`).toBe(false);
      } else ev(`${w}px: không xác định được thanh bên/nội dung, xem ảnh chụp spa-therapist-${w}.png`);
    }
    await page.close();
  });

  test('[SPA-FLOW-05] Business rules: >24h cancel/reschedule, Q30 completion after 50% duration, credit refund, Admin correction', async ({ browser }) => {
    const s = await need(browser, 'guest', 'reception'); if (!s.guest || !s.reception) return;
    if (!WRITES) { pending('Đặt/hủy buổi spa tạo dữ liệu thật trên folio của khách; chạy với -AllowWrites. Quy tắc đã có unit test TDD-003 (JUnit).'); return; }
    const st = await stayOf(s.guest);
    if (st.error) { pending(NO_STAY); ev(st.error); return; }
    const date = iso(3); // trong kỳ lưu trú, cách hiện tại hơn 24 giờ
    const sessionIds = async () => { const h = await (await s.guest.req.get(U(`/itinerary?stay=${st.id}`))).text(); return { html: h, ids: [...new Set([...h.matchAll(/name\s*=\s*["']sessionId["'][^>]*value\s*=\s*["'](\d+)/gi), ...h.matchAll(/excludeSessionId=(\d+)/g)].map((m) => m[1]))] }; };
    // Lễ tân hủy buổi (không bị giới hạn lượt tự huỷ của khách, Q31); dùng để dọn dữ liệu khi khách đã hết lượt huỷ trong ngày
    const receptionCancel = async (id) => {
      const rp = await (await s.reception.req.get(U(`/spa/reception/stay?roomBookingId=${st.id}`))).text();
      const c = await s.reception.req.post(U('/spa/reception/cancel'), { form: { _csrf: csrfOf(rp), roomBookingId: st.id, sessionId: id, reasonCode: 'OTHER', reason: 'Dọn dữ liệu system test' }, maxRedirects: 0 });
      return `lễ tân hủy buổi ${id} -> ${await errText(c)}`;
    };
    const before = await sessionIds();
    // 1. Đặt một buổi trả phí (ghi vào folio của phòng): thử lần lượt các dịch vụ cho tới khi có dịch vụ không nằm trong gói
    let booked, tried = [];
    for (const svc of [1, 2, 3, 4, 5, 6]) {
      const sl = await (await s.guest.req.get(U(`/spa/schedule/slots?spaServiceId=${svc}&mode=PAID&date=${date}&stay=${st.id}`))).text();
      const slot = /name\s*=\s*["']slot["'][^>]*value\s*=\s*["'](\d{4}-[^"'|]+\|\d+)["']/i.exec(sl);
      const csrf = csrfOf(sl);
      if (!slot || !csrf) { tried.push(`dv${svc}: không có khung giờ`); continue; }
      const [startTime, therapistAccountId] = slot[1].split('|');
      // Như giao diện: phòng nhiều người phải chọn người dùng liệu trình (member) và người đặt (bookedBy, radio bắt buộc)
      const member = (/[?&;]member=(-?\d+)/.exec(sl) || [])[1];
      const radios = [...sl.matchAll(/<input\b[^>]*name\s*=\s*["']bookedBy["'][^>]*value\s*=\s*["'](-?\d+)["']/gi)].map((m) => m[1]);
      const bookedBy = radios.includes(member) ? member : radios[0];
      const form = { _csrf: csrf, spaServiceId: String(svc), startTime, therapistAccountId, paymentMode: 'ROOM', stay: st.id };
      if (member) form.member = member;
      if (bookedBy) form.bookedBy = bookedBy;
      const r = await s.guest.req.post(U('/spa/schedule/paid'), { form, maxRedirects: 0 });
      const loc = rel(r.headers()['location'] || '');
      let flash = '';
      if (r.status() === 302 && !/\/itinerary/.test(loc)) {
        const fh = await (await s.guest.req.get(U(loc))).text();
        flash = ' | thông báo: ' + textOf((/<div[^>]*class="[^"]*gh-alert[^"]*"[^>]*>[\s\S]*?<\/div>/i.exec(fh) || [''])[0]).slice(0, 160);
      }
      tried.push(`dv${svc}: member=${member ?? '-'} bookedBy=${bookedBy ?? '-'} -> HTTP ${r.status()} ${loc}${flash}`);
      if (/\/itinerary/.test(loc)) { booked = { svc, startTime }; break; }
    }
    ev(`Đặt buổi trả phí: ${tried.join('; ')}`);
    expect(booked, 'không đặt được buổi spa trả phí nào').toBeTruthy();
    let sid, cancelled = false;
    try {
      const after = await sessionIds();
      const created = after.ids.filter((i) => !before.ids.includes(i));
      ev(`Buổi mới ${booked.startTime} (dịch vụ ${booked.svc}); mã buổi mới: ${created.join(',') || '(không tìm thấy)'}`);
      expect(created.length, 'lịch trình không hiện buổi vừa đặt').toBeGreaterThan(0);
      sid = created[0];
      const f1 = await folioText(s.guest);
      ev(`Folio sau khi đặt: ${/spa/i.test(f1) ? 'có dòng spa' : 'KHÔNG thấy dòng spa'}`);
      expect.soft(/spa/i.test(f1), 'folio không có dòng phí spa').toBe(true);
      // 2. Lễ tân đóng buổi (Hoàn thành) TRƯỚC giờ kết thúc phải bị từ chối: trạng thái không đổi
      const rp = await (await s.reception.req.get(U(`/spa/reception/stay?roomBookingId=${st.id}`))).text();
      const rcsrf = csrfOf(rp);
      const doneBefore = (after.html.match(/Completed/g) || []).length;
      if (rcsrf) {
        const c = await s.reception.req.post(U('/spa/reception/close'), { form: { _csrf: rcsrf, roomBookingId: st.id, sessionId: sid, newStatus: 'COMPLETED' }, maxRedirects: 0 });
        ev(`Lễ tân đóng buổi ${sid} trước giờ kết thúc -> ${await errText(c)}`);
        const doneAfter = ((await sessionIds()).html.match(/Completed/g) || []).length;
        expect.soft(doneAfter, 'buổi chưa diễn ra mà vẫn bị đóng là Completed').toBe(doneBefore);
      } else ev('Không lấy được _csrf trang lễ tân spa: bỏ qua bước đóng sớm');
      // 3. Khách tự hủy buổi khi còn hơn 24 giờ. Q31: mỗi phòng chỉ tự hủy tối đa max(2, số người) lần/ngày; hết lượt thì bị chặn (M3-025)
      // Khi hết lượt hủy trang lịch trình không có form hủy (không có _csrf), nên lấy token từ trang đặt lịch cùng phiên
      const itiCsrf = csrfOf((await sessionIds()).html) || csrfOf(await (await s.guest.req.get(U(`/spa/schedule?stay=${st.id}`))).text());
      const cancel = await s.guest.req.post(U('/spa/schedule/cancel'), { form: { _csrf: itiCsrf, sessionId: sid, stay: st.id }, maxRedirects: 0 });
      ev(`Khách hủy buổi ${sid} (còn hơn 24 giờ) -> ${await errText(cancel)}`);
      const end = await sessionIds();
      const f2a = await folioText(s.guest);
      cancelled = !end.ids.includes(sid) && f2a.length !== f1.length;
      if (cancelled) {
        ev('Khách tự hủy thành công; folio đã đổi (có dòng hoàn phí).');
      } else {
        ev(`Khách chưa hủy được buổi ${sid} (nhiều khả năng đã hết lượt tự hủy trong ngày, Q31/M3-025: mỗi phòng tối đa max(2, số người) lần mỗi ngày). Dọn bằng lễ tân.`);
        ev(await receptionCancel(sid));
        cancelled = true;
        const f2b = await folioText(s.guest);
        ev(`Folio sau khi lễ tân hủy: ${f2b.length === f1.length ? 'KHÔNG đổi' : 'đã đổi (có dòng hoàn phí)'}`);
        expect.soft(f2b.length === f1.length, 'folio không đổi sau khi hủy buổi trả phí (thiếu dòng hoàn)').toBe(false);
      }
      ev('Chưa kiểm bằng test này (đã có unit test TDD-003): hủy/đổi trong vòng 24 giờ bị từ chối, đóng buổi sau 50% thời lượng (Q30), Admin chỉnh kết quả buổi đã đóng.');
    } finally {
      // Dù test lỗi ở bước nào, buổi trả phí do test tạo vẫn được hủy (qua lễ tân, không phụ thuộc lượt tự hủy của khách)
      if (sid && !cancelled) {
        try { ev(`[cleanup] ${await receptionCancel(sid)}`); } catch (e) { ev(`[cleanup] không hủy được buổi ${sid}: ${e.message}`); }
      }
    }
  });

  test('[SPA-SEC-01] Spa POST endpoints reject requests without a CSRF token', async ({ browser }) => {
    const s = await need(browser, 'guest'); if (!s.guest) return;
    for (const p of ['/spa/schedule', '/spa/cancel', '/spa/correct', '/spa/session/status']) {
      const r = await s.guest.req.post(U(p), { form: {}, maxRedirects: 0 });
      ev(`POST không token ${p} -> HTTP ${r.status()}`);
      expect.soft(r.status(), p).toBe(403);
    }
  });
});

// ====================================================================== M4 - DiningFnbFlow
test.describe('DiningFnbFlow', () => {
  test('[FNB-FLOW-01] Chef dashboard opens for a range of dates', async ({ browser }) => {
    const s = await need(browser, 'chef'); if (!s.chef) return;
    const html = await (await s.chef.req.get(U('/fnb/chef/dashboard'))).text();
    ev(`Tiêu đề: ${(/<title>([^<]*)/i.exec(html) || [])[1]}`);
    expect.soft(/Meal Operations|chef/i.test(html), 'không thấy dashboard vận hành bữa ăn').toBe(true);
    const res = [];
    for (let n = -2; n <= 2; n++) res.push(...(await crawl(s.chef.req, [`/fnb/chef/dashboard?date=${iso(n)}`], { depth: 1, max: 6 })));
    checkCrawl(res, 'chef');
  });

  test('[FNB-SEC-01] Guest meal page opens; other staff roles are blocked', async ({ browser }) => {
    const s = await need(browser, 'guest', 'housekeeper', 'therapist');
    const want = { guest: 200, housekeeper: 403, therapist: 403 };
    for (const [role, code] of Object.entries(want)) {
      if (!s[role]) continue;
      const r = await s[role].req.get(U('/fnb/meals'));
      ev(`${role} /fnb/meals -> HTTP ${r.status()} (mong đợi ${code})`);
      expect.soft(r.status(), role).toBe(code);
    }
  });

  test('[FNB-FLOW-02] Order meals, kitchen cut-off, cancel/refund, extra F&B', async ({ browser }) => {
    const s = await need(browser, 'guest'); if (!s.guest) return;
    if (!WRITES) { pending('Chọn bữa và gọi thêm đồ tạo dữ liệu thật trên lưu trú của khách; chạy với -AllowWrites.'); return; }
    const st = await stayOf(s.guest);
    if (st.error) { pending(NO_STAY); ev(st.error); return; }
    // 1. Chọn một bữa trong gói. Bữa đã đặt bị khóa sửa sau ít phút, và mỗi khách chỉ đặt một bữa cho một ngày ở MỘT phòng (phòng kia hiện
    //    "đã đặt ở villa ..."), nên lấy ngày đầu tiên còn bữa chọn được: từ ngày mai (giờ chốt bếp là 120 phút trước giờ phục vụ) đến +8
    let date, page, csrf, item; const tried = [];
    for (let d = 1; d <= 8 && !item; d++) {
      date = iso(d);
      const resp = await s.guest.req.get(U(`/fnb/meals?edit=1&date=${date}&stay=${st.id}`));
      page = await resp.text();
      csrf = csrfOf(page);
      item = /name\s*=\s*["'](qty_([A-Z]+)_(\d+))["']/.exec(page);
      const why = [...new Set([...page.matchAll(/<p[^>]*class\s*=\s*["'][^"']*fnb-empty[^"']*["'][^>]*>([\s\S]*?)<\/p>/gi)].map((m) => textOf(m[1]).slice(0, 90)).filter(Boolean))].join(' / ');
      tried.push(`${date}: ${/\/fnb\/stays/.test(resp.url()) ? 'bị chuyển sang trang chọn phòng' : csrf ? 'có form' : 'không có form'}${item ? ', có món' : why ? `, không chọn được (${why})` : ', không có món'}`);
    }
    ev(`Lưu trú ${st.id}; đã thử ${tried.join(' | ')}`);
    ev(`Trang chọn bữa ${date}: _csrf ${csrf ? 'có' : 'THIẾU'}; món chọn được ${item ? item[1] : '(không thấy)'}`);
    if (!item) { pending(`Không có ngày nào (từ +1 đến +8) còn bữa chọn được trong lưu trú ${st.id}: gói của lưu trú không kèm bữa, hoặc các ngày còn lại đã hết hạn đặt / nằm ngoài kỳ lưu trú. Chi tiết từng ngày ở evidence.`); return; }
    expect(csrf, 'trang chọn bữa thiếu _csrf').toBeTruthy();
    const save = await s.guest.req.post(U('/fnb/meals'), { form: { _csrf: csrf, stay: hiddenOf(page, 'stay') || st.id, date, meals: item[2], [item[1]]: '1' }, maxRedirects: 0 });
    ev(`Lưu bữa ${item[2]} ngày ${date} -> ${await errText(save)}`);
    expect(rel(save.headers()['location'] || ''), 'lưu bữa hợp lệ phải chuyển tới trang xác nhận').toMatch(/\/fnb\/meals\/confirmation/);
    // 2. Giờ chốt bếp: ngày đã qua không được chọn
    const past = await s.guest.req.post(U('/fnb/meals'), { form: { _csrf: csrf, stay: hiddenOf(page, 'stay') || st.id, date: iso(-1), meals: item[2], [item[1]]: '1' }, maxRedirects: 0 });
    const pastLoc = rel(past.headers()['location'] || '');
    ev(`Chọn bữa ngày đã qua (${iso(-1)}) -> ${await errText(past)}`);
    expect.soft(/\/fnb\/meals\/confirmation/.test(pastLoc), 'ngày đã qua vẫn được lưu bữa').toBe(false);
    // 3. Gọi thêm món (extra F&B) phát sinh phí vào folio
    const f1 = await folioText(s.guest);
    const ala = await (await s.guest.req.get(U(`/fnb/alacarte?date=${date}&serveWith=${item[2]}&stay=${st.id}`))).text();
    const acsrf = csrfOf(ala); const extra = /name\s*=\s*["'](qty_\d+)["']/.exec(ala);
    ev(`Trang gọi thêm: _csrf ${acsrf ? 'có' : 'THIẾU'}; món ${extra ? extra[1] : '(không thấy)'}`);
    expect(extra, 'trang gọi thêm không có món nào').toBeTruthy();
    const ord = await s.guest.req.post(U('/fnb/alacarte'), { form: { _csrf: acsrf, stay: hiddenOf(ala, 'stay') || st.id, date, serveWith: item[2], [extra[1]]: '1' }, maxRedirects: 0 });
    ev(`Gọi thêm ${extra[1]} -> ${await errText(ord)}`);
    expect(rel(ord.headers()['location'] || ''), 'gọi thêm hợp lệ phải chuyển tới trang xác nhận').toMatch(/\/fnb\/meals\/confirmation/);
    const f2 = await folioText(s.guest);
    ev(`Folio sau khi gọi thêm: ${f2.length === f1.length ? 'KHÔNG đổi' : 'đã đổi (có dòng phí F&B)'}`);
    expect.soft(f2.length === f1.length, 'folio không có dòng phí F&B sau khi gọi thêm').toBe(false);
    ev('Chưa kiểm bằng test này: hủy bữa đã chọn và hoàn tiền (giao diện hủy chạy bằng script phía trình duyệt), chu kỳ giờ chốt bếp trong ngày.');
  });
});

// ====================================================================== M5 - CheckoutBillingFlow
test.describe('CheckoutBillingFlow', () => {
  test('[CHK-FLOW-01] Admin revenue dashboard and occupancy report open', async ({ browser }) => {
    const s = await need(browser, 'admin'); if (!s.admin) return;
    const d = new Date();
    for (const p of ['/admin/revenue-dashboard', `/admin/revenue-dashboard?from=${iso(-30)}&to=${iso(0)}`, `/admin/report?year=${d.getFullYear()}&month=${d.getMonth() + 1}`]) {
      const r = await s.admin.req.get(U(p)); const html = await r.text();
      ev(`${p} -> HTTP ${r.status()}`);
      expect.soft(r.status(), p).toBe(200);
      expect.soft(BAD.test(html), p).toBe(false);
    }
  });

  test('[CHK-FLOW-02] Guest folio page', async ({ browser }) => {
    const s = await need(browser, 'guest'); if (!s.guest) return;
    const r = await s.guest.req.get(U('/guest/folio')); const t = textOf(await r.text());
    ev(`HTTP ${r.status()}: ${t.slice(0, 100)}`);
    expect(r.status()).toBe(200);
    expect.soft(BAD.test(t)).toBe(false);
  });

  test('[CHK-FLOW-03] Reception checkout invoice page; finalize requires CSRF', async ({ browser }) => {
    const s = await need(browser, 'reception'); if (!s.reception) return;
    const r = await s.reception.req.get(U('/reception/checkout/invoice')); const html = await r.text();
    expect(r.status()).toBe(200);
    expect.soft(BAD.test(html)).toBe(false);
    const url = U('/checkout/invoice');
    const p = await s.reception.req.post(url, { form: {}, maxRedirects: 0 });
    ev(`POST không token ${rel(url)} -> HTTP ${p.status()}`);
    expect.soft(blocked(p), 'POST /checkout/invoice không token vẫn được chấp nhận').toBe(true);
  });

  test('[CHK-FLOW-04] Finalize folio, settle (VNPay/VietQR), check out, villa becomes Dirty, guest review', async ({ browser }) => {
    // Chốt hóa đơn + thanh toán VNPay/VietQR + trả phòng là thao tác một chiều và đi qua cổng thanh toán bên thứ ba,
    // nên làm tay (ảnh chụp). Test chỉ kiểm phần chỉ-đọc: hóa đơn của lưu trú đang ở mở được và gộp phí từ các module.
    const s = await need(browser, 'guest', 'reception'); if (!s.guest || !s.reception) return;
    const st = await stayOf(s.guest);
    if (st.error) { pending(NO_STAY); ev(st.error); return; }
    const r = await s.reception.req.get(U(`/reception/checkout/invoice?roomBookingId=${st.id}`)); const t = textOf(await r.text());
    ev(`Hóa đơn lưu trú ${st.id} -> HTTP ${r.status()}; có nút chốt hóa đơn: ${/finali[sz]e|chốt/i.test(t) ? 'có' : 'không thấy'}; nhắc tới spa: ${/spa/i.test(t)}, bữa/F&B: ${/meal|dining|f&b|food/i.test(t)}, minibar: ${/minibar/i.test(t)}, giặt là: ${/laundry/i.test(t)}`);
    expect(r.status()).toBe(200);
    expect.soft(BAD.test(t)).toBe(false);
    pending('Chốt hóa đơn, thanh toán (VNPay/VietQR), trả phòng, villa chuyển Dirty và đánh giá của khách phải làm tay vì đi qua cổng thanh toán và kết thúc lưu trú. Xem phần hóa đơn chỉ-đọc ở evidence.');
  });
});

// ====================================================================== M6 - HousekeepingFlow
test.describe('HousekeepingFlow', () => {
  test('[HK-FLOW-01] Housekeeper pages open', async ({ browser }) => {
    const s = await need(browser, 'housekeeper'); if (!s.housekeeper) return;
    checkCrawl(await crawl(s.housekeeper.req, ['/housekeeping/dashboard', '/housekeeping/tasks', '/housekeeping/minibar', '/housekeeping/laundry', '/housekeeping/maintenance'], { depth: 2, max: 60 }), 'housekeeper');
    for (const p of ['/my-bookings', '/fnb/meals', '/guest/folio']) {
      const r = await s.housekeeper.req.get(U(p));
      ev(`${p} -> HTTP ${r.status()} (trang của khách, mong đợi 403)`);
      expect.soft(r.status(), p).toBe(403);
    }
  });

  test('[HK-FLOW-02] Minibar and laundry records post to the guest folio', async ({ browser }) => {
    const s = await need(browser, 'housekeeper', 'guest'); if (!s.housekeeper || !s.guest) return;
    if (!WRITES) { pending('Ghi minibar và đồ giặt tạo phí thật trên folio của khách; chạy với -AllowWrites.'); return; }
    const st = await stayOf(s.guest);
    if (st.error) { pending(NO_STAY); ev(st.error); return; }
    const f0 = await folioText(s.guest);
    // Minibar
    // Villa của lưu trú của lily (số villa lấy từ lịch trình của khách), KHÔNG lấy villa đầu danh sách (có thể là khách khác)
    const list = await (await s.housekeeper.req.get(U('/housekeeping/minibar'))).text();
    const all = [...list.matchAll(/villaId=(\d+)/g)];
    // Thẻ villa ghi "Stay #<mã lưu trú> · Villa ID: <villaId>": khớp theo mã lưu trú của lily, không lấy villa đầu danh sách
    const hit = new RegExp('Stay\\s*#\\s*' + st.id + '\\b[^0-9]{0,40}?(\\d+)').exec(textOf(list));
    const villa = hit ? hit[1] : undefined;
    ev(`Lưu trú ${st.id} của lily nằm ở villaId ${villa ?? 'không tìm thấy'} (các villaId đang ở: ${[...new Set(all.map((m) => m[1]))].join(', ') || 'không có'})`);
    const mb = await (await s.housekeeper.req.get(U(`/housekeeping/minibar?villaId=${villa}`))).text();
    const code = hiddenOf(mb, 'itemCode');
    expect(code, 'trang minibar không có mặt hàng').toBeTruthy();
    const rec = await s.housekeeper.req.post(U('/housekeeping/minibar'), { form: { _csrf: csrfOf(mb), submissionId: hiddenOf(mb, 'submissionId'), villaId: villa, itemCode: code, quantity: '1' }, maxRedirects: 0 });
    ev(`Ghi minibar ${code} x1 -> ${await errText(rec)}`);
    expect(rel(rec.headers()['location'] || ''), 'ghi minibar hợp lệ phải chuyển tới trang xác nhận').toMatch(/\/housekeeping\/minibar\/confirmation/);
    const f1 = await folioText(s.guest);
    ev(`Folio sau minibar: ${f1.length === f0.length ? 'KHÔNG đổi' : 'đã đổi'}`);
    expect.soft(f1.length === f0.length, 'folio không có dòng minibar').toBe(false);
    // Giặt là
    const lg = await (await s.housekeeper.req.get(U(`/housekeeping/laundry/new?villaId=${villa}`))).text();
    const lrec = await s.housekeeper.req.post(U('/housekeeping/laundry'), { form: { _csrf: csrfOf(lg), submissionId: hiddenOf(lg, 'submissionId'), villaId: villa, serviceType: 'WASH_AND_FOLD', turnaround: 'STANDARD', category: 'SHIRT_TOP', quantity: '2' }, maxRedirects: 0 });
    ev(`Ghi đồ giặt (Wash & Fold, 2 áo) -> ${await errText(lrec)}`);
    expect(rel(lrec.headers()['location'] || ''), 'ghi đồ giặt hợp lệ phải chuyển tới trang xác nhận').toMatch(/\/housekeeping\/laundry\/confirmation/);
    const f2 = await folioText(s.guest);
    ev(`Folio sau giặt là: ${f2.length === f1.length ? 'KHÔNG đổi' : 'đã đổi'}`);
    expect.soft(f2.length === f1.length, 'folio không có dòng giặt là').toBe(false);
  });
});

// ====================================================================== PlatformQuality
test.describe('PlatformQuality', () => {
  test('[QA-ENV-01] Application is reachable on the deployed context path', async ({ request }) => {
    const r = await request.get(U('/')); const html = await r.text();
    expect(r.status()).toBe(200);
    expect.soft(/Grand Haven/i.test(html)).toBe(true);
    const n = (textOf(html).match(/VNĐ|VND/g) || []).length;
    ev(`HTTP 200; ${n} mức giá trên trang chủ`);
  });

  test('[QA-DOC-01] README lists the correct initial URL', async ({ request }) => {
    const readme = fs.readFileSync(path.join(__dirname, '..', '..', 'TheGrandHeaven', 'README.md'), 'utf8');
    const urls = [...new Set([...readme.matchAll(/https?:\/\/localhost:8080\/[A-Za-z0-9_]+\/?/g)].map((m) => m[0]))];
    ev(`URL ban đầu trong README: ${urls.join(', ') || '(không có)'}`);
    expect(urls.length, 'README không nêu URL ban đầu').toBeGreaterThan(0);
    for (const u of urls) {
      const r = await request.get(u);
      expect.soft(r.status(), `README ghi ${u}`).toBe(200);
    }
  });

  test('[QA-DOC-02] README states Module 4 status correctly', async ({ browser }) => {
    const readme = fs.readFileSync(path.join(__dirname, '..', '..', 'TheGrandHeaven', 'README.md'), 'utf8');
    const stale = /Module 4[^\n]*has no controllers or pages yet|static placeholder dashboard/i.test(readme);
    const s = await need(browser, 'chef');
    let live = false;
    if (s.chef) { const r = await s.chef.req.get(U('/fnb/chef/dashboard')); live = r.status() === 200 && /Meal Operations/i.test(await r.text()); }
    ev(`README ${stale ? 'vẫn ghi' : 'không còn ghi'} "Module 4 chưa có controller/page"; ứng dụng ${live ? 'đã có' : 'chưa xác nhận được'} chef dashboard`);
    if (!s.chef) return;
    expect(stale && live, 'README lỗi thời: Module 4 đã có chef dashboard và /fnb/meals').toBe(false);
  });

  test('[QA-PERF-01] Page response time', async ({ request }) => {
    const pages = ['/', '/villas', '/dining', '/spa', '/packages', '/auth/login', '/auth/register', '/villas/detail?id=1'];
    const times = [];
    for (let round = 0; round < 3; round++) for (const p of pages) {
      const t0 = Date.now(); const r = await request.get(U(p)); await r.body(); times.push([p, Date.now() - t0]);
    }
    const ms = times.map((x) => x[1]).sort((a, b) => a - b);
    ev(`${times.length} lượt tải: trung vị ${ms[Math.floor(ms.length / 2)]} ms, lớn nhất ${ms[ms.length - 1]} ms`);
    for (const [p, t] of times) expect.soft(t, `${p} chậm`).toBeLessThan(2000);
  });

  test('[QA-ERR-01] Invalid ids show a controlled error page', async ({ request }) => {
    const ids = ['', 'abc', '-1', "1'", '999999'];
    let plain = 0;
    for (const id of ids) {
      const r = await request.get(U('/villas/detail?id=' + encodeURIComponent(id))); const html = await r.text();
      ev(`id="${id}" -> HTTP ${r.status()}`);
      expect.soft(r.status() >= 400 && r.status() < 500, `id="${id}" phải trả 4xx (nhận ${r.status()})`).toBe(true);
      expect.soft(BAD.test(html) || /at (org|com|java)\.\w+/.test(html), `id="${id}" lộ stack trace`).toBe(false);
      if (!/Grand Haven/i.test(html)) plain++;
    }
    if (plain) pending(`${plain}/${ids.length} trang lỗi là trang mặc định của Tomcat, không phải trang lỗi có thương hiệu của site (cần nhóm quyết định có làm trang lỗi riêng không).`);
  });
});
