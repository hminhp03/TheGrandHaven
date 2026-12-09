import { test, expect } from '@playwright/test';
import {
  ACC, PASSWORD, as, asAnon, openAs, go, url, bodyText, expectText, pick, csrf, uniqueEmail,
  dbConfigured, dbExec, expectBlocked, expectRedirectToLogin, wasRejected, writeState, readState,
} from './support/helpers';

/* ======================= Module 1 - Account, Access & Health Profile ======================= */

const NEW_PWD = 'Gh#Test2026';
const CHANGED_PWD = 'Gh#Test2027';

test('M1-FLOW-01 New guest registers -> verified -> login -> settings -> change password', async ({ browser }) => {
  test.skip(!dbConfigured(), 'needs GH_DB_* (OTP e-mail cannot be read by the test)');
  const email = uniqueEmail('reg');

  await asAnon(browser, async page => {
    await go(page, '/auth/register?lang=en');
    await page.locator('input[name="firstName"]').fill('Sys');
    await page.locator('input[name="lastName"]').fill('Tester');
    await page.locator('input[name="phone"]').fill('0912345678');
    await page.locator('input[name="email"]').fill(email);
    await pick(page.locator('select[name="country"]'), /viet/i);
    await page.locator('#regPwd').fill(NEW_PWD);
    await page.locator('#regConfirmPwd').fill(NEW_PWD);
    await page.locator('#btnSubmitRegister').click();
    await expect(page, 'registration must lead to the OTP step').toHaveURL(/verify/i);
  });

  const affected = await dbExec('UPDATE account SET is_verified = 1 WHERE email = @e', { e: email });
  expect(affected, 'new account row not found in DB').toBe(1);
  writeState({ registeredEmail: email, registeredPassword: NEW_PWD });

  const s = await openAs(browser, email, NEW_PWD);
  try {
    const page = s.page;
    await go(page, '/account/settings?lang=en');
    await page.locator('#fullName').fill('Sys Tester Updated');
    await page.locator('#phoneNumber').fill('0987654321');
    await page.getByRole('button', { name: /save contact details/i }).click();
    await go(page, '/account/settings?lang=en');
    await expect(page.locator('#fullName')).toHaveValue('Sys Tester Updated');

    await page.locator('#currPass').fill(NEW_PWD);
    await page.locator('#newPass').fill(CHANGED_PWD);
    await page.locator('#confirmPass').fill(CHANGED_PWD);
    await page.getByRole('button', { name: /update password/i }).click();
    await expect(page).not.toHaveURL(/error/i);
  } finally {
    await s.ctx.close();
  }
  const again = await openAs(browser, email, CHANGED_PWD);   // throws when the new password does not work
  await again.ctx.close();
  writeState({ registeredPassword: CHANGED_PWD });
});

test('M1-FLOW-02 Guest creates a health profile with consent -> views -> edits', async ({ browser }) => {
  await as(browser, ACC.jane, async page => {
    await go(page, '/health/profile/edit?lang=en');
    await page.locator('.mode-card').nth(1).click();                       // "Add new profile"
    await page.locator('input[name="physicalCondition"]').fill('Lower back pain (systest)');
    await pick(page.locator('select[name="physicalSeverity"]'));
    await page.locator('[name="physicalNotes"]').fill('Avoid deep-tissue pressure (systest)');
    await page.locator('#consentPhysical').check();

    await page.locator('.btn-modal-trigger').first().click();             // dietary preferences
    await page.locator('#dietaryModalOverlay input[type="checkbox"][value="Gluten Free Diet"]').check();
    await page.locator('#dietaryModalOverlay .btn-modal-save').first().click();

    await page.locator('.btn-modal-trigger').nth(1).click();              // allergies
    await page.locator('#allergiesModalOverlay input[type="checkbox"]').first().check();
    await page.locator('#allergiesModalOverlay .btn-modal-save').first().click();

    await page.locator('#consentGiven').check();
    await page.locator('.btn-save-changes').click();

    await go(page, '/health/profile?lang=en');
    await expectText(page, /Physical Health Data/i);
    await expectText(page, /Dietary Preferences/i);
    await expectText(page, /Allergies/i);
    await expectText(page, /Lower back pain \(systest\)/i, 'saved physical condition');
    await expectText(page, /Gluten Free/i, 'saved dietary preference');

    await go(page, '/health/profile/edit?lang=en');
    await page.locator('[name="physicalNotes"]').fill('Updated note (systest)');
    await page.locator('#consentPhysical').check();
    await page.locator('#consentGiven').check();
    await page.locator('.btn-save-changes').click();
    await go(page, '/health/profile?lang=en');
    await expectText(page, /Updated note \(systest\)/i, 'edited note');
  });
});

