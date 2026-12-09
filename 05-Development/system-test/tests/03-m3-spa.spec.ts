import { test, expect, Page } from '@playwright/test';
import {
  ACC, THERAPISTS, as, asAnon, openAs, go, url, bodyText, expectText, expectBlocked, expectRedirectToLogin,
  isoDate, needStay, writeState, readState, wasRejected,
} from './support/helpers';

/* ======================= Module 3 - Spa & Therapy ======================= */

type Booked = { slot: string; sessionId: string };

/** Select the first free slot on the slot page of the given date; returns the slot value or null. */
async function pickSlot(page: Page, dateIso: string): Promise<string | null> {
  const u = new URL(page.url());
  u.searchParams.set('date', dateIso);
  await page.goto(u.toString(), { waitUntil: 'domcontentloaded' });
  const radio = page.locator('input[name="slot"]:not([disabled])').first();
  if (!(await radio.count())) return null;
  await radio.check({ force: true });
  return await radio.getAttribute('value');
}

/** Opens the service list of the stay and goes to the slot page of the first service (INCLUDED preferred). */
async function openSlots(page: Page, stayId: string) {
  await go(page, `/spa/schedule?stay=${stayId}&lang=en`);
  let link = page.locator('a[href*="/spa/schedule/slots"][href*="mode=INCLUDED"]').first();
  if (!(await link.count())) link = page.locator('a[href*="/spa/schedule/slots"]').first();
  await expect(link, 'no spa service can be booked for this stay').toBeVisible();
  await link.click();
  const who = page.locator('.gh-whopick__item').first();
  if (await who.count()) await who.click();
  await expect(page.locator('form:has(input[name="slot"])')).toBeAttached();
}

/** Books the first free slot (search from `fromDay` .. `fromDay+tries-1` days) and returns the new session id. */
async function bookSpa(page: Page, stayId: string, opts: { fromDay?: number; tries?: number } = {}): Promise<Booked> {
  const { fromDay = 0, tries = 6 } = opts;
  await openSlots(page, stayId);
  let slot: string | null = null;
  for (let d = fromDay; d < fromDay + tries && !slot; d++) slot = await pickSlot(page, isoDate(d));
  expect(slot, 'no free spa slot found in the next days').toBeTruthy();
  const pay = page.locator('input[name="paymentMode"]').first();
  if (await pay.count()) await pay.check({ force: true });
  await page.locator('#notes').fill('systest booking').catch(() => undefined);
  await page.locator('form:has(input[name="slot"]) button[type="submit"]').click();
  await page.waitForLoadState('domcontentloaded');
  await expect(page, 'booking must leave the slot page').not.toHaveURL(/\/spa\/schedule\/slots/);
  return { slot: slot as string, sessionId: await latestSessionId(page, stayId) };
}

async function latestSessionId(page: Page, stayId: string): Promise<string> {
  await go(page, `/itinerary?stay=${stayId}&lang=en`);
  const ids = await page.locator('form[action$="/spa/schedule/cancel"] input[name="sessionId"]')
    .evaluateAll(els => els.map(e => Number((e as HTMLInputElement).value)));
  expect(ids.length, 'the new session must appear in the itinerary').toBeGreaterThan(0);
  return String(Math.max(...ids));
}

/* ------------------------------------------------------------------ FLOW */

test('M3-FLOW-01 Visitor sees the spa services; booking requires login', async ({ browser }) => {
  await asAnon(browser, async page => {
    await go(page, '/spa-services?lang=en');
    const detail = page.locator('a[href*="/spa-services/detail"]').first();
    await expect(detail, 'spa catalogue is empty').toBeVisible();
    await detail.click();
    await expect(page).toHaveURL(/\/spa-services\/detail/);
    const book = page.locator('a.gh-btn--block').first();
    await expect(book).toBeVisible();
    expect(await book.getAttribute('href')).toMatch(/login/i);
  });
});

