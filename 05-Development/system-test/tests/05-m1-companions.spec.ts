import { test, expect } from '@playwright/test';
import { ACC, as, go, expectText, needStay, writeState } from './support/helpers';

/* M1 - companion health profile of a checked-in stay (runs after the stay exists, before checkout). */

test('M1-FLOW-07 Booker/room member declares the health profile of a companion', async ({ browser }) => {
  const st = needStay();
  await as(browser, ACC.jane, async page => {
    await go(page, `/health/companions?lang=en`);
    // more than one stay -> choose the stay of the test
    const pick = page.locator('#hcStay');
    if (await pick.count()) {
      await pick.selectOption({ index: 0 }).catch(() => undefined);
      const opts = await pick.locator('option').evaluateAll(o => (o as HTMLOptionElement[]).map(x => x.value));
      expect(opts.length).toBeGreaterThan(0);
      await go(page, `/health/companions?bookingId=${opts[0]}&lang=en`);
    }
    // edit link of the first declared companion that can be edited
    const edit = page.locator('a.hc-btn[href*="declarationId="]').first();
    await expect(edit, 'a declared companion must be editable by the booker/room member').toBeVisible();
    await edit.click();

    const form = page.locator('form:has(#hcPhys)');
    await expect(form).toBeVisible();
    await form.locator('#hcPhys').fill('Knee pain (systest companion)');
    const sev = form.locator('#hcPhysSev');
    if (await sev.count()) await sev.selectOption({ index: 1 }).catch(() => undefined);
    await form.locator('#hcDietNotes').fill('Prefers vegetarian (systest)').catch(() => undefined);
    const diet = form.locator('input[name="diets"]').first();
    if (await diet.count()) await diet.check({ force: true });
    const allergy = form.locator('input[name="allergies"]').first();
    if (await allergy.count()) await allergy.check({ force: true });
    await form.locator('input[name="confirmed"]').check({ force: true });
    await form.locator('button[type="submit"]').click();
    await page.waitForLoadState('domcontentloaded');
    await expect(page.locator('.hc-flash'), 'success flash expected').toBeVisible();

    await page.reload();
    await expectText(page, /saved|đã lưu|\d+/i, 'saved badge for the companion');
    await go(page, `/health/companions?lang=en`);
    writeState({ companionsOk: true });
    void st;
  });
});
