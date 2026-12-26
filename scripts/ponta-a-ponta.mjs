// Sobe um FlyRPG só para os testes de ponta a ponta e roda o Playwright nele.
//
// Tudo é à parte do seu: um PostgreSQL novo, vazio, que vive na memória e some no fim (porta 5433),
// a API na 8090 e as telas na 5183. O seu banco (5432) não é usado nem lido.
//
//   node scripts/ponta-a-ponta.mjs            compila, roda os testes e desmonta
//   node scripts/ponta-a-ponta.mjs --abrir    só sobe e deixa aberto, para olhar em http://localhost:5183
//   node scripts/ponta-a-ponta.mjs --pronto   não compila de novo
// O que vier a mais vai para o Playwright: node scripts/ponta-a-ponta.mjs --pronto conta
import { execFileSync, spawn, spawnSync } from 'node:child_process'
import { copyFileSync, mkdirSync, openSync, readdirSync } from 'node:fs'
import { tmpdir } from 'node:os'
import { dirname, join } from 'node:path'
import { fileURLToPath } from 'node:url'

const RAIZ = dirname(dirname(fileURLToPath(import.meta.url)))
const TELAS = join(RAIZ, 'frontend')
const TRABALHO = join(tmpdir(), 'flyrpg-ponta-a-ponta')
const BANCO = 'flyrpg-ponta-a-ponta'
const PORTAS = { banco: 5433, api: 8090, telas: 5183 }
const windows = process.platform === 'win32'

const opcoes = process.argv.slice(2)
const abrir = opcoes.includes('--abrir')
const pronto = opcoes.includes('--pronto')
const paraOPlaywright = opcoes.filter((o) => o !== '--abrir' && o !== '--pronto')

const processos = []

function rodar(programa, argumentos, pasta) {
  const r = spawnSync(programa, argumentos, { cwd: pasta, stdio: 'inherit', shell: windows && programa !== 'node' })
  if (r.status !== 0) throw new Error(`Falhou: ${programa} ${argumentos.join(' ')}`)
}

/** Deixa um programa aberto; o que ele escreve vai para um arquivo de log. */
function deixarAberto(nome, programa, argumentos, pasta, ambiente = {}) {
  const log = openSync(join(TRABALHO, `${nome}.log`), 'w')
  const processo = spawn(programa, argumentos, { cwd: pasta, stdio: ['ignore', log, log], env: { ...process.env, ...ambiente } })
  processo.on('exit', (codigo) => (processo.acabou = codigo ?? 1))
  processos.push(processo)
  return processo
}

async function esperar(nome, processo, conferir) {
  const limite = Date.now() + 90_000
  while (Date.now() < limite) {
    if (processo?.acabou !== undefined) break
    if (await conferir().catch(() => false)) return
    await new Promise((r) => setTimeout(r, 300))
  }
  throw new Error(`${nome} não subiu. Veja o log em ${TRABALHO}`)
}

const responde = (url) => () => fetch(url).then((r) => r.ok)

function desmontar() {
  processos.forEach((p) => p.kill())
  spawnSync('docker', ['rm', '-f', BANCO], { stdio: 'ignore' })
}

async function subir() {
  mkdirSync(TRABALHO, { recursive: true })
  const jar = join(TRABALHO, 'flyrpg.jar')
  if (!pronto) {
    console.log('Compilando a API e as telas...')
    rodar(windows ? '.\\mvnw.cmd' : './mvnw', ['-q', '-B', 'clean', 'package', '-DskipTests'], RAIZ)
    copyFileSync(join(RAIZ, 'target', readdirSync(join(RAIZ, 'target')).find((f) => f.endsWith('.jar'))), jar)
    rodar('npm', ['run', 'build'], TELAS)
  }

  console.log('Subindo um banco novo, a API e as telas...')
  spawnSync('docker', ['rm', '-f', BANCO], { stdio: 'ignore' })
  execFileSync('docker', ['run', '-d', '--rm', '--name', BANCO, '-p', `127.0.0.1:${PORTAS.banco}:5432`,
    '--tmpfs', '/var/lib/postgresql', '-e', 'POSTGRES_DB=flyrpg', '-e', 'POSTGRES_USER=flyrpg', '-e', 'POSTGRES_PASSWORD=flyrpg',
    'postgres:18-alpine'], { stdio: 'ignore' })
  // Pela rede do contêiner: durante a criação ele só atende por dentro
  await esperar('O banco', null, async () =>
    spawnSync('docker', ['exec', BANCO, 'pg_isready', '-h', '127.0.0.1', '-U', 'flyrpg'], { stdio: 'ignore' }).status === 0)

  const api = deixarAberto('api', 'java', ['-jar', jar, `--server.port=${PORTAS.api}`,
    `--spring.datasource.url=jdbc:postgresql://127.0.0.1:${PORTAS.banco}/flyrpg`,
    '--spring.datasource.username=flyrpg', '--spring.datasource.password=flyrpg'], TRABALHO,
  // O nome que cada um põe no próprio .env não entra nos testes nem nos prints
  { FLYRPG_NOME_DO_OP: 'OP' })
  const telas = deixarAberto('telas', 'node', [join(TELAS, 'node_modules', 'vite', 'bin', 'vite.js'), 'preview',
    '--port', String(PORTAS.telas), '--strictPort'], TELAS, { FLYRPG_API: `http://localhost:${PORTAS.api}` })
  await esperar('A API', api, responde(`http://localhost:${PORTAS.api}/api/compendio/condicoes`))
  await esperar('As telas', telas, responde(`http://localhost:${PORTAS.telas}/`))
}

process.on('SIGINT', () => {
  desmontar()
  process.exit(0)
})

try {
  await subir()
  if (abrir) {
    console.log(`\nAberto em http://localhost:${PORTAS.telas}  (Ctrl+C desmonta tudo)`)
    await new Promise(() => setInterval(() => {}, 60_000))
  }
  rodar('npx', ['playwright', 'test', ...paraOPlaywright], TELAS)
} catch (erro) {
  console.error(`\n${erro.message}`)
  process.exitCode = 1
} finally {
  desmontar()
}