test('M3-FLOW-02 Checked-in guest books a spa session', async ({ browser }) => {
  const st = needStay();
  await as(browser, ACC.jane, async page => {
    await go(page, '/spa/stays?lang=en');
    await expect(page.locator(`a[href*="stay=${st.roomBookingId}"]`).first(), 'checked-in stay offered').toBeVisible();
    const booked = await bookSpa(page, st.roomBookingId);
    expect(booked.sessionId).toBeTruthy();
    writeState({ spaSessionId: booked.sessionId });
    await go(page, `/itinerary?stay=${st.roomBookingId}&lang=en`);
    await expect(page.locator(`form[action$="/spa/schedule/cancel"] input[name="sessionId"][value="${booked.sessionId}"]`)).toBeAttached();
  });
});

test('M3-FLOW-03 Guest reschedules the session, then cancels it', async ({ browser }) => {
  const st = needStay();
  test.skip(!st.spaSessionId, 'needs the session of M3-FLOW-02');
  await as(browser, ACC.jane, async page => {
    await go(page, `/itinerary?stay=${st.roomBookingId}&lang=en`);
    const resched = page.locator('a.iti-btn[href*="excludeSessionId="]').first();
    await expect(resched, 'reschedule link').toBeVisible();
    await resched.click();
    let slot: string | null = null;
    for (let d = 0; d < 6 && !slot; d++) slot = await pickSlot(page, isoDate(d));
    expect(slot, 'another free slot needed to reschedule').toBeTruthy();
    await page.locator('form:has(input[name="slot"]) button[type="submit"]').click();
    await page.waitForLoadState('domcontentloaded');

    await go(page, `/itinerary?stay=${st.roomBookingId}&lang=en`);
    const cancel = page.locator('form[action$="/spa/schedule/cancel"] button[type="submit"]').first();
    await expect(cancel).toBeVisible();
    const countBefore = await page.locator('form[action$="/spa/schedule/cancel"]').count();
    await cancel.click();
    await page.waitForLoadState('domcontentloaded');
    await go(page, `/itinerary?stay=${st.roomBookingId}&lang=en`);
    expect(await page.locator('form[action$="/spa/schedule/cancel"]').count(), 'one session fewer').toBeLessThan(countBefore);
  });
});

test('M3-FLOW-04 Therapist opens the assigned session and marks it completed', async ({ browser }) => {
  const st = needStay();
  let booked: Booked | undefined;
  await as(browser, ACC.jane, async page => {
    booked = await bookSpa(page, st.roomBookingId, { fromDay: 0, tries: 1 });   // today: therapist detail link is only shown for today
  });
  const sessionId = (booked as Booked).sessionId;
  writeState({ spaSessionId: sessionId });

  let found: string | undefined;
  for (const email of [ACC.therapist, ...THERAPISTS.filter(t => t !== ACC.therapist)]) {
    const s = await openAs(browser, email);
    try {
      await go(s.page, '/spa/therapist/schedule?lang=en');
      if (await s.page.locator(`a[href$="/spa/therapist/session?id=${sessionId}"]`).count()) {
        found = email;
        await s.page.locator(`a[href$="/spa/therapist/session?id=${sessionId}"]`).click();
        await expect(s.page).toHaveURL(/\/spa\/therapist\/session/);
        await expectText(s.page, /health|allerg|dietary|note|no health/i, 'recipient health information area');
        await s.page.locator('form[action$="/spa/therapist/session-status"] input[name="newStatus"][value="COMPLETED"] >> xpath=ancestor::form//button').first().click();
        await s.page.waitForLoadState('domcontentloaded');
        await expectText(s.page, /completed/i, 'status Completed');
        break;
      }
    } finally {
      await s.ctx.close();
    }
  }
  expect(found, 'no therapist has the new session in today\'s schedule').toBeTruthy();
  writeState({ therapistEmail: found });

  // a therapist who is not assigned must not see the session
  const other = [ACC.therapist, 'mai@staff.com'].find(e => e !== found) as string;
  await as(browser, other, async page => {
    const resp = await page.goto(url(`/spa/therapist/session?id=${sessionId}`));
    const blocked = (resp?.status() ?? 0) >= 400 || !page.url().includes('/session?id=') || /not found|not allowed|denied|forbidden|không/i.test(await bodyText(page));
    expect(blocked, 'unassigned therapist must not open the session').toBeTruthy();
  });
});

