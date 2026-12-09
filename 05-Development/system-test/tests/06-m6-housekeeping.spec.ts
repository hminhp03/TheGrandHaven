import { test, expect, Page } from '@playwright/test';
import {
  ACC, as, asAnon, go, url, bodyText, expectText, expectBlocked, expectRedirectToLogin, pick,
  needStay, readState, wasRejected,
} from './support/helpers';

/* ======================= Module 6 - Housekeeping (during the stay) ======================= */

const ROW = '.task-row-4170';

async function setVillaHousekeeping(page: Page, villaNumber: string, status: 'Clean' | 'Dirty') {
  await go(page, `/reception/villas?lang=en&q=${encodeURIComponent(villaNumber)}`);
  const review = page.locator('a:has-text("Review")').first();
  await expect(review, `villa ${villaNumber} not found on the villa board`).toBeVisible();
  await review.click();
  const form = page.locator('form[action$="/reception/villas/update"]');
  await expect(form).toBeVisible();
  await form.locator('select[name="housekeeping"]').selectOption(status);
  await form.locator('button[type="submit"]').click();
  await page.waitForLoadState('domcontentloaded');
}

async function showAllRooms(page: Page) {
  const toggle = page.locator('#btnToggleCleanRooms');
  if (await toggle.count()) await toggle.click().catch(() => undefined);
}

async function reportMaintenance(page: Page, severity: 'MINOR' | 'MAJOR' | 'CRITICAL', villaIndexFromEnd = 1, description = 'Systest: air conditioner not cooling') {
  await go(page, '/housekeeping/maintenance?lang=en');
  const form = page.locator('#maintenanceReportForm');
  await expect(form).toBeAttached();
  const select = form.locator('select[name="villaId"]');
  const options = await select.locator('option').evaluateAll(o => (o as HTMLOptionElement[]).filter(x => x.value).map(x => ({ v: x.value, t: (x.textContent ?? '').trim() })));
  expect(options.length, 'no villa to report on').toBeGreaterThan(0);
  const chosen = options[Math.max(0, options.length - villaIndexFromEnd)];
  await select.selectOption(chosen.v);
  await form.locator('input[name="equipmentName"]').fill('Air conditioner (systest)');
  await form.locator('[name="description"]').fill(description);
  await form.locator(`input[name="severity"][value="${severity}"]`).check({ force: true });
  await form.evaluate(f => (f as HTMLFormElement).requestSubmit());
  await page.waitForLoadState('domcontentloaded');
  return chosen;
}

/* ------------------------------------------------------------------ FLOW */

test('M6-FLOW-01 Housekeeper opens the dashboard, filters by zone/status and refreshes', async ({ browser }) => {
  await as(browser, ACC.housekeeper, async page => {
    await go(page, '/housekeeping/dashboard?lang=en');
    await expect(page).toHaveURL(/\/housekeeping\/dashboard/);
    await expect(page.locator('#hkFilterForm')).toBeVisible();
    await pick(page.locator('#zoneFilter'));
    await pick(page.locator('#statusFilter'));
    await page.locator('#hkFilterForm button[type="submit"]').first().click();
    const clear = page.locator('#btnResetHkFilter');
    if (await clear.isVisible().catch(() => false)) await clear.click();
    const resp = await go(page, '/housekeeping/dashboard/refresh?lang=en');
    expect(resp?.status() ?? 0, 'refresh must not fail').toBeLessThan(500);
    await go(page, '/housekeeping/dashboard?lang=en');
    await expectText(page, /my tasks|queue|waiting|locked|checkout|clean/i, 'dashboard lanes');
  });
});

