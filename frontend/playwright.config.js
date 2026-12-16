import { defineConfig } from '@playwright/test';

// Roda contra o front publicado pelo `vite preview` (4173), que encaminha /api e /ws para o back em Java.
export default defineConfig({
  testDir: './e2e',
  timeout: 90_000,
  expect: { timeout: 15_000 },
  fullyParallel: false,
  workers: 1,
  retries: 0,
  reporter: [['list']],
  use: {
    baseURL: process.env.AROEIRA_FRONT ?? 'http://localhost:4173',
    locale: 'pt-BR',
    timezoneId: 'America/Fortaleza',
    trace: 'off',
    launchOptions: process.env.CHROME ? { executablePath: process.env.CHROME } : {},
  },
});
