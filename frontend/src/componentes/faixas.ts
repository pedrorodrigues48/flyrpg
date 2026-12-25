import type { FaixaDePv } from '../api/tipos'

/** Como o personagem ou o monstro parece estar, para quem não pode ver o número. */
export const FAIXAS: Record<FaixaDePv, string> = {
  CHEIO: 'Bem',
  BAIXO: 'Ferido',
  CRITICO: 'Muito ferido',
  CAIDO: 'Caído',
  MORTO: 'Morto',
}
