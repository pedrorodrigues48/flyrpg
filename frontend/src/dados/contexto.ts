import { createContext, useContext } from 'react'
import type { ErroDaApi } from '../api/cliente'
import type { Modo, Rolagem } from '../api/tipos'

export type Bandeja = {
  modo: Modo
  trocarModo: (modo: Modo) => void
  historico: Rolagem[]
  /** A rolagem que acabou de acontecer, para mostrar em destaque. */
  ultima: Rolagem | null
  ocupado: boolean
  erro: ErroDaApi | null
  rolar: (expressao: string, descricao?: string) => Promise<void>
  /** Põe na bandeja uma rolagem que o servidor fez sozinho (teste contra a morte, concentração). */
  registrar: (rolagem: Rolagem) => void
}

export const ContextoDaBandeja = createContext<Bandeja | null>(null)

export function useBandeja(): Bandeja {
  const bandeja = useContext(ContextoDaBandeja)
  if (!bandeja) throw new Error('useBandeja precisa estar dentro do ProvedorDaBandeja')
  return bandeja
}

/** Vantagem e desvantagem só valem para um d20 sozinho, com ou sem bônus (regra da API). */
export function modoPara(expressao: string, modo: Modo): Modo {
  return /^\s*1?d20\s*([+-]\s*\d+\s*)*$/i.test(expressao) ? modo : 'NORMAL'
}
