// Como os monstros aparecem nas telas e o que o formulário deles pergunta. As contas vêm da API.
import type {
  Atributos, Conteudo, DadosDeMonstro, Defesa, Habilidade, Monstro, PedidoDeConteudo, PedidoDeMonstro, QuandoDefende, QuandoDoDano,
  SalvaguardaDaHabilidade, TipoDeDefesa,
} from '../../api/tipos'
import { ATRIBUTOS, CONDICOES, danoEscrito, infoDoAtributo, metros, PERICIAS, sinal, TIPOS_DE_DANO } from '../../util/formato'
import { NDS } from '../../util/monstros'
import { distancia, opcoesDe, type Campo } from './campos'
import type { Entrada } from './ListaDeConteudo'

export const ONDE: Record<Habilidade['onde'], string> = { TRACO: 'Traço', ACAO: 'Ação', REACAO: 'Reação', LENDARIA: 'Ação lendária' }

export const DEFESAS: Record<TipoDeDefesa, string> = { RESISTENTE: 'Resistência', IMUNE: 'Imunidade', VULNERAVEL: 'Vulnerabilidade' }

export const QUANDO_DEFENDE: Record<QuandoDefende, string> = {
  SEMPRE: 'De qualquer golpe',
  SO_NAO_MAGICO: 'Só de golpes não mágicos',
  SO_NAO_MAGICO_NEM_DE_PRATA: 'Só de golpes não mágicos e que não sejam de prata',
  SO_NAO_MAGICO_NEM_DE_ADAMANTE: 'Só de golpes não mágicos e que não sejam de adamante',
  SO_DE_MAGIA: 'Só de magias',
  SO_MAGICO_DE_CRIATURA_BOA: 'Só de armas mágicas usadas por criaturas boas',
}

export const QUANDO_DO_DANO: Record<QuandoDoDano, string> = {
  SEMPRE: 'Sempre',
  SALVAGUARDA: 'Se falhar',
  ALTERNATIVA: 'No lugar do primeiro',
  EXTRA: 'Só em certos casos',
}

export const resumoDoMonstro = (m: DadosDeMonstro) => `${m.tipo} · ${m.tamanho}`

export function entradaDeMonstro(m: Conteudo<DadosDeMonstro>): Entrada<Conteudo<DadosDeMonstro>> {
  return {
    chave: m.codigo, nome: m.nome, origem: m.origem, fonte: m.fonte, resumo: resumoDoMonstro(m.dados), destaque: `ND ${m.dados.nd}`, valor: m,
  }
}

export const daParaRolar = (h: Habilidade) => h.ataque !== null || h.danos.length > 0

/** "Destreza CD 21, metade se passar". */
export function salvaguardaDaHabilidade(s: SalvaguardaDaHabilidade): string {
  return `${infoDoAtributo(s.atributo).nome} CD ${s.cd}${s.aoPassar === 'METADE' ? ', metade se passar' : ''}`
}

/** Os números da habilidade: "+4 · 1d6+2 cortante". */
export function numerosDa(h: Habilidade): string {
  return [
    h.ataque !== null && sinal(h.ataque),
    ...h.danos.map((d) => danoEscrito(d.dados, d.tipo)),
    h.salvaguarda && salvaguardaDaHabilidade(h.salvaguarda),
  ].filter(Boolean).join(' · ')
}

function defesaEscrita(d: Defesa): string {
  const tudo = d.danos.length === Object.keys(TIPOS_DE_DANO).length
  const danos = tudo ? 'todo dano' : d.danos.map((t) => TIPOS_DE_DANO[t].toLowerCase()).join(', ')
  return d.quando === 'SEMPRE' ? danos : `${danos} (${QUANDO_DEFENDE[d.quando].toLowerCase()})`
}

const defesasDe = (m: DadosDeMonstro, tipo: TipoDeDefesa) =>
  (m.defesas ?? []).filter((d) => d.tipo === tipo).map(defesaEscrita).join('; ')

function movimentos(m: DadosDeMonstro): string {
  const outros: [string, number | null | undefined][] = [
    [m.paira ? 'voo pairando' : 'voo', m.voo], ['natação', m.natacao], ['escalada', m.escalada], ['escavação', m.escavacao],
  ]
  return [metros(m.deslocamento), ...outros.filter(([, pes]) => pes).map(([nome, pes]) => `${nome} ${metros(pes!)}`)].join(', ')
}

/** As linhas da ficha com nome e valor; o que o monstro não tem nem aparece. */
export function fatosDoMonstro(m: DadosDeMonstro): [string, string][] {
  const imune = [...(m.condicoesImunes ?? []).map((c) => (CONDICOES[c] ?? c).toLowerCase()), ...(m.imuneAExaustao ? ['exaustão'] : [])]
  const fatos: [string, string | null | undefined][] = [
    ['Armadura', m.armadura],
    ['Deslocamento', movimentos(m)],
    ['Salvaguardas', ATRIBUTOS.filter((a) => m.salvaguardas?.[a.codigo] != null).map((a) => `${a.sigla} ${sinal(m.salvaguardas![a.codigo]!)}`).join(', ')],
    [
      'Perícias',
      (Object.keys(PERICIAS) as (keyof typeof PERICIAS)[])
        .filter((p) => m.pericias?.[p] != null)
        .map((p) => `${PERICIAS[p].nome} ${sinal(m.pericias![p]!)}`)
        .join(', '),
    ],
    ['Vulnerabilidades', defesasDe(m, 'VULNERAVEL')],
    ['Resistências', defesasDe(m, 'RESISTENTE')],
    ['Imunidades', defesasDe(m, 'IMUNE')],
    ['Imune às condições', imune.join(', ')],
    ['Sentidos', [m.sentidos, m.percepcaoPassiva != null && `Percepção passiva ${m.percepcaoPassiva}`].filter(Boolean).join(', ')],
    ['Idiomas', m.idiomas],
  ]
  return fatos.filter((f): f is [string, string] => !!f[1])
}

