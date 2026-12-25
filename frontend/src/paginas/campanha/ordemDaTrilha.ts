import type { Sessao } from '../../api/tipos'

/** Uma sessão que já começou continua sendo "a próxima" enquanto a mesa provavelmente ainda joga (o mesmo que a API usa). */
const DURACAO = 6 * 60 * 60 * 1000

export type Situacao = 'jogada' | 'proxima' | 'marcada' | 'semData'
export type Parada = { sessao: Sessao; situacao: Situacao }

/**
 * As sessões na ordem do caminho: as jogadas, a próxima (o X), as marcadas depois dela e as que ainda não têm data.
 * Sem data mas com resumo, a sessão já foi jogada: fica logo depois da jogada anterior a ela.
 */
export function montarTrilha(sessoes: Sessao[], agora = Date.now()): Parada[] {
  const comData = sessoes
    .filter((s) => s.agendadaPara)
    .sort((a, b) => Date.parse(a.agendadaPara!) - Date.parse(b.agendadaPara!) || a.id - b.id)
  const jaFoi = (s: Sessao) => Date.parse(s.agendadaPara!) + DURACAO < agora
  const jogadas = comData.filter(jaFoi)
  const semData = sessoes.filter((s) => !s.agendadaPara).sort((a, b) => a.id - b.id)
  for (const s of semData.filter((x) => x.resumo)) {
    const anterior = jogadas.findLastIndex((j) => j.id < s.id)
    jogadas.splice(anterior + 1, 0, s)
  }
  const [proxima, ...depois] = comData.filter((s) => !jaFoi(s))
  return [
    ...jogadas.map((sessao) => ({ sessao, situacao: 'jogada' as const })),
    ...(proxima ? [{ sessao: proxima, situacao: 'proxima' as const }] : []),
    ...depois.map((sessao) => ({ sessao, situacao: 'marcada' as const })),
    ...semData.filter((s) => !s.resumo).map((sessao) => ({ sessao, situacao: 'semData' as const })),
  ]
}

/** A última já jogada que tem o que contar. */
export const ultimaComResumo = (paradas: Parada[]) => paradas.findLast((p) => p.situacao === 'jogada' && p.sessao.resumo)

export type Ponto = { x: number; y: number }
export type Medidas = { colunas: number; largura: number; altura: number; topo: number; margem: number }

/** Cada ponto sobe ou desce um pouco, sempre igual, para o caminho não parecer uma régua. */
const DESVIOS = [0, 9, -5, 6, -9, 3, -4]

/** O caminho vai e volta: a primeira linha para a direita, a segunda para a esquerda... */
export function ondeFica(indice: number, { colunas, largura, altura, topo, margem }: Medidas): Ponto {
  const linha = Math.floor(indice / colunas)
  const naLinha = indice % colunas
  const coluna = linha % 2 ? colunas - 1 - naLinha : naLinha
  return { x: margem + (coluna + 0.5) * largura, y: topo + linha * altura + DESVIOS[indice % DESVIOS.length]! }
}

const r = (n: number) => Math.round(n * 10) / 10

/** Uma curva só entre dois pontos; quando muda de linha, dá a volta por fora. */
export function curva(a: Ponto, b: Ponto, volta: number): string {
  if (Math.abs(b.x - a.x) > 1) {
    const meio = (b.x - a.x) / 2
    return `M${r(a.x)} ${r(a.y)}C${r(a.x + meio)} ${r(a.y - 14)} ${r(b.x - meio)} ${r(b.y + 14)} ${r(b.x)} ${r(b.y)}`
  }
  return `M${r(a.x)} ${r(a.y)}C${r(a.x + volta)} ${r(a.y + 6)} ${r(b.x + volta)} ${r(b.y - 6)} ${r(b.x)} ${r(b.y)}`
}
