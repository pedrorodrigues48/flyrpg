// O que cada pessoa ajusta no próprio aparelho: claro ou escuro, tamanho da letra e atalhos de teclado.
import { useSyncExternalStore } from 'react'

export type Modo = 'escuro' | 'claro'
export type Letra = 'normal' | 'grande' | 'maior'
export type Aparencia = { modo: Modo; letra: Letra; atalhos: boolean }

const CHAVE = 'flyrpg.aparencia'
const PADRAO: Aparencia = { modo: 'escuro', letra: 'normal', atalhos: true }

let atual = PADRAO
const ouvintes = new Set<() => void>()

/** O modo e a letra vão para a raiz da página; as cores estão em styles/temas e os tamanhos em styles/tokens.css. */
function aplicar() {
  const raiz = document.documentElement
  raiz.dataset.modo = atual.modo
  raiz.dataset.letra = atual.letra
}

/** Chamado uma vez, antes da primeira tela. */
export function lerAparencia() {
  try {
    atual = { ...PADRAO, ...(JSON.parse(localStorage.getItem(CHAVE) ?? '{}') as Partial<Aparencia>) }
  } catch {
    atual = PADRAO
  }
  aplicar()
}

export function mudarAparencia(mudanca: Partial<Aparencia>) {
  atual = { ...atual, ...mudanca }
  localStorage.setItem(CHAVE, JSON.stringify(atual))
  aplicar()
  ouvintes.forEach((avisar) => avisar())
}

function ouvir(avisar: () => void) {
  ouvintes.add(avisar)
  return () => ouvintes.delete(avisar)
}

export function useAparencia(): Aparencia {
  return useSyncExternalStore(ouvir, () => atual)
}
