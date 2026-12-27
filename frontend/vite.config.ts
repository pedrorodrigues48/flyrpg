import { createHash } from 'node:crypto'
import { readdirSync, readFileSync } from 'node:fs'
import { env } from 'node:process'
import type { Plugin } from 'vite'
import react from '@vitejs/plugin-react'
import { defineConfig } from 'vitest/config'

// Os testes de ponta a ponta usam outra API (scripts/ponta-a-ponta.mjs)
const API = env.FLYRPG_API ?? 'http://localhost:8080'

/** Escreve o /sw.js com a lista dos arquivos deste build: são eles que abrem sem internet. */
function telasSemInternet(): Plugin {
  return {
    name: 'telas-sem-internet',
    apply: 'build',
    generateBundle(_opcoes, pacote) {
      const arquivos = ['/', ...readdirSync('public').map((a) => `/${a}`), ...Object.keys(pacote).filter((a) => a.startsWith('assets/')).map((a) => `/${a}`)]
      const lista = JSON.stringify(arquivos)
      const modelo = readFileSync('pwa/sw.js', 'utf8')
      const versao = createHash('sha256').update(modelo + lista + readFileSync('index.html', 'utf8')).digest('hex').slice(0, 10)
      this.emitFile({ type: 'asset', fileName: 'sw.js', source: modelo.replace('__ARQUIVOS__', lista).replace('__VERSAO__', versao) })
    },
  }
}

export default defineConfig({
  plugins: [react(), telasSemInternet()],
  server: {
    port: 5173,
    strictPort: true,
    // A tela de licenças mostra o texto que está em docs/licencas
    fs: { allow: ['.', '../docs/licencas'] },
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