test('M3-FLOW-05 Reception books on behalf of the guest and cancels with a reason', async ({ browser }) => {
  const st = needStay();
  await as(browser, ACC.reception, async page => {
    await go(page, '/spa/reception?lang=en');
    await page.locator('#keyword').fill('Jane');
    await page.locator('form:has(#keyword) button[type="submit"]').click();
    const slotsForm = page.locator('form[action$="/spa/reception/slots"]').first();
    await expect(slotsForm, 'search must show the stay of Jane').toBeAttached();
    await page.evaluate(() => document.querySelectorAll('details').forEach(d => ((d as HTMLDetailsElement).open = true)));
    const sel = (css: string) => slotsForm.locator(css).first();
    await sel('select[name="recipientGuestProfileId"]').selectOption({ index: 1 }).catch(() => undefined);
    await sel('select[name="spaServiceId"]').selectOption({ index: 1 });
    let booked = false;
    for (let d = 0; d < 6 && !booked; d++) {
      await sel('input[name="date"]').fill(isoDate(d));
      await slotsForm.locator('button[type="submit"]').first().click();
      await page.waitForLoadState('domcontentloaded');
      const radio = page.locator('form[action$="/spa/reception/book"] input[name="slot"]:not([disabled])').first();
      if (await radio.count()) {
        await radio.check({ force: true });
        const pay = page.locator('form[action$="/spa/reception/book"] input[name="paymentMode"]').first();
        if (await pay.count()) await pay.check({ force: true });
        await page.locator('form[action$="/spa/reception/book"] button[type="submit"]').click();
        await page.waitForLoadState('domcontentloaded');
        booked = true;
      } else {
        await go(page, '/spa/reception?keyword=Jane&lang=en');
      }
    }
    expect(booked, 'reception could not book any slot').toBeTruthy();

    await go(page, '/spa/reception?keyword=Jane&lang=en');
    await page.evaluate(() => document.querySelectorAll('details').forEach(d => ((d as HTMLDetailsElement).open = true)));
    const cancel = page.locator('form[action$="/spa/reception/cancel"]').first();
    await expect(cancel, 'booked session listed for cancellation').toBeAttached();
    await cancel.locator('textarea, input[name="reason"], [name="reason"]').first().fill('systest cancellation');
    await cancel.locator('button[type="submit"]').click({ force: true });
    await page.waitForLoadState('domcontentloaded');
    await expect(page).not.toHaveURL(/error/i);
    void st;
  });
});

/* ------------------------------------------------------------------- NEG */

test('M3-NEG-01.A Confirm without selecting a slot is refused', async ({ browser }) => {
  const st = needStay();
  await as(browser, ACC.jane, async page => {
    await openSlots(page, st.roomBookingId);
    const form = page.locator('form:has(input[name="slot"])');
    const before = page.url();
    await form.evaluate(f => {
      f.querySelectorAll('input[name="slot"]').forEach(r => { (r as HTMLInputElement).checked = false; r.removeAttribute('required'); });
      (f as HTMLFormElement).submit();
    });
    await page.waitForLoadState('domcontentloaded');
    await expect(page, 'must not reach the confirmation').not.toHaveURL(/confirm/i);
    void before;
  });
});

