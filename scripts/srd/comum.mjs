// O que os geradores dividem: ler a fonte e a tradução, conferir uma contra a outra e gravar o resultado.
import { readFileSync, writeFileSync } from 'node:fs'
import { fileURLToPath } from 'node:url'

const raiz = new URL('../../', import.meta.url)
const lerJson = (url) => JSON.parse(readFileSync(url, 'utf8'))

/** Um arquivo do 5e-database (em inglês), guardado em src/test/resources/srd-fonte. */
export const fonte = (nome) => lerJson(new URL(`src/test/resources/srd-fonte/5e-SRD-${nome}.json`, raiz))

/** O que foi escrito à mão em português, com a chave igual ao "index" da fonte. */
export const traducao = (nome) => lerJson(new URL(`traducao/${nome}.json`, import.meta.url))

/** Para o script se sobrar ou faltar tradução: nada entra no catálogo pela metade. */
export function conferir(oQue, originais, traduzidas) {
  const daFonte = new Set(originais.map((o) => o.index))
  const faltam = [...daFonte].filter((index) => !traduzidas[index])
  const sobram = Object.keys(traduzidas).filter((index) => !daFonte.has(index))
  if (faltam.length || sobram.length) {
    throw new Error(`${oQue}: faltam ${JSON.stringify(faltam)}, sobram ${JSON.stringify(sobram)}`)
  }
  const codigos = Object.values(traduzidas).map((t) => t.codigo).filter(Boolean)
  const repetidos = codigos.filter((c, i) => codigos.indexOf(c) !== i)
  if (repetidos.length) throw new Error(`${oQue}: códigos repetidos ${JSON.stringify(repetidos)}`)
}

/** Uma entrada por linha: o git mostra direito o que mudou, sem o arquivo crescer à toa. */
export function gravar(nome, entradas) {
  const emOrdem = [...entradas].sort((a, b) => (a.codigo < b.codigo ? -1 : 1))
  const url = new URL(`src/main/resources/srd/${nome}.json`, raiz)
  writeFileSync(url, `[\n${emOrdem.map((e) => JSON.stringify(e)).join(',\n')}\n]\n`)
  console.log(`${nome}: ${emOrdem.length} em ${fileURLToPath(url)}`)
}

export const TIPOS_DE_DANO = {
  acid: 'ACIDO', bludgeoning: 'CONCUSSAO', slashing: 'CORTANTE', lightning: 'ELETRICO', force: 'ENERGIA', fire: 'FOGO',
  cold: 'FRIO', necrotic: 'NECROTICO', piercing: 'PERFURANTE', psychic: 'PSIQUICO', radiant: 'RADIANTE',
  thunder: 'TROVEJANTE', poison: 'VENENO',
}

const MOEDAS = { cp: 'PC', sp: 'PP', ep: 'PE', gp: 'PO', pp: 'PL' }
export const preco = (custo) => ({ quantidade: custo.quantity, moeda: MOEDAS[custo.unit] })

/** O português de um círculo: o formato está no README desta pasta. */
function traducaoDoCirculo(circulo) {
  const texto = readFileSync(new URL(`traducao/magias/circulo-${circulo}.md`, import.meta.url), 'utf8')
  return Object.fromEntries(texto.split(/^## /m).slice(1).map((bloco) => {
    const [titulo, ...linhas] = bloco.trimEnd().split(/\r?\n/)
    const [index, nome] = titulo.split(' · ')
    const comeca = (marca) => linhas.find((l) => l.startsWith(marca))?.slice(marca.length) ?? null
    return [index, {
      codigo: slug(nome),
      nome,
      descricao: linhas.filter((l) => !l.startsWith('+ ') && !l.startsWith('M: ')).join('\n').trim(),
      emCirculosMaiores: comeca('+ '),
      material: comeca('M: '),
    }]
  }))
}
export const slug = (nome) => nome.normalize('NFD').replace(/\p{M}/gu, '').toLowerCase().replace(/[^a-z0-9]+/g, '-').replace(/^-|-$/g, '')

export const magiasEmPortugues = () => Object.assign({}, ...Array.from({ length: 10 }, (_, circulo) => traducaoDoCirculo(circulo)))

// ---------- Conferir contra o inglês ----------

const todos = (texto, exp) => [...texto.matchAll(exp)].map((m) => m[1])
const emOrdem = (lista) => [...lista].sort().join(' ')
const decimal = (n) => String(Math.round(n * 10) / 10).replace('.', ',')

/** Para o script se um parágrafo, um dado, uma CD ou uma distância do inglês não estiver no português. */
export function mesmoQueAFonte(index, linhas, originais) {
  const contadas = linhas.filter((l) => !l.startsWith('+'))
  if (contadas.length !== originais.length) {
    throw new Error(`${index}: ${contadas.length} linhas em português e ${originais.length} em inglês`)
  }
  const [portugues, ingles] = [linhas.join('\n'), originais.join('\n')]
  const dados = /(\d+d\d+(?: [+-] \d+)?)/g
  if (emOrdem(todos(portugues, dados)) !== emOrdem(todos(ingles, dados))) throw new Error(`${index}: os dados não batem`)
  if (emOrdem(todos(portugues, /CD (\d+)/g)) !== emOrdem(todos(ingles, /DC (?:of )?(\d+)/g))) {
    throw new Error(`${index}: as CDs não batem`)
  }
  for (const pes of todos(ingles, /(?<!d)\b(\d+)[- ](?:feet|foot|ft)\b/g).map(Number)) {
    const metros = decimal(pes * 0.3)
    if (!portugues.includes(`${metros} m`) && !portugues.includes(`${pes * 30} cm`) && !portugues.includes(`${metros} ×`)
      && !portugues.includes(`${metros} a `)) {
      throw new Error(`${index}: não achei ${pes} pés (${metros} m) no português`)
    }
  }
}
