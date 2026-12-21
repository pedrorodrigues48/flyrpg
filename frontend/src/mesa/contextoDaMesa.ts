// A mesa ao vivo: o servidor avisa "algo mudou" e a tela busca de novo o que é dela.
import { createContext, useContext, useEffect, useRef } from 'react'

export type Presente = { nome: string; mestre: boolean }
export type AvisoDaMesa = { tipo: string; dados: unknown }
export type Ouvinte = (aviso: AvisoDaMesa) => void

export type Mesa = {
  conectado: boolean
  presentes: Presente[]
  ouvir: (ouvinte: Ouvinte) => () => void
}

/** Fora de uma mesa (ou nos testes) ninguém avisa nada, e as telas voltam a buscar de tempos em tempos. */
export const SemMesa: Mesa = { conectado: false, presentes: [], ouvir: () => () => undefined }

export const ContextoDaMesa = createContext<Mesa>(SemMesa)

export function useMesa(): Mesa {
  return useContext(ContextoDaMesa)
}

/** Chama `aoAvisar` toda vez que a mesa avisa um destes tipos de mudança. */
export function useAoVivo(tipos: string[], aoAvisar: () => void) {
  const mesa = useMesa()
  const atual = useRef(aoAvisar)
  useEffect(() => {
    atual.current = aoAvisar
  })
  const chave = tipos.join(',')
  useEffect(() => {
    const quais = chave.split(',')
    return mesa.ouvir((aviso) => {
      if (quais.includes(aviso.tipo)) atual.current()
    })
  }, [mesa, chave])
}

/** Busca de tempos em tempos só enquanto a mesa ao vivo não está conectada. */
export function useBuscaDeReserva(buscar: () => void, segundos: number) {
  const { conectado } = useMesa()
  const atual = useRef(buscar)
  useEffect(() => {
    atual.current = buscar
  })
  useEffect(() => {
    if (conectado) return
    const relogio = setInterval(() => atual.current(), segundos * 1000)
    return () => clearInterval(relogio)
  }, [conectado, segundos])
}

export function enderecoDaMesa(campanhaId: number, token: string, local: Location = window.location): string {
  const protocolo = local.protocol === 'https:' ? 'wss' : 'ws'
  return `${protocolo}://${local.host}/ws/mesa?campanha=${campanhaId}&token=${encodeURIComponent(token)}`
}
