import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter, Route, Routes } from 'react-router'
import { afterEach, describe, expect, it, vi } from 'vitest'
import type { Campanha } from '../../api/tipos'
import { apiFalsa, quando } from '../../testes/apiFalsa'
import { Campanhas } from './Campanhas'
import { PaginaDaCampanha } from './PaginaDaCampanha'

const MINA: Campanha = {
  id: 3,
  nome: 'A Mina Perdida',
  descricao: '',
  sistema: 'DND_5E',
  meuPapel: 'MESTRE',
  membros: [{ id: 1, nome: 'Ana', papel: 'MESTRE', souEu: true }],
}

function abrir(rota: string) {
  render(
    <MemoryRouter initialEntries={[rota]}>
      <Routes>
        <Route path="/campanhas" element={<Campanhas />} />
        <Route path="/campanhas/:id" element={<PaginaDaCampanha />} />
      </Routes>
    </MemoryRouter>,
  )
}

afterEach(() => vi.unstubAllGlobals())

describe('campanhas', () => {
  it('sem campanha nenhuma, a tela diz o que fazer', async () => {
    apiFalsa(quando('GET', '/campanhas', { corpo: [] }))
    abrir('/campanhas')

    expect(await screen.findByText(/ainda não está em nenhuma campanha/)).toBeInTheDocument()
  })

  it('criar leva para a campanha nova, no tema do sistema', async () => {
    const chamadas = apiFalsa(
      quando('POST', '/campanhas', { status: 201, corpo: MINA }),
      quando('GET', '/campanhas/3', { corpo: MINA }),
      quando('GET', '/campanhas', { corpo: [] }),
    )
    abrir('/campanhas')

    await userEvent.type(screen.getByLabelText('Nome da campanha'), 'A Mina Perdida')
    await userEvent.click(screen.getByRole('button', { name: 'Criar e ser o mestre' }))

    expect(await screen.findByRole('heading', { name: 'A Mina Perdida' })).toBeInTheDocument()
    expect(document.documentElement).toHaveAttribute('data-theme', 'dnd5e')
    expect(chamadas.find((c) => c.metodo === 'POST')?.corpo).toEqual({ nome: 'A Mina Perdida', descricao: '' })
  })
})
