// Os efeitos que mudam números na ficha: a lista é a mesma do TipoDeEfeito, na API.
import type { Efeito, TipoDeDano, TipoDeEfeito } from '../../api/tipos'
import { ATRIBUTOS, metros, PERICIAS, sinal, TIPOS_DE_DANO } from '../../util/formato'

type Opcao = { valor: string; nome: string }
export type InfoDoEfeito = {
  nome: string
  alvos?: Opcao[]
  /** Se vier, dá para não escolher alvo, e é isto que aparece no lugar. */
  semAlvo?: string
  /** Sem limites, o efeito não tem valor. */
  valor?: { min: number; max: number; padrao: number; emPes?: boolean }
  escrever: (alvo: string, valor: number) => string
}

const DE_ATRIBUTO: Opcao[] = ATRIBUTOS.map((a) => ({ valor: a.codigo, nome: a.nome }))
const DE_PERICIA: Opcao[] = Object.entries(PERICIAS)
  .map(([valor, p]) => ({ valor, nome: p.nome }))
  .sort((a, b) => a.nome.localeCompare(b.nome, 'pt'))
const DE_ARMAS: Opcao[] = [
  { valor: 'CORPO_A_CORPO', nome: 'Corpo a corpo' },
  { valor: 'A_DISTANCIA', nome: 'À distância' },
  { valor: 'ARCOS', nome: 'Arcos' },
  { valor: 'CORPO_A_CORPO_COM_FORCA', nome: 'Corpo a corpo com Força' },
  { valor: 'UMA_MAO', nome: 'Arma em uma mão só' },
]
const soma = { min: -10, max: 10, padrao: 1 }
const comArmas = (alvo: string) => (alvo ? ` (${alvo.toLowerCase()})` : '')

