// O que é só do sistema OP: os tipos e um atalho para cada endpoint. O diário, o retrato e apagar são os de todo personagem (fly.ts).
import { chamar } from './cliente'
import type { PedidoDeConteudo, Rolagem, TipoDoOp } from './tipos'

export type AtributoDoOp = 'AGILIDADE' | 'FORCA' | 'INTELECTO' | 'PRESENCA' | 'VIGOR'
export type AtributosDoOp = { agilidade: number; forca: number; intelecto: number; presenca: number; vigor: number }
export type ClasseDoOp = 'COMBATENTE' | 'ESPECIALISTA' | 'OCULTISTA'
export type Treino = 'DESTREINADO' | 'TREINADO' | 'VETERANO' | 'EXPERT'
export type Elemento = 'CONHECIMENTO' | 'ENERGIA' | 'MORTE' | 'SANGUE' | 'MEDO'
export type FormaDoRitual = 'PADRAO' | 'DISCENTE' | 'VERDADEIRO'
export type Beira = { ativa: boolean; turnos: number; socorros: number; perdido: boolean }
export type EfeitoDoOp = { tipo: string; valor: number; cada?: string | null; alvo?: string | null }

export type OrigemDoAgente = {
  codigo: string; nome: string; descricao: string; pericias: string[]; poder: { nome: string; descricao: string } | null; efeitos: EfeitoDoOp[]
}
export type PoderDoAgente = {
  codigo: string; nome: string; tipo: 'CLASSE' | 'PARANORMAL'; de: string[]; requisito: string | null; custo: string | null
  descricao: string; efeitos: EfeitoDoOp[]
}
export type TrilhaDoAgente = {
  codigo: string; nome: string; classe: ClasseDoOp; descricao: string
  habilidades: { nex: number; nome: string; custo: string | null; descricao: string; efeitos: EfeitoDoOp[] }[]
}
export type Ritual = {
  codigo: string; nome: string; elemento: Elemento; circulo: number; execucao: string; alcance: string; alvo: string | null
  duracao: string; resistencia: string | null; dano: { dados: string; tipo: string } | null
  discente: number | null; verdadeiro: number | null; descricao: string
}
export type ArmaDoAgente = {
  codigo: string; nome: string; categoria: number; dano: string; danoComDuasMaos: string | null; margem: number; multiplicador: number
  alcance: string | null; tipoDeDano: string; espacos: number; empunhadura: 'LEVE' | 'UMA_MAO' | 'DUAS_MAOS'; proficiencia: string
  uso: 'CORPO_A_CORPO' | 'DISPARO' | 'FOGO'; agil: boolean; arremesso: boolean; municao: string | null
}
export type TipoDeItemDoOp =
  | 'PROTECAO_LEVE' | 'PROTECAO_PESADA' | 'ESCUDO' | 'MUNICAO' | 'ACESSORIO' | 'EXPLOSIVO' | 'OPERACIONAL' | 'PARANORMAL'
export type ItemDoAgente = {
  codigo: string; nome: string; tipo: TipoDeItemDoOp; categoria: number; espacos: number; descricao: string; efeitos: EfeitoDoOp[]
}

export type CatalogoDoOp = {
  classes: {
    codigo: ClasseDoOp; nome: string; resumo: string | null; descricao: string; pv: number; pvPorNex: number; pe: number; sanidade: number
    sanidadePorNex: number; sabeUsar: string[]; habilidade: string; oQueAHabilidadeFaz: string
  }[]
  pericias: { codigo: string; nome: string; atributo: string; siglaDoAtributo: string; soTreinada: boolean; sofreComCarga: boolean }[]
  condicoes: { codigo: string; nome: string; descricao: string }[]
  patentes: { codigo: string; nome: string; prestigio: number; credito: string; porCategoria: number[] }[]
  proficiencias: { codigo: string; nome: string }[]
  efeitos: { codigo: string; nome: string }[]
  origens: OrigemDoAgente[]
  poderes: PoderDoAgente[]
  trilhas: TrilhaDoAgente[]
  rituais: Ritual[]
  armas: ArmaDoAgente[]
  itens: ItemDoAgente[]
  /** Só as que a pessoa criou ou recebeu como mestre: o FlyRPG não traz nenhuma pronta. */
  ameacas: Ameaca[]
  danos: { codigo: string; nome: string }[]
  tamanhos: { codigo: string; nome: string }[]
  /** De quem é cada coisa que alguém criou. O que não está aqui já vem no FlyRPG. */
  proprios: Proprio[]
}
export type Proprio = { codigo: string; id: number; nome: string; origem: 'MEU' | 'CAMPANHA'; fonte: string }