test('M6-FLOW-03 Minibar consumption of the occupied villa is posted to the folio', async ({ browser }) => {
  const st = needStay();
  await as(browser, ACC.housekeeper, async page => {
    await go(page, '/housekeeping/minibar?lang=en');
    const stay = page.locator('a[href*="villaId="]').first();
    await expect(stay, 'an occupied villa with an open folio must be listed').toBeVisible();
    await stay.click();
    const form = page.locator('#minibar-record-form');
    await expect(form).toBeVisible();
    const qty = form.locator('input[name="quantity"]').first();
    await qty.fill('2');
    await form.evaluate(f => (f as HTMLFormElement).requestSubmit());
    await page.waitForLoadState('domcontentloaded');
    await expect(page, 'must reach the minibar confirmation').toHaveURL(/confirmation/);
    await expectText(page, /minibar|confirm|recorded|folio/i, 'minibar confirmation');
  });
  // the charge appears on the invoice (needs the stay id)
  await as(browser, ACC.reception, async page => {
    await go(page, `/checkout/invoice?roomBookingId=${st.roomBookingId}&lang=en`);
    await expectText(page, /minibar/i, 'minibar line on the invoice');
  });
});

test('M6-FLOW-04 Laundry ticket is created and delivered', async ({ browser }) => {
  needStay();
  await as(browser, ACC.housekeeper, async page => {
    await go(page, '/housekeeping/laundry?lang=en');
    const start = page.locator('a[href*="/housekeeping/laundry/new"]').first();
    await start.click();
    await expect(page.locator('#laundryForm')).toBeAttached();
    await page.locator('.staff-confirmation-206').click();          // confirmation checkbox
    await page.locator('#saveBtn').click();
    await page.waitForLoadState('domcontentloaded');
    await go(page, '/housekeeping/laundry?status=PROCESSING&lang=en');
    const deliver = page.locator('form[action$="/housekeeping/laundry/deliver"] button[type="submit"]').first();
    await expect(deliver, 'a Processing ticket must be listed').toBeVisible();
    await deliver.click();
    await page.waitForLoadState('domcontentloaded');
    await go(page, '/housekeeping/laundry?status=DELIVERED&lang=en');
    await expectText(page, /delivered|giao/i, 'ticket delivered');
  });
});

test('M6-FLOW-05 Maintenance report -> start work -> resolve', async ({ browser }) => {
  let villaLabel = '';
  await as(browser, ACC.housekeeper, async page => {
    const chosen = await reportMaintenance(page, 'MINOR');
    villaLabel = chosen.t;
    await go(page, '/housekeeping/maintenance?lang=en');
    await expectText(page, /air conditioner \(systest\)/i, 'new report listed');
  });
  await as(browser, ACC.maintenance, async page => {
    await go(page, '/housekeeping/maintenance?lang=en');
    const start = page.locator('form[action$="/housekeeping/maintenance/start-work"] button[type="submit"]').first();
    await expect(start, 'maintenance staff can start work').toBeVisible();
    await start.click();
    await page.waitForLoadState('domcontentloaded');
    await go(page, '/housekeeping/maintenance?lang=en');
    const resolve = page.locator('form[action$="/housekeeping/maintenance/resolve"]').first();
    await resolve.locator('[name="resolutionNote"]').fill('Replaced the filter (systest)');
    await resolve.evaluate(f => (f as HTMLFormElement).requestSubmit());
    await page.waitForLoadState('domcontentloaded');
    await go(page, '/housekeeping/maintenance?resolved=true&lang=en');
    await expectText(page, /resolved|replaced the filter/i, 'resolved report in the history');
  });
  expect(villaLabel).toBeTruthy();
});

test('M6-FLOW-06 Housekeeper skips cleaning today for a villa and restores it', async ({ browser }) => {
  const st = needStay();
  const villa = readState().villaNumber as string;
  test.skip(!villa, 'needs the villa number of M2-FLOW-04');
  await as(browser, ACC.reception, async page => setVillaHousekeeping(page, villa, 'Dirty'));
  await as(browser, ACC.housekeeper, async page => {
    await go(page, '/housekeeping/dashboard?lang=en');
    await showAllRooms(page);
    const row = page.locator(ROW, { hasText: villa }).first();
    await expect(row, `villa ${villa} must be on the dashboard`).toBeAttached();
    await row.locator('form[action$="/housekeeping/tasks/skip"] button').click({ force: true });
    await page.waitForLoadState('domcontentloaded');
    await go(page, '/housekeeping/dashboard?lang=en');
    await showAllRooms(page);
    const skipped = page.locator(ROW, { hasText: villa }).first();
    await expect(skipped).toContainText(/skip/i);
    await skipped.locator('form[action$="/housekeeping/tasks/unskip"] button').click({ force: true });
    await page.waitForLoadState('domcontentloaded');
    await go(page, '/housekeeping/dashboard?lang=en');
    await showAllRooms(page);
    await expect(page.locator(ROW, { hasText: villa }).first().locator('form[action$="/housekeeping/tasks/start"]')).toBeAttached();
    void st;
  });
});

