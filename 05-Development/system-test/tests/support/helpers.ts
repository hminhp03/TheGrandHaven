import { Browser, BrowserContext, Page, expect, test, Locator } from '@playwright/test';
import * as fs from 'fs';
import * as path from 'path';

/* ------------------------------------------------------------------ config */

export const BASE = (process.env.GH_BASE_URL ?? 'http://localhost:8080/TheGrandHeaven_Old').replace(/\/$/, '');
/** Development password seeded by resort.sql for the demo accounts (see README.md of the project). */
export const PASSWORD = process.env.GH_PASSWORD ?? 'Staff@123';
/** Synthetic 12-digit CCCD used only for the declaration form of the test stay. */
export const TEST_ID_NUMBER = process.env.GH_TEST_ID_NUMBER ?? '079090123456';

export const ACC = {
  lily: 'lily@guest.com',
  alex: 'alex@guest.com',
  jane: 'jane@guest.com',
  reception: 'robert@staff.com',
  housekeeper: 'elena@staff.com',
  chef: 'marco@staff.com',
  fnb: 'nina@staff.com',
  therapist: 'sarah@staff.com',
  admin: 'admin@staff.com',
  maintenance: 'david@staff.com',
} as const;

/** All seeded therapist mailboxes (resort.sql) - used to find who got a session. */
export const THERAPISTS = [
  'sarah', 'mai', 'linh', 'lan', 'huong', 'thao', 'ngoc', 'vy', 'trang', 'ha', 'quan', 'tuan', 'minh',
  'hoa', 'dung', 'phuc', 'nhi', 'khoa', 'yen', 'bao', 'chi', 'duy', 'my', 'son',
].map(n => `${n}@staff.com`);

/* ---------------------------------------------------------------- sessions */

export type Session = { ctx: BrowserContext; page: Page };

export const url = (p: string) => (p.startsWith('http') ? p : BASE + (p.startsWith('/') ? p : '/' + p));

export async function login(page: Page, email: string, password = PASSWORD) {
  await page.goto(url('/auth/login?lang=en'));
  await page.locator('#loginEmail').fill(email);
  await page.locator('#loginPwd').fill(password);
  await Promise.all([
    page.waitForLoadState('domcontentloaded'),
    page.locator('form.login-panel-7926 button[type="submit"]').click(),
  ]);
}

/** Fresh browser context (own cookies) logged in as the given account. */
export async function openAs(browser: Browser, email: string, password = PASSWORD): Promise<Session> {
  const ctx = await browser.newContext({ baseURL: BASE + '/', locale: 'en-US', timezoneId: 'Asia/Ho_Chi_Minh' });
  const page = await ctx.newPage();
  page.on('dialog', d => d.accept().catch(() => undefined));
  await login(page, email, password);
  await expect(page, `login as ${email} failed`).not.toHaveURL(/\/auth\/login/);
  return { ctx, page };
}

/** Anonymous context. */
export async function openAnon(browser: Browser): Promise<Session> {
  const ctx = await browser.newContext({ baseURL: BASE + '/', locale: 'en-US' });
  const page = await ctx.newPage();
  page.on('dialog', d => d.accept().catch(() => undefined));
  return { ctx, page };
}

/** Runs `fn` with a logged-in page and always closes the context. */
export async function as<T>(browser: Browser, email: string, fn: (page: Page, s: Session) => Promise<T>): Promise<T> {
  const s = await openAs(browser, email);
  try {
    return await fn(s.page, s);
  } finally {
    await s.ctx.close();
  }
}

export async function asAnon<T>(browser: Browser, fn: (page: Page) => Promise<T>): Promise<T> {
  const s = await openAnon(browser);
  try {
    return await fn(s.page);
  } finally {
    await s.ctx.close();
  }
}

/* ----------------------------------------------------------------- helpers */

export async function go(page: Page, p: string) {
  return page.goto(url(p), { waitUntil: 'domcontentloaded' });
}

export async function bodyText(page: Page): Promise<string> {
  return (await page.locator('body').innerText()).replace(/\s+/g, ' ');
}

/** Today (resort time zone) as yyyy-mm-dd, shifted by `days`. */
export function isoDate(days = 0): string {
  const d = new Date(Date.now() + days * 86_400_000);
  return new Intl.DateTimeFormat('en-CA', { timeZone: 'Asia/Ho_Chi_Minh', year: 'numeric', month: '2-digit', day: '2-digit' }).format(d);
}

export function uniqueEmail(prefix: string) {
  return `${prefix}.${Date.now().toString(36)}@gh-systest.local`;
}

