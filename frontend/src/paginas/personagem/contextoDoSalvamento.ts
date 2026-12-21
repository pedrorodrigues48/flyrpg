// O contexto do salvar automático (os componentes ficam em Salvamento.tsx).
import { createContext, useContext } from 'react'

export type SituacaoDoSalvamento = 'parado' | 'salvando' | 'salvo' | 'erro'

export type Salvamento = {
  situacao: SituacaoDoSalvamento
  erro: string | null
  /** Roda a gravação na fila (uma de cada vez, na ordem dos cliques) e atualiza o aviso. */
  salvar: <T>(gravar: () => Promise<T>) => Promise<T | undefined>
}

export const ContextoDoSalvamento = createContext<Salvamento | null>(null)

export function useSalvamento(): Salvamento {
  const salvamento = useContext(ContextoDoSalvamento)
  if (!salvamento) throw new Error('useSalvamento fora do ProvedorDoSalvamento')
  return salvamento
}
