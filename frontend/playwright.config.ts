import { defineConfig } from '@playwright/test'

// Os testes de ponta a ponta. Quem sobe o banco, a API e as telas é o scripts/ponta-a-ponta.mjs.
export default defineConfig({
  testDir: './e2e',
  outputDir: './node_modules/.cache/ponta-a-ponta',
  fullyParallel: true,
  workers: 3,
  timeout: 45_000,
  expect: { timeout: 8_000 },
  reporter: 'list',
  use: {
    baseURL: 'http://localhost:5183',
    // O Edge que já vem no Windows: nenhum navegador para baixar
    channel: 'msedge',
    locale: 'pt-BR',
    timezoneId: 'America/Sao_Paulo',
    screenshot: 'only-on-failure',
    trace: 'retain-on-failure',
  },
})
