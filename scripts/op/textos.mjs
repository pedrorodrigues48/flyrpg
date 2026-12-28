// Preenche as descrições de src/main/resources/op com o texto de regras do livro básico, que é Conteúdo
// Open Game (OGL 1.0a, em docs/licencas). Só copia: onde a fonte não serve (não tem o texto, ou ele não é Conteúdo Open
// Game), fica o que o arquivo já tem, que é um resumo escrito no FlyRPG.
//
//   git clone https://github.com/SouOWendel/ordemparanormal_fvtt.git <pasta>
//   git -C <pasta> checkout 9a3bb87d65656f8fffe7a033281af850f3a6e595
//   node scripts/op/textos.mjs <pasta>             grava e mostra o relatório
//   node scripts/op/textos.mjs <pasta> --conferir  só confere se os arquivos já estão assim
import { execFileSync } from 'node:child_process'
import { existsSync, readdirSync, readFileSync, writeFileSync } from 'node:fs'
import { join } from 'node:path'

const COMMIT = '9a3bb87d65656f8fffe7a033281af850f3a6e595'
const LIVRO = 'livro-de-regras'
const [pasta, opcao] = process.argv.slice(2)
if (!pasta || !existsSync(join(pasta, 'packs/_source'))) throw new Error('Diga a pasta onde a fonte foi clonada')
const commit = execFileSync('git', ['-C', pasta, 'rev-parse', 'HEAD'], { encoding: 'utf8' }).trim()
if (commit !== COMMIT) throw new Error(`A fonte está no commit ${commit}; o esperado é ${COMMIT}`)

// ---------- Ler a fonte ----------

const ENTIDADES = {
  nbsp: ' ', amp: '&', lt: '<', gt: '>', quot: '"', ldquo: '“', rdquo: '”', lsquo: '‘', rsquo: '’', ndash: '–', mdash: '—', hellip: '…',
  ordm: 'º', ordf: 'ª', ccedil: 'ç', Ccedil: 'Ç',
}
const ACENTOS = { acute: '\u0301', grave: '\u0300', circ: '\u0302', tilde: '\u0303', uml: '\u0308' }

function entidade(inteira, nome) {
  if (nome in ENTIDADES) return ENTIDADES[nome]
  const [, letra, acento] = /^([A-Za-z])(acute|grave|circ|tilde|uml)$/.exec(nome) ?? []
  if (!letra) throw new Error(`Não conheço ${inteira}`)
  return (letra + ACENTOS[acento]).normalize('NFC')
}