export type DefesaDaAmeaca = { classe: 'RESISTENTE' | 'IMUNE' | 'VULNERAVEL'; danos: string[]; valor: number }
export type AcaoDaAmeaca = {
  nome: string; execucao: string | null
  ataque: { dados: number; bonus: number; margem: number; multiplicador: number; alcance: string | null } | null
  dano: string | null; tipoDeDano: string | null; descricao: string | null
}
export type Ameaca = {
  codigo: string; nome: string; vd: number; tamanho: string; tipo: 'CRIATURA' | 'PESSOA' | 'ANIMAL'; elemento: Elemento | null
  defesa: number; pv: number; deslocamento: number; atributos: AtributosDoOp; pericias: Record<string, number>
  defesas: DefesaDaAmeaca[]; presenca: { dt: number; dano: string; nexImune: number | null } | null
  acoes: AcaoDaAmeaca[]; descricao: string | null
}

export type TesteDoOp = { dados: number; ficaOMenor: boolean; bonus: number }
export type PericiaNaFicha = { pericia: string; treino: Treino; teste: TesteDoOp; podeUsar: boolean }
export type AtaqueDoAgente = {
  item: string | null; arma: string; nome: string; pericia: string; teste: TesteDoOp; dano: string; danoCritico: string
  margem: number; multiplicador: number; tipoDeDano: string; alcance: string | null; sabeUsar: boolean
}
export type FichaDoAgente = {
  nex: number; maximos: { pv: number; pe: number; sanidade: number }; limiteDePe: number; defesa: number
  esquiva: number | null; bloqueio: number | null; deslocamento: number; resistenciaADano: number; dtDosRituais: number
  /** O teste só do atributo, sem perícia. */
  atributos: Record<AtributoDoOp, TesteDoOp>
  pericias: PericiaNaFicha[]; ataques: AtaqueDoAgente[]
  carga: { usada: number; limite: number; maximo: number; sobrecarregado: boolean; passouDoMaximo: boolean }
  patente: string; itensPorCategoria: number[]; proficiencias: string[]; machucado: boolean; perturbado: boolean
}
export type ItemNaMochila = {
  id: string; codigo: string | null; nome: string; quantidade: number; espacos: number; categoria: number
  emUso: boolean; pericia: string | null; nota: string | null
}
export type EscolhasDoAgente = {
  conceito: string | null; classe: ClasseDoOp; passo: number; atributos: AtributosDoOp; origem: string; trilha: string | null
  trilhaVersatil: string | null; treinos: Record<string, Treino>; peritas: string[]
  poderes: { codigo: string; passo: number; escolha: string | null }[]; rituais: string[]; itens: ItemNaMochila[]; prestigio: number
  recursos: { pv: number; pvTemporarios: number; pe: number; sanidade: number; morte: Beira; loucura: Beira }
  condicoes: string[]
}
export type UsoDaClasse = { pe: number; bonus: number; dado: string | null }
export type Ganho = 'TRILHA' | 'PODER' | 'ATRIBUTO' | 'GRAU' | 'VERSATILIDADE' | 'CLASSE'
export type ProximoNex = {
  nex: number; ganhos: Ganho[]; graus: number; rituais: number; circuloMaximo: number; escolheTrilha: boolean; podeAumentarAtributo: boolean
}
export type RitualNaFicha = { ritual: Ritual; custos: Partial<Record<FormaDoRitual, number>>; dt: number }
export type ItemNaFicha = { item: ItemNaMochila; tipo: TipoDeItemDoOp | 'ARMA' | null; descricao: string | null; arma: ArmaDoAgente | null; pedePericia: boolean }

