import { render, screen } from '@testing-library/react'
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

function abrir(papel: 'MESTRE' | 'JOGADOR' = 'MESTRE') {
  const chamadas = apiFalsa(
    quando('GET', '/campanhas/3/tesouros', { corpo: [] }),
    quando('GET', '/campanhas/3', { corpo: { ...MINA, meuPapel: papel } }),
    quando('GET', '/conteudos?tipo=ITEM', { corpo: [] }),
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
  it('divide as moedas entre quem recebe', async () => {
    const chamadas = abrir()
    await userEvent.click(await screen.findByLabelText(/Thorin/))
    await userEvent.click(screen.getByLabelText(/Elara/))
    await userEvent.type(screen.getByLabelText('Ouro'), '101')
    await userEvent.click(screen.getByRole('button', { name: 'Entregar' }))

    const corpo = chamadas.find((c) => c.metodo === 'POST')?.corpo as { entregas: { membroId: number; po: number }[] }
    expect(corpo.entregas.map((e) => [e.membroId, e.po])).toEqual([[2, 51], [3, 50]])
  })

  it('não deixa entregar sem destinatário nem sem nada para dar', async () => {
    abrir()
    const entregar = await screen.findByRole('button', { name: 'Entregar' })
    expect(entregar).toBeDisabled()

    await userEvent.click(screen.getByLabelText(/Thorin/))
    expect(entregar).toBeDisabled()
    await userEvent.type(screen.getByLabelText('Prata'), '5')
    expect(entregar).toBeEnabled()
  })

  it('o jogador só vê o registro', async () => {
    abrir('JOGADOR')

    expect(await screen.findByText('Nenhum tesouro entregue ainda.')).toBeInTheDocument()
    expect(screen.queryByRole('button', { name: 'Entregar' })).not.toBeInTheDocument()
  })
})
