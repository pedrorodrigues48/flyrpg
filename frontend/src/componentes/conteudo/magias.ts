// Como as magias aparecem nas telas. Os números já vêm prontos da API.
import type { Conteudo, DadosDeMagia, EscolaDeMagia, OQueRola, Salvaguarda, TextoDeMagia, TipoDeDano } from '../../api/tipos'
import { ATRIBUTOS, danoEscrito, infoDoAtributo, metros, TIPOS_DE_DANO } from '../../util/formato'
import { emMetros, opcoesDe, type Campo, type Valores } from './campos'
import type { Entrada } from './ListaDeConteudo'

export const ESCOLAS: Record<EscolaDeMagia, string> = {
  ABJURACAO: 'Abjuração',
  ADIVINHACAO: 'Adivinhação',
  CONJURACAO: 'Conjuração',
  ENCANTAMENTO: 'Encantamento',
  EVOCACAO: 'Evocação',
  ILUSAO: 'Ilusão',
  NECROMANCIA: 'Necromancia',
  TRANSMUTACAO: 'Transmutação',
}

export const QUEM_CONJURA: Record<string, string> = {
  bardo: 'Bardo',
  bruxo: 'Bruxo',
  clerigo: 'Clérigo',
  druida: 'Druida',
  feiticeiro: 'Feiticeiro',
  mago: 'Mago',
  paladino: 'Paladino',
  patrulheiro: 'Patrulheiro',
}

const FORMAS = { ESFERA: 'esfera', CUBO: 'cubo', CONE: 'cone', LINHA: 'linha', CILINDRO: 'cilindro' }

export const O_QUE_ROLA: Record<OQueRola, string> = {
  DANO: 'Dano',
  CURA: 'Cura',
  PV_TEMPORARIOS: 'PV temporários',
  PV_MAXIMOS: 'PV máximos',
  PV_AFETADOS: 'PV afetados',
}

export const circuloEscrito = (circulo: number) => (circulo === 0 ? 'Truque' : `${circulo}º círculo`)

export function areaEscrita(area: NonNullable<TextoDeMagia['area']>): string {
  const raio = area.forma === 'ESFERA' || area.forma === 'CILINDRO'
  return `${FORMAS[area.forma]} de ${metros(area.tamanho)}${raio ? ' de raio' : ''}`
}

/** "Destreza, metade se passar". */
export function salvaguardaEscrita(s: Salvaguarda): string {
  const fim = { METADE: ', metade se passar', NADA: ', nada se passar', OUTRO: '' }[s.aoPassar]
  return `${infoDoAtributo(s.atributo).nome}${fim}`
}

/** "8d6 fogo", "cura 1d8+3". */
export function rolagemEscrita(r: { oQue: OQueRola; dados: string; tipo: TipoDeDano | null }): string {
  return r.oQue === 'DANO' ? danoEscrito(r.dados, r.tipo) : `${O_QUE_ROLA[r.oQue]} ${danoEscrito(r.dados, null)}`
}

export function entradaDeMagia(magia: Conteudo<DadosDeMagia>): Entrada<Conteudo<DadosDeMagia>> {
  const { dados } = magia
  return {
    chave: magia.codigo,
    nome: magia.nome,
    origem: magia.origem,
    fonte: magia.fonte,
    resumo: [
      circuloEscrito(dados.circulo),
      ESCOLAS[dados.escola],
      dados.concentracao && 'Concentração',
      dados.ritual && 'Ritual',
    ].filter(Boolean).join(' · '),
    destaque: dados.rolagens[0] && dados.rolagens[0].oQue === 'DANO' ? dados.rolagens[0].dados : undefined,
    valor: magia,
  }
}

export const porCirculo = (a: Conteudo<DadosDeMagia>, b: Conteudo<DadosDeMagia>) =>
  a.dados.circulo - b.dados.circulo || a.nome.localeCompare(b.nome, 'pt-BR')

const SIM_NAO = [{ valor: 'false', nome: 'Não' }, { valor: 'true', nome: 'Sim' }]
const NENHUM = (nome: string) => ({ valor: '', nome })
const ataca = (v: Valores) => !!v.ataque

/** Uma rolagem da magia. A segunda existe para não perder nada de quem duplica uma magia com duas. */
function camposDaRolagem(n: 0 | 1): Campo[] {
  const chave = (c: string) => `rolagens.${n}.${c}`
  const qual = n === 0 ? '' : ' (segunda rolagem)'
  const rola = (v: Valores) => !!v[chave('oQue')] && (n === 0 || !!v['rolagens.0.oQue'])
  return [
    {
      chave: chave('oQue'), rotulo: n === 0 ? 'O que rola' : 'Segunda rolagem', tipo: 'selecao', opcional: true, linha: `r${n}`, mais: n === 1,
      opcoes: [NENHUM('Nada'), ...opcoesDe(O_QUE_ROLA)], quando: n === 0 ? undefined : (v) => !!v['rolagens.0.oQue'],
    },
    { chave: chave('dados'), rotulo: `Dados${qual}`, tipo: 'texto', padrao: '2d6', maximoDeLetras: 30, exemplo: '8d6', linha: `r${n}`, mais: n === 1, quando: rola },
    {
      chave: chave('tipo'), rotulo: `Tipo de dano${qual}`, tipo: 'selecao', opcional: true, linha: `r${n}`, mais: n === 1,
      opcoes: [NENHUM('Depende'), ...opcoesDe(TIPOS_DE_DANO)], quando: (v) => rola(v) && v[chave('oQue')] === 'DANO',
    },
    {
      chave: chave('aMais'), rotulo: `Dados a mais por círculo${qual}`, tipo: 'texto', opcional: true, maximoDeLetras: 30,
      exemplo: '1d6 (truque: níveis 5, 11 e 17)', linha: `m${n}`, mais: true, quando: rola,
    },
    { chave: chave('aCada'), rotulo: 'A cada quantos círculos', tipo: 'numero', min: 1, max: 9, padrao: '1', linha: `m${n}`, mais: true, quando: rola },
    { chave: chave('somaAtributo'), rotulo: 'Soma o modificador', tipo: 'simNao', padrao: 'false', linha: `m${n}`, mais: true, opcoes: SIM_NAO, quando: rola },
  ]
}

