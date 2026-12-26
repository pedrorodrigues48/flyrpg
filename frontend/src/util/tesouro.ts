import type { Bolsa } from '../api/tipos'
import { formatarNumero, MOEDAS } from './formato'

/** Divide as moedas em partes iguais; o que sobra vai, uma moeda por vez, para os primeiros. */
export function dividir(total: number, partes: number): number[] {
  const base = Math.floor(total / partes)
  const resto = total % partes
  return Array.from({ length: partes }, (_, i) => base + (i < resto ? 1 : 0))
}

export const SEM_MOEDAS: Bolsa = { pc: 0, pp: 0, pe: 0, po: 0, pl: 0 }

export const temMoedas = (bolsa: Bolsa) => MOEDAS.some((m) => bolsa[m.chave] > 0)

/** "2 pl, 50 po, 5 pp". */
export function bolsaEscrita(bolsa: Bolsa): string {
  return MOEDAS.filter((m) => bolsa[m.chave] > 0)
    .map((m) => `${formatarNumero(bolsa[m.chave])} ${m.chave}`)
    .join(', ')
}
