import { readFileSync } from 'node:fs'
import { describe, expect, it } from 'vitest'

/*
  O contraste entre a letra e o fundo, medido nas cores de cada tema, de dia e de noite.
  Um tema de sistema herda do neutro o que não escreve, como no navegador.
  4,5 é o mínimo da WCAG (nível AA) para texto; 3, para barras e bordas que informam alguma coisa.
*/
function cores(tema: string, noite: boolean): Record<string, string> {
  const ler = (arquivo: string) => {
    const css = readFileSync(`src/styles/temas/${arquivo}.css`, 'utf8')
    const [dia, soDaNoite = ''] = css.split("[data-modo='escuro'] {")
    const pares = (texto: string) => Object.fromEntries([...texto.matchAll(/--(?:ds|op)-([a-z0-9-]+):\s*(#[0-9a-f]{6})/g)].map((m) => [m[1]!, m[2]!]))
    return { ...pares(dia!), ...(noite && pares(soDaNoite)) }
  }
  return { ...ler('flyrpg'), ...(tema !== 'flyrpg' && ler(tema)) }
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

const PV = ['pv-cheio', 'pv-baixo', 'pv-critico', 'pv-temporario', 'ouro', 'perigo']
const REGRAS = [
  ...pares(['mesa-texto', 'mesa-texto-fraco', 'acento-claro', 'acento-mais-claro'], [...MESAS, 'acento-fundo'], 4.5),
  ...pares(PV, MESAS, 4.5),
  ...pares(['tinta', 'tinta-fraca', 'acento', 'acento-forte'], [...FOLHAS, 'folha-acento-fundo'], 4.5),
  ...pares(PV.map((c) => `folha-${c}`), FOLHAS, 4.5),
  // Avisos de erro
  ...pares(['mesa-texto', 'perigo'], ['perigo-fundo'], 4.5),
  ...pares(['tinta', 'folha-perigo'], ['folha-perigo-fundo'], 4.5),
  // Botões: a letra no botão e o botão no fundo
  ...pares(['sobre-acento'], ['acento', 'acento-forte'], 4.5),
  ...pares(['mesa-sobre-botao'], ['mesa-botao', 'mesa-botao-forte'], 4.5),
  ...pares(['mesa-botao'], ['mesa'], 3),
  ...pares(['contorno'], ['folha', 'folha-campo'], 3),
  ...pares(['chao-texto'], ['chao'], 4.5),
  ...pares(['sobre-lacre'], ['lacre', 'lacre-forte'], 4.5),
  // O número em cada cor de dado
  ...pares(['numero-do-dado'], ['dado-mar', 'dado-vinho', 'dado-mata', 'dado-ambar', 'dado-noite'], 4.5),
  ...pares(['numero-do-dado-osso'], ['dado-osso'], 4.5),
  // Os cartões da escolha do sistema
  ...pares(['cartao-dnd-texto'], ['cartao-dnd'], 4.5),
  ...pares(['cartao-dnd-pe-texto'], ['cartao-dnd-pe'], 4.5),
  ...pares(['cartao-dnd-sobre'], ['cartao-dnd-botao'], 4.5),
  ...pares(['cartao-op-texto'], ['cartao-op', 'cartao-op-pe-texto'], 4.5),
  ...pares(['cartao-op-pe-texto'], ['cartao-op-pe'], 4.5),
  ...pares(['cartao-outros-texto'], ['cartao-outros'], 4.5),
  // O mapa de entrar: o logo e a frase ficam na terra
  ...pares(['mapa-traco', 'tinta'], ['mapa-terra', 'mapa-claro'], 4.5),
]

// Só do OP: a pasta, a etiqueta do NEX, as barras de Sanidade e Esforço e os dados
const REGRAS_DO_OP = [
  ...pares(['pasta-texto'], ['pasta', 'pasta-aba'], 4.5),
  ...pares(['pasta-perigo'], ['pasta'], 4.5),
  ...pares(['acento', 'barbante'], ['pasta'], 3),
  ...pares(['sobre-etiqueta'], ['etiqueta'], 4.5),
  ...pares(['sanidade', 'esforco'], FOLHAS, 4.5),
  // O dado é só o contorno, direto na folha
  ...pares(['dado-mar', 'dado-vinho', 'dado-mata', 'dado-ambar', 'dado-noite', 'dado-osso'], FOLHAS, 3),
]

describe.each(['flyrpg', 'dnd5e', 'op'])('contraste do tema %s', (tema) => {
  it.each([
    ['dia', false],
    ['noite', true],
  ])('de %s dá para ler tudo', (_nome, noite) => {
    const cor = cores(tema, noite)
    const ruins = [...REGRAS, ...(tema === 'op' ? REGRAS_DO_OP : [])].map((r) => ({ ...r, valor: contraste(cor[r.letra]!, cor[r.fundo]!) }))
      .filter((r) => !(r.valor >= r.minimo))
      .map((r) => `${r.letra} em ${r.fundo}: ${r.valor.toFixed(2)} (mínimo ${r.minimo})`)
    expect(ruins).toEqual([])
  })
})
