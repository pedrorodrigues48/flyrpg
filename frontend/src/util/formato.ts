// Nomes e formatos que as telas mostram. Só apresentação: as contas de verdade vêm da API.
import type {
  Atributo, Atributos, CategoriaDeItem, EstadoDeCarga, Modo, Moeda, Pericia, PropriedadeDeArma, TipoDeDano,
} from '../api/tipos'

export type InfoDeAtributo = { codigo: Atributo; chave: keyof Atributos; nome: string; sigla: string }

export const ATRIBUTOS: InfoDeAtributo[] = [
  { codigo: 'FORCA', chave: 'forca', nome: 'Força', sigla: 'FOR' },
  { codigo: 'DESTREZA', chave: 'destreza', nome: 'Destreza', sigla: 'DES' },
  { codigo: 'CONSTITUICAO', chave: 'constituicao', nome: 'Constituição', sigla: 'CON' },
  { codigo: 'INTELIGENCIA', chave: 'inteligencia', nome: 'Inteligência', sigla: 'INT' },
  { codigo: 'SABEDORIA', chave: 'sabedoria', nome: 'Sabedoria', sigla: 'SAB' },
  { codigo: 'CARISMA', chave: 'carisma', nome: 'Carisma', sigla: 'CAR' },
]

export function infoDoAtributo(codigo: Atributo): InfoDeAtributo {
  return ATRIBUTOS.find((a) => a.codigo === codigo) ?? ATRIBUTOS[0]!
}

/** Cada perícia do SRD e o atributo que ela usa, para agrupar na ficha. */
export const PERICIAS: Record<Pericia, { nome: string; atributo: Atributo }> = {
  ATLETISMO: { nome: 'Atletismo', atributo: 'FORCA' },
  ACROBACIA: { nome: 'Acrobacia', atributo: 'DESTREZA' },
  FURTIVIDADE: { nome: 'Furtividade', atributo: 'DESTREZA' },
  PRESTIDIGITACAO: { nome: 'Prestidigitação', atributo: 'DESTREZA' },
  ARCANISMO: { nome: 'Arcanismo', atributo: 'INTELIGENCIA' },
  HISTORIA: { nome: 'História', atributo: 'INTELIGENCIA' },
  INVESTIGACAO: { nome: 'Investigação', atributo: 'INTELIGENCIA' },
  NATUREZA: { nome: 'Natureza', atributo: 'INTELIGENCIA' },
  RELIGIAO: { nome: 'Religião', atributo: 'INTELIGENCIA' },
  INTUICAO: { nome: 'Intuição', atributo: 'SABEDORIA' },
  LIDAR_COM_ANIMAIS: { nome: 'Lidar com Animais', atributo: 'SABEDORIA' },
  MEDICINA: { nome: 'Medicina', atributo: 'SABEDORIA' },
  PERCEPCAO: { nome: 'Percepção', atributo: 'SABEDORIA' },
  SOBREVIVENCIA: { nome: 'Sobrevivência', atributo: 'SABEDORIA' },
  ATUACAO: { nome: 'Atuação', atributo: 'CARISMA' },
  ENGANACAO: { nome: 'Enganação', atributo: 'CARISMA' },
  INTIMIDACAO: { nome: 'Intimidação', atributo: 'CARISMA' },
  PERSUASAO: { nome: 'Persuasão', atributo: 'CARISMA' },
}

export function periciasDo(atributo: Atributo): Pericia[] {
  return (Object.keys(PERICIAS) as Pericia[]).filter((p) => PERICIAS[p].atributo === atributo)
}

/** +2, +0, −1: o sinal sempre aparece, com o sinal de menos tipográfico. */
export function sinal(valor: number): string {
  return valor < 0 ? `−${Math.abs(valor)}` : `+${valor}`
}

/** Como o d20 foi rolado; vazio no jeito normal. */
export function nomeDoModo(modo: Modo): string {
  const nomes: Record<Modo, string> = {
    NORMAL: '', VANTAGEM: 'vantagem', DESVANTAGEM: 'desvantagem', FICA_O_MAIOR: 'fica o maior', FICA_O_MENOR: 'fica o menor',
  }
  return nomes[modo]
}

const numero = new Intl.NumberFormat('pt-BR', { maximumFractionDigits: 2 })

export function formatarNumero(valor: number): string {
  return numero.format(valor)
}

