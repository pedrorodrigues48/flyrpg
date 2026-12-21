// Prévia das regras de criação, só para a tela avisar antes de enviar.
// Quem decide de verdade é a API (CompraDePontos.java e ValoresPadrao.java).
import type { Atributos } from '../api/tipos'

export const VALORES_PADRAO = [15, 14, 13, 12, 10, 8]

export const PONTOS_DA_COMPRA = 27
export const MINIMO_DA_COMPRA = 8
export const MAXIMO_DA_COMPRA = 15
const CUSTO = [0, 1, 2, 3, 4, 5, 7, 9]

export function custoDoValor(valor: number): number {
  const custo = CUSTO[valor - MINIMO_DA_COMPRA]
  if (custo === undefined) throw new Error(`Na compra de pontos cada valor vai de 8 a 15, veio ${valor}`)
  return custo
}

export function pontosGastos(atributos: Atributos): number {
  return Object.values(atributos).reduce((total, valor) => total + custoDoValor(valor), 0)
}

/** Modificador de um valor de atributo: 10 e 11 dão +0, cada 2 pontos a mais somam 1. */
export function modificador(valor: number): number {
  return Math.floor((valor - 10) / 2)
}
