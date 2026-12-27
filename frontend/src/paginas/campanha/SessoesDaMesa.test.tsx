import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router'
import { afterEach, describe, expect, it, vi } from 'vitest'
import type { Sessao } from '../../api/tipos'
import { apiFalsa, quando } from '../../testes/apiFalsa'
import { SessoesDaMesa } from './SessoesDaMesa'

const SESSAO: Sessao = {
  id: 1,
  titulo: 'Sessão 1',
  agendadaPara: null,
  resumo: 'Chegaram em Pedravila.',
  notasDoMestre: 'O ferreiro é o vilão.',
  atualizadoEm: '2026-12-21T04:00:00Z',
}

afterEach(() => vi.unstubAllGlobals())

describe('sessões da mesa', () => {
  it('o mestre vê as notas privadas e os botões de editar', async () => {
    apiFalsa(quando('GET', '/campanhas/3/sessoes', { corpo: [SESSAO] }))
    render(<SessoesDaMesa campanhaId={3} souMestre />, { wrapper: MemoryRouter })

    expect(await screen.findByText('O ferreiro é o vilão.')).toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Nova sessão' })).toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Editar' })).toBeInTheDocument()
  })

  it('o jogador só lê o resumo, sem botões', async () => {
    apiFalsa(quando('GET', '/campanhas/3/sessoes', { corpo: [{ ...SESSAO, notasDoMestre: null }] }))
    render(<SessoesDaMesa campanhaId={3} souMestre={false} />, { wrapper: MemoryRouter })

    expect(await screen.findByText('Chegaram em Pedravila.')).toBeInTheDocument()
    expect(screen.queryByText('Notas privadas')).not.toBeInTheDocument()
    for (const nome of ['Nova sessão', 'Editar', 'Apagar']) expect(screen.queryByRole('button', { name: nome })).not.toBeInTheDocument()
  })

  it('começa na última com resumo, e tocar em outro ponto abre a outra', async () => {
    const jogadas = [1, 2].map((id) => ({ ...SESSAO, id, titulo: `Sessão ${id}`, resumo: `Resumo ${id}.`, agendadaPara: `2020-01-0${id}T22:00:00Z` }))
    const marcada = { ...SESSAO, id: 3, titulo: 'A mina', resumo: '', agendadaPara: '2999-01-01T22:00:00Z' }
    apiFalsa(quando('GET', '/campanhas/3/sessoes', { corpo: [marcada, ...jogadas] }))
    render(<SessoesDaMesa campanhaId={3} souMestre={false} />, { wrapper: MemoryRouter })

    expect(await screen.findByText('Resumo 2.')).toBeInTheDocument()
    expect(screen.getAllByRole('listitem').map((li) => li.textContent)).toEqual([
      expect.stringContaining('Sessão 1'),
      expect.stringContaining('Sessão 2'),
      expect.stringContaining('Próxima: A mina'),
    ])
    await userEvent.click(screen.getByRole('button', { name: /Sessão 1/ }))
    expect(screen.getByText('Resumo 1.')).toBeInTheDocument()
    expect(screen.queryByText('Resumo 2.')).not.toBeInTheDocument()
  })

  it('o mestre cria uma sessão', async () => {
    const chamadas = apiFalsa(
      quando('GET', '/campanhas/3/sessoes', { corpo: [] }),
      quando('POST', '/campanhas/3/sessoes', { status: 201, corpo: SESSAO }),
    )
    render(<SessoesDaMesa campanhaId={3} souMestre />, { wrapper: MemoryRouter })

    await userEvent.click(await screen.findByRole('button', { name: 'Nova sessão' }))
    await userEvent.type(screen.getByLabelText('Título'), 'Sessão 1')
    await userEvent.type(screen.getByLabelText(/Notas privadas/), 'Segredo')
    await userEvent.click(screen.getByRole('button', { name: 'Salvar sessão' }))

    expect(chamadas.find((c) => c.metodo === 'POST')?.corpo).toEqual({
      titulo: 'Sessão 1',
      agendadaPara: null,
      resumo: '',
      notasDoMestre: 'Segredo',
    })
  })
})
