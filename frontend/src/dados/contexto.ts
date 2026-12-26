import { createContext, useContext, useEffect } from 'react'
import type { ErroDaApi } from '../api/cliente'
import type { DestinoDaRolagem } from '../api/fly'
import type { Modo, Rolagem } from '../api/tipos'

export type Bandeja = {
  modo: Modo
  trocarModo: (modo: Modo) => void
  historico: Rolagem[]
  /** A rolagem que acabou de acontecer, para mostrar em destaque. */
  ultima: Rolagem | null
  ocupado: boolean
  erro: ErroDaApi | null
  /** @param modo só quando a tela já sabe qual é: no OP, a ficha diz se fica o maior ou o menor */
  rolar: (expressao: string, descricao?: string, secreta?: boolean, modo?: Modo) => Promise<void>
  /** A tela aberta diz de onde são as rolagens (ficha ou campanha); null ao sair dela. */
  definirDestino: (destino: DestinoDaRolagem | null) => void
  /** Põe na bandeja uma rolagem que o servidor fez sozinho (teste contra a morte, concentração). */
  registrar: (rolagem: Rolagem) => void
}

export const ContextoDaBandeja = createContext<Bandeja | null>(null)

export function useBandeja(): Bandeja {
  const bandeja = useContext(ContextoDaBandeja)
  if (!bandeja) throw new Error('useBandeja precisa estar dentro do ProvedorDaBandeja')
  return bandeja
}

/** Enquanto a tela está aberta, tudo que se rola vai para este personagem ou esta campanha. */
export function useDestinoDaRolagem(personagemId?: number, campanhaId?: number) {
  const { definirDestino } = useBandeja()
  useEffect(() => {
    definirDestino({ personagemId, campanhaId })
    return () => definirDestino(null)
  }, [definirDestino, personagemId, campanhaId])
}

/** Vantagem e desvantagem só valem para um d20 sozinho, com ou sem bônus (regra da API). */
export function modoPara(expressao: string, modo: Modo): Modo {
  return /^\s*1?d20\s*([+-]\s*\d+\s*)*$/i.test(expressao) ? modo : 'NORMAL'
}
