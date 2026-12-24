import { readFileSync } from 'node:fs'
import { conferir, fonte, gravar, mesmoQueAFonte, slug } from './comum.mjs'

const ATRIBUTOS = { str: 'FORCA', dex: 'DESTREZA', con: 'CONSTITUICAO', int: 'INTELIGENCIA', wis: 'SABEDORIA', cha: 'CARISMA' }

/** O SRD 5.1 só traz um talento. */
export function gerarTalentos() {
  const texto = readFileSync(new URL('traducao/talentos.md', import.meta.url), 'utf8').replace(/\r/g, '')
  const traduzidos = Object.fromEntries(texto.split(/^## /m).slice(1).map((bloco) => {
    const [titulo, ...linhas] = bloco.trimEnd().split('\n')
    const [index, nome] = titulo.split(' · ')
    return [index, { codigo: slug(nome), nome, linhas }]
  }))
  const originais = fonte('Feats')
  conferir('talentos', originais, traduzidos)
  gravar('talentos', originais.map((f) => {
    const { codigo, nome, linhas } = traduzidos[f.index]
    mesmoQueAFonte(f.index, linhas, f.desc)
    return {
      codigo, nome, original: f.index, efeitos: [],
      dados: {
        descricao: linhas.join('\n'),
        minimos: Object.fromEntries(f.prerequisites.map((p) => [ATRIBUTOS[p.ability_score.index], p.minimum_score])),
        conjura: false, usos: null, ativavel: false, danoExtra: null,
      },
    }
  }))
}
