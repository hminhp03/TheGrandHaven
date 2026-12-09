import { test, expect } from '@playwright/test';
import {
  ACC, as, go, url, bodyText, expectText, expectBlocked, needStay, readState, writeState, wasRejected,
} from './support/helpers';

/* ======================= Module 5 - Checkout, Invoice, Payment & Review ======================= */

const invoiceUrl = (id: string) => `/checkout/invoice?roomBookingId=${id}&lang=en`;

test('M5-FLOW-01 Reception looks up the invoice and sees all folio lines', async ({ browser }) => {
  const st = needStay();
  await as(browser, ACC.reception, async page => {
    await go(page, '/checkout/invoice?lang=en');
    await page.locator('#roomBookingId').fill(st.roomBookingId);
    await page.getByRole('button', { name: /tra cứu|look ?up|search/i }).click();
    await expect(page).toHaveURL(/checkout\/invoice/);
    await expectText(page, /room|phòng|villa/i, 'room charge');
    await expectText(page, /tax|thuế|total|tổng|balance|số dư/i, 'totals');
    await expect(page.locator('form[action$="/checkout/invoice"] input[name="action"][value="adjust"]'), 'adjustment form available').toBeAttached();
  });
});

test('M5-FLOW-02 Reception adjusts a line and confirms the invoice with the guest', async ({ browser }) => {
  const st = needStay();
  await as(browser, ACC.reception, async page => {
    await go(page, invoiceUrl(st.roomBookingId));
    const adjust = page.locator('form:has(input[name="action"][value="adjust"])');
    const options = await adjust.locator('select[name="lineItemId"] option').evaluateAll(o =>
      (o as HTMLOptionElement[]).map(x => ({ v: x.value, t: x.textContent ?? '' })));
    expect(options.length, 'invoice has line items').toBeGreaterThan(0);
    const parsed = options.map(o => ({ v: o.v, amount: Number((o.t.split('—').pop() ?? '0').replace(/[^0-9.]/g, '')) }));
    const biggest = parsed.sort((a, b) => b.amount - a.amount)[0];
    await adjust.locator('select[name="lineItemId"]').selectOption(biggest.v);
    await adjust.locator('input[name="adjustedAmount"]').fill(String(Math.max(0, biggest.amount - 1)));
    await adjust.locator('button[type="submit"]').click();
    await page.waitForLoadState('domcontentloaded');

    await go(page, invoiceUrl(st.roomBookingId));
    const finalize = page.locator('form:has(input[name="action"][value="finalize"]) button[type="submit"]');
    if (await finalize.count()) {
      await finalize.click();
      await page.waitForLoadState('domcontentloaded');
    }
    await go(page, invoiceUrl(st.roomBookingId));
    await expect(page.locator('form:has(input[name="action"][value="finalize"])'), 'invoice must now be confirmed').toHaveCount(0);
  });
});

test('M5-FLOW-03 Reception settles the invoice and completes the checkout', async ({ browser }) => {
  const st = needStay();
  const villa = readState().villaNumber;
  await as(browser, ACC.reception, async page => {
    await go(page, invoiceUrl(st.roomBookingId));
    const done = page.locator('form[action$="/checkout/payment"]:has(input[name="paymentMethod"][value="NO_PAYMENT_REQUIRED"]) button[type="submit"]');
    test.skip(!(await done.count()), 'balance due > 0: needs a configured payment gateway (VNPay / VietQR) - settle manually, then re-run from M5-FLOW-04');
    await done.click();
    await page.waitForLoadState('domcontentloaded');
    await go(page, invoiceUrl(st.roomBookingId));
    await expectText(page, /paid|đã thanh toán|checked.out|trả phòng/i, 'folio paid / stay checked out');
    writeState({ checkedOut: true, dirtyVillaNumber: villa });
    if (villa) {
      await go(page, `/reception/villas?lang=en&q=${encodeURIComponent(villa)}`);
      await expectText(page, /dirty|vacant/i, 'villa Dirty / Vacant after checkout');
    }
  });
});

test('M5-FLOW-04 Guest submits a review after checkout; a second review is refused', async ({ browser }) => {
  const st = readState();
  test.skip(!st.checkedOut || !st.bookingId, 'needs the checkout of M5-FLOW-03');
  await as(browser, ACC.jane, async page => {
    await go(page, `/checkout/review?bookingId=${st.bookingId}&lang=en`);
    await page.locator('#bookingId').fill(st.bookingId as string);
    await page.locator('#starRating').evaluate(el => ((el as HTMLInputElement).value = '5'));
    await page.locator('#reviewText').fill('Wonderful stay, thank you (systest)');
    await page.locator('form[action$="/checkout/review"] button[type="submit"]').click();
    await page.waitForLoadState('domcontentloaded');
    await expectText(page, /thank|cảm ơn|submitted|đã gửi|success/i, 'review accepted');

    await go(page, `/checkout/review?bookingId=${st.bookingId}&lang=en`);
    await page.locator('#bookingId').fill(st.bookingId as string);
    await page.locator('#starRating').evaluate(el => ((el as HTMLInputElement).value = '4'));
    await page.locator('#reviewText').fill('Second review (systest)');
    await page.locator('form[action$="/checkout/review"] button[type="submit"]').click();
    await page.waitForLoadState('domcontentloaded');
    await expectText(page, /already|đã đánh giá|đã gửi|once|duplicate/i, 'second review refused');
  });
});

