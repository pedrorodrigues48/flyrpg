// Se a API está respondendo. O cliente da API avisa a cada pedido; as telas acompanham com useConexao().
import { useSyncExternalStore } from 'react'

export type Conexao = {
  caiu: boolean
  /** De quando é a cópia mais antiga que está na tela. */
  guardadoEm: Date | null
  /** Quantas vezes a conexão voltou: quem mostra dados busca de novo quando muda. */
  voltas: number
}

let atual: Conexao = { caiu: false, guardadoEm: null, voltas: 0 }
const ouvintes = new Set<() => void>()

function trocar(nova: Conexao) {
  atual = nova
  ouvintes.forEach((avisar) => avisar())
}

export function respondeu() {
  if (atual.caiu) trocar({ caiu: false, guardadoEm: null, voltas: atual.voltas + 1 })
}

export function naoRespondeu() {
  if (!atual.caiu) trocar({ ...atual, caiu: true })
}

export function mostrouGuardado(em: Date) {
  if (!atual.guardadoEm || em < atual.guardadoEm) trocar({ ...atual, guardadoEm: em })
}

function ouvir(avisar: () => void) {
  ouvintes.add(avisar)
  return () => ouvintes.delete(avisar)
}

export function useConexao(): Conexao {
  return useSyncExternalStore(ouvir, () => atual)
}