/** As mesmas palavras, sem HTML, sem link interno e sem macro. Um parágrafo por linha. */
function limpar(html) {
  const texto = html
    // A fonte escreve a mesma coisa das duas formas: a macro com 3 dados a menos é "–3 dados" nos textos das trilhas
    .replace(/@DisplayDice\[qtd:(\d+)\|sign:(minus|plus)\|dc:d20\]/g, (_, n, sinal) => `${sinal === 'minus' ? '–' : '+'}${n} dado${n === '1' ? '' : 's'}`)
    .replace(/@UUID\[[^\]]*\]\{([^}]*)\}/g, '$1')
    .replace(/<\/(p|li|div|h\d)>|<br\s*\/?>/g, '\n')
    .replace(/<[^>]+>/g, '')
    .replace(/&(\w+);/g, entidade)
    // Sobra da quebra de linha do livro, no meio da palavra
    .replace(/[\x00-\x08\x0e-\x1f]/g, '')
    .split('\n').map((l) => l.replace(/\s+/g, ' ').trim()).filter(Boolean).join('\n')
    // O requisito já é um campo do poder
    .replace(/\s*Pré-requisitos?: [^\n]*$/, '')
  if (/@\w+\[|\[\[|&\w+;/.test(texto)) throw new Error(`Sobrou marcação em: ${texto}`)
  return texto
}

const chave = (nome) => nome.normalize('NFD').replace(/\p{M}/gu, '').toLowerCase().replace(/[^a-z0-9%]+/g, ' ').trim()

/** Os textos de um pacote pelo nome. O que ainda está com o texto de exemplo do Foundry fica de fora. */
function ler(...pacotes) {
  const textos = new Map()
  for (const pacote of pacotes) {
    const raiz = join(pasta, 'packs/_source', pacote)
    for (const arquivo of readdirSync(raiz, { recursive: true })) {
      if (!arquivo.endsWith('.json') || arquivo.endsWith('_folder.json')) continue
      const { name, system } = JSON.parse(readFileSync(join(raiz, arquivo), 'utf8'))
      if (/^(Your text here\.|A descrição do seu item aqui\.)$/.test(limpar(system.description))) continue
      if (!textos.has(chave(name))) textos.set(chave(name), limpar(system.description))
    }
  }
  return textos
}

const origens = ler(`origins/${LIVRO}`)
const poderesDeOrigem = ler(`originPowers/${LIVRO}`)
const poderes = ler(...['fighterPowers', 'specialistPowers', 'occultistPowers', 'generalPowers'].map((p) => `${p}/${LIVRO}`))
const trilhas = ler(`paths/${LIVRO}`)
// "protections" não separa por livro: as três proteções são do capítulo de equipamento do livro básico
const itens = ler(`general/${LIVRO}`, 'protections')

/** Cada página traz a condição e, em citações, as outras que ela cita e definições de dicionário: fica só a condição. */
const condicoes = new Map(JSON.parse(readFileSync(join(pasta, 'packs/_source/bookrules/condi-es.json'), 'utf8')).pages.map(({ name, text }) => {
  const inteiro = limpar(text.content.replace(/<blockquote>.*?<\/blockquote>/gs, ''))
  if (!inteiro.startsWith(`${name}. `)) throw new Error(`A condição ${name} não começa pelo nome`)
  return [chave(name), inteiro.slice(name.length + 2)]
}))
/** O último parágrafo da classe é uma lista de personagens da história. */
const classes = new Map(['combatente', 'especialista', 'ocultista'].map((classe) => {
  const { name, system } = JSON.parse(readFileSync(join(pasta, `packs/_source/classes/${classe}.json`), 'utf8'))
  return [chave(name), limpar(system.description).split('\n').filter((p) => !/^\S+ Famosos: /.test(p)).join('\n')]
}))

// ---------- O que não vem da fonte ----------

/** O catálogo no singular ou com nome curto, a fonte de outro jeito. */
const OUTRA_GRAFIA = {
  'Ferramenta Favorita': 'Ferramentas Favoritas', 'Ferramenta de Trabalho': 'Ferramentas de Trabalho', Patrocinador: 'Patrocinador da Ordem',
  Foguete: 'Foguetes',
}

const SANIDADE = 'regra de Sanidade ou dano mental'
const PARANORMAL = 'regra de ritual, item ou poder paranormal'
const FORA_DA_FONTE = {
  'origem Cultista Arrependido': 'história do cenário',
  ...Object.fromEntries(['Acalentar', 'Cicatrizes Psicológicas', 'Eu Já Sabia'].map((n) => [`poder de origem ${n}`, SANIDADE])),
  'poder de origem Traços do Outro Lado': PARANORMAL,
  ...Object.fromEntries(['Camuflar Ocultismo', 'Criar Selo', 'Especialista em Elemento', 'Ferramentas Paranormais', 'Fluxo de Poder',
    'Improvisar Componentes', 'Mestre em Elemento', 'Ritual Potente', 'Ritual Predileto', 'Tatuagem Ritualística', 'Transcender']
    .map((n) => [`poder ${n}`, PARANORMAL])),
  ...Object.fromEntries(['Conduíte', 'Flagelador', 'Graduado', 'Intuitivo', 'Lâmina Paranormal'].map((n) => [`trilha ${n}`, PARANORMAL])),
  ...Object.fromEntries(['Ampliar Ritual', 'Acelerar Ritual', 'Anular Ritual', 'Canalizar o Medo', 'Poder do Flagelo', 'Absorver Agonia',
    'Medo Tangível', 'Saber Ampliado', 'Grimório Ritualístico', 'Rituais Eficientes', 'Conhecendo o Medo', 'Mente Sã', 'Presença Poderosa',
    'Presença do Medo', 'Lâmina Maldita', 'Conjuração Marcial', 'Lâmina do Medo'].map((n) => [`habilidade ${n}`, PARANORMAL])),
  'habilidade Inabalável': SANIDADE,
  'habilidade da classe Escolhido pelo Outro Lado': 'o resumo muda com o NEX e é montado em CatalogoPronto.java',
  'item Combustível': 'a fonte repete nele o texto dos cartuchos',
}

/** Termos do cenário não são Conteúdo Open Game. */
const DO_CENARIO = /\b(Ordem|Ordo Realitas|Outro Lado|Membrana)\b/
/** Se um texto novo falar disto, alguém precisa ler e decidir. */
const PARA_LER = /Sanidade|dano mental|ritua(l|is)|conjura|poder(es)? paranorma|Medo\b/
/** Já lidos: citam de passagem, sem explicar a regra. */
const LIDOS = ['origem Magnata', 'origem Vítima', 'poder Identificação Paranormal', 'item Algemas', 'condição Alquebrado', 'condição Surdo']

/** Rituais, poderes e itens paranormais não são Conteúdo Open Game: nem se procura na fonte. */
const NENHUMA = null

const copiados = {}
const mantidos = []
const vazios = []
/** @param atual o que está no arquivo: fica quando a fonte não serve */
function texto(tipo, nome, fonte, atual) {
  const quem = `${tipo} ${nome}`
  const achado = fonte?.get(chave(OUTRA_GRAFIA[nome] ?? nome))
  const motivo = !fonte ? PARANORMAL : FORA_DA_FONTE[quem] ?? (!achado ? 'não está na fonte' : DO_CENARIO.test(achado) ? 'cita um nome do cenário' : null)
  if (motivo) {
    const lista = atual ? mantidos : vazios
    lista.push(`${quem}: ${motivo}`)
    return atual
  }
  if (PARA_LER.test(achado) && !LIDOS.includes(quem)) throw new Error(`Leia antes de incluir ${quem}: ${achado}`)
  copiados[tipo] = (copiados[tipo] ?? 0) + 1
  return achado
}

/** O texto da origem traz as perícias e o poder no fim, que no catálogo são outros campos. */
const historia = new Map([...origens].map(([nome, t]) => [nome, t.split(/\nPerícias [Tt]reinadas/)[0]]))
/** O da trilha traz as quatro habilidades: "NEX 10% - A Favorita. Escolha uma arma..." */
const sobreATrilha = new Map([...trilhas].map(([nome, t]) => [nome, t.split(/\nNEX \d+% - /)[0]]))
const habilidadesDa = (nome) => new Map((trilhas.get(chave(nome)) ?? '').split(/\nNEX \d+% - /).slice(1).map((t) => {
  const ponto = t.indexOf('. ')
  return [chave(t.slice(0, ponto)), t.slice(ponto + 2)]
}))

// ---------- Gravar ----------

const RECURSOS = new URL('../../src/main/resources/op/', import.meta.url)
/** O jeito dos arquivos do OP: uma entrada por linha, com espaço depois de vírgula e dois-pontos. */
const escrever = (v) => Array.isArray(v) ? `[${v.map(escrever).join(', ')}]`
  : v && typeof v === 'object' ? `{${Object.entries(v).map(([k, x]) => `${JSON.stringify(k)}: ${escrever(x)}`).join(', ')}}`
    : JSON.stringify(v)

let diferentes = 0
function preencher(nome, mudar) {
  const url = new URL(`${nome}.json`, RECURSOS)
  const antes = readFileSync(url, 'utf8')
  const entradas = JSON.parse(antes)
  entradas.forEach(mudar)
  const depois = `[\n${entradas.map((e) => `  ${escrever(e)}`).join(',\n')}\n]\n`
  if (antes.replace(/\r\n/g, '\n') === depois) return
  diferentes++
  if (opcao !== '--conferir') writeFileSync(url, depois)
}

preencher('origens', (o) => {
  o.descricao = texto('origem', o.nome, historia, o.descricao)
  o.poder.descricao = texto('poder de origem', o.poder.nome, poderesDeOrigem, o.poder.descricao)
})
preencher('poderes', (p) => {
  p.descricao = texto(p.tipo === 'PARANORMAL' ? 'poder paranormal' : 'poder', p.nome, p.tipo === 'PARANORMAL' ? NENHUMA : poderes, p.descricao)
})
preencher('trilhas', (t) => {
  t.descricao = texto('trilha', t.nome, sobreATrilha, t.descricao)
  const daTrilha = habilidadesDa(t.nome)
  for (const h of t.habilidades) h.descricao = texto('habilidade', h.nome, daTrilha, h.descricao)
})
preencher('itens', (i) => {
  i.descricao = texto(i.tipo === 'PARANORMAL' ? 'item paranormal' : 'item', i.nome, i.tipo === 'PARANORMAL' ? NENHUMA : itens, i.descricao)
})
preencher('condicoes', (c) => {
  c.descricao = texto('condição', c.nome, condicoes, c.descricao)
})
preencher('classes', (c) => {
  c.descricao = texto('classe', c.nome, classes, c.descricao)
  c.habilidade.descricao = texto('habilidade da classe', c.habilidade.nome, poderes, c.habilidade.descricao)
})
preencher('rituais', (r) => {
  r.descricao = texto('ritual', r.nome, NENHUMA, r.descricao)
})

console.log('Copiados:', copiados, 'total', Object.values(copiados).reduce((a, b) => a + b, 0))
console.log(`Resumos do FlyRPG, mantidos (${mantidos.length}):\n  ${mantidos.join('\n  ')}`)
console.log(`Vazios no arquivo (${vazios.length}):\n  ${vazios.join('\n  ')}`)
if (opcao === '--conferir' && diferentes) {
  console.error(`${diferentes} arquivo(s) diferentes da fonte`)
  process.exitCode = 1
}
