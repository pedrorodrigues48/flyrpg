// O que cada tipo de conteúdo pergunta no formulário. A API confere tudo; aqui é só o que aparece.
import type { ComponentType } from 'react'
import type { Efeito, PedidoDeConteudo, PropriedadeDeArma, TipoDeEfeito, UnidadeDePeso } from '../../api/tipos'
import { TODOS_OS_EFEITOS } from './efeitos'
import { RARIDADES, TIPOS_DE_ARMADURA, TIPOS_MAGICOS } from './itens'
import { QUEM_CONJURA } from './quemConjura'
import { MOEDAS, PROPRIEDADES, TIPOS_DE_DANO } from '../../util/formato'

export type PropsDoEditor = { rotulo: string; valor: string; aoMudar: (valor: string) => void }

export type Campo = {
  /** Onde fica em "dados"; com ponto, dentro de um grupo ("atributos.forca") ou de uma lista ("rolagens.0.dados"). */
  chave: string
  rotulo: string
  /** "marcas" escolhe várias opções; "simNao" é uma seleção entre "true" e "false"; "efeitos" é o editor de efeitos;
   * "habilidades", "defesas" e "caracteristicas" são listas, guardadas como JSON no valor; "magiasPorNivel" é um mapa em JSON; "grupo" é um sim ou não que cria o grupo inteiro;
   * "oculto" não aparece: só leva junto, ao duplicar ou editar, o que o formulário não pergunta. */
  tipo: 'texto' | 'numero' | 'selecao' | 'area' | 'marcas' | 'simNao' | 'efeitos' | 'habilidades' | 'defesas' | 'grupo' | 'oculto'
    | 'caracteristicas' | 'magiasPorNivel' | 'lista'
  /** Quem desenha uma "lista" que só um sistema tem. O valor é a lista em JSON, como em "habilidades". */
  editor?: ComponentType<PropsDoEditor>
  /** Vazio some do pedido. */
  opcional?: boolean
  /** Vazio leva junto o grupo em que o campo está: preço sem quantidade é item sem preço. */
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
]
const CAMPOS_DA_ARMA = SO_DA_ARMA.map((c): Campo => ({ ...c, quando: (v) => ehArma(v) && (c.quando?.(v) ?? true) }))

const ehArmadura = (v: Valores) => v.categoria === 'ARMADURA'
const temCorpo = (v: Valores) => ehArmadura(v) && v['armadura.tipo'] !== 'ESCUDO'
const ehMagico = (v: Valores) => !!v['magico.raridade']
const nemUmNemOutro = (v: Valores) => ehMagico(v) && !ehArma(v) && !ehArmadura(v)
const oculto = (chave: string, quando?: Campo['quando']): Campo => ({ chave, rotulo: '', tipo: 'oculto', opcional: true, quando })

const CAMPOS_DA_ARMADURA: Campo[] = [
  { chave: 'armadura.tipo', rotulo: 'Tipo', tipo: 'selecao', padrao: 'LEVE', linha: 'armadura', opcoes: opcoesDe(TIPOS_DE_ARMADURA), quando: ehArmadura },
  { chave: 'armadura.caBase', rotulo: 'CA', tipo: 'numero', padrao: '12', min: 10, max: 20, linha: 'armadura', quando: temCorpo },
  { chave: 'armadura.forcaMinima', rotulo: 'FOR mínima', tipo: 'numero', padrao: '0', min: 0, max: 30, linha: 'armadura', quando: temCorpo, mais: true },
  {
    chave: 'armadura.desvantagemEmFurtividade', rotulo: 'Furtividade', tipo: 'simNao', padrao: 'false', linha: 'armadura', quando: temCorpo, mais: true,
    opcoes: [{ valor: 'false', nome: 'Normal' }, { valor: 'true', nome: 'Com desvantagem' }],
  },
]

const CAMPOS_MAGICOS: Campo[] = [
  {
    chave: 'magico.raridade', rotulo: 'Raridade', tipo: 'selecao', opcional: true, levaOGrupo: true, mais: true, linha: 'magico',
    opcoes: [{ valor: '', nome: 'Não é mágico' }, ...opcoesDe(RARIDADES).filter((o) => o.valor !== 'VARIA')],
  },
  { chave: 'magico.tipo', rotulo: 'Tipo mágico', tipo: 'selecao', padrao: 'MARAVILHOSO', mais: true, linha: 'magico', opcoes: opcoesDe(TIPOS_MAGICOS), quando: ehMagico },
  {
    chave: 'magico.sintonia', rotulo: 'Sintonia', tipo: 'grupo', padrao: 'false', mais: true, linha: 'magico', quando: ehMagico,
    opcoes: [{ valor: 'false', nome: 'Não pede' }, { valor: 'true', nome: 'Pede' }],
  },
  {
    chave: 'magico.sintonia.classes', rotulo: 'Só para estas classes (opcional)', tipo: 'marcas', opcional: true, mais: true,
    opcoes: opcoesDe(QUEM_CONJURA), quando: (v) => ehMagico(v) && v['magico.sintonia'] === 'true',
  },
  {
    chave: 'magico.cura', rotulo: 'Cura quem bebe (opcional)', tipo: 'texto', opcional: true, maximoDeLetras: 30, exemplo: '2d4+2', mais: true,
    quando: (v) => ehMagico(v) && v['magico.tipo'] === 'POCAO',
  },
  {
    chave: 'magico.cargas.total', rotulo: 'Cargas (opcional)', tipo: 'numero', opcional: true, levaOGrupo: true, min: 1, max: 100, mais: true, linha: 'cargas',
    quando: ehMagico,
  },
  {
    chave: 'magico.cargas.recarga', rotulo: 'Voltam ao amanhecer (TODAS ou dados)', tipo: 'texto', opcional: true, maximoDeLetras: 30, exemplo: '1d6+1',
    mais: true, linha: 'cargas', quando: (v) => ehMagico(v) && !!v['magico.cargas.total'],
  },
  oculto('magico.sintonia.raca', (v) => ehMagico(v) && v['magico.sintonia'] === 'true'),
  oculto('magico.bases', nemUmNemOutro),
  oculto('magico.semPenalidades', ehMagico),
  oculto('conteudo'),
  oculto('transporte'),
]

