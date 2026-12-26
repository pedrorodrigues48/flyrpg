import { useOutletContext } from 'react-router'
import type { ErroDaApi } from '../../api/cliente'
import type { Caracteristicas, Estado, FichaCompleta, Magias } from '../../api/tipos'

/** O que a página do personagem passa para cada aba. */
export type DoPersonagem = {
  id: number
  ficha: FichaCompleta
  estado: Estado | undefined
  /** As magias ficam aqui em cima porque o HUD também mostra os espaços de magia. */
  magias: { dados: Magias | undefined; erro: ErroDaApi | undefined }
  caracteristicas: { dados: Caracteristicas | undefined; erro: ErroDaApi | undefined }
  recarregarCaracteristicas: () => void
  /** Também carrega de novo a ficha, o estado e as magias: uma característica pode mudar todos. */
  trocarCaracteristicas: (novas: Caracteristicas) => void
  recarregarFicha: () => void
  recarregarEstado: () => void
  recarregarMagias: () => void
  trocarEstado: (estado: Estado) => void
  /** Mostra a lista de outra classe que conjura. */
  verMagiasDe: (classe: string) => void
  trocarMagias: (magias: Magias) => void
}

export function useDoPersonagem(): DoPersonagem {
  return useOutletContext<DoPersonagem>()
}
