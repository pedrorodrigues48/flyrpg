import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter, Route, Routes } from 'react-router'
import { afterEach, describe, expect, it, vi } from 'vitest'
import type { Campanha } from '../../api/tipos'
import { apiFalsa, quando } from '../../testes/apiFalsa'
import { Tesouros } from './Tesouros'

const personagem = (id: number, nome: string) => ({ id, nome, classeDeArmadura: 10, condicoes: [], temRetrato: false })
const MINA = {
  id: 3, nome: 'Mina', descricao: '', sistema: 'DND_5E', meuPapel: 'MESTRE', codigoDeConvite: 'X',
  membros: [
    { id: 1, nome: 'Ana', papel: 'MESTRE', souEu: true, personagem: null },
    { id: 2, nome: 'Pedro', papel: 'JOGADOR', souEu: false, personagem: personagem(10, 'Thorin') },
    { id: 3, nome: 'Bia', papel: 'JOGADOR', souEu: false, personagem: personagem(11, 'Elara') },
  ],
} as unknown as Campanha

const BAU = {
  moedas: { pc: 0, pp: 0, pe: 0, po: 30, pl: 0 },
  itens: [{ codigo: 'tocha', nome: 'Tocha', quantidade: 5, descricao: null }],
  comigo: { nome: 'Thorin', bolsa: { pc: 0, pp: 0, pe: 0, po: 0, pl: 0 }, itens: [] },
}

function abrir(papel: 'MESTRE' | 'JOGADOR' = 'MESTRE') {
  const chamadas = apiFalsa(
    quando('GET', '/campanhas/3/tesouros', { corpo: [] }),
    quando('GET', '/campanhas/3/bau', { corpo: papel === 'MESTRE' ? { ...BAU, comigo: null } : BAU }),
    quando('POST', '/campanhas/3/bau/colocar', { corpo: BAU }),
    quando('POST', '/campanhas/3/bau/pegar', { corpo: BAU }),
    quando('POST', '/campanhas/3/tesouros/sortear', {
      corpo: { moedas: { pc: 0, pp: 5, pe: 0, po: 80, pl: 0 }, itens: [{ codigo: 'arma-1:adaga', nome: 'Adaga +1', quantidade: 1 }] },
    }),
    quando('GET', '/campanhas/3', { corpo: { ...MINA, meuPapel: papel } }),
    quando('GET', '/conteudos?tipo=ITEM', { corpo: [] }),
    quando('POST', '/campanhas/3/tesouros/recompensas', {
      status: 201,
      corpo: {
        entregas: [{ id: 1, personagem: 'Thorin', entregue: '200 XP, inspiração', descricao: '', criadoEm: '2026-12-24T12:00:00Z' }],
        avisos: ['Elara avança por marcos: ficou sem o XP'],
      },
    }),
    quando('POST', '/campanhas/3/tesouros', { status: 201, corpo: [] }),
  )
  render(
    <MemoryRouter initialEntries={['/campanhas/3/tesouros']}>
      <Routes>
        <Route path="/campanhas/:id/tesouros" element={<Tesouros />} />
      </Routes>
    </MemoryRouter>,
  )
  return chamadas
}

afterEach(() => vi.unstubAllGlobals())

describe('tesouros', () => {
  it('o sorteio preenche a entrega, e o mestre pode mandar para o baú', async () => {
    const chamadas = abrir()
    await userEvent.click(await screen.findByRole('button', { name: 'Sortear' }))
    expect(await screen.findByText('1× Adaga +1')).toBeInTheDocument()
    await userEvent.click(screen.getByRole('button', { name: 'Pôr no baú do grupo' }))
    await vi.waitFor(() =>
      expect(chamadas.find((c) => c.url.endsWith('/bau/colocar'))?.corpo).toMatchObject({ po: 80, pp: 5, itens: [{ codigo: 'arma-1:adaga', quantidade: 1 }] }),
    )
  })

  it('o jogador pega do baú, só o que tem lá', async () => {
    const chamadas = abrir('JOGADOR')
    const quantos = await screen.findByLabelText('Quantos de Tocha')
    await userEvent.clear(quantos)
    await userEvent.type(quantos, '9')
    expect(screen.getByRole('button', { name: 'Pegar Tocha' })).toBeDisabled()
    await userEvent.clear(quantos)
    await userEvent.type(quantos, '2')
    await userEvent.click(screen.getByRole('button', { name: 'Pegar Tocha' }))
    await vi.waitFor(() => expect(chamadas.find((c) => c.url.endsWith('/bau/pegar'))?.corpo).toEqual({ itens: [{ codigo: 'tocha', quantidade: 2 }] }))
    expect(screen.queryByRole('button', { name: /Dividir/ })).not.toBeInTheDocument()
  })

  it('divide as moedas entre quem recebe', async () => {
    const chamadas = abrir()
    const tesouro = within(await screen.findByRole('form', { name: 'Entregar tesouro' }))
    await userEvent.click(tesouro.getByLabelText(/Thorin/))
    await userEvent.click(tesouro.getByLabelText(/Elara/))
    await userEvent.type(screen.getByLabelText('Ouro'), '101')
    await userEvent.click(screen.getByRole('button', { name: 'Entregar' }))

    const corpo = chamadas.find((c) => c.metodo === 'POST')?.corpo as { entregas: { membroId: number; po: number }[] }
    expect(corpo.entregas.map((e) => [e.membroId, e.po])).toEqual([[2, 51], [3, 50]])
  })

  it('não deixa entregar sem destinatário nem sem nada para dar', async () => {
    abrir()
    const entregar = await screen.findByRole('button', { name: 'Entregar' })
    expect(entregar).toBeDisabled()

    await userEvent.click(within(screen.getByRole('form', { name: 'Entregar tesouro' })).getByLabelText(/Thorin/))
    expect(entregar).toBeDisabled()
    await userEvent.type(screen.getByLabelText('Prata'), '5')
    expect(entregar).toBeEnabled()
  })

  it('o jogador só vê o registro', async () => {
    abrir('JOGADOR')

    expect(await screen.findByText('Nenhum tesouro entregue ainda.')).toBeInTheDocument()
    expect(screen.queryByRole('button', { name: 'Entregar' })).not.toBeInTheDocument()
  })

  it('dá XP e inspiração ao grupo e conta quem ficou sem', async () => {
    const chamadas = abrir()
    const recompensa = within(await screen.findByRole('form', { name: 'Recompensar o grupo' }))
    expect(recompensa.getByRole('button', { name: 'Recompensar' })).toBeDisabled()
    await userEvent.type(recompensa.getByLabelText('XP para cada um'), '200')
    await userEvent.click(recompensa.getByLabelText('Inspiração'))
    await userEvent.click(recompensa.getByRole('button', { name: 'Recompensar' }))

    expect(await recompensa.findByText('Thorin: 200 XP, inspiração')).toBeInTheDocument()
    expect(recompensa.getByText('Elara avança por marcos: ficou sem o XP')).toBeInTheDocument()
    expect(chamadas.find((c) => c.metodo === 'POST')?.corpo).toEqual({ membros: [2, 3], xp: 200, inspiracao: true, descricao: '' })
  })
})