test('M1-FLOW-03 Forgot-password shows neutral confirmation; reset page rejects an invalid token', async ({ browser }) => {
  await asAnon(browser, async page => {
    await go(page, '/auth/forgot-password?lang=en');
    await page.locator('#email').fill(ACC.lily);
    await page.getByRole('button', { name: /send reset link/i }).click();
    await expectText(page, /check your email|sent|kiểm tra/i, 'neutral confirmation');

    await go(page, '/auth/reset-password?token=invalid-token&lang=en');
    const form = page.locator('form[action$="/auth/reset-password"]');
    if (await form.count()) {
      await page.locator('#newPassword').fill(CHANGED_PWD);
      await page.locator('#confirmPassword').fill(CHANGED_PWD);
      await form.locator('button[type="submit"]').click();
    }
    await expectText(page, /invalid|expired|không hợp lệ|hết hạn|not valid/i, 'invalid-token message');
  });
  const s = await openAs(browser, ACC.lily);        // password unchanged
  await s.ctx.close();
});

test('M1-FLOW-04 Admin creates a staff account -> filters -> deactivates -> reactivates', async ({ browser }) => {
  const email = uniqueEmail('hk');
  await as(browser, ACC.admin, async page => {
    await go(page, '/admin/staff?lang=en');
    await page.locator('#btn-add-staff').click();
    await page.locator('#inputFullName').fill('Systest Housekeeper');
    await page.locator('#inputEmail').fill(email);
    await page.locator('#inputPhone').fill('0911000111');
    await page.locator('#selectRole').selectOption('Housekeeper');
    await page.locator('#btnSubmit').click();

    await go(page, '/admin/staff?q=' + encodeURIComponent(email));
    const row = page.locator('#staffTable tbody tr', { hasText: email });
    await expect(row, 'new staff must be listed').toHaveCount(1);
    await expect(row).toContainText(/housekeeper/i);

    const toggle = () => row.locator('form[action$="/admin/staff/toggle"] button').click();
    await toggle();
    await go(page, '/admin/staff?q=' + encodeURIComponent(email));
    await expect(page.locator('#staffTable tbody tr', { hasText: email })).toContainText(/inactive/i);
    await page.locator('#staffTable tbody tr', { hasText: email }).locator('form[action$="/admin/staff/toggle"] button').click();
    await go(page, '/admin/staff?q=' + encodeURIComponent(email));
    await expect(page.locator('#staffTable tbody tr', { hasText: email })).toContainText(/active/i);
    // deactivate again so M1-NEG-01.E has an inactive account to try
    await page.locator('#staffTable tbody tr', { hasText: email }).locator('form[action$="/admin/staff/toggle"] button').click();
  });
  writeState({ deactivatedEmail: email });
});

test('M1-FLOW-05 Admin opens Master Data, switches tabs and toggles an item off/on', async ({ browser }) => {
  await as(browser, ACC.admin, async page => {
    await go(page, '/admin/master-data?lang=en');
    await expect(page.locator('.data-table').first()).toBeVisible();
    const tabs = page.locator('.tabs-nav .tab-btn');
    const n = await tabs.count();
    expect(n, 'master data has catalogue tabs').toBeGreaterThanOrEqual(2);
    for (let i = 0; i < n; i++) {
      await go(page, '/admin/master-data?lang=en');
      await page.locator('.tabs-nav .tab-btn').nth(i).click();
      await expect(page.locator('.data-table').first()).toBeVisible();
    }
    await go(page, '/admin/master-data?lang=en');
    const toggle = page.locator('form[action$="/admin/master-data/toggle"] button').first();
    await toggle.click();
    await expect(page).not.toHaveURL(/error/i);
    await go(page, '/admin/master-data?lang=en');
    await page.locator('form[action$="/admin/master-data/toggle"] button').first().click();
    await expect(page.locator('.data-table').first()).toBeVisible();
  });
});

test('M1-FLOW-06 Each role lands on its own area after login', async ({ browser }) => {
  const landing: Array<[string, RegExp]> = [
    [ACC.lily, /\/(dashboard|home|my-bookings|$)/],
    [ACC.reception, /\/reception\/dashboard/],
    [ACC.housekeeper, /\/housekeeping\/dashboard/],
    [ACC.chef, /\/fnb\/chef\/dashboard/],
    [ACC.therapist, /\/spa\/therapist\/schedule/],
    [ACC.admin, /\/admin\/dashboard/],
  ];
  for (const [email, re] of landing) {
    const s = await openAs(browser, email);
    try {
      await expect(s.page, `${email} landing`).toHaveURL(re);
    } finally {
      await s.ctx.close();
    }
  }
});

