// Cấu hình cho system test The Grand Haven (50 test case của Report5_System_Tests.xlsx).
// Chạy bằng run-system-test.ps1 (hoặc: npx playwright test -c playwright.system.config.js).
const { defineConfig } = require('@playwright/test');

module.exports = defineConfig({
  testDir: '.',
  testMatch: 'system-test.spec.js',
  fullyParallel: false,
  workers: 1,
  retries: 0,
  timeout: 120000,
  expect: { timeout: 10000 },
  reporter: [
    ['list'],
    ['html', { outputFolder: 'playwright-report', open: 'never' }],
    ['./tc-reporter.js'],
  ],
  outputDir: 'test-results',
  use: {
    baseURL: (process.env.GH_BASE_URL || 'http://localhost:8080/TheGrandHaven').replace(/\/$/, '') + '/',
    // GH_CHANNEL=msedge | chrome : dung trinh duyet da cai san tren may, khong can tai Chromium cua Playwright
    channel: process.env.GH_CHANNEL || undefined,
    headless: !process.env.HEADED,
    viewport: { width: 1366, height: 900 },
    locale: 'en-US',
    timezoneId: 'Asia/Ho_Chi_Minh',
    actionTimeout: 15000,
    navigationTimeout: 30000,
    screenshot: 'off',
    trace: 'off',
  },
});