test('M3-NEG-01.B A slot just booked is no longer offered (conflict)', async ({ browser }) => {
  const st = needStay();
  await as(browser, ACC.jane, async page => {
    await openSlots(page, st.roomBookingId);
    const slotsUrl = page.url();
    let slot: string | null = null;
    let dateUsed = isoDate(1);
    for (let d = 1; d < 7 && !slot; d++) { dateUsed = isoDate(d); slot = await pickSlot(page, dateUsed); }
    expect(slot, 'need one free slot').toBeTruthy();
    await page.locator('form:has(input[name="slot"]) button[type="submit"]').click();
    await page.waitForLoadState('domcontentloaded');

    const u = new URL(slotsUrl);
    u.searchParams.set('date', dateUsed);
    await page.goto(u.toString(), { waitUntil: 'domcontentloaded' });
    const same = page.locator(`input[name="slot"][value="${slot}"]:not([disabled])`);
    expect(await same.count(), 'the booked time must be unavailable / flagged as conflict').toBe(0);
    // cleanup
    await go(page, `/itinerary?stay=${st.roomBookingId}&lang=en`);
    const cancel = page.locator('form[action$="/spa/schedule/cancel"] button[type="submit"]').last();
    if (await cancel.count()) await cancel.click();
  });
});

test('M3-NEG-01.C A date outside the stay offers no slot', async ({ browser }) => {
  const st = needStay();
  await as(browser, ACC.jane, async page => {
    await openSlots(page, st.roomBookingId);
    const slot = await pickSlot(page, isoDate(400)).catch(() => null);
    expect(slot, 'no slot may be offered 400 days ahead').toBeNull();
  });
});

test('M3-NEG-01.D POST without CSRF token is rejected', async ({ browser }) => {
  const st = needStay();
  await as(browser, ACC.jane, async page => {
    await openSlots(page, st.roomBookingId);
    const slot = await pickSlot(page, isoDate(2)) ?? await pickSlot(page, isoDate(3));
    test.skip(!slot, 'no free slot to build the request');
    const form = page.locator('form:has(input[name="slot"])');
    const action = await form.getAttribute('action');
    const fields = await form.locator('input[type="hidden"]:not([name="_csrf"]), input[name="slot"]:checked, input[name="paymentMode"]:checked')
      .evaluateAll(els => Object.fromEntries(els.map(e => [(e as HTMLInputElement).name, (e as HTMLInputElement).value])));
    const resp = await page.request.post(url(action as string), { form: fields, maxRedirects: 0 });
    const loc = resp.headers()['location'] ?? '';
    expect(wasRejected(resp.status(), loc) || /csrf|invalid/i.test(loc), `status ${resp.status()} -> ${loc}`).toBeTruthy();
  });
});

test('M3-NEG-02.A Another guest cannot see the session or the stay', async ({ browser }) => {
  const st = needStay();
  await as(browser, ACC.alex, async page => {
    if (st.spaSessionId) {
      const resp = await page.goto(url(`/spa/therapist/session?id=${st.spaSessionId}`));
      const blocked = (resp?.status() ?? 0) >= 400 || !page.url().includes('/session?id=');
      expect(blocked, 'guest must not open a therapist session page').toBeTruthy();
    }
    const resp2 = await page.goto(url(`/spa/schedule?stay=${st.roomBookingId}&lang=en`));
    const txt = await bodyText(page);
    const leaked = /Jane/.test(txt) && (resp2?.status() ?? 200) < 400 && page.url().includes(`stay=${st.roomBookingId}`);
    expect(leaked, "another guest's stay must not be shown").toBeFalsy();
  });
});

test('M3-NEG-02.B Guest cannot open therapist or reception spa pages', async ({ browser }) => {
  await as(browser, ACC.lily, async page => {
    await expectBlocked(page, '/spa/therapist/schedule');
    await expectBlocked(page, '/spa/reception');
  });
});

test('M3-NEG-02.C Therapist cannot open the reception spa desk', async ({ browser }) => {
  await as(browser, ACC.therapist, async page => {
    await expectBlocked(page, '/spa/reception');
  });
});

test('M3-NEG-02.D Anonymous users are sent to the login page', async ({ browser }) => {
  await asAnon(browser, async page => {
    await expectRedirectToLogin(page, '/spa/stays');
  });
});

void readState;