export const EFEITOS: Partial<Record<TipoDeEfeito, InfoDoEfeito>> = {
  CA: {
    nome: 'Bônus na CA', valor: soma, semAlvo: 'Sempre', alvos: [{ valor: 'SEM_ARMADURA', nome: 'Sem armadura e sem escudo' }],
    escrever: (alvo, v) => `${sinal(v)} na CA${alvo ? ` ${alvo.toLowerCase()}` : ''}`,
  },
  ATAQUE: { nome: 'Bônus de ataque', valor: soma, alvos: DE_ARMAS, semAlvo: 'Todas as armas', escrever: (a, v) => `${sinal(v)} no ataque${comArmas(a)}` },
  DANO: { nome: 'Bônus de dano', valor: soma, alvos: DE_ARMAS, semAlvo: 'Todas as armas', escrever: (a, v) => `${sinal(v)} no dano${comArmas(a)}` },
  SALVAGUARDA: {
    nome: 'Bônus em salvaguarda', valor: soma, alvos: DE_ATRIBUTO, semAlvo: 'Todas',
    escrever: (a, v) => `${sinal(v)} ${a ? `nas salvaguardas de ${a}` : 'nas salvaguardas'}`,
  },
  PERICIA: { nome: 'Bônus em perícia', valor: soma, alvos: DE_PERICIA, semAlvo: 'Todas', escrever: (a, v) => `${sinal(v)} em ${a || 'todas as perícias'}` },
  ATRIBUTO: { nome: 'Soma em atributo', valor: { ...soma, padrao: 2 }, alvos: DE_ATRIBUTO, escrever: (a, v) => `${sinal(v)} em ${a}` },
  ATRIBUTO_MINIMO: { nome: 'Atributo passa a ser', valor: { min: 1, max: 30, padrao: 19 }, alvos: DE_ATRIBUTO, escrever: (a, v) => `${a} ${v}` },
  PV: { nome: 'PV máximo', valor: { min: -500, max: 500, padrao: 5 }, escrever: (_, v) => `${sinal(v)} no PV máximo` },
  PV_POR_NIVEL: { nome: 'PV máximo por nível', valor: soma, escrever: (_, v) => `${sinal(v)} no PV máximo por nível` },
  INICIATIVA: { nome: 'Bônus na iniciativa', valor: soma, escrever: (_, v) => `${sinal(v)} na iniciativa` },
  DESLOCAMENTO: {
    nome: 'Deslocamento (m)', valor: { min: -36, max: 36, padrao: 3, emPes: true },
    escrever: (_, v) => `${v < 0 ? '−' : '+'}${metros(Math.abs(v))} de deslocamento`,
  },
  RESISTENCIA: {
    nome: 'Resistência a dano', alvos: Object.entries(TIPOS_DE_DANO).map(([valor, nome]) => ({ valor, nome })),
    escrever: (a) => `resistência a ${a.toLowerCase()}`,
  },
  PROFICIENCIA: { nome: 'Bônus de proficiência', valor: soma, escrever: (_, v) => `${sinal(v)} na proficiência` },
  CA_BASE: { nome: 'CA sem armadura (valor + DES)', valor: { min: 10, max: 20, padrao: 13 }, escrever: (_, v) => `CA ${v} + DES sem armadura` },
  ATAQUE_DE_MAGIA: { nome: 'Ataque com magia', valor: soma, escrever: (_, v) => `${sinal(v)} no ataque com magia` },
  PROFICIENCIA_EM_PERICIA: { nome: 'Proficiência em perícia', alvos: DE_PERICIA, escrever: (a) => `proficiência em ${a}` },
  PROFICIENCIA_EM_SALVAGUARDA: {
    nome: 'Proficiência em salvaguarda', alvos: DE_ATRIBUTO, semAlvo: 'Todas',
    escrever: (a) => `proficiência ${a ? `nas salvaguardas de ${a}` : 'em todas as salvaguardas'}`,
  },
  MEIA_PROFICIENCIA: {
    nome: 'Metade da proficiência nos outros testes', alvos: DE_ATRIBUTO, semAlvo: 'Todos os atributos',
    escrever: (a) => `metade da proficiência nos testes${a ? ` de ${a}` : ''} sem ela`,
  },
  SALVAGUARDAS_COM_ATRIBUTO: {
    nome: 'Soma um modificador nas salvaguardas', alvos: DE_ATRIBUTO, escrever: (a) => `modificador de ${a} em todas as salvaguardas`,
  },
  CRITICO: { nome: 'Crítico a partir de', valor: { min: 15, max: 19, padrao: 19 }, escrever: (_, v) => `crítico com ${v} ou mais` },
  MODIFICADOR_NA_SEGUNDA_MAO: { nome: 'Modificador no dano da segunda mão', escrever: () => 'modificador no dano da segunda mão' },
  ATRIBUTO_ATE_24: {
    nome: 'Soma em atributo (até 24)', valor: { ...soma, padrao: 2 }, alvos: DE_ATRIBUTO, escrever: (a, v) => `${sinal(v)} em ${a}, até 24`,
  },
  CD_DE_MAGIA: { nome: 'CD das magias', valor: soma, escrever: (_, v) => `${sinal(v)} na CD das magias` },
}

export const TODOS_OS_EFEITOS = Object.keys(EFEITOS) as TipoDeEfeito[]

/** Um efeito novo do tipo, já com um alvo e um valor que valem. */
export function efeitoNovo(tipo: TipoDeEfeito): Efeito {
  const info = EFEITOS[tipo]!
  return {
    tipo,
    alvo: info.alvos && !info.semAlvo ? info.alvos[0]!.valor : null,
    valor: info.valor ? Math.round(info.valor.padrao / (info.valor.emPes ? 0.3 : 1)) : null,
  }
}

/** "+1 na CA". Vazio quando a ficha ainda não sabe mostrar esse tipo. */
export function efeitoEscrito(e: Efeito): string {
  const info = EFEITOS[e.tipo]
  if (!info) return ''
  return info.escrever(info.alvos?.find((a) => a.valor === e.alvo)?.nome ?? '', e.valor ?? 0)
}

export function efeitosEscritos(efeitos: Efeito[]): string {
  const escritos = efeitos.map(efeitoEscrito).filter(Boolean)
  const texto = escritos.length < 2 ? escritos.join('') : `${escritos.slice(0, -1).join(', ')} e ${escritos.at(-1)}`
  return texto && texto[0]!.toUpperCase() + texto.slice(1)
}

export const resistenciasEscritas = (tipos: TipoDeDano[]) => tipos.map((t) => TIPOS_DE_DANO[t].toLowerCase()).join(', ')
