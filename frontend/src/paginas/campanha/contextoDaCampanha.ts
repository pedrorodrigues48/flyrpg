import { useOutletContext } from 'react-router'
import type { Campanha } from '../../api/tipos'

/** O que a página da campanha entrega para a aba que está aberta. */
export type CampanhaAberta = {
  campanha: Campanha
  souMestre: boolean
  trocar: (campanha: Campanha) => void
  recarregar: () => void
}

export const useCampanha = () => useOutletContext<CampanhaAberta>()
