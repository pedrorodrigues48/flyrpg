// O texto dos traços das raças e da característica do antecedente. Os números já estão nas regras: aqui é só para ler.
import { readFileSync } from 'node:fs'
import { conferir, fonte, gravar, magiasEmPortugues, mesmoQueAFonte, TIPOS_DE_DANO } from './comum.mjs'

/** O site usa a sub-raça quando o SRD tem uma. */
const RACAS = {
  'anao-da-colina': ['dwarf', 'hill-dwarf'], 'alto-elfo': ['elf', 'high-elf'], 'halfling-pes-leves': ['halfling', 'lightfoot-halfling'],
  humano: ['human'], draconato: ['dragonborn'], 'gnomo-das-rochas': ['gnome', 'rock-gnome'], 'meio-elfo': ['half-elf'],
  'meio-orc': ['half-orc'], tiefling: ['tiefling'],
}
const DRAGOES = {
  black: 'Negro', blue: 'Azul', brass: 'de Latão', bronze: 'de Bronze', copper: 'de Cobre', gold: 'de Ouro', green: 'Verde', red: 'Vermelho',
  silver: 'de Prata', white: 'Branco',
}
const DANOS = { ACIDO: 'ácido', ELETRICO: 'elétrico', FOGO: 'fogo', FRIO: 'frio', VENENO: 'veneno' }
const SALVAGUARDAS = { dex: 'Destreza', con: 'Constituição' }
const metros = (pes) => `${String(Math.round(pes * 3) / 10).replace('.', ',')} m`

function sopro({ size, type }) {
  if (type === 'cone') return `cone de ${metros(size)}`
  if (type === 'line') return `linha de ${metros(size)}`
  throw new Error(`Não conheço a forma ${type}`)
}

/** Na fonte, cada tipo de dragão é um traço à parte; no SRD é uma tabela só. */
function tabelaDosDragoes(tracos) {
  const linhas = tracos.filter((t) => t.parent?.index === 'draconic-ancestry').map(({ index, trait_specific: t }) => {
    const [dragao, dano, salva] = [
      DRAGOES[index.replace('draconic-ancestry-', '')], DANOS[TIPOS_DE_DANO[t.damage_type.index]], SALVAGUARDAS[t.breath_weapon.dc.dc_type.index],
    ]
    if (!dragao || !dano || !salva) throw new Error(`${index}: falta traduzir`)
    return `| ${dragao} | ${dano} | ${sopro(t.breath_weapon.area_of_effect)} (salvaguarda de ${salva}) |`
  })
  if (linhas.length !== 10) throw new Error(`Eram 10 dragões, vieram ${linhas.length}`)
  return ['| Dragão | Tipo de dano | Sopro |', ...linhas].join('\n')
}

export function gerarTracos() {
  const texto = readFileSync(new URL('traducao/tracos.md', import.meta.url), 'utf8').replace(/\r/g, '')
  const emPortugues = Object.fromEntries(texto.split(/^## /m).slice(1).map((bloco) => {
    const [titulo, ...linhas] = bloco.trimEnd().split('\n')
    const [index, nome] = titulo.split(' · ')
    return [index, { nome, linhas }]
  }))
  const [acolito] = fonte('Backgrounds')
  const tracos = fonte('Traits')
  const comTexto = [...tracos.filter((t) => !t.parent), { ...acolito.feature, index: 'shelter-of-the-faithful' }]
  conferir('traços', comTexto, emPortugues)

  const magias = magiasEmPortugues()
  const pronto = Object.fromEntries(comTexto.map(({ index, desc }) => {
    const { nome, linhas } = emPortugues[index]
    mesmoQueAFonte(index, linhas, desc)
    const descricao = linhas.join('\n').replace(/\[([a-z-]+)\]/g, (_, m) => magias[m]?.nome ?? (() => { throw new Error(`${index}: não conheço "${m}"`) })())
    return [index, { nome, descricao: index === 'draconic-ancestry' ? `${descricao}\n${tabelaDosDragoes(tracos)}` : descricao }]
  }))

  const daRaca = Object.fromEntries([...fonte('Races').map((r) => [r.index, r.traits]), ...fonte('Subraces').map((r) => [r.index, r.racial_traits])])
  gravar('tracos', [
    ...Object.entries(RACAS).map(([codigo, partes]) => ({
      codigo, original: partes.at(-1), dados: { tracos: partes.flatMap((p) => daRaca[p]).map((t) => pronto[t.index]) },
    })),
    { codigo: 'acolito', original: acolito.index, dados: { tracos: [pronto['shelter-of-the-faithful']] } },
  ])
}
