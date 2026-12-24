// O que cada tipo de conteúdo pergunta no formulário. A API confere tudo; aqui é só o que aparece.
import type { Efeito, PedidoDeConteudo, PropriedadeDeArma, TipoDeEfeito, UnidadeDePeso } from '../../api/tipos'
import { MOEDAS, PROPRIEDADES, TIPOS_DE_DANO } from '../../util/formato'

export type Campo = {
  /** Onde fica em "dados"; com ponto, dentro de um grupo ("atributos.forca") ou de uma lista ("rolagens.0.dados"). */
  chave: string
  rotulo: string
  /** "marcas" escolhe várias opções; "simNao" é uma seleção entre "true" e "false"; "efeitos" é o editor de efeitos;
   * "habilidades" e "defesas" são listas, guardadas como JSON no valor. */
  tipo: 'texto' | 'numero' | 'selecao' | 'area' | 'marcas' | 'simNao' | 'efeitos' | 'habilidades' | 'defesas'
  /** Vazio some do pedido. */
  opcional?: boolean
  /** Vazio leva junto o grupo inteiro: preço sem quantidade é item sem preço. */
  levaOGrupo?: boolean
  /** Só aparece (e só vai no pedido) quando isto é verdade. */
  quando?: (valores: Valores) => boolean
  /** Quais efeitos dá para escolher aqui. */
  efeitos?: TipoDeEfeito[]
  opcoes?: { valor: string; nome: string }[]
  min?: number
  max?: number
  passo?: number
  /** As regras guardam em pés; na tela tudo é em metros. min, max e padrao ficam em metros também. */
  emPes?: boolean
  maximoDeLetras?: number
  exemplo?: string
  padrao?: string
  /** Fica escondido em "Mais opções". */
  mais?: boolean
  /** Campos seguidos com a mesma linha ficam lado a lado. */
  linha?: string
  /** Completa o rótulo conforme o valor: "Círculo (truque)". */
  dica?: (valor: string) => string
}

export type Valores = Record<string, string>
/** O que o formulário está editando; id nulo é um conteúdo novo. */
export type Rascunho = { id: number | null; valores: Valores; efeitos: Efeito[] }
type Existente = { nome: string; fonte: string; dados: object; efeitos?: Efeito[] }

export const opcoesDe = (nomes: Record<string, string>) => Object.entries(nomes).map(([valor, nome]) => ({ valor, nome }))

/** As marcas ficam guardadas em um texto só: "LEVE,ACUIDADE". */
export const marcados = (valor: string | undefined): string[] => (valor ? valor.split(',') : [])

const ehArma = (v: Valores) => v.categoria === 'ARMA'
const temPropriedade = (v: Valores, p: PropriedadeDeArma) => marcados(v['arma.propriedades']).includes(p)
const vaiLonge = (v: Valores) => ehArma(v) && (v['arma.aDistancia'] === 'true' || temPropriedade(v, 'ARREMESSO'))
const METROS_POR_PE = 0.3
const paraMetros = (pes: number) => Number((pes * METROS_POR_PE).toFixed(1))
const paraPes = (metros: number) => Math.round(metros / METROS_POR_PE)

/** Uma distância escrita em metros, de pé em pé (0,3 m). O limite vem em pés, como nas regras. */
export function distancia(chave: string, rotulo: string, maximoEmPes: number, minimoEmPes = 1): Campo {
  return {
    chave, rotulo: `${rotulo} (m)`, tipo: 'numero', emPes: true, passo: METROS_POR_PE,
    min: paraMetros(minimoEmPes), max: paraMetros(maximoEmPes),
  }
}

/** "Especial" não é escolha: quem escreve a regra própria já diz que ela existe. */
const PROPRIEDADES_PARA_ESCOLHER = opcoesDe(PROPRIEDADES).filter((o) => o.valor !== 'ESPECIAL')

const SO_DA_ARMA: Campo[] = [
  { chave: 'arma.dano', rotulo: 'Dano', tipo: 'texto', padrao: '1d6', maximoDeLetras: 30, exemplo: '1d8', linha: 'dano' },
  { chave: 'arma.tipoDeDano', rotulo: 'Tipo de dano', tipo: 'selecao', padrao: 'CORTANTE', linha: 'dano', opcoes: opcoesDe(TIPOS_DE_DANO) },
  {
    chave: 'arma.categoria', rotulo: 'Treino', tipo: 'selecao', padrao: 'SIMPLES', linha: 'arma',
    opcoes: [{ valor: 'SIMPLES', nome: 'Simples' }, { valor: 'MARCIAL', nome: 'Marcial' }],
  },
  {
    chave: 'arma.aDistancia', rotulo: 'Uso', tipo: 'simNao', padrao: 'false', linha: 'arma',
    opcoes: [{ valor: 'false', nome: 'Corpo a corpo' }, { valor: 'true', nome: 'À distância' }],
  },
  { chave: 'arma.propriedades', rotulo: 'Propriedades', tipo: 'marcas', opcional: true, opcoes: PROPRIEDADES_PARA_ESCOLHER },
  {
    chave: 'arma.danoVersatil', rotulo: 'Dano com as duas mãos', tipo: 'texto', padrao: '1d8', maximoDeLetras: 30,
    quando: (v) => temPropriedade(v, 'VERSATIL'),
  },
  { ...distancia('arma.alcance', 'Alcance', 5000), padrao: '6', linha: 'alcance', quando: vaiLonge },
  { ...distancia('arma.alcanceLongo', 'Alcance longo', 5000), opcional: true, padrao: '18', linha: 'alcance', quando: vaiLonge },
  { chave: 'arma.especial', rotulo: 'Regra especial (opcional)', tipo: 'area', opcional: true, maximoDeLetras: 2000, mais: true },
  { chave: 'efeitos', rotulo: 'Efeitos', tipo: 'efeitos', efeitos: ['ATAQUE', 'DANO'], mais: true },
]
const CAMPOS_DA_ARMA = SO_DA_ARMA.map((c): Campo => ({ ...c, quando: (v) => ehArma(v) && (c.quando?.(v) ?? true) }))

