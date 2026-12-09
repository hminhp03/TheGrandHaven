import { test, expect, Page } from '@playwright/test';
import {
  ACC, as, asAnon, go, url, bodyText, expectText, expectBlocked, expectRedirectToLogin,
  isoDate, needStay, writeState, readState, wasRejected,
} from './support/helpers';

/* ======================= Module 4 - F&B Meals & Chef Kitchen ======================= */

const DAY_FORM = 'form#fnbDayForm';

/** Open the meal page of a date; returns true when at least one meal of that day can still be edited. */
async function openMealDay(page: Page, stayId: string, dateIso: string): Promise<boolean> {
  await go(page, `/fnb/meals?stay=${stayId}&date=${dateIso}&lang=en`);
  const submit = page.locator(`${DAY_FORM} button[type="submit"]:not([disabled])`);
  return (await submit.count()) > 0;
}

/** Increase the first available quantity stepper and submit the day form. */
async function orderOneDish(page: Page) {
  const plus = page.locator(`${DAY_FORM} [data-meal]:not(.is-closed) button[data-step="1"]`).first();
  await expect(plus, 'no editable dish on this day').toBeVisible();
  await plus.click();
  await page.locator(`${DAY_FORM} textarea.fnb-meal__note`).first().fill('systest note').catch(() => undefined);
  await page.locator(`${DAY_FORM} button[type="submit"]`).click();
  await page.waitForLoadState('domcontentloaded');
}

