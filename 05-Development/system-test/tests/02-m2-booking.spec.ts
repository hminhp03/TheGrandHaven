import { test, expect, Page } from '@playwright/test';
import {
  ACC, as, asAnon, openAs, go, url, bodyText, expectText, pick, isoDate, uniqueEmail,
  TEST_ID_NUMBER, writeState, readState, wasRejected,
} from './support/helpers';

/* ================= Module 2 - Booking, Reception & Villa Status ================= */

/** Fill the booking summary form (booker + one guest) and submit it. */
async function fillSummary(page: Page, email: string, acceptTerms = true) {
  await pick(page.locator('select[name="title"]'), /mr|ms|mrs/i);
  await page.locator('input[name="firstName"]').fill('Sys');
  await page.locator('input[name="surname"]').fill('Booker');
  await page.locator('input[name="phone"]').fill('0912345678');
  await page.locator('input[name="email"]').evaluate(el => ((el as HTMLInputElement).type = 'text'));
  await page.locator('input[name="email"]').fill(email);
  const guestFirst = page.locator('input[name^="guestFirst_"]');
  for (let i = 0; i < await guestFirst.count(); i++) {
    await guestFirst.nth(i).fill('Guest' + i);
    await page.locator('input[name^="guestSurname_"]').nth(i).fill('Test');
    const title = page.locator('select[name^="guestTitle_"]').nth(i);
    if (await title.count()) await pick(title, /mr|ms|mrs/i);
  }
  if (acceptTerms) await page.locator('input[name="acceptTerms"]').check();
}

function roomsUrl(checkIn: string, checkOut: string) {
  return `/booking/rooms?checkIn=${checkIn}&checkOut=${checkOut}&roomGuests=1&roomChildren=0&lang=en`;
}

/** Opens the reception arrivals page with the check-in drawer of one booking. */
async function openDrawer(page: Page, bookingId: string) {
  await go(page, `/reception/arrivals?open=${bookingId}&lang=en#checkin`);
  await expect(page.locator('#checkin')).toBeVisible();
}

/** Create a walk-in booking (Cash) for the given guest e-mail and return its booking id. */
async function createWalkIn(page: Page, guestEmail: string, names: string[]): Promise<string> {
  await go(page, '/reception/arrivals?walkin=1&lang=en');
  const dialog = page.locator('dialog');
  await expect(dialog).toBeVisible();
  await dialog.locator('input[name="guestEmail"]').fill(guestEmail);
  await pick(dialog.locator('#walkVillaCategory'));
  await pick(dialog.locator('#walkPackage'));
  await dialog.locator('#walkNights').fill('2');
  await dialog.locator('#walkGuestNames').fill(names.join('\n'));
  await dialog.locator('select[name="paymentMethod"]').selectOption({ label: 'Cash' });
  await dialog.locator('button[type="submit"]').click();
  await page.waitForLoadState('domcontentloaded');
  const m = /open=(\d+)/.exec(page.url());
  if (m) return m[1];
  const href = await page.locator('a[href*="open="]').first().getAttribute('href');
  const mm = /open=(\d+)/.exec(href ?? '');
  expect(mm, `walk-in created but no booking link found (url ${page.url()})`).toBeTruthy();
  return (mm as RegExpExecArray)[1];
}

/* ------------------------------------------------------------------ FLOW */

test('M2-FLOW-01 Visitor browses packages and the villa catalogue', async ({ browser }) => {
  await asAnon(browser, async page => {
    await go(page, '/packages?lang=en');
    const pkg = page.locator('a[href*="/packages/detail"]').first();
    await expect(pkg, 'package list is empty').toBeVisible();
    await pkg.click();
    await expect(page).toHaveURL(/\/packages\/detail/);
    await expectText(page, /book|check availability|price|night/i, 'package detail content');

    await go(page, '/villas?lang=en');
    const villa = page.locator('a[href*="/villas/detail"]').first();
    await expect(villa, 'villa catalogue is empty').toBeVisible();
    await villa.click();
    await expect(page).toHaveURL(/\/villas\/detail/);
    await expectText(page, /book|check availability|guests|bedroom/i, 'villa detail content');
  });
});