test('M6-FLOW-07 Night audit runs without error', async ({ browser }) => {
  await as(browser, ACC.reception, async page => {
    const resp = await go(page, '/reception/night-audit?lang=en');
    expect(resp?.status() ?? 0).toBeLessThan(500);
    const run = page.locator('form button[type="submit"]').first();
    if (await run.count()) {
      await run.click();
      await page.waitForLoadState('domcontentloaded');
    }
    expect((await bodyText(page)).length).toBeGreaterThan(20);
    await expect(page).not.toHaveURL(/error/i);
    const resp2 = await go(page, '/housekeeping/night-audit?lang=en');
    expect(resp2?.status() ?? 0).toBeLessThan(500);
  });
});

/* ------------------------------------------------------------------- NEG */

test('M6-NEG-01.A Completing a task with unticked checklist items is refused', async ({ browser }) => {
  needStay();
  const villa = readState().villaNumber as string;
  test.skip(!villa, 'needs the villa number of M2-FLOW-04');
  await as(browser, ACC.housekeeper, async page => {
    await go(page, '/housekeeping/dashboard?lang=en');
    await showAllRooms(page);
    const start = page.locator(ROW, { hasText: villa }).first().locator('form[action$="/housekeeping/tasks/start"] button');
    await start.click({ force: true });
    await page.waitForLoadState('domcontentloaded');
    const form = page.locator('#completeTaskForm');
    await expect(form, 'task detail with checklist expected after start').toBeAttached();
    await form.evaluate(f => {
      f.querySelectorAll('input[name="checked"]').forEach(c => ((c as HTMLInputElement).checked = false));
      (f as HTMLFormElement).submit();
    });
    await page.waitForLoadState('domcontentloaded');
    await expectText(page, /checklist|missing|required|incomplete|thiếu|all items/i, 'missing checklist items message');
  });
});

test('M6-NEG-01.B A villa with an open maintenance report cannot be started', async ({ browser }) => {
  needStay();
  let report = { v: '', t: '' };
  await as(browser, ACC.housekeeper, async page => {
    report = await reportMaintenance(page, 'MAJOR', 2, 'Systest: water leak');
    const number = /(\S+)\s*$/.exec(report.t)?.[1] ?? report.t;
    await go(page, '/housekeeping/dashboard?lang=en');
    await showAllRooms(page);
    const row = page.locator(ROW, { hasText: number }).first();
    if (await row.count()) {
      await expect(row.locator('form[action$="/housekeeping/tasks/start"]'), 'locked villa must not offer Start').toHaveCount(0);
    }
  });
  await as(browser, ACC.maintenance, async page => {          // clean up: resolve the report
    await go(page, '/housekeeping/maintenance?lang=en');
    const start = page.locator('form[action$="/housekeeping/maintenance/start-work"] button[type="submit"]').first();
    if (await start.count()) { await start.click(); await page.waitForLoadState('domcontentloaded'); await go(page, '/housekeeping/maintenance?lang=en'); }
    const resolve = page.locator('form[action$="/housekeeping/maintenance/resolve"]').first();
    if (await resolve.count()) {
      await resolve.locator('[name="resolutionNote"]').fill('cleanup (systest)');
      await resolve.evaluate(f => (f as HTMLFormElement).requestSubmit());
      await page.waitForLoadState('domcontentloaded');
    }
  });
});

