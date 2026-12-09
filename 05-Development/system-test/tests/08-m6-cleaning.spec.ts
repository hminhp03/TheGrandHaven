import { test, expect } from '@playwright/test';
import { ACC, as, go, expectText, readState } from './support/helpers';

/* M6 - cleaning of the villa that became Dirty at checkout (needs 07-m5-checkout first). */

test('M6-FLOW-02 Housekeeper starts the cleaning, completes the checklist; villa becomes Clean', async ({ browser }) => {
  const st = readState();
  const villa = st.dirtyVillaNumber ?? st.villaNumber;
  test.skip(!st.checkedOut || !villa, 'needs the checkout of M5-FLOW-03 (villa Dirty)');

  await as(browser, ACC.housekeeper, async page => {
    await go(page, '/housekeeping/dashboard?lang=en');
    const toggle = page.locator('#btnToggleCleanRooms');
    if (await toggle.count()) await toggle.click().catch(() => undefined);
    const row = page.locator('.task-row-4170', { hasText: villa as string }).first();
    await expect(row, `villa ${villa} must be on the dashboard`).toBeAttached();

    const start = row.locator('form[action$="/housekeeping/tasks/start"] button');
    if (await start.count()) {
      await start.click({ force: true });
    } else {
      await row.locator('a[href*="/housekeeping/tasks?taskId="]').first().click();
    }
    await page.waitForLoadState('domcontentloaded');

    const form = page.locator('#completeTaskForm');
    await expect(form, 'task detail with checklist').toBeAttached();
    await form.evaluate(f => f.querySelectorAll('input[name="checked"]').forEach(c => ((c as HTMLInputElement).checked = true)));
    await form.locator('[name="note"]').fill('Cleaned (systest)').catch(() => undefined);
    await form.evaluate(f => (f as HTMLFormElement).requestSubmit());
    await page.waitForLoadState('domcontentloaded');
    await expect(page).not.toHaveURL(/error/i);
  });

  await as(browser, ACC.reception, async page => {
    await go(page, `/reception/villas?lang=en&q=${encodeURIComponent(villa as string)}`);
    await expectText(page, /clean/i, 'villa housekeeping status Clean');
  });
});
