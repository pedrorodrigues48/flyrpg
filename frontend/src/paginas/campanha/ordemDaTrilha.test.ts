import { describe, expect, it } from 'vitest'
import type { Sessao } from '../../api/tipos'
import { montarTrilha, ondeFica, ultimaComResumo } from './ordemDaTrilha'

const AGORA = Date.parse('2026-12-24T12:00:00Z')
const s = (id: number, agendadaPara: string | null, resumo = ''): Sessao => ({
  id, titulo: `S${id}`, agendadaPara, resumo, notasDoMestre: null, atualizadoEm: '2026-12-01T00:00:00Z',
})
const resumo = (sessoes: Sessao[]) => montarTrilha(sessoes, AGORA).map((p) => `${p.sessao.id} ${p.situacao}`)

describe('ordem das sessões no caminho', () => {
  it('jogadas, a próxima, as marcadas depois e as sem data', () => {
    expect(resumo([s(5, null), s(4, '2027-01-10T22:00:00Z'), s(3, '2026-12-27T22:00:00Z'), s(1, '2026-12-04T22:00:00Z'), s(2, '2026-12-11T22:00:00Z')])).toEqual([
      '1 jogada', '2 jogada', '3 proxima', '4 marcada', '5 semData',
    ])
  })

  it('a sessão que começou há pouco ainda é a próxima', () => {
    expect(resumo([s(1, '2026-12-24T08:00:00Z')])).toEqual(['1 proxima'])
    expect(resumo([s(1, '2026-12-24T05:00:00Z')])).toEqual(['1 jogada'])
  })

  it('sem data mas com resumo, conta como jogada e fica no lugar dela', () => {
    expect(resumo([s(1, '2026-12-04T22:00:00Z'), s(2, null, 'Fugiram.'), s(3, '2026-12-11T22:00:00Z')])).toEqual(['1 jogada', '2 jogada', '3 jogada'])
  })

  it('a última que tem o que contar pula as sem resumo', () => {
    const paradas = montarTrilha([s(1, '2026-12-04T22:00:00Z', 'Chegaram.'), s(2, '2026-12-11T22:00:00Z')], AGORA)
    expect(ultimaComResumo(paradas)?.sessao.id).toBe(1)
  })

  it('o caminho vai para a direita e volta para a esquerda', () => {
    const medidas = { colunas: 3, largura: 100, altura: 90, topo: 30, margem: 10 }
    expect([0, 1, 2, 3, 4, 5].map((i) => ondeFica(i, medidas).x)).toEqual([60, 160, 260, 260, 160, 60])
    expect(ondeFica(3, medidas).y).toBeGreaterThan(ondeFica(2, medidas).y)
  })
})
