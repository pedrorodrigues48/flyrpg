// Como o OP escreve as coisas na tela. Só apresentação: as contas vêm da API.
import type { Ameaca, AtributoDoOp, AtributosDoOp, CatalogoDoOp, Elemento, FormaDoRitual, TesteDoOp, TipoDeItemDoOp, Treino } from '../../api/op'

/** Na ordem da ficha: a Agilidade no alto e o resto no sentido do relógio. */
export const ATRIBUTOS_DO_OP: { codigo: AtributoDoOp; chave: keyof AtributosDoOp; nome: string; sigla: string }[] = [
  { codigo: 'AGILIDADE', chave: 'agilidade', nome: 'Agilidade', sigla: 'AGI' },
  { codigo: 'INTELECTO', chave: 'intelecto', nome: 'Intelecto', sigla: 'INT' },
  { codigo: 'VIGOR', chave: 'vigor', nome: 'Vigor', sigla: 'VIG' },
  { codigo: 'PRESENCA', chave: 'presenca', nome: 'Presença', sigla: 'PRE' },
  { codigo: 'FORCA', chave: 'forca', nome: 'Força', sigla: 'FOR' },
]

export const TREINOS: Record<Treino, string> = { DESTREINADO: 'Destreinado', TREINADO: 'Treinado', VETERANO: 'Veterano', EXPERT: 'Expert' }
export const ELEMENTOS: Record<Elemento, string> = {
  CONHECIMENTO: 'Conhecimento', ENERGIA: 'Energia', MORTE: 'Morte', SANGUE: 'Sangue', MEDO: 'Medo',
}
export const FORMAS: Record<FormaDoRitual, string> = { PADRAO: 'Padrão', DISCENTE: 'Discente', VERDADEIRO: 'Verdadeiro' }
export const TIPOS_DE_ITEM: Record<TipoDeItemDoOp | 'ARMA', string> = {
  ARMA: 'Armas', PROTECAO_LEVE: 'Proteções', PROTECAO_PESADA: 'Proteções', ESCUDO: 'Proteções', MUNICAO: 'Munição', ACESSORIO: 'Acessórios',
  EXPLOSIVO: 'Explosivos', OPERACIONAL: 'Itens operacionais', PARANORMAL: 'Itens paranormais',
}

export const TIPOS_DE_AMEACA: Record<Ameaca['tipo'], string> = { CRIATURA: 'Criatura', PESSOA: 'Pessoa', ANIMAL: 'Animal' }

/** "3d20+5" */
export function testeEscrito({ dados, bonus }: TesteDoOp) {
  return `${dados}d20${bonus > 0 ? `+${bonus}` : bonus < 0 ? `−${-bonus}` : ''}`
}

const ROMANOS = ['0', 'I', 'II', 'III', 'IV']
export const categoria = (numero: number) => ROMANOS[numero] ?? String(numero)

const NUMERO = new Intl.NumberFormat('pt-BR')
export const emMetros = (m: number) => `${NUMERO.format(m)} m`

export const espacos = (n: number) => (n === 1 ? '1 espaço' : `${n} espaços`)

export function nomeDaPericia(catalogo: CatalogoDoOp, codigo: string) {
  return catalogo.pericias.find((p) => p.codigo === codigo)?.nome ?? codigo
}

export function nomesDePericias(catalogo: CatalogoDoOp, codigos: string[]) {
  return codigos.map((c) => nomeDaPericia(catalogo, c)).sort((a, b) => a.localeCompare(b, 'pt')).join(', ')
}

/** Uma arma em uma linha: "1d8 de corte, crítico 19, x2, alcance curto". */
export function armaEscrita(a: { dano: string; tipoDeDano: string; margem: number; multiplicador: number; alcance: string | null }) {
  const critico = a.margem < 20 ? `${a.margem} a 20, x${a.multiplicador}` : `20, x${a.multiplicador}`
  return `${a.dano} de ${a.tipoDeDano.toLowerCase()}, crítico ${critico}${a.alcance ? `, alcance ${a.alcance.toLowerCase()}` : ''}`
}

/** No lugar da descrição que o FlyRPG não traz. */
export const NO_LIVRO = 'Descrição no livro'
/** O que alguém criou tem o código começando assim (CodigoProprio.java). */
export const ehDoSistema = (codigo: string | null | undefined) => !!codigo && !codigo.startsWith('proprio-')