export function camposDoItem(unidade: UnidadeDePeso): Campo[] {
  return [
    {
      chave: 'categoria', rotulo: 'O que é', tipo: 'selecao', padrao: 'PROPRIO',
      opcoes: [{ valor: 'PROPRIO', nome: 'Item comum' }, { valor: 'ARMA', nome: 'Arma' }],
    },
    ...CAMPOS_DA_ARMA,
    unidade === 'KG'
      ? { chave: 'pesoEmQuilos', rotulo: 'Peso (kg)', tipo: 'numero', min: 0, passo: 0.01, padrao: '0', linha: 'a' }
      : { chave: 'pesoEmLibras', rotulo: 'Peso (lb)', tipo: 'numero', min: 0, passo: 0.01, padrao: '0', linha: 'a' },
    { chave: 'preco.quantidade', rotulo: 'Preço (opcional)', tipo: 'numero', min: 0, max: 1000000, opcional: true, levaOGrupo: true, linha: 'a' },
    { chave: 'preco.moeda', rotulo: 'Moeda', tipo: 'selecao', padrao: 'PO', linha: 'a', opcoes: MOEDAS.map((m) => ({ valor: m.codigo, nome: m.nome })) },
  ]
}

function ler(dados: object, chave: string): unknown {
  return chave.split('.').reduce<unknown>((o, parte) => (o as Record<string, unknown> | null | undefined)?.[parte], dados)
}

/** Um rascunho em branco, já com o que foi digitado na busca. */
export function rascunhoNovo(campos: Campo[], nome: string): Rascunho {
  return { id: null, efeitos: [], valores: { nome, fonte: '', ...Object.fromEntries(campos.map((c) => [c.chave, c.padrao ?? ''])) } }
}

/** Parte de algo que existe. Sem id é uma cópia: não carrega a fonte, porque deixa de ser o texto dela. */
export function rascunhoDe(campos: Campo[], existente: Existente, id: number | null, nome = existente.nome): Rascunho {
  const valores = campos.map((c) => {
    const valor = ler(existente.dados, c.chave)
    if (valor === null || valor === undefined) return [c.chave, c.opcional ? '' : (c.padrao ?? '')]
    // Um equipamento do SRD duplicado vira "item comum": a categoria dele não está entre as opções
    if (c.tipo === 'selecao' && !c.opcoes!.some((o) => o.valor === valor)) return [c.chave, c.padrao ?? '']
    if (ehLista(c.tipo)) return [c.chave, emLista(valor as unknown[])]
    return [c.chave, String(c.emPes ? paraMetros(Number(valor)) : valor)]
  })
  return {
    id,
    efeitos: existente.efeitos ?? [],
    valores: { nome, fonte: id === null ? '' : existente.fonte, ...Object.fromEntries(valores) },
  }
}

const ehLista = (tipo: Campo['tipo']) => tipo === 'habilidades' || tipo === 'defesas'
/** Lista vazia é valor vazio, como nos outros campos. */
export const emLista = (lista: unknown[]) => (lista.length === 0 ? '' : JSON.stringify(lista))
export const daLista = <T,>(valor: string): T[] => (valor ? (JSON.parse(valor) as T[]) : [])

function converter({ tipo, emPes }: Campo, texto: string): unknown {
  if (emPes) return paraPes(Number(texto))
  if (tipo === 'numero') return Number(texto)
  if (tipo === 'marcas') return marcados(texto)
  if (tipo === 'simNao') return texto === 'true'
  if (ehLista(tipo)) return daLista(texto)
  return texto
}

/** Guarda o valor no caminho, criando os grupos e as listas (partes só com número) que faltarem. */
function guardar(dados: Record<string, unknown>, partes: string[], valor: unknown) {
  let onde = dados
  partes.slice(0, -1).forEach((parte, i) => {
    onde[parte] ??= /^\d+$/.test(partes[i + 1]!) ? [] : {}
    onde = onde[parte] as Record<string, unknown>
  })
  onde[partes.at(-1)!] = valor
}

export function pedidoDe(campos: Campo[], { valores, efeitos }: Rascunho): PedidoDeConteudo {
  const dados: Record<string, unknown> = {}
  const gruposVazios = new Set<string>()
  for (const campo of campos) {
    if (campo.tipo === 'efeitos' || (campo.quando && !campo.quando(valores))) continue
    const texto = valores[campo.chave] ?? ''
    if (campo.opcional && texto.trim() === '') {
      if (campo.levaOGrupo) gruposVazios.add(campo.chave.split('.')[0]!)
      continue
    }
    guardar(dados, campo.chave.split('.'), converter(campo, texto))
  }
  for (const grupo of gruposVazios) delete dados[grupo]
  return { nome: valores.nome ?? '', fonte: valores.fonte ?? '', dados, efeitos }
}
