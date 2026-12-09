// Cấu hình Playwright cho system test The Grand Haven.
// Chạy trên máy đang bật Tomcat + SQL Server:
//   set GH_BASE_URL=http://localhost:8080/TheGrandHaven
//   set GH_TEST_PASSWORD=<mật khẩu seed trong README>
//   npx playwright test
const { defineConfig } = require('@playwright/test');
module.exports = defineConfig({
  testDir: '.',
  timeout: 30000,
  retries: 0,
  reporter: [['list'], ['html', { outputFolder: '../playwright-report', open: 'never' }]],
  use: { baseURL: process.env.GH_BASE_URL || 'http://localhost:8080/TheGrandHaven', trace: 'retain-on-failure' },
});