/** Os monstros da campanha têm uma rota própria, com os atributos soltos. */
export function paraMonstro({ nome, fonte, dados }: PedidoDeConteudo): PedidoDeMonstro {
  const { atributos, ...resto } = dados as { atributos: Atributos } & Omit<PedidoDeMonstro, keyof Atributos | 'nome' | 'fonte'>
  return { ...resto, ...atributos, nome, fonte }
}

/** A chave na lista: o código no SRD, o id nos da campanha. */
export const chaveDoMonstro = (m: Monstro) => m.codigo ?? `p${m.id}`

const iguais = (nomes: string[]) => nomes.map((n) => ({ valor: n, nome: n }))
const SIM_NAO = [{ valor: 'false', nome: 'Não' }, { valor: 'true', nome: 'Sim' }]
const movimento = (chave: string, rotulo: string): Campo => ({
  ...distancia(chave, rotulo, 500, 0), opcional: true, mais: true, linha: 'movimento',
})

export const CAMPOS_DO_MONSTRO: Campo[] = [
  { chave: 'tamanho', rotulo: 'Tamanho', tipo: 'selecao', padrao: 'Médio', linha: 'a', opcoes: iguais(['Miúdo', 'Pequeno', 'Médio', 'Grande', 'Enorme', 'Imenso']) },
  { chave: 'tipo', rotulo: 'Tipo', tipo: 'texto', maximoDeLetras: 60, exemplo: 'Fera, morto-vivo...', linha: 'a' },
  { chave: 'nd', rotulo: 'Nível de desafio', tipo: 'selecao', padrao: '1/4', linha: 'a', opcoes: iguais(NDS) },
  { chave: 'classeDeArmadura', rotulo: 'CA', tipo: 'numero', min: 1, max: 40, padrao: '10', linha: 'b' },
  { chave: 'pv', rotulo: 'PV', tipo: 'numero', min: 1, max: 9999, padrao: '10', linha: 'b' },
  { ...distancia('deslocamento', 'Deslocamento', 500, 0), padrao: '9', linha: 'b' },
  { chave: 'habilidades', rotulo: 'Traços e ações', tipo: 'habilidades', opcional: true },
  ...ATRIBUTOS.map((a): Campo => ({
    chave: `atributos.${a.chave}`, rotulo: a.sigla, tipo: 'numero', min: 1, max: 30, padrao: '10', mais: true, linha: 'atributos',
  })),
  { chave: 'alinhamento', rotulo: 'Alinhamento', tipo: 'texto', opcional: true, maximoDeLetras: 60, mais: true, linha: 'c' },
  { chave: 'dadosDeVida', rotulo: 'Dados de vida', tipo: 'texto', opcional: true, maximoDeLetras: 30, exemplo: '2d8+4', mais: true, linha: 'c' },
  { chave: 'armadura', rotulo: 'De onde vem a CA', tipo: 'texto', opcional: true, maximoDeLetras: 200, exemplo: 'couro, escudo', mais: true, linha: 'c' },
  movimento('voo', 'Voo'), movimento('natacao', 'Natação'), movimento('escalada', 'Escalada'), movimento('escavacao', 'Escavação'),
  { chave: 'paira', rotulo: 'Paira parado no ar', tipo: 'simNao', padrao: 'false', opcoes: SIM_NAO, mais: true, quando: (v) => Number(v.voo) > 0 },
  { chave: 'defesas', rotulo: 'Resistências, imunidades e vulnerabilidades', tipo: 'defesas', opcional: true, mais: true },
  { chave: 'condicoesImunes', rotulo: 'Imune às condições', tipo: 'marcas', opcional: true, mais: true, opcoes: opcoesDe(CONDICOES) },
  { chave: 'imuneAExaustao', rotulo: 'Imune à exaustão', tipo: 'simNao', padrao: 'false', opcoes: SIM_NAO, mais: true },
  { chave: 'sentidos', rotulo: 'Sentidos', tipo: 'texto', opcional: true, maximoDeLetras: 200, exemplo: 'Visão no escuro 18 m', mais: true, linha: 'd' },
  { chave: 'percepcaoPassiva', rotulo: 'Percepção passiva', tipo: 'numero', min: 0, max: 40, opcional: true, mais: true, linha: 'd' },
  { chave: 'idiomas', rotulo: 'Idiomas', tipo: 'texto', opcional: true, maximoDeLetras: 200, mais: true, linha: 'd' },
  ...ATRIBUTOS.map((a): Campo => ({
    chave: `salvaguardas.${a.codigo}`, rotulo: `Salv. ${a.sigla}`, tipo: 'numero', min: -10, max: 30, opcional: true, mais: true, linha: 'salvaguardas',
  })),
  ...Object.entries(PERICIAS).map(([codigo, p]): Campo => ({
    chave: `pericias.${codigo}`, rotulo: p.nome, tipo: 'numero', min: -10, max: 30, opcional: true, mais: true, linha: 'pericias',
  })),
  { chave: 'descricao', rotulo: 'Descrição', tipo: 'area', opcional: true, maximoDeLetras: 20000, mais: true },
  { chave: 'acoes', rotulo: 'Outros traços e ações, em texto livre', tipo: 'area', opcional: true, maximoDeLetras: 20000, mais: true },
]