/** @param classe já vem marcada: quem cria pela ficha quer usar a magia nela */
export function camposDaMagia(classe = ''): Campo[] {
  const [oQue, dados, tipo, ...crescimento] = camposDaRolagem(0)
  return [
    {
      chave: 'circulo', rotulo: 'Círculo', tipo: 'numero', min: 0, max: 9, padrao: '1', linha: 'a',
      dica: (v) => (v === '0' ? ' (truque)' : ' (0 é truque)'),
    },
    { chave: 'escola', rotulo: 'Escola', tipo: 'selecao', padrao: 'EVOCACAO', linha: 'a', opcoes: opcoesDe(ESCOLAS) },
    { chave: 'tempo', rotulo: 'Tempo', tipo: 'texto', opcional: true, padrao: '1 ação', maximoDeLetras: 80, linha: 'b' },
    { chave: 'alcance', rotulo: 'Alcance', tipo: 'texto', opcional: true, padrao: '18 m', maximoDeLetras: 80, linha: 'b' },
    { chave: 'duracao', rotulo: 'Duração', tipo: 'texto', opcional: true, padrao: 'Instantânea', maximoDeLetras: 80, linha: 'b' },
    { chave: 'classes', rotulo: 'Quem aprende', tipo: 'marcas', opcional: true, padrao: classe, opcoes: opcoesDe(QUEM_CONJURA) },
    { chave: 'descricao', rotulo: 'O que ela faz', tipo: 'area', maximoDeLetras: 10000 },
    {
      chave: 'ataque', rotulo: 'Jogada de ataque', tipo: 'selecao', opcional: true, linha: 'c',
      opcoes: [NENHUM('Nenhuma'), { valor: 'A_DISTANCIA', nome: 'À distância' }, { valor: 'CORPO_A_CORPO', nome: 'Corpo a corpo' }],
    },
    {
      chave: 'salvaguarda.atributo', rotulo: 'Salvaguarda', tipo: 'selecao', opcional: true, linha: 'c',
      opcoes: [NENHUM('Nenhuma'), ...ATRIBUTOS.map((a) => ({ valor: a.codigo, nome: a.nome }))],
    },
    {
      chave: 'salvaguarda.aoPassar', rotulo: 'Se passar', tipo: 'selecao', padrao: 'METADE', linha: 'c', quando: (v) => !!v['salvaguarda.atributo'],
      opcoes: [{ valor: 'METADE', nome: 'Metade do dano' }, { valor: 'NADA', nome: 'Nada acontece' }, { valor: 'OUTRO', nome: 'Está na descrição' }],
    },
    oQue!, dados!, tipo!,
    ...crescimento,
    { chave: 'emCirculosMaiores', rotulo: 'Em círculos maiores (opcional)', tipo: 'area', opcional: true, maximoDeLetras: 2000, mais: true },
    { chave: 'concentracao', rotulo: 'Concentração', tipo: 'simNao', padrao: 'false', opcoes: SIM_NAO, mais: true, linha: 'd' },
    { chave: 'ritual', rotulo: 'Ritual', tipo: 'simNao', padrao: 'false', opcoes: SIM_NAO, mais: true, linha: 'd' },
    { chave: 'componentes', rotulo: 'Componentes', tipo: 'texto', opcional: true, padrao: 'V, S', maximoDeLetras: 80, mais: true, linha: 'd' },
    { chave: 'material', rotulo: 'Material (opcional)', tipo: 'texto', opcional: true, maximoDeLetras: 500, mais: true },
    {
      chave: 'area.forma', rotulo: 'Área', tipo: 'selecao', opcional: true, mais: true, linha: 'area',
      opcoes: [NENHUM('Nenhuma'), ...opcoesDe(FORMAS).map((o) => ({ ...o, nome: o.nome[0]!.toUpperCase() + o.nome.slice(1) }))],
    },
    {
      chave: 'area.tamanho', rotulo: 'Tamanho (pés)', tipo: 'numero', min: 1, max: 5000, padrao: '20', mais: true, linha: 'area',
      dica: emMetros, quando: (v) => !!v['area.forma'],
    },
    { chave: 'projeteis.base', rotulo: 'Ataques (vazio é um)', tipo: 'numero', min: 1, max: 10, opcional: true, mais: true, linha: 'proj', quando: ataca },
    {
      chave: 'projeteis.aMais', rotulo: 'Ataques a mais por círculo', tipo: 'numero', min: 0, max: 5, padrao: '0', mais: true, linha: 'proj',
      quando: (v) => ataca(v) && !!v['projeteis.base'],
    },
    {
      chave: 'rolaDepois', rotulo: 'Quando rola', tipo: 'simNao', padrao: 'false', mais: true,
      opcoes: [{ valor: 'false', nome: 'Ao conjurar' }, { valor: 'true', nome: 'Só depois, enquanto dura' }],
    },
    ...camposDaRolagem(1),
  ]
}
