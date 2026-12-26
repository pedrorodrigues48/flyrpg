import { useLayoutEffect } from 'react'
import { useLocation } from 'react-router'
import type { Sistema } from '../api/tipos'
import { sistemaDoEndereco } from '../sistemas/endereco'
import { pintarBarraDoNavegador } from './aparencia'

/**
 * Os temas visuais. Cada sistema de RPG tem o seu; "flyrpg" é o neutro,
 * das partes do portal que não são de um sistema (a escolha, Minha conta, erros).
 * As cores e fontes de cada um estão em styles/temas/<tema>.css.
 */
export type Tema = 'flyrpg' | 'dnd5e'

export const TEMA_NEUTRO: Tema = 'flyrpg'

const TEMA_DO_SISTEMA: Partial<Record<Sistema, Tema>> = {
  DND_5E: 'dnd5e',
}

/** O tema de um sistema; sem sistema (ou um que ainda não tem tema), o neutro. */
export function temaDoSistema(sistema: Sistema | undefined): Tema {
  return (sistema && TEMA_DO_SISTEMA[sistema]) ?? TEMA_NEUTRO
}

/** O endereço diz o sistema, e o sistema diz o tema. Entrar e criar conta usam o do mapa: o desenho delas é ele. */
export function temaDoEndereco(caminho: string): Tema {
  return /^\/(entrar|cadastrar)$/.test(caminho) ? 'dnd5e' : temaDoSistema(sistemaDoEndereco(caminho))
}

/** Liga o tema na raiz da página (html data-theme). Ao sair da tela, volta para o neutro. */
export function aplicarTema(tema: Tema) {
  document.documentElement.dataset.theme = tema
  pintarBarraDoNavegador()
}

/** Só para telas de fora de um sistema que têm a cara de um (o convite de uma campanha). Ao sair, volta o neutro. */
export function useTema(tema: Tema) {
  useLayoutEffect(() => {
    aplicarTema(tema)
    return () => aplicarTema(TEMA_NEUTRO)
  }, [tema])
}

/** Uma vez só, em volta de todas as telas: cada mudança de endereço liga o tema dele. */
export function useTemaDoEndereco() {
  const { pathname } = useLocation()
  const tema = temaDoEndereco(pathname)
  useLayoutEffect(() => aplicarTema(tema), [tema, pathname])
}