/** As regras usam pés; os livros em português usam metros (30 pés = 9 m). */
export function metros(pes: number): string {
  return `${numero.format(pes * 0.3)} m`
}

export const MOEDAS: { codigo: Moeda; chave: 'pc' | 'pp' | 'pe' | 'po' | 'pl'; nome: string }[] = [
  { codigo: 'PL', chave: 'pl', nome: 'Platina' },
  { codigo: 'PO', chave: 'po', nome: 'Ouro' },
  { codigo: 'PE', chave: 'pe', nome: 'Electro' },
  { codigo: 'PP', chave: 'pp', nome: 'Prata' },
  { codigo: 'PC', chave: 'pc', nome: 'Cobre' },
]

export const CATEGORIAS: Record<CategoriaDeItem, string> = {
  ARMA: 'Arma',
  ARMADURA: 'Armadura',
  MUNICAO: 'Munição',
  EQUIPAMENTO: 'Equipamento',
  PROPRIO: 'Item próprio',
}

export const TIPOS_DE_DANO: Record<TipoDeDano, string> = {
  ACIDO: 'Ácido',
  CONCUSSAO: 'Concussão',
  CORTANTE: 'Cortante',
  ELETRICO: 'Elétrico',
  ENERGIA: 'Energia',
  FOGO: 'Fogo',
  FRIO: 'Frio',
  NECROTICO: 'Necrótico',
  PERFURANTE: 'Perfurante',
  PSIQUICO: 'Psíquico',
  RADIANTE: 'Radiante',
  TROVEJANTE: 'Trovejante',
  VENENO: 'Veneno',
}

/** Os nomes das condições pelo código. Os efeitos delas vêm da API. */
export const CONDICOES: Record<string, string> = {
  AGARRADO: 'Agarrado',
  AMEDRONTADO: 'Amedrontado',
  ATORDOADO: 'Atordoado',
  CAIDO: 'Caído',
  CEGO: 'Cego',
  CONTIDO: 'Contido',
  ENFEITICADO: 'Enfeitiçado',
  ENVENENADO: 'Envenenado',
  INCAPACITADO: 'Incapacitado',
  INCONSCIENTE: 'Inconsciente',
  INVISIVEL: 'Invisível',
  PARALISADO: 'Paralisado',
  PETRIFICADO: 'Petrificado',
  SURDO: 'Surdo',
}

export const PROPRIEDADES: Record<PropriedadeDeArma, string> = {
  ACUIDADE: 'Acuidade',
  ALCANCE: 'Alcance',
  ARREMESSO: 'Arremesso',
  DUAS_MAOS: 'Duas mãos',
  ESPECIAL: 'Especial',
  LEVE: 'Leve',
  MUNICAO: 'Munição',
  PESADA: 'Pesada',
  RECARGA: 'Recarga',
  VERSATIL: 'Versátil',
}

/** "1d8+3" com o sinal de menos tipográfico, e "1d8 cortante" quando vem o tipo. */
export function danoEscrito(dano: string, tipo: TipoDeDano | null): string {
  return `${dano.replace('-', '−')}${tipo ? ` ${TIPOS_DE_DANO[tipo].toLowerCase()}` : ''}`
}

export const CARGAS: Record<EstadoDeCarga, string> = {
  LIVRE: 'Carga normal',
  SOBRECARREGADO: 'Sobrecarregado',
  MUITO_SOBRECARREGADO: 'Muito sobrecarregado',
  ACIMA_DA_CAPACIDADE: 'Acima da capacidade',
  PESADO_DEMAIS: 'Pesado demais para mover',
}

const dataEHora = new Intl.DateTimeFormat('pt-BR', { dateStyle: 'short', timeStyle: 'short' })
const hora = new Intl.DateTimeFormat('pt-BR', { timeStyle: 'short' })

export function quando(iso: string): string {
  return dataEHora.format(new Date(iso))
}

export function horario(iso: string): string {
  return hora.format(new Date(iso))
}

/** "1 magia", "2 magias". */
export function plural(quantidade: number, singular: string, varias: string): string {
  return `${quantidade} ${quantidade === 1 ? singular : varias}`
}

/** "guerreiro de nível 3", ou "guerreiro 3 / mago 2, nível 5". */
export function classesENivel(p: { nomeDasClasses: string; classes: unknown[]; nivel: number }): string {
  return `${p.nomeDasClasses.toLowerCase()}${p.classes.length > 1 ? ',' : ' de'} nível ${p.nivel}`
}
