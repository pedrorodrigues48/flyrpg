// O que cada pessoa ajusta no próprio aparelho: claro ou escuro, tamanho da letra, cor dos dados e atalhos de teclado.
import { useSyncExternalStore } from 'react'

export type Modo = 'escuro' | 'claro'
export type Letra = 'normal' | 'grande' | 'maior'
export type CorDoDado = 'mar' | 'vinho' | 'mata' | 'ambar' | 'noite' | 'osso'
export type Aparencia = { modo: Modo; letra: Letra; atalhos: boolean; dado: CorDoDado }

const CHAVE = 'flyrpg.aparencia'
const PADRAO: Aparencia = { modo: 'claro', letra: 'normal', atalhos: true, dado: 'mar' }

let atual = PADRAO
const ouvintes = new Set<() => void>()

/** O modo e a letra vão para a raiz da página; as cores estão em styles/temas e os tamanhos em styles/tokens.css. */
function aplicar() {
  const raiz = document.documentElement
  raiz.dataset.modo = atual.modo
  raiz.dataset.letra = atual.letra
  raiz.dataset.dado = atual.dado
  pintarBarraDoNavegador()
}

/** A barra do navegador e a do app instalado acompanham o topo da página, no tema e no modo de agora. */
export function pintarBarraDoNavegador() {
  const cor = getComputedStyle(document.documentElement).getPropertyValue('--ds-mesa-funda').trim()
  if (cor) document.querySelector('meta[name="theme-color"]')?.setAttribute('content', cor)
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
