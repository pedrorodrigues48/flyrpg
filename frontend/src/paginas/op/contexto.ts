import { useOutletContext } from 'react-router'
import type { Agente, CatalogoDoOp } from '../../api/op'

/** O que a pasta do agente passa para cada aba. */
export type DoAgente = {
  agente: Agente
  catalogo: CatalogoDoOp
  /** Faz a mudança na API e mostra a ficha que voltou. O erro aparece no aviso da pasta. */
  mudar: (acao: () => Promise<Agente>) => Promise<Agente | undefined>
  /** Como o mudar, para o que devolve mais que a ficha (uma rolagem). */
  rolar: <T extends { agente: Agente }>(acao: () => Promise<T>) => Promise<T | undefined>
  /** Dados a mais ou a menos na próxima rolagem: uma ajuda ou um problema do momento. */
  dadosAMais: number
  mudarDadosAMais: (quantos: number) => void
}

export const useDoAgente = () => useOutletContext<DoAgente>()