test('M1-NEG-01.A Wrong password is refused', async ({ browser }) => {
  await asAnon(browser, async page => {
    await page.goto(url('/auth/login?lang=en'));
    await page.locator('#loginEmail').fill(ACC.lily);
    await page.locator('#loginPwd').fill('definitely-wrong-password');
    await page.locator('form.login-panel-7926 button[type="submit"]').click();
    await expect(page).toHaveURL(/\/auth\/login/);
    await expectText(page, /invalid|incorrect|wrong|sai|không đúng/i);
  });
});

test('M1-NEG-01.B Unknown e-mail is refused with the same generic message', async ({ browser }) => {
  await asAnon(browser, async page => {
    await page.goto(url('/auth/login?lang=en'));
    await page.locator('#loginEmail').fill('nobody.' + Date.now() + '@example.com');
    await page.locator('#loginPwd').fill(PASSWORD);
    await page.locator('form.login-panel-7926 button[type="submit"]').click();
    await expect(page).toHaveURL(/\/auth\/login/);
    await expectText(page, /invalid|incorrect|wrong|sai|không đúng|not found/i);
  });
});

test('M1-NEG-01.C Empty credentials do not submit the form', async ({ browser }) => {
  await asAnon(browser, async page => {
    await page.goto(url('/auth/login?lang=en'));
    await page.locator('form.login-panel-7926 button[type="submit"]').click();
    await expect(page).toHaveURL(/\/auth\/login/);
    const valid = await page.locator('#loginEmail').evaluate(el => (el as HTMLInputElement).validity.valid);
    expect(valid, 'e-mail field must be flagged invalid (required)').toBeFalsy();
  });
});

test('M1-NEG-01.D SQL-injection text is treated as an invalid login', async ({ browser }) => {
  await asAnon(browser, async page => {
    await page.goto(url('/auth/login?lang=en'));
    await page.locator('#loginEmail').evaluate(el => ((el as HTMLInputElement).type = 'text'));
    await page.locator('#loginEmail').fill("' OR '1'='1' --");
    await page.locator('#loginPwd').fill("' OR '1'='1");
    const resp = await Promise.all([
      page.waitForResponse(r => r.url().includes('/auth/login') && r.request().method() === 'POST'),
      page.locator('form.login-panel-7926 button[type="submit"]').click(),
    ]);
    expect(resp[0].status(), 'no server error').toBeLessThan(500);
    await expect(page).toHaveURL(/\/auth\/login/);
  });
});

test('M1-NEG-01.E Deactivated account cannot log in', async ({ browser }) => {
  const email = readState().deactivatedEmail;
  test.skip(!email, 'needs the deactivated staff of M1-FLOW-04');
  await asAnon(browser, async page => {
    await page.goto(url('/auth/login?lang=en'));
    await page.locator('#loginEmail').fill(email as string);
    await page.locator('#loginPwd').fill(PASSWORD);
    await page.locator('form.login-panel-7926 button[type="submit"]').click();
    await expect(page).toHaveURL(/\/auth\/login/);
  });
});

const regCases: Array<[string, string, (v: Record<string, string>) => Record<string, string>, RegExp | null]> = [
  ['A', 'passwords differ', v => ({ ...v, confirmPassword: 'Different#123' }), /match|khớp|same|không trùng/i],
  ['B', 'e-mail already registered', v => ({ ...v, email: ACC.lily }), /already|exist|registered|tồn tại|đã được/i],
  ['C', 'password too weak', v => ({ ...v, password: '123', confirmPassword: '123' }), /password|mật khẩu|weak|characters|ký tự/i],
  ['D', 'invalid e-mail format', v => ({ ...v, email: 'not-an-email' }), null],
  ['E', 'required name empty', v => ({ ...v, firstName: '' }), null],
];
for (const [sub, label, mutate, msg] of regCases) {
  test(`M1-NEG-02.${sub} Registration refused: ${label}`, async ({ browser }) => {
    await asAnon(browser, async page => {
      const base = {
        firstName: 'Sys', lastName: 'Neg', phone: '0912345000', email: uniqueEmail('neg'),
        password: NEW_PWD, confirmPassword: NEW_PWD,
      };
      const v = mutate(base);
      await go(page, '/auth/register?lang=en');
      await page.locator('input[name="firstName"]').fill(v.firstName);
      await page.locator('input[name="lastName"]').fill(v.lastName);
      await page.locator('input[name="phone"]').fill(v.phone);
      await page.locator('input[name="email"]').evaluate(el => ((el as HTMLInputElement).type = 'text'));
      await page.locator('input[name="email"]').fill(v.email);
      await pick(page.locator('select[name="country"]'), /viet/i);
      await page.locator('#regPwd').fill(v.password);
      await page.locator('#regConfirmPwd').fill(v.confirmPassword);
      await page.locator('#btnSubmitRegister').click();
      await expect(page, 'must not reach the OTP step').not.toHaveURL(/verify/i);
      if (msg) await expectText(page, msg, label);
    });
  });
}

