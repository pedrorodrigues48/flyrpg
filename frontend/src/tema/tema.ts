import { useLayoutEffect } from 'react'
import type { Sistema } from '../api/tipos'

/**
 * Os temas visuais. Cada sistema de RPG tem o seu; "flyrpg" é o neutro,
 * das partes do portal que não são de um sistema (entrar, lista, configurações).
 * As cores e fontes de cada um estão em styles/temas/<tema>.css.
 */
export type Tema = 'flyrpg' | 'dnd5e'

export const TEMA_NEUTRO: Tema = 'flyrpg'

const TEMA_DO_SISTEMA: Record<Sistema, Tema> = {
  DND_5E: 'dnd5e',
}

/** O tema de um sistema; sem sistema (ou um que ainda não tem tema), o neutro. */
export function temaDoSistema(sistema: Sistema | undefined): Tema {
  return (sistema && TEMA_DO_SISTEMA[sistema]) ?? TEMA_NEUTRO
}

/** Liga o tema na raiz da página (html data-theme). Ao sair da tela, volta para o neutro. */
export function aplicarTema(tema: Tema) {
  document.documentElement.dataset.theme = tema
}

/** A tela que chama isto passa a usar o tema; quando ela sai, o portal volta para o neutro. */
export function useTema(tema: Tema) {
  useLayoutEffect(() => {
    aplicarTema(tema)
    return () => aplicarTema(TEMA_NEUTRO)
  }, [tema])
}
