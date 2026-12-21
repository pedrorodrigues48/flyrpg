import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { afterEach, describe, expect, it, vi } from 'vitest'
import type { Combate } from '../../api/tipos'
import { apiFalsa, quando } from '../../testes/apiFalsa'
import { RastreadorDeIniciativa } from './RastreadorDeIniciativa'

const COMBATE: Combate = {
  ativo: true,
  rodada: 2,
  turnoAtualId: 2,
  combatentes: [
    { id: 1, nome: 'Thorin', tipo: 'PERSONAGEM', personagemId: 5, iniciativa: 15, pvAtual: 14, pvMaximo: 14, faixa: 'CHEIO', classeDeArmadura: 10, condicoes: [], codigosDasCondicoes: [] },
    { id: 2, nome: 'Goblin 1', tipo: 'MONSTRO', personagemId: null, iniciativa: 12, pvAtual: 7, pvMaximo: 7, faixa: 'CHEIO', classeDeArmadura: 15, condicoes: ['Envenenado'], codigosDasCondicoes: ['ENVENENADO'] },
  ],
}
const VISTO_PELO_JOGADOR: Combate = {
  ...COMBATE,
  combatentes: [
    COMBATE.combatentes[0]!,
    { ...COMBATE.combatentes[1]!, pvAtual: null, pvMaximo: null, classeDeArmadura: null, faixa: 'BAIXO' },
  ],
}
const CONDICOES = quando('GET', '/compendio/condicoes', { corpo: [{ codigo: 'CEGO', nome: 'Cego' }] })

afterEach(() => vi.unstubAllGlobals())

describe('rastreador de iniciativa', () => {
  it('o mestre vê PV e CA dos monstros e ajusta o PV', async () => {
    const chamadas = apiFalsa(
      quando('GET', '/campanhas/3/combate', { corpo: COMBATE }),
      quando('PUT', '/campanhas/3/combate/combatentes/2', { corpo: COMBATE }),
      CONDICOES,
    )
    render(<RastreadorDeIniciativa campanhaId={3} souMestre />)

    expect(await screen.findByText('Iniciativa · rodada 2')).toBeInTheDocument()
    expect(screen.getByText(/CA 15/)).toBeInTheDocument()
    await userEvent.click(screen.getByRole('button', { name: '−5' }))

    const envio = chamadas.find((c) => c.metodo === 'PUT')
    expect(envio?.corpo).toEqual({ pvAtual: 2 })
  })

  it('o jogador vê só a faixa do monstro, sem botões', async () => {
    apiFalsa(quando('GET', '/campanhas/3/combate', { corpo: VISTO_PELO_JOGADOR }), CONDICOES)
    render(<RastreadorDeIniciativa campanhaId={3} souMestre={false} />)

    expect(await screen.findByText('Ferido')).toBeInTheDocument()
    expect(screen.queryByText(/CA 15/)).not.toBeInTheDocument()
    expect(screen.queryByRole('button')).not.toBeInTheDocument()
  })

  it('marca de quem é a vez', async () => {
    apiFalsa(quando('GET', '/campanhas/3/combate', { corpo: COMBATE }), CONDICOES)
    render(<RastreadorDeIniciativa campanhaId={3} souMestre={false} />)

    const itens = await screen.findAllByRole('listitem')
    const daVez = itens.filter((li) => li.getAttribute('aria-current') === 'true')
    expect(daVez).toHaveLength(1)
    expect(daVez[0]).toHaveTextContent('Goblin 1')
  })

  it('sem combate, o jogador não vê nada e o mestre pode começar um', async () => {
    const nenhum = quando('GET', '/campanhas/3/combate', { corpo: { ativo: false, rodada: 0, turnoAtualId: null, combatentes: [] } })
    apiFalsa(nenhum)
    const { container } = render(<RastreadorDeIniciativa campanhaId={3} souMestre={false} />)
    await vi.waitFor(() => expect(container).toBeEmptyDOMElement())

    const chamadas = apiFalsa(nenhum, quando('GET', '/campanhas/3/encontros', { corpo: [] }), quando('POST', '/campanhas/3/combate', { status: 201, corpo: COMBATE }))
    render(<RastreadorDeIniciativa campanhaId={3} souMestre />)
    await userEvent.click(await screen.findByRole('button', { name: 'Começar combate' }))
    expect(chamadas.find((c) => c.metodo === 'POST')?.corpo).toEqual({ encontroId: null, incluirGrupo: true })
  })
})