const protectedAnon = ['/health/profile', '/my-bookings', '/spa/stays'];
test('M1-NEG-03.A Anonymous users are sent to the login page', async ({ browser }) => {
  await asAnon(browser, async page => {
    for (const p of protectedAnon) await expectRedirectToLogin(page, p);
  });
});
test('M1-NEG-03.B Guest cannot open staff areas', async ({ browser }) => {
  await as(browser, ACC.lily, async page => {
    for (const p of ['/admin/staff', '/reception/dashboard', '/housekeeping/dashboard', '/fnb/chef/dashboard', '/spa/therapist/schedule']) {
      await expectBlocked(page, p);
    }
  });
});
test('M1-NEG-03.C Housekeeper cannot open admin / reception pages', async ({ browser }) => {
  await as(browser, ACC.housekeeper, async page => {
    for (const p of ['/admin/master-data', '/reception/villas']) await expectBlocked(page, p);
  });
});
test('M1-NEG-03.D Chef cannot open housekeeping pages', async ({ browser }) => {
  await as(browser, ACC.chef, async page => {
    await expectBlocked(page, '/housekeeping/tasks');
  });
});

test('M1-NEG-04.A Health form is not saved without consent', async ({ browser }) => {
  await as(browser, ACC.jane, async page => {
    await go(page, '/health/profile/edit?lang=en');
    await page.locator('input[name="physicalCondition"]').fill('Consent test (systest)');
    await page.locator('#consentPhysical').uncheck();
    await page.locator('#consentGiven').uncheck();
    await page.locator('.btn-save-changes').click();
    await go(page, '/health/profile?lang=en');
    const txt = await bodyText(page);
    expect(/Consent test \(systest\)/.test(txt), 'data saved without consent').toBeFalsy();
  });
});

test('M1-NEG-04.B Permanent deletion needs the correct password', async ({ browser }) => {
  await as(browser, ACC.jane, async page => {
    await go(page, '/health/profile/edit?lang=en');
    const form = page.locator('form[action$="/health/delete"]');
    await form.locator('input[name="password"]').evaluate(el => el.removeAttribute('required'));
    await form.locator('input[name="password"]').fill('wrong-password-123');
    await form.evaluate(f => (f as HTMLFormElement).submit());
    await page.waitForLoadState('domcontentloaded');
    await expect(page).not.toHaveURL(/deletion-success|success/i);
    await go(page, '/health/profile?lang=en');
    await expectText(page, /Physical Health Data/i, 'profile must still exist');
  });
});

test('M1-NEG-04.C POST without CSRF token is rejected', async ({ browser }) => {
  await as(browser, ACC.jane, async page => {
    const resp = await page.request.post(url('/health/profile'), {
      form: { physicalCondition: 'csrf-test (systest)', consentGiven: 'true' },
      maxRedirects: 0,
    });
    const loc = resp.headers()['location'] ?? '';
    expect(wasRejected(resp.status(), loc) || /csrf|invalid/i.test(loc), `status ${resp.status()} location ${loc}`).toBeTruthy();
    await go(page, '/health/profile?lang=en');
    expect(/csrf-test \(systest\)/.test(await bodyText(page))).toBeFalsy();
  });
});

test('M1-NEG-04.D Companion page refuses a stay that is not accessible', async ({ browser }) => {
  await as(browser, ACC.alex, async page => {
    const resp = await page.goto(url('/health/companions?stay=99999999&lang=en'));
    const txt = await bodyText(page);
    expect(resp?.status() ?? 0).toBeLessThan(500);
    expect(/not allowed|not available|no stay|checked in|không|denied|forbidden/i.test(txt) || page.url() !== url('/health/companions?stay=99999999&lang=en')).toBeTruthy();
  });
});

// csrf is imported for specs that read tokens from rendered forms
void csrf;
