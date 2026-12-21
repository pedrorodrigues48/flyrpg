import { useOutletContext } from 'react-router'
import type { Estado, FichaCompleta } from '../../api/tipos'

/** O que a página do personagem passa para cada aba. */
export type DoPersonagem = {
  id: number
  ficha: FichaCompleta
  estado: Estado | undefined
  recarregarFicha: () => void
  recarregarEstado: () => void
  trocarEstado: (estado: Estado) => void
}

export function useDoPersonagem(): DoPersonagem {
  return useOutletContext<DoPersonagem>()
}
