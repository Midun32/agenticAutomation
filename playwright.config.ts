import { defineConfig } from '@playwright/test';
declare const process: { env: Record<string, string | undefined> };

export default defineConfig({
  testDir: './recordings',
  testMatch: '**/*.spec.ts',
  fullyParallel: false,
  reporter: 'list',
  use: {
    baseURL: process.env.BASE_URL ?? 'https://www.qapractice.com',
    headless: false,
    trace: 'on-first-retry',
  },
});