export type Agente = {
  id: number; nome: string; nomeDaClasse: string; origem: string | null; trilha: string | null
  escolhas: EscolhasDoAgente; ficha: FichaDoAgente
  /** Do sistema e sem descrição: a tela diz onde ler. */
  habilidades: { de: string; nome: string; custo: string | null; descricao: string; doSistema: boolean }[]
  usosDaClasse: UsoDaClasse[]; rituais: RitualNaFicha[]; itens: ItemNaFicha[]
  condicoes: { codigo: string; nome: string; descricao: string }[]
  proximoNex: ProximoNex | null; podeDesfazer: boolean; dtParaEstabilizar: number; dtParaAcalmar: number
  /** Até que NEX o mestre já deu; null se não há nada para escolher. */
  nexLiberadoAte?: number | null
}
export type AgenteNaLista = {
  id: number; nome: string; conceito: string | null; classe: ClasseDoOp; nomeDaClasse: string; origem: string | null; nex: number
}
export type AgentePronto = { codigo: string; nome: string; classe: ClasseDoOp; nomeDaClasse: string; origem: string; resumo: string }

/** Na prévia, o que ainda não foi escolhido fica de fora. */
export type PedidoDeAgente = {
  nome?: string; conceito?: string; atributos?: AtributosDoOp; origem?: string; classe?: ClasseDoOp; pericias?: string[]; peritas?: string[]
  rituais?: string[]; poderParanormal?: string; itens?: { codigo: string; quantidade: number; pericia?: string }[]
}
export type PreviaDoAgente = {
  pontosDeAtributo: number; errosDeAtributo: string[]
  pericias: { daOrigem: string[]; daClasse: string[]; escolhas: string[][]; total: number } | null
  peritas: number; rituais: number; pedePoderParanormal: boolean; ficha: FichaDoAgente | null; faltam: string[]
}

export type AcaoNosRecursos =
  | 'DANO' | 'CURA' | 'PV_TEMPORARIOS' | 'PERDER_SANIDADE' | 'RECUPERAR_SANIDADE' | 'GASTAR_PE' | 'RECUPERAR_PE'
  | 'COMECAR_TURNO' | 'ESTABILIZAR' | 'ACALMAR' | 'FIM_DA_CENA'
export type Conforto = 'PRECARIO' | 'NORMAL' | 'CONFORTAVEL' | 'LUXUOSO'
export type PedidoDeNex = {
  trilha?: string; poder?: string; poderParanormal?: string; escolhaDoPoder?: string; atributo?: AtributoDoOp
  pericias?: string[]; periciaNova?: string; rituais?: string[]
}
export type OpcoesDoNex = {
  poderes: Record<string, { falta: string[]; pede: 'ELEMENTO' | 'RITUAL' | 'PERICIAS' | null }>; periciasQueSobem: string[]; circulo: number
}
export type AtaqueDoAgenteRolado = { nome: string; d20: Rolagem; critico: boolean; dano: Rolagem; tipoDeDano: string; agente: Agente }
export type RitualConjurado = {
  nome: string; pe: number; ocultismo: Rolagem; dt: number; passou: boolean; sanidadePerdida: number; dano: Rolagem | null
  tipoDeDano: string | null; agente: Agente
}

const AGENTES = '/op/agentes'
const doAgente = (id: number) => `${AGENTES}/${id}`

/** Apagar, liberar e exportar são os de todo conteúdo (fly.ts). */
export const conteudoDoOp = {
  criar: (tipo: TipoDoOp, pedido: PedidoDeConteudo) =>
    chamar<{ id: number; codigo: string; nome: string }>('/conteudos', { metodo: 'POST', consulta: { tipo }, corpo: pedido }),
  editar: (id: number, pedido: PedidoDeConteudo) =>
    chamar<{ id: number; codigo: string; nome: string }>(`/conteudos/${id}`, { metodo: 'PUT', corpo: pedido }),
}