/** Select the option whose label/value matches `preferred`, else the first non-empty enabled option. */
export async function pick(select: Locator, preferred?: RegExp) {
  const options = await select.locator('option').evaluateAll(els =>
    (els as HTMLOptionElement[]).map(o => ({ value: o.value, label: o.textContent ?? '', disabled: o.disabled || o.hidden })));
  const usable = options.filter(o => o.value && !o.disabled);
  expect(usable.length, 'select has no usable option').toBeGreaterThan(0);
  const hit = (preferred && usable.find(o => preferred.test(o.label) || preferred.test(o.value))) ?? usable[0];
  await select.selectOption(hit.value);
  return hit;
}

/**
 * A page counts as "blocked" for the current user when the server answers 401/403/404 or
 * redirects away from the requested path (login page, dashboard, forbidden page ...).
 */
export async function expectBlocked(page: Page, p: string) {
  const resp = await page.goto(url(p), { waitUntil: 'domcontentloaded' });
  const status = resp?.status() ?? 0;
  const requested = new URL(url(p)).pathname;
  const final = new URL(page.url()).pathname;
  const blocked = status >= 400 || final !== requested || /forbidden|denied/i.test(await bodyText(page));
  expect(blocked, `${p} must be blocked for this user (status ${status}, url ${page.url()})`).toBeTruthy();
}

export async function expectRedirectToLogin(page: Page, p: string) {
  await page.goto(url(p), { waitUntil: 'domcontentloaded' });
  await expect(page, `${p} must redirect anonymous users to login`).toHaveURL(/\/auth\/login/);
}

/** True when a POST was refused (HTTP error, or redirected to login/error/forbidden). */
export function wasRejected(status: number, finalUrl: string) {
  return status >= 400 || /\/auth\/login|forbidden|denied|error/i.test(finalUrl);
}

export async function csrf(page: Page): Promise<string> {
  const v = await page.locator('input[name="_csrf"], input[name="csrfToken"]').first().getAttribute('value');
  expect(v, 'no CSRF hidden field found on the page').toBeTruthy();
  return v as string;
}

/** Expect any of these (case-insensitive) fragments in the page text. */
export async function expectText(page: Page, re: RegExp, what = '') {
  const txt = await bodyText(page);
  expect(re.test(txt), `${what || re} not found in page text: ${txt.slice(0, 300)}`).toBeTruthy();
}

/* --------------------------------------------------------------- state file */

const STATE_FILE = path.resolve('.state', 'state.json');

export type State = {
  bookingId?: string;       // reception booking id (walk-in, checked in)
  roomBookingId?: string;   // "stay" id of the checked-in booking
  villaNumber?: string;
  guestEmail?: string;
  spaSessionId?: string;
  therapistEmail?: string;
  mealRef?: string;
  mealDay?: string;
  checkedOut?: boolean;
  dirtyVillaNumber?: string;
  companionsOk?: boolean;
  registeredEmail?: string;
  registeredPassword?: string;
  deactivatedEmail?: string;
};

export function readState(): State {
  try {
    return JSON.parse(fs.readFileSync(STATE_FILE, 'utf8'));
  } catch {
    return {};
  }
}

export function writeState(patch: Partial<State>) {
  fs.mkdirSync(path.dirname(STATE_FILE), { recursive: true });
  fs.writeFileSync(STATE_FILE, JSON.stringify({ ...readState(), ...patch }, null, 2));
}

/** Skip the current test (reported as Pending) when the stay of M2-FLOW-04 does not exist. */
export function needStay(): Required<Pick<State, 'roomBookingId'>> & State {
  const s = readState();
  test.skip(!s.roomBookingId, 'needs the checked-in stay of M2-FLOW-04 (run 02-m2-booking first)');
  return s as Required<Pick<State, 'roomBookingId'>> & State;
}

/* ----------------------------------------------------------------------- DB */

/**
 * Optional SQL Server access (npm package "mssql"). Needed only for fixtures that the UI cannot
 * provide (e-mail OTP). Configure with GH_DB_HOST, GH_DB_PORT, GH_DB_USER, GH_DB_PASSWORD, GH_DB_NAME.
 */
export function dbConfigured() {
  return !!(process.env.GH_DB_HOST && process.env.GH_DB_USER && process.env.GH_DB_PASSWORD);
}

export async function dbExec(sql: string, params: Record<string, string | number> = {}): Promise<number> {
  // eslint-disable-next-line @typescript-eslint/no-var-requires
  const mssql = require('mssql');
  const pool = await mssql.connect({
    server: process.env.GH_DB_HOST,
    port: Number(process.env.GH_DB_PORT ?? 1433),
    user: process.env.GH_DB_USER,
    password: process.env.GH_DB_PASSWORD,
    database: process.env.GH_DB_NAME ?? 'TheGrandHaven',
    options: { encrypt: false, trustServerCertificate: true },
  });
  try {
    const req = pool.request();
    for (const [k, v] of Object.entries(params)) req.input(k, v);
    const r = await req.query(sql);
    return r.rowsAffected?.[0] ?? 0;
  } finally {
    await pool.close();
  }
}