test('M2-FLOW-02 Guest searches, selects a room, reaches payment; pending booking can be cancelled', async ({ browser }) => {
  await as(browser, ACC.lily, async page => {
    await go(page, '/booking/new?lang=en');
    await expect(page.locator('#stayForm')).toBeAttached();

    await go(page, roomsUrl(isoDate(40), isoDate(42)));
    const choose = page.locator('a[href*="/booking/summary"], a[href*="/booking/rooms"][href*="room="]').first();
    await expect(choose, 'no available room for the searched dates').toBeVisible();
    await choose.click();
    if (!/\/booking\/summary/.test(page.url())) {
      await page.locator('a[href*="/booking/summary"]').first().click();
    }
    await expect(page).toHaveURL(/\/booking\/summary/);

    await fillSummary(page, ACC.lily);
    await page.locator('#confirmForm button[type="submit"]').click();
    await expect(page).toHaveURL(/\/booking\/payment/);
    await expectText(page, /held for|minutes/i, 'hold countdown');
    await expect(page.locator('input[name="option"][value="DEPOSIT"]')).toBeAttached();
    await expect(page.locator('input[name="option"][value="FULL"]')).toBeAttached();
    await page.locator('input[name="method"][value="BANK_TRANSFER"]').check({ force: true });
    await expectText(page, /transfer/i, 'bank-transfer instructions');

    await go(page, '/my-bookings?lang=en');
    const cancelBtn = page.locator('button[data-cancel]').first();
    await expect(cancelBtn, 'pending booking should be cancellable').toBeVisible();
    await cancelBtn.click();
    await expect(page.locator('#mbCancelDialog')).toBeVisible();
    await page.locator('#mbCancelAck').check({ force: true });
    // real key events so the page script enables the submit button
    await page.locator('#mbCancelEmail').pressSequentially(ACC.lily, { delay: 10 });
    const submit = page.locator('#mbCancelSubmit');
    await expect(submit, 'submit enabled after acknowledging and typing the e-mail').toBeEnabled();
    await submit.click();
    await page.waitForLoadState('domcontentloaded');
    await go(page, '/my-bookings?lang=en');
    await expectText(page, /cancel/i, 'cancelled status');
  });
});

test('M2-FLOW-03 Reception creates a walk-in booking paid in cash', async ({ browser }) => {
  await as(browser, ACC.reception, async page => {
    const id = await createWalkIn(page, ACC.jane, ['Jane Guest', 'Tom Companion']);
    writeState({ bookingId: id, guestEmail: ACC.jane, roomBookingId: undefined, villaNumber: undefined });
    await openDrawer(page, id);
    await expectText(page, /Jane/i, 'walk-in guest in the drawer');
  });
});

test('M2-FLOW-04 Reception declares all guests, assigns a clean villa and checks in', async ({ browser }) => {
  const st = readState();
  test.skip(!st.bookingId, 'needs M2-FLOW-03');
  const bookingId = st.bookingId as string;

  await as(browser, ACC.reception, async page => {
    await openDrawer(page, bookingId);
    for (let i = 0; i < 6; i++) {
      const form = page.locator('form.rc-decl-form').first();
      if (!(await form.count()) || !(await form.isVisible())) break;
      await form.locator('input[name="dateOfBirth"]').fill('1990-05-20');
      await pick(form.locator('select[name="gender"]'));
      await form.locator('select[name="nationalityCode"]').selectOption('VN');
      await form.locator('select[name="idType"]').selectOption('CCCD');
      const unique = (Number(TEST_ID_NUMBER.slice(-6)) + Date.now() % 1000 + i * 7).toString().padStart(6, '0').slice(-6);
      await form.locator('input[name="idNumber"]').fill(TEST_ID_NUMBER.slice(0, 6) + unique);
      await form.locator('select[name="issuingCountryCode"]').selectOption('VN');
      await form.locator('button.rc-btn-dark[type="submit"]').click();
      await page.waitForLoadState('domcontentloaded');
      await go(page, `/reception/arrivals?open=${bookingId}&lang=en#checkin`);
    }
    await expect(page.locator('form.rc-decl-form'), 'all guests must be declared').toHaveCount(0);

    const pay = page.getByRole('button', { name: /confirm payment received|collect balance/i }).first();
    if (await pay.isVisible().catch(() => false)) {
      await pay.click();
      await openDrawer(page, bookingId);
    }

    const checked = page.locator('input[name="villaId"]:checked');
    if (!(await checked.count())) await page.locator('input[name="villaId"]:not([disabled])').first().check({ force: true });
    const villaNumber = (await page.locator('#assignNumber').innerText()).trim();
    await page.locator('#assignButton').click();
    await page.waitForLoadState('domcontentloaded');
    await go(page, `/reception/arrivals?group=checked&lang=en`);
    await expectText(page, /Jane/i, 'guest now under "Checked in"');
    writeState({ villaNumber });
  });

  // the guest side: find the stay id used by every later module
  await as(browser, ACC.jane, async page => {
    await go(page, '/itinerary?lang=en');
    const hrefs = await page.locator('a[href*="stay="]').evaluateAll(a => a.map(x => (x as HTMLAnchorElement).href));
    const ids = hrefs.map(h => Number(/stay=(\d+)/.exec(h)?.[1])).filter(n => n > 0);
    expect(ids.length, 'the checked-in stay must show in the itinerary').toBeGreaterThan(0);
    writeState({ roomBookingId: String(Math.max(...ids)) });
  });
});

