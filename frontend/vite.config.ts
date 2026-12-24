import { env } from 'node:process'
import react from '@vitejs/plugin-react'
import { defineConfig } from 'vitest/config'

// Os testes de ponta a ponta usam outra API (scripts/ponta-a-ponta.mjs)
const API = env.FLYRPG_API ?? 'http://localhost:8080'

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    strictPort: true,
    // As telas chamam /api/... e o Vite repassa para a API Spring.
    // Assim navegador e API parecem o mesmo site e não precisa de CORS.
    // xfwd: conta para a API o endereço de quem chamou (o limite de tentativas de login usa).
    proxy: { '/api': { target: API, xfwd: true }, '/ws': { target: API.replace('http', 'ws'), ws: true } },
  },
  test: {
    include: ['src/**/*.test.{ts,tsx}'],
    environment: 'jsdom',
    setupFiles: ['./src/testes/preparar.ts'],
    css: { modules: { classNameStrategy: 'non-scoped' } },
  },
})
