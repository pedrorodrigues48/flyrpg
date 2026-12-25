// As cartas que a pessoa já abriu neste aparelho: a que ela abriu não volta a chegar lacrada.
import { useSyncExternalStore } from 'react'

const CHAVE = 'flyrpg.cartas-abertas'
const ouvintes = new Set<() => void>()

const guardado = () => localStorage.getItem(CHAVE) ?? '[]'

function ler(texto: string): number[] {
  try {
    const lista: unknown = JSON.parse(texto)
    return Array.isArray(lista) ? lista.filter((n) => typeof n === 'number') : []
  } catch {
    return []
  }
}

export function abrirCarta(id: number) {
  const abertas = ler(guardado())
  if (abertas.includes(id)) return
  localStorage.setItem(CHAVE, JSON.stringify([...abertas, id]))
  ouvintes.forEach((avisar) => avisar())
}

function ouvir(avisar: () => void) {
  ouvintes.add(avisar)
  return () => ouvintes.delete(avisar)
}

export function useCartasAbertas(): number[] {
  return ler(useSyncExternalStore(ouvir, guardado))
}
