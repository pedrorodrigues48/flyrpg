import { useCallback, useEffect, useRef, useState, type ReactNode } from 'react'
import { rolagens, type DestinoDaRolagem } from '../api/fly'
import type { Modo, Rolagem } from '../api/tipos'
import { useSistema } from '../sistemas/endereco'
import { comoErro, useAcao } from '../util/usarDados'
import { ContextoDaBandeja, modoPara } from './contexto'

const QUANTAS_NO_HISTORICO = 30

/** Guarda o histórico de rolagens e o modo (vantagem/desvantagem) para todas as telas. */
export function ProvedorDaBandeja({ children }: { children: ReactNode }) {
  const [modo, setModo] = useState<Modo>('NORMAL')
  const [historico, setHistorico] = useState<Rolagem[]>([])
  const [ultima, setUltima] = useState<Rolagem | null>(null)
  const acao = useAcao()
  // Vantagem e desvantagem são do D&D: o que ficou marcado lá não vale aqui
  const sistema = useSistema()
  const { executar } = acao
  const destino = useRef<DestinoDaRolagem | null>(null)
  const definirDestino = useCallback((novo: DestinoDaRolagem | null) => {
    destino.current = novo
  }, [])

  useEffect(() => {
    rolagens.historico(QUANTAS_NO_HISTORICO).then(setHistorico, (e: unknown) => console.warn(comoErro(e).message))
  }, [])

  function registrar(rolagem: Rolagem) {
    setUltima(rolagem)
    setHistorico((antes) => [rolagem, ...antes.filter((r) => r.id !== rolagem.id)].slice(0, QUANTAS_NO_HISTORICO))
  }

  async function rolar(expressao: string, descricao?: string, secreta?: boolean, modoCerto?: Modo) {
    const rolagem = await executar(() =>
      rolagens.rolar(expressao, modoCerto ?? (sistema === 'DND_5E' ? modoPara(expressao, modo) : 'NORMAL'), descricao, {
        ...destino.current,
        secreta: secreta || undefined,
      }),
    )
    if (rolagem) registrar(rolagem)
  }

  return (
    <ContextoDaBandeja.Provider
      value={{ modo, trocarModo: setModo, historico, ultima, ocupado: acao.ocupado, erro: acao.erro, rolar, registrar, definirDestino }}
    >
      {children}
    </ContextoDaBandeja.Provider>
  )
}
