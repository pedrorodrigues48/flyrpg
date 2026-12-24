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
  const codigos = Object.values(traduzidas).map((t) => t.codigo)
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
