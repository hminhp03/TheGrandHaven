import { defineConfig } from '@playwright/test';

/**
 * System tests run in ONE worker, files in alphabetical order (01-..07-):
 * later specs reuse the checked-in stay created by 02-m2-booking.spec.ts
 * (state kept in .state/state.json).
 */
export default defineConfig({
  testDir: './tests',
  fullyParallel: false,
  workers: 1,
  retries: 0,
  timeout: 90_000,
  expect: { timeout: 10_000 },
  reporter: [
    ['list'],
    ['html', { open: 'never', outputFolder: 'playwright-report' }],
    ['./reporters/tc-reporter.ts'],
  ],
  use: {
    baseURL: (process.env.GH_BASE_URL ?? 'http://localhost:8080/TheGrandHeaven_Old').replace(/\/$/, '') + '/',
    headless: process.env.HEADED ? false : true,
    viewport: { width: 1366, height: 900 },
    screenshot: 'only-on-failure',
    trace: 'retain-on-failure',
    actionTimeout: 15_000,
    navigationTimeout: 30_000,
    locale: 'en-US',
    timezoneId: 'Asia/Ho_Chi_Minh',
  },
});