export const agentes = {
  catalogo: () => chamar<CatalogoDoOp>('/op/catalogo'),
  listar: () => chamar<AgenteNaLista[]>(AGENTES),
  criar: (pedido: PedidoDeAgente) => chamar<Agente>(AGENTES, { metodo: 'POST', corpo: pedido }),
  /** Os números da ficha com o que já foi escolhido. Não grava nada. */
  previa: (pedido: PedidoDeAgente) => chamar<PreviaDoAgente>(`${AGENTES}/previa`, { metodo: 'POST', corpo: pedido }),
  prontos: () => chamar<AgentePronto[]>(`${AGENTES}/prontos`),
  criarPronto: (codigo: string, nome: string) => chamar<Agente>(`${AGENTES}/prontos/${codigo}`, { metodo: 'POST', corpo: { nome } }),
  importar: (arquivo: string) => chamar<{ agente: Agente; conteudos: string[]; avisos: string[] }>(`${AGENTES}/importacao`, { metodo: 'POST', texto: arquivo }),

  ver: (id: number) => chamar<Agente>(doAgente(id)),
  exportar: (id: number) => chamar<unknown>(`${doAgente(id)}/exportacao`),
  duplicar: (id: number, nome: string) => chamar<Agente>(`${doAgente(id)}/copias`, { metodo: 'POST', corpo: { nome } }),

  mudarRecursos: (id: number, acao: AcaoNosRecursos, valor = 0) =>
    chamar<Agente>(`${doAgente(id)}/recursos`, { metodo: 'POST', corpo: { acao, valor } }),
  aplicarCondicao: (id: number, condicao: string) => chamar<Agente>(`${doAgente(id)}/condicoes`, { metodo: 'POST', corpo: { condicao } }),
  removerCondicao: (id: number, condicao: string) => chamar<Agente>(`${doAgente(id)}/condicoes/${condicao}`, { metodo: 'DELETE' }),
  descansar: (id: number, pedido: { acoes: ('DORMIR' | 'RELAXAR')[]; conforto: Conforto; relaxando: number }) =>
    chamar<Agente>(`${doAgente(id)}/descansos`, { metodo: 'POST', corpo: pedido }),

  porItem: (id: number, pedido: { codigo?: string; nome?: string; espacos?: number; categoria?: number; quantidade: number }) =>
    chamar<Agente>(`${doAgente(id)}/itens`, { metodo: 'POST', corpo: { espacos: 0, categoria: 0, ...pedido } }),
  mudarItem: (id: number, item: string, mudanca: { quantidade?: number; emUso?: boolean; pericia?: string; nota?: string }) =>
    chamar<Agente>(`${doAgente(id)}/itens/${item}`, { metodo: 'PATCH', corpo: mudanca }),
  tirarItem: (id: number, item: string) => chamar<Agente>(`${doAgente(id)}/itens/${item}`, { metodo: 'DELETE' }),
  mudarPrestigio: (id: number, pontos: number) => chamar<Agente>(`${doAgente(id)}/prestigio`, { metodo: 'PUT', corpo: { pontos } }),

  opcoesDoNex: (id: number) => chamar<OpcoesDoNex>(`${doAgente(id)}/nex`),
  subirDeNex: (id: number, pedido: PedidoDeNex) => chamar<Agente>(`${doAgente(id)}/nex`, { metodo: 'POST', corpo: pedido }),
  desfazerNex: (id: number) => chamar<Agente>(`${doAgente(id)}/nex`, { metodo: 'DELETE' }),

  rolarAtributo: (id: number, atributo: AtributoDoOp, pedido: { dadosAMais?: number }) =>
    chamar<{ rolagem: Rolagem; agente: Agente }>(`${doAgente(id)}/atributos/${atributo}/rolagens`, {
      metodo: 'POST', corpo: { dadosAMais: 0, bonus: 0, ...pedido },
    }),
  rolarPericia: (id: number, pericia: string, pedido: { dadosAMais?: number; bonus?: number; pe?: number }) =>
    chamar<{ rolagem: Rolagem; agente: Agente }>(`${doAgente(id)}/pericias/${pericia}/rolagens`, {
      metodo: 'POST', corpo: { dadosAMais: 0, bonus: 0, pe: 0, ...pedido },
    }),
  atacar: (id: number, pedido: { ataque: number; dadosAMais?: number; especialNoAtaque?: number; especialNoDano?: number }) =>
    chamar<AtaqueDoAgenteRolado>(`${doAgente(id)}/ataques`, {
      metodo: 'POST', corpo: { dadosAMais: 0, especialNoAtaque: 0, especialNoDano: 0, ...pedido },
    }),
  conjurar: (id: number, ritual: string, forma: FormaDoRitual) =>
    chamar<RitualConjurado>(`${doAgente(id)}/rituais/${encodeURIComponent(ritual)}/conjuracoes`, { metodo: 'POST', corpo: { forma } }),
}
