import { readFileSync } from 'node:fs'
import { describe, expect, it } from 'vitest'

/*
  O contraste entre a letra e o fundo, medido nas cores de cada tema, no escuro e no claro.
  4,5 é o mínimo da WCAG (nível AA) para texto; 3, para barras e bordas que informam alguma coisa.
*/
function cores(tema: string, claro: boolean): Record<string, string> {
  const css = readFileSync(`src/styles/temas/${tema}.css`, 'utf8')
  const [escuro, soDoClaro = ''] = css.split("[data-modo='claro'] {")
  const ler = (texto: string) => Object.fromEntries([...texto.matchAll(/--ds-([a-z0-9-]+):\s*(#[0-9a-f]{6})/g)].map((m) => [m[1]!, m[2]!]))
  return { ...ler(escuro!), ...(claro && ler(soDoClaro)) }
}

function luminancia(hex: string) {
  const [r, g, b] = [1, 3, 5].map((i) => {
    const c = parseInt(hex.slice(i, i + 2), 16) / 255
    return c <= 0.04045 ? c / 12.92 : ((c + 0.055) / 1.055) ** 2.4
  })
  return 0.2126 * r! + 0.7152 * g! + 0.0722 * b!
}

function contraste(a: string, b: string) {
  const [claro, escuro] = [luminancia(a), luminancia(b)].sort((x, y) => y - x)
  return (claro! + 0.05) / (escuro! + 0.05)
}

const MESAS = ['mesa-funda', 'mesa', 'mesa-alta', 'mesa-realce']
const FOLHAS = ['folha', 'folha-campo', 'folha-realce']
const pares = (letras: string[], fundos: string[], minimo: number) =>
  letras.flatMap((letra) => fundos.map((fundo) => ({ letra, fundo, minimo })))

const REGRAS = [
  ...pares(['mesa-texto', 'mesa-texto-fraco', 'acento-claro', 'acento-mais-claro'], MESAS, 4.5),
  ...pares(['tinta', 'tinta-fraca', 'acento'], FOLHAS, 4.5),
  ...pares(['sobre-acento'], ['acento', 'acento-forte'], 4.5),
  // Os botões antigos: letra da cor da mesa funda sobre o acento ou sobre o texto
  ...pares(['mesa-funda'], ['acento-claro', 'mesa-texto'], 4.5),
  ...pares(['mesa-texto'], ['acento-fundo'], 4.5),
  ...pares(['pv-cheio', 'pv-baixo', 'pv-temporario', 'ouro'], ['mesa-funda', 'mesa-alta'], 3),
]

describe.each(['flyrpg', 'dnd5e'])('contraste do tema %s', (tema) => {
  it.each([
    ['escuro', false],
    ['claro', true],
  ])('no modo %s dá para ler tudo', (_nome, claro) => {
    const cor = cores(tema, claro)
    const ruins = REGRAS.map((r) => ({ ...r, valor: contraste(cor[r.letra]!, cor[r.fundo]!) }))
      .filter((r) => r.valor < r.minimo)
      .map((r) => `${r.letra} em ${r.fundo}: ${r.valor.toFixed(2)} (mínimo ${r.minimo})`)
    expect(ruins).toEqual([])
  })
})
