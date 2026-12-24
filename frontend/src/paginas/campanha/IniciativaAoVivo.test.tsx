import { act, render, screen } from '@testing-library/react'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { guardarToken } from '../../api/cliente'
import type { Combate } from '../../api/tipos'
import { ProvedorDaMesa } from '../../mesa/ProvedorDaMesa'
import { apiFalsa, quando } from '../../testes/apiFalsa'
import { RastreadorDeIniciativa } from './RastreadorDeIniciativa'

const SEM_COMBATE: Combate = { ativo: false, rodada: 0, turnoAtualId: null, combatentes: [] }
const COMBATE: Combate = {
  ativo: true,
  rodada: 1,
  turnoAtualId: 1,
  combatentes: [
    { id: 1, nome: 'Thorin', tipo: 'PERSONAGEM', personagemId: 5, iniciativa: 15, pvAtual: 14, pvMaximo: 14, faixa: 'CHEIO', classeDeArmadura: 10, condicoes: [], codigosDasCondicoes: [], rodadasDasCondicoes: [], concentracao: null, meu: false },
  ],
}

class SocketFalso {
  static ultimo: SocketFalso | null = null
  onopen: (() => void) | null = null
  onclose: (() => void) | null = null
  onmessage: ((e: { data: string }) => void) | null = null
  constructor() {
    SocketFalso.ultimo = this
  }
  close() {}
}

beforeEach(() => {
  vi.stubGlobal('WebSocket', SocketFalso)
  guardarToken('abc')
})
afterEach(() => vi.unstubAllGlobals())

describe('iniciativa ao vivo', () => {
  it('o combate aparece para o jogador assim que o mestre começa, sem esperar a busca de tempos em tempos', async () => {
    let atual = SEM_COMBATE
    const chamadas = apiFalsa((url, init) =>
      (init.method ?? 'GET') === 'GET' && url.endsWith('/campanhas/3/combate') ? { corpo: atual } : undefined,
    quando('GET', '/combate/registro', { corpo: [] }), quando('GET', '/compendio/condicoes', { corpo: [] }))
    render(
      <ProvedorDaMesa campanhaId={3}>
        <RastreadorDeIniciativa campanhaId={3} souMestre={false} emFolha />
      </ProvedorDaMesa>,
    )
    await vi.waitFor(() => expect(SocketFalso.ultimo).not.toBeNull())
    act(() => SocketFalso.ultimo?.onopen?.())
    expect(screen.queryByText(/Iniciativa/)).not.toBeInTheDocument()

    atual = COMBATE
    act(() => SocketFalso.ultimo?.onmessage?.({ data: JSON.stringify({ tipo: 'combate', dados: {} }) }))

    // O registro chega depois do combate e entra na mesma tela
    await vi.waitFor(() => expect(chamadas.some((c) => c.url.endsWith('/combate/registro'))).toBe(true))
    await act(async () => {
      await new Promise((pronto) => setTimeout(pronto, 20))
    })
    expect(await screen.findByText('Iniciativa · rodada 1')).toBeInTheDocument()
  })
})
