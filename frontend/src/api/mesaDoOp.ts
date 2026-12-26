// A campanha do OP: o que só ela tem. O resto (combate, mapa, wiki...) é o de toda campanha, em fly.ts.
import { chamar } from './cliente'
import type { Agente, Ameaca, TesteDoOp } from './op'
import type { Combate, FaixaDePv, Gerador, OrigemDoConteudo, Rolagem, Tabela, TipoDoOp } from './tipos'

export type AgenteNoEscudo = {
  membroId: number; jogador: string; personagemId: number; nome: string; classe: string; codigoDaClasse: string
  nex: number
  /** Até que NEX o mestre já deu; null se não há nada para escolher na ficha. */
  nexLiberadoAte: number | null
  pv: number; pvMaximo: number; pvTemporarios: number; faixa: FaixaDePv; sanidade: number; sanidadeMaxima: number
  pe: number; peMaximo: number; limiteDePe: number; defesa: number; esquiva: number | null; bloqueio: number | null
  iniciativa: TesteDoOp; percepcao: TesteDoOp; vontade: TesteDoOp; deslocamento: number; prestigio: number; patente: string
  condicoes: string[]; semAprovacao: { tipo: TipoDoOp; nome: string; pendente: boolean }[]
}
export type AmeacaDaMesa = { id: number; codigo: string; nome: string; origem: OrigemDoConteudo; fonte: string; dados: Ameaca }
export type AcaoRolada = {
  combatenteId: number; nome: string; teste: Rolagem | null; critico: boolean; dano: Rolagem | null; tipoDeDano: string | null
}
export type PresencaRolada = {
  combatenteId: number; nome: string; dt: number; dano: Rolagem | null
  grupo: { combatenteId: number; nome: string; imune: boolean; vontade: Rolagem | null; passou: boolean }[]
}
export type DanoNoAlvoDoOp = {
  combatenteId: number; nome: string; danos: { tipo: string | null; valor: number; sofrido: number; naSanidade: boolean }[]
  pv: number; sanidade: number; aviso: string | null
}
export type PedidoDeDanoNoOp = { alvos: { combatenteId: number; metade: boolean }[]; danos: { valor: number; tipo: string | null }[] }

const daMesa = (campanhaId: number) => `/op/campanhas/${campanhaId}`
const doCombatente = (campanhaId: number, id: number) => `${daMesa(campanhaId)}/combate/combatentes/${id}`

export const mesaDoOp = {
  escudo: (campanhaId: number) => chamar<AgenteNoEscudo[]>(`${daMesa(campanhaId)}/escudo`),
  agente: (campanhaId: number, membroId: number) => chamar<Agente>(`${daMesa(campanhaId)}/membros/${membroId}/agente`),
  recompensar: (campanhaId: number, pedido: { membros: number[]; passos: number; prestigio: number }) =>
    chamar<AgenteNoEscudo[]>(`${daMesa(campanhaId)}/recompensas`, { metodo: 'POST', corpo: pedido }),
  ameacas: (campanhaId: number) => chamar<AmeacaDaMesa[]>(`${daMesa(campanhaId)}/ameacas`),
  /** A ficha de quem está no combate: vale mesmo se ela saiu da lista. */
  ameaca: (campanhaId: number, combatenteId: number) => chamar<Ameaca>(`${doCombatente(campanhaId, combatenteId)}/ameaca`),
  rolar: (campanhaId: number, combatenteId: number, posicao: number, dadosAMais: number, naVistaDaMesa: boolean) =>
    chamar<AcaoRolada>(`${doCombatente(campanhaId, combatenteId)}/acoes/${posicao}/rolar`, { metodo: 'POST', corpo: { dadosAMais, naVistaDaMesa } }),
  presenca: (campanhaId: number, combatenteId: number, naVistaDaMesa: boolean) =>
    chamar<PresencaRolada>(`${doCombatente(campanhaId, combatenteId)}/presenca`, { metodo: 'POST', corpo: { dadosAMais: 0, naVistaDaMesa } }),
  aplicarDano: (campanhaId: number, pedido: PedidoDeDanoNoOp) =>
    chamar<{ combate: Combate; alvos: DanoNoAlvoDoOp[] }>(`${daMesa(campanhaId)}/combate/dano`, { metodo: 'POST', corpo: pedido }),
}

export const ferramentasDoOp = {
  tabelas: () => chamar<Tabela[]>('/op/ferramentas/tabelas'),
  geradores: () => chamar<Gerador[]>('/op/ferramentas/geradores'),
  gerar: (tipo: string, quantidade = 5) => chamar<string[]>(`/op/ferramentas/geradores/${tipo}`, { consulta: { quantidade } }),
}
