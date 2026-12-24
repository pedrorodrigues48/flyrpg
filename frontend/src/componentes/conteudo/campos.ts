// O que cada tipo de conteúdo pergunta no formulário. A API confere tudo; aqui é só o que aparece.
import type { Efeito, PedidoDeConteudo, UnidadeDePeso } from '../../api/tipos'
import { ATRIBUTOS, metros, MOEDAS } from '../../util/formato'
import { NDS } from '../../util/monstros'

export type Campo = {
  /** Onde fica em "dados"; com ponto, dentro de um grupo: "atributos.forca". */
  chave: string
  rotulo: string
  tipo: 'texto' | 'numero' | 'selecao' | 'area'
  /** Vazio some do pedido. Se o campo é de um grupo, o grupo inteiro some. */
  opcional?: boolean
  opcoes?: { valor: string; nome: string }[]
  min?: number
  max?: number
  passo?: number
  maximoDeLetras?: number
  exemplo?: string
  padrao?: string
  /** Fica escondido em "Mais opções". */
  mais?: boolean
  /** Campos seguidos com a mesma linha ficam lado a lado. */
  linha?: string
  /** Completa o rótulo conforme o valor: "Deslocamento (pés), 9 m". */
  dica?: (valor: string) => string
}

export type Valores = Record<string, string>
/** O que o formulário está editando; id nulo é um conteúdo novo. */
export type Rascunho = { id: number | null; valores: Valores; efeitos: Efeito[] }
type Existente = { nome: string; fonte: string; dados: object; efeitos?: Efeito[] }

const iguais = (nomes: string[]) => nomes.map((n) => ({ valor: n, nome: n }))

export const CAMPOS_DO_MONSTRO: Campo[] = [
  { chave: 'tamanho', rotulo: 'Tamanho', tipo: 'selecao', padrao: 'Médio', linha: 'a', opcoes: iguais(['Miúdo', 'Pequeno', 'Médio', 'Grande', 'Enorme', 'Imenso']) },
  { chave: 'tipo', rotulo: 'Tipo', tipo: 'texto', maximoDeLetras: 60, exemplo: 'Fera, morto-vivo...', linha: 'a' },
  { chave: 'nd', rotulo: 'Nível de desafio', tipo: 'selecao', padrao: '1/4', linha: 'a', opcoes: iguais(NDS) },
  { chave: 'classeDeArmadura', rotulo: 'CA', tipo: 'numero', min: 1, max: 40, padrao: '10', linha: 'b' },
  { chave: 'pv', rotulo: 'PV', tipo: 'numero', min: 1, max: 9999, padrao: '10', linha: 'b' },
  {
    chave: 'deslocamento', rotulo: 'Deslocamento (pés)', tipo: 'numero', min: 0, max: 500, padrao: '30', linha: 'b',
    dica: (v) => (Number(v) > 0 ? `, ${metros(Number(v))}` : ''),
  },
  { chave: 'acoes', rotulo: 'Traços e ações (separe com uma linha em branco)', tipo: 'area', opcional: true, maximoDeLetras: 20000 },
  { chave: 'alinhamento', rotulo: 'Alinhamento', tipo: 'texto', opcional: true, maximoDeLetras: 60, mais: true, linha: 'c' },
  { chave: 'dadosDeVida', rotulo: 'Dados de vida', tipo: 'texto', opcional: true, maximoDeLetras: 30, exemplo: '2d8+4', mais: true, linha: 'c' },
  ...ATRIBUTOS.map((a): Campo => ({
    chave: `atributos.${a.chave}`, rotulo: a.sigla, tipo: 'numero', min: 1, max: 30, padrao: '10', mais: true, linha: 'atributos',
  })),
]

export function camposDoItem(unidade: UnidadeDePeso): Campo[] {
  return [
    unidade === 'KG'
      ? { chave: 'pesoEmQuilos', rotulo: 'Peso (kg)', tipo: 'numero', min: 0, passo: 0.01, padrao: '0', linha: 'a' }
      : { chave: 'pesoEmLibras', rotulo: 'Peso (lb)', tipo: 'numero', min: 0, passo: 0.01, padrao: '0', linha: 'a' },
    { chave: 'preco.quantidade', rotulo: 'Preço (opcional)', tipo: 'numero', min: 0, max: 1000000, opcional: true, linha: 'a' },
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
    return [c.chave, valor === null || valor === undefined ? (c.opcional ? '' : (c.padrao ?? '')) : String(valor)]
  })
  return {
    id,
    efeitos: existente.efeitos ?? [],
    valores: { nome, fonte: id === null ? '' : existente.fonte, ...Object.fromEntries(valores) },
  }
}

export function pedidoDe(campos: Campo[], { valores, efeitos }: Rascunho): PedidoDeConteudo {
  const dados: Record<string, unknown> = {}
  const gruposVazios = new Set<string>()
  for (const campo of campos) {
    const texto = valores[campo.chave] ?? ''
    const [grupo, dentro] = campo.chave.split('.') as [string, string | undefined]
    if (campo.opcional && texto.trim() === '') {
      if (dentro) gruposVazios.add(grupo)
      continue
    }
    const valor = campo.tipo === 'numero' ? Number(texto) : texto
    if (dentro) dados[grupo] = { ...(dados[grupo] as object | undefined), [dentro]: valor }
    else dados[grupo] = valor
  }
  for (const grupo of gruposVazios) delete dados[grupo]
  return { nome: valores.nome ?? '', fonte: valores.fonte ?? '', dados, efeitos }
}
