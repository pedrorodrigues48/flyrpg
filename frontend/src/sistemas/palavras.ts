// O que muda de nome de um sistema para o outro nas telas da campanha, num lugar só.
import type { PersonagemNaMesa, Sistema } from '../api/tipos'

type Palavras = {
  personagem: string
  personagens: string
  /** Quem o mestre põe do outro lado. */
  adversario: string
  adversarios: string
  nenhumAdversario: string
  umAdversario: string
  /** A tela com todos eles. */
  lista: string
  defesa: string
  /** Quem é o personagem, em uma linha. */
  quem: (p: PersonagemNaMesa) => string
}

export const PALAVRAS: Record<Sistema, Palavras> = {
  DND_5E: {
    personagem: 'Personagem', personagens: 'Personagens', adversario: 'Monstro', adversarios: 'Monstros', nenhumAdversario: 'Nenhum monstro',
    umAdversario: 'um monstro', lista: 'Bestiário', defesa: 'CA', quem: (p) => `${p.raca}, ${p.classe.toLowerCase()}, nível ${p.nivel}`,
  },
  OP: {
    personagem: 'Agente', personagens: 'Agentes', adversario: 'Ameaça', adversarios: 'Ameaças', nenhumAdversario: 'Nenhuma ameaça',
    umAdversario: 'uma ameaça', lista: 'Ameaças', defesa: 'Defesa',
    quem: (p) => [p.classe, p.raca?.toLowerCase(), `NEX ${p.nivel}%`].filter(Boolean).join(', '),
  },
}