test('M2-FLOW-05 Checked-in guest sees the stay in My Bookings and Itinerary', async ({ browser }) => {
  const st = readState();
  test.skip(!st.roomBookingId, 'needs M2-FLOW-04');
  await as(browser, ACC.jane, async page => {
    await go(page, '/my-bookings?lang=en');
    await expectText(page, /checked.in/i, 'status Checked-In');
    await go(page, `/itinerary?stay=${st.roomBookingId}&lang=en`);
    await expect(page).toHaveURL(/itinerary/);
    await expectText(page, /spa|dining|meal|itinerary/i, 'itinerary sections');
  });
});

test('M2-FLOW-06 Reception filters the villa board and changes housekeeping status', async ({ browser }) => {
  await as(browser, ACC.reception, async page => {
    await go(page, '/reception/villas?lang=en');
    await pick(page.locator('select[name="hk"]'), /clean/i);
    await page.locator('form[action$="/reception/villas"] button[type="submit"]').first().click();
    await expect(page).toHaveURL(/hk=/);

    await go(page, '/reception/villas?lang=en&fd=Vacant');
    const review = page.locator('a:has-text("Review")').first();
    await expect(review, 'needs a vacant villa on the board').toBeVisible();
    await review.click();
    const form = page.locator('form[action$="/reception/villas/update"]');
    await expect(form).toBeVisible();
    await form.locator('select[name="housekeeping"]').selectOption('Dirty');
    await form.locator('button[type="submit"]').click();
    await page.waitForLoadState('domcontentloaded');
    await expectText(page, /dirty/i, 'housekeeping Dirty');
    const again = page.locator('form[action$="/reception/villas/update"]');
    if (await again.count()) {
      await again.locator('select[name="housekeeping"]').selectOption('Clean');
      await again.locator('button[type="submit"]').click();
      await page.waitForLoadState('domcontentloaded');
      await expectText(page, /clean/i, 'housekeeping Clean again');
    }
  });
});

/* ------------------------------------------------------------------- NEG */

test('M2-NEG-01.A Departure on/before arrival is refused', async ({ browser }) => {
  await as(browser, ACC.lily, async page => {
    await go(page, roomsUrl(isoDate(40), isoDate(40)));
    await expect(page.locator('a[href*="/booking/summary"]'), 'no room may be offered').toHaveCount(0);
  });
});

test('M2-NEG-01.B Arrival in the past is refused', async ({ browser }) => {
  await as(browser, ACC.lily, async page => {
    await go(page, roomsUrl(isoDate(-10), isoDate(-8)));
    await expect(page.locator('a[href*="/booking/summary"]'), 'no room may be offered').toHaveCount(0);
  });
});

async function toSummary(page: Page) {
  await go(page, roomsUrl(isoDate(50), isoDate(52)));
  await page.locator('a[href*="/booking/summary"], a[href*="/booking/rooms"][href*="room="]').first().click();
  if (!/\/booking\/summary/.test(page.url())) await page.locator('a[href*="/booking/summary"]').first().click();
  await expect(page).toHaveURL(/\/booking\/summary/);
}

