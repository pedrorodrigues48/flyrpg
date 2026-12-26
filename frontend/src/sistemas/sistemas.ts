import type { ComponentType } from 'react'
import type { Sistema } from '../api/tipos'
import { Brasao } from './dnd5e/Brasao'
import { CartaLacrada } from './dnd5e/CartaLacrada'

/**
 * O que cada sistema de RPG desenha no portal, além das cores e letras do tema.
 * As telas do portal não sabem o que é um brasão: pedem o emblema do personagem, e o sistema dele decide.
 */
export type PropsDoEmblema = {
  /** O id do personagem: o mesmo personagem tem sempre o mesmo desenho. */
  semente: number
  /** A classe, a ocupação... o que o sistema usa para escolher o símbolo. */
  papel: string
  className?: string
}
/** O handout ainda fechado. O nome do botão é "Abrir" e o título, em qualquer sistema. */
export type PropsDaCarta = { titulo: string; aoAbrir: () => void }
export type VisualDoSistema = { Emblema: ComponentType<PropsDoEmblema>; Carta: ComponentType<PropsDaCarta> }

/** Aparecem na escolha, mas ainda não abrem. */
export const EM_CONSTRUCAO: Sistema[] = ['OP']

export const VISUAIS: Partial<Record<Sistema, VisualDoSistema>> = {
  DND_5E: { Emblema: Brasao, Carta: CartaLacrada },
}