export function camposDoItem(unidade: UnidadeDePeso): Campo[] {
  return [
    {
      chave: 'categoria', rotulo: 'O que é', tipo: 'selecao', padrao: 'PROPRIO',
      opcoes: [{ valor: 'PROPRIO', nome: 'Item comum' }, { valor: 'ARMA', nome: 'Arma' }, { valor: 'ARMADURA', nome: 'Armadura ou escudo' }],
    },
    ...CAMPOS_DA_ARMA,
    ...CAMPOS_DA_ARMADURA,
    unidade === 'KG'
      ? { chave: 'pesoEmQuilos', rotulo: 'Peso (kg)', tipo: 'numero', min: 0, passo: 0.01, padrao: '0', linha: 'a' }
      : { chave: 'pesoEmLibras', rotulo: 'Peso (lb)', tipo: 'numero', min: 0, passo: 0.01, padrao: '0', linha: 'a' },
    { chave: 'preco.quantidade', rotulo: 'Preço (opcional)', tipo: 'numero', min: 0, max: 1000000, opcional: true, levaOGrupo: true, linha: 'a' },
    { chave: 'preco.moeda', rotulo: 'Moeda', tipo: 'selecao', padrao: 'PO', linha: 'a', opcoes: MOEDAS.map((m) => ({ valor: m.codigo, nome: m.nome })) },
    { chave: 'descricao', rotulo: 'Descrição (opcional)', tipo: 'area', opcional: true, maximoDeLetras: 10000 },
    ...CAMPOS_MAGICOS,
    { chave: 'efeitos', rotulo: 'Efeitos', tipo: 'efeitos', efeitos: TODOS_OS_EFEITOS, mais: true },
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
    if (c.tipo === 'grupo') return [c.chave, String(valor != null)]
    if (valor === null || valor === undefined) return [c.chave, c.opcional ? '' : (c.padrao ?? '')]
    // Um equipamento do SRD duplicado vira "item comum": a categoria dele não está entre as opções
    if (c.tipo === 'selecao' && !c.opcoes!.some((o) => o.valor === valor)) return [c.chave, c.padrao ?? '']
    if (c.tipo === 'oculto') return [c.chave, Array.isArray(valor) ? emLista(valor) : JSON.stringify(valor)]
    if (c.tipo === 'magiasPorNivel') return [c.chave, Object.keys(valor).length ? JSON.stringify(valor) : '']
    if (ehLista(c.tipo)) return [c.chave, emLista(valor as unknown[])]
    return [c.chave, String(c.emPes ? paraMetros(Number(valor)) : valor)]
  })
  return {
    id,
    efeitos: existente.efeitos ?? [],
    valores: { nome, fonte: id === null ? '' : existente.fonte, ...Object.fromEntries(valores) },
  }
}

const ehLista = (tipo: Campo['tipo']) => tipo === 'habilidades' || tipo === 'defesas' || tipo === 'caracteristicas' || tipo === 'lista'
/** Lista vazia é valor vazio, como nos outros campos. */
export const emLista = (lista: unknown[]) => (lista.length === 0 ? '' : JSON.stringify(lista))
export const daLista = <T,>(valor: string): T[] => (valor ? (JSON.parse(valor) as T[]) : [])

function converter({ tipo, emPes }: Campo, texto: string): unknown {
  if (emPes) return paraPes(Number(texto))
  if (tipo === 'numero') return Number(texto)
  if (tipo === 'marcas') return marcados(texto)
  if (tipo === 'simNao') return texto === 'true'
  if (tipo === 'oculto' || tipo === 'magiasPorNivel') return JSON.parse(texto)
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
    if (campo.tipo === 'grupo') {
      if (texto === 'true') guardar(dados, campo.chave.split('.'), {})
      continue
    }
    if (campo.opcional && texto.trim() === '') {
      if (campo.levaOGrupo) gruposVazios.add(campo.chave.slice(0, campo.chave.lastIndexOf('.')))
      continue
    }
    guardar(dados, campo.chave.split('.'), converter(campo, texto))
  }
  for (const grupo of gruposVazios) {
    const partes = grupo.split('.')
    const dono = partes.length === 1 ? dados : (ler(dados, partes.slice(0, -1).join('.')) as Record<string, unknown> | undefined)
    if (dono) delete dono[partes.at(-1)!]
  }
  return { nome: valores.nome ?? '', fonte: valores.fonte ?? '', dados, efeitos }
}