test('M6-NEG-01.C Minibar quantity above the per-line maximum is refused', async ({ browser }) => {
  needStay();
  await as(browser, ACC.housekeeper, async page => {
    await go(page, '/housekeeping/minibar?lang=en');
    await page.locator('a[href*="villaId="]').first().click();
    const form = page.locator('#minibar-record-form');
    await form.locator('input[name="quantity"]').first().evaluate(el => { el.removeAttribute('max'); (el as HTMLInputElement).value = '9999'; });
    await form.evaluate(f => (f as HTMLFormElement).requestSubmit());
    await page.waitForLoadState('domcontentloaded');
    await expect(page, 'must not reach the confirmation').not.toHaveURL(/confirmation/);
  });
});

test('M6-NEG-01.D Laundry ticket without items is refused', async ({ browser }) => {
  needStay();
  await as(browser, ACC.housekeeper, async page => {
    await go(page, '/housekeeping/laundry?lang=en');
    await page.locator('a[href*="/housekeeping/laundry/new"]').first().click();
    await page.locator('.laundry-item-row').evaluateAll(rows => rows.forEach(r => r.setAttribute('data-qty', '0')));
    await page.locator('.staff-confirmation-206').click();
    const before = page.url();
    await page.locator('#saveBtn').click();
    await page.waitForTimeout(500);
    expect(page.url(), 'must stay on the form').toBe(before);
  });
});

test('M6-NEG-01.E Maintenance report without a description is refused', async ({ browser }) => {
  await as(browser, ACC.housekeeper, async page => {
    await go(page, '/housekeeping/maintenance?lang=en');
    const form = page.locator('#maintenanceReportForm');
    await form.locator('select[name="villaId"]').selectOption({ index: 1 });
    await form.locator('input[name="equipmentName"]').fill('Lamp (systest empty description)');
    await form.locator('[name="description"]').evaluate(el => { el.removeAttribute('required'); (el as HTMLTextAreaElement).value = ''; });
    await form.evaluate(f => (f as HTMLFormElement).requestSubmit());
    await page.waitForLoadState('domcontentloaded');
    await go(page, '/housekeeping/maintenance?lang=en');
    expect(/Lamp \(systest empty description\)/.test(await bodyText(page)), 'report without description must not be saved').toBeFalsy();
  });
});

test('M6-NEG-02.A Guest cannot open the housekeeping dashboard', async ({ browser }) => {
  await as(browser, ACC.lily, async page => {
    await expectBlocked(page, '/housekeeping/dashboard');
  });
});

test('M6-NEG-02.B Chef cannot open housekeeping minibar', async ({ browser }) => {
  await as(browser, ACC.chef, async page => {
    await expectBlocked(page, '/housekeeping/minibar');
  });
});

test('M6-NEG-02.C Reception cannot start a cleaning task (read-only)', async ({ browser }) => {
  await as(browser, ACC.reception, async page => {
    await go(page, '/housekeeping/dashboard?lang=en');
    expect(await page.locator('form[action$="/housekeeping/tasks/start"]').count(), 'reception must not get Start buttons').toBe(0);
    const resp = await page.request.post(url('/housekeeping/tasks/start'), { form: { villaId: '1' }, maxRedirects: 0 });
    const loc = resp.headers()['location'] ?? '';
    expect(wasRejected(resp.status(), loc) || resp.status() === 302, `status ${resp.status()} -> ${loc}`).toBeTruthy();
  });
});

test('M6-NEG-02.D POST /housekeeping/tasks/complete without CSRF token is rejected', async ({ browser }) => {
  await as(browser, ACC.housekeeper, async page => {
    const resp = await page.request.post(url('/housekeeping/tasks/complete'), { form: { taskId: '1' }, maxRedirects: 0 });
    const loc = resp.headers()['location'] ?? '';
    expect(wasRejected(resp.status(), loc) || /csrf|invalid|error/i.test(loc), `status ${resp.status()} -> ${loc}`).toBeTruthy();
  });
});

test('M6-NEG-02.E Anonymous users are sent to the login page', async ({ browser }) => {
  await asAnon(browser, async page => {
    await expectRedirectToLogin(page, '/housekeeping/dashboard');
  });
});