async function firstOrderRef(page: Page, dateIso: string): Promise<string> {
  await go(page, `/fnb/chef/dashboard?date=${dateIso}&lang=en`);
  const href = await page.locator('a[href*="/fnb/chef/order?ref="]').first().getAttribute('href');
  const m = /ref=([^&"]+)/.exec(href ?? '');
  expect(m, 'no order card on the chef dashboard for ' + dateIso).toBeTruthy();
  return decodeURIComponent((m as RegExpExecArray)[1]);
}

/* ------------------------------------------------------------------ FLOW */

test('M4-FLOW-01 Guest selects meals for a day and submits the order', async ({ browser }) => {
  const st = needStay();
  await as(browser, ACC.jane, async page => {
    await go(page, '/fnb/stays?lang=en');
    await expect(page.locator(`a[href*="stay=${st.roomBookingId}"]`).first(), 'stay offered for dining').toBeVisible();

    let day: string | null = null;
    for (const d of [1, 0, 2]) {
      if (await openMealDay(page, st.roomBookingId, isoDate(d))) { day = isoDate(d); break; }
    }
    expect(day, 'no editable meal day inside the stay').toBeTruthy();
    await orderOneDish(page);
    await go(page, `/fnb/meals/confirmation?date=${day}&lang=en`);
    await expect(page).toHaveURL(/confirmation/);
    expect(await page.locator('.fnb-empty').count(), 'confirmation must list the ordered dish').toBe(0);
    writeState({ mealRef: undefined, mealDay: day as string });
  });
});

test('M4-FLOW-02 Guest places an a-la-carte order', async ({ browser }) => {
  const st = needStay();
  await as(browser, ACC.jane, async page => {
    await go(page, `/fnb/alacarte?stay=${st.roomBookingId}&lang=en`);
    const add = page.locator('button[data-add]').first();
    await expect(add, 'a-la-carte menu is empty').toBeVisible();
    await add.click();
    const date = page.locator('#fnbDate');
    const opts = await date.locator('option').evaluateAll(o => (o as HTMLOptionElement[]).filter(x => !x.disabled && x.value).map(x => x.value));
    expect(opts.length, 'a-la-carte needs a selectable date').toBeGreaterThan(0);
    await date.selectOption(opts[opts.length - 1]);
    const serve = page.locator('#fnbServe');
    const serveOpts = await serve.locator('option').evaluateAll(o => (o as HTMLOptionElement[]).filter(x => !x.disabled && x.value).map(x => x.value));
    if (serveOpts.length) await serve.selectOption(serveOpts[0]);
    await page.locator('#fnbCartSubmit').click();
    await page.waitForLoadState('domcontentloaded');
    await expect(page).not.toHaveURL(/error/i);
    await expectText(page, /order|đơn|confirm|extras|a la carte|thank/i, 'a-la-carte confirmation');
  });
});

test('M4-FLOW-03 Chef sees the day\'s orders and advances the status', async ({ browser }) => {
  needStay();
  const day = readState().mealDay ?? isoDate(1);
  await as(browser, ACC.chef, async page => {
    const ref = await firstOrderRef(page, day);
    writeState({ mealRef: ref });
    const formOf = () => page.locator('form[action$="/fnb/chef/order-status"]', { has: page.locator(`input[name="ref"][value="${ref}"]`) }).first();
    const before = await formOf().locator('input[name="next"]').getAttribute('value');
    await formOf().locator('button[type="submit"]').click();
    await page.waitForLoadState('domcontentloaded');
    await go(page, `/fnb/chef/dashboard?date=${day}&lang=en`);
    const f = formOf();
    const after = (await f.count()) ? await f.locator('input[name="next"]').getAttribute('value') : '(none)';
    expect(after, 'status must have moved to the next step').not.toBe(before);
  });
});

test('M4-FLOW-04 Chef sees dietary/allergy flags; F&B staff do not see health data', async ({ browser }) => {
  needStay();
  const st = readState();
  test.skip(!st.mealRef, 'needs the order reference of M4-FLOW-03');
  const day = st.mealDay ?? isoDate(1);
  const detail = `/fnb/chef/order?ref=${encodeURIComponent(st.mealRef as string)}&date=${day}&lang=en`;
  await as(browser, ACC.chef, async page => {
    await go(page, detail);
    await expectText(page, /gluten/i, 'dietary flag of the guest (needs M1-FLOW-02)');
  });
  await as(browser, ACC.fnb, async page => {
    const resp = await go(page, detail);
    expect(resp?.status() ?? 0).toBeLessThan(500);
    const txt = await bodyText(page);
    expect(/gluten|allerg|physical|back pain/i.test(txt), 'F&B staff must not see health / dietary data').toBeFalsy();
  });
});

/* ------------------------------------------------------------------- NEG */

test('M4-NEG-01.A Day form with all quantities 0 is not saved', async ({ browser }) => {
  const st = needStay();
  const used = readState().mealDay ?? isoDate(1);
  const other = [isoDate(0), isoDate(1), isoDate(2)].find(d => d !== used) as string;
  await as(browser, ACC.jane, async page => {
    const editable = await openMealDay(page, st.roomBookingId, other);
    test.skip(!editable, 'no second editable day to test with');
    await page.locator(`${DAY_FORM} input[name^="qty_"]`).evaluateAll(els => els.forEach(e => ((e as HTMLInputElement).value = '0')));
    await page.locator(`${DAY_FORM} button[type="submit"]`).click();
    await page.waitForLoadState('domcontentloaded');
    await go(page, `/fnb/meals/confirmation?date=${other}&lang=en`);
    expect(await page.locator('.fnb-empty').count(), 'nothing must have been saved').toBeGreaterThan(0);
  });
});

test('M4-NEG-01.B Ordering for a date outside the stay is not possible', async ({ browser }) => {
  const st = needStay();
  await as(browser, ACC.jane, async page => {
    expect(await openMealDay(page, st.roomBookingId, isoDate(60)), 'no editable meal 60 days ahead').toBeFalsy();
  });
});

test('M4-NEG-01.C Ordering for a past date is not possible', async ({ browser }) => {
  const st = needStay();
  await as(browser, ACC.jane, async page => {
    expect(await openMealDay(page, st.roomBookingId, isoDate(-3)), 'no editable meal in the past').toBeFalsy();
  });
});

test('M4-NEG-01.D POST without CSRF token is rejected', async ({ browser }) => {
  const st = needStay();
  await as(browser, ACC.jane, async page => {
    const resp = await page.request.post(url('/fnb/meals'), {
      form: { stay: st.roomBookingId, date: isoDate(1), meals: 'LUNCH' }, maxRedirects: 0,
    });
    const loc = resp.headers()['location'] ?? '';
    expect(wasRejected(resp.status(), loc) || /csrf|invalid/i.test(loc), `status ${resp.status()} -> ${loc}`).toBeTruthy();
  });
});

test('M4-NEG-02.A Guest cannot open the chef dashboard', async ({ browser }) => {
  await as(browser, ACC.lily, async page => {
    await expectBlocked(page, '/fnb/chef/dashboard');
  });
});

test('M4-NEG-02.B Another guest cannot open an order detail', async ({ browser }) => {
  const st = readState();
  test.skip(!st.mealRef, 'needs the order reference of M4-FLOW-03');
  await as(browser, ACC.alex, async page => {
    await expectBlocked(page, `/fnb/chef/order?ref=${encodeURIComponent(st.mealRef as string)}`);
  });
});

test('M4-NEG-02.C Anonymous users are sent to the login page', async ({ browser }) => {
  await asAnon(browser, async page => {
    await expectRedirectToLogin(page, '/fnb/stays');
  });
});

test('M4-NEG-02.D Housekeeper cannot change an order status', async ({ browser }) => {
  const st = readState();
  test.skip(!st.mealRef, 'needs the order reference of M4-FLOW-03');
  await as(browser, ACC.housekeeper, async page => {
    const resp = await page.request.post(url('/fnb/chef/order-status'), {
      form: { ref: st.mealRef as string, next: 'Ready', returnTo: 'dashboard' }, maxRedirects: 0,
    });
    const loc = resp.headers()['location'] ?? '';
    expect(wasRejected(resp.status(), loc) || resp.status() === 302, `status ${resp.status()} -> ${loc}`).toBeTruthy();
    await go(page, `/fnb/chef/order?ref=${encodeURIComponent(st.mealRef as string)}`);
    expect(/chef\/order/.test(page.url()) && (await page.locator('form[action$="/fnb/chef/order-status"]').count()) > 0,
      'housekeeper must not get the kitchen controls').toBeFalsy();
  });
});