test('M5-FLOW-05 Admin filters the revenue dashboard and opens the monthly report', async ({ browser }) => {
  await as(browser, ACC.admin, async page => {
    await go(page, '/admin/analytics/revenue?lang=en');
    const form = page.locator('form[action$="/admin/analytics/revenue"]');
    await form.locator('input[name="start"]').fill(new Date().getFullYear() + '-01-01');
    await form.locator('input[name="end"]').fill(new Date().getFullYear() + '-12-31');
    await form.locator('button[type="submit"]').click();
    await expect(page).toHaveURL(/analytics\/revenue/);
    expect((await page.locator('body').innerText()).length).toBeGreaterThan(100);

    await go(page, '/checkout/report?lang=en');
    const rep = page.locator('form[action$="/admin/export-report"]');
    await expect(rep).toBeVisible();
    await rep.locator('button[type="submit"]').click();
    await page.waitForLoadState('domcontentloaded');
    const resp = await go(page, '/checkout/report?lang=en');
    expect(resp?.status() ?? 0).toBeLessThan(500);
  });
});

test('M5-NEG-01.A Non-existent room booking id shows a not-found message', async ({ browser }) => {
  await as(browser, ACC.reception, async page => {
    await go(page, '/checkout/invoice?roomBookingId=99999999&lang=en');
    await expectText(page, /không tìm thấy|not found|không tồn tại|invalid|no invoice/i, 'not-found message');
  });
});

test('M5-NEG-01.B Guest cannot open the invoice desk', async ({ browser }) => {
  await as(browser, ACC.lily, async page => {
    await expectBlocked(page, '/checkout/invoice');
  });
});

test('M5-NEG-01.C POST /checkout/payment without CSRF token is rejected', async ({ browser }) => {
  const st = needStay();
  await as(browser, ACC.reception, async page => {
    const resp = await page.request.post(url('/checkout/payment'), {
      form: { roomBookingId: st.roomBookingId, folioId: '1', amount: '0', paymentMethod: 'NO_PAYMENT_REQUIRED' }, maxRedirects: 0,
    });
    const loc = resp.headers()['location'] ?? '';
    expect(wasRejected(resp.status(), loc) || /csrf|invalid|error/i.test(loc), `status ${resp.status()} -> ${loc}`).toBeTruthy();
  });
});

test('M5-NEG-01.D A negative adjusted amount is refused', async ({ browser }) => {
  const st = needStay();
  await as(browser, ACC.reception, async page => {
    await go(page, invoiceUrl(st.roomBookingId));
    const adjust = page.locator('form:has(input[name="action"][value="adjust"])');
    test.skip(!(await adjust.count()), 'no adjustment form (invoice already settled)');
    await adjust.locator('input[name="adjustedAmount"]').evaluate(el => { el.removeAttribute('min'); (el as HTMLInputElement).value = '-5'; });
    await adjust.evaluate(f => (f as HTMLFormElement).requestSubmit());
    await page.waitForLoadState('domcontentloaded');
    await expectText(page, /invalid|không hợp lệ|negative|âm|must|phải|error/i, 'negative amount refused');
  });
});

test('M5-NEG-01.E A guest cannot review a booking that is not theirs', async ({ browser }) => {
  const st = readState();
  test.skip(!st.bookingId, 'needs the booking of M2-FLOW-03');
  await as(browser, ACC.alex, async page => {
    await go(page, `/checkout/review?bookingId=${st.bookingId}&lang=en`);
    const form = page.locator('form[action$="/checkout/review"]');
    if (await form.count()) {
      await page.locator('#bookingId').fill(st.bookingId as string);
      await page.locator('#starRating').evaluate(el => ((el as HTMLInputElement).value = '1'));
      await page.locator('#reviewText').fill('Not my booking (systest)');
      await form.locator('button[type="submit"]').click();
      await page.waitForLoadState('domcontentloaded');
    }
    const txt = await bodyText(page);
    expect(/thank|cảm ơn|submitted|success/i.test(txt) && !/not|không|denied|invalid|error/i.test(txt), 'review of a foreign booking must be refused').toBeFalsy();
  });
});