test('M2-NEG-01.C Summary without accepting the terms is refused', async ({ browser }) => {
  await as(browser, ACC.lily, async page => {
    await toSummary(page);
    await fillSummary(page, ACC.lily, false);
    await page.locator('input[name="acceptTerms"]').uncheck();
    await page.locator('#confirmForm button[type="submit"]').click();
    await expect(page).not.toHaveURL(/\/booking\/payment/);
  });
});

test('M2-NEG-01.D Summary with an invalid e-mail is refused', async ({ browser }) => {
  await as(browser, ACC.lily, async page => {
    await toSummary(page);
    await fillSummary(page, 'not-an-email');
    await page.locator('#confirmForm button[type="submit"]').click();
    await expect(page).not.toHaveURL(/\/booking\/payment/);
  });
});

test('M2-NEG-01.E Another guest\'s payment page is not shown', async ({ browser }) => {
  await as(browser, ACC.lily, async page => {
    const resp = await page.goto(url('/booking/payment?ids=99999999&lang=en'));
    const txt = await bodyText(page);
    const blocked = (resp?.status() ?? 0) >= 400 || !/\/booking\/payment/.test(page.url()) || /not found|unavailable|expired|error|không/i.test(txt);
    expect(blocked, 'foreign booking id must not render a payment page').toBeTruthy();
    expect(/Pay now/i.test(txt) && /US\$/.test(txt) && /payNow/.test(await page.content())).toBeFalsy();
  });
});

test('M2-NEG-02 Check-in is refused without a full residence declaration', async ({ browser }) => {
  await as(browser, ACC.reception, async page => {
    const id = await createWalkIn(page, ACC.alex, ['Alex Member', 'Second Guest']);
    await openDrawer(page, id);
    const resp = await page.request.post(url('/reception/arrivals/check-in'), { form: { bookingId: id }, maxRedirects: 5 });
    await openDrawer(page, id);
    await expect(page.locator('form.rc-decl-form').first(), 'declaration form must still be required').toBeVisible();
    await go(page, '/reception/arrivals?group=checked&lang=en');
    expect(/Alex Member/.test(await bodyText(page)), 'booking must not be checked in').toBeFalsy();
    void resp;
    // cleanup: mark as no-show
    await openDrawer(page, id);
    const noShow = page.locator('form[action$="/reception/arrivals/no-show"] button[type="submit"]').first();
    if (await noShow.count()) {
      await noShow.click({ force: true });
      await page.waitForLoadState('domcontentloaded');
    }
  });
});

const walkCases: Array<[string, string]> = [
  ['A', 'unknown guest e-mail'],
  ['B', 'nights = 0'],
  ['C', 'no package selected'],
  ['D', 'guest names empty'],
];
for (const [sub, label] of walkCases) {
  test(`M2-NEG-03.${sub} Walk-in refused: ${label}`, async ({ browser }) => {
    await as(browser, ACC.reception, async page => {
      await go(page, '/reception/arrivals?walkin=1&lang=en');
      const dialog = page.locator('dialog');
      await expect(dialog).toBeVisible();
      await dialog.locator('input[name="guestEmail"]').evaluate(el => ((el as HTMLInputElement).type = 'text'));
      await dialog.locator('input[name="guestEmail"]').fill(sub === 'A' ? uniqueEmail('nobody') : ACC.jane);
      await pick(dialog.locator('#walkVillaCategory'));
      if (sub !== 'C') await pick(dialog.locator('#walkPackage'));
      await dialog.locator('#walkNights').evaluate((el, v) => { (el as HTMLInputElement).min = '0'; (el as HTMLInputElement).value = v; }, sub === 'B' ? '0' : '2');
      await dialog.locator('#walkGuestNames').fill(sub === 'D' ? '' : 'Jane Guest');
      await dialog.locator('form').evaluate(f => (f as HTMLFormElement).setAttribute('novalidate', ''));
      await dialog.locator('button[type="submit"]').click();
      await page.waitForLoadState('domcontentloaded');
      const created = /[?&]open=\d+/.test(page.url());
      expect(created, `walk-in must not be created (${label})`).toBeFalsy();
    });
  });
}

// keep helper imports referenced
void openAs;
void wasRejected;
