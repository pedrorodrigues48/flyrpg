import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter, Route, Routes } from 'react-router'
import { afterEach, describe, expect, it, vi } from 'vitest'
import type { Campanha } from '../../api/tipos'
import { apiFalsa, quando } from '../../testes/apiFalsa'
import { Campanhas } from './Campanhas'
import { PaginaDaCampanha } from './PaginaDaCampanha'
import { PaginaDoConvite } from './PaginaDoConvite'

const MINA: Campanha = {
  id: 3,
  nome: 'A Mina Perdida',
  descricao: '',
  sistema: 'DND_5E',
  meuPapel: 'MESTRE',
  codigoDeConvite: 'ABCD2345',
  membros: [{ id: 1, nome: 'Ana', papel: 'MESTRE', souEu: true, personagem: null }],
}

function abrir(rota: string) {
  render(
    <MemoryRouter initialEntries={[rota]}>
      <Routes>
        <Route path="/campanhas" element={<Campanhas />} />
        <Route path="/campanhas/:id" element={<PaginaDaCampanha />} />
        <Route path="/convite/:codigo" element={<PaginaDoConvite />} />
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

  it('pelo convite, o jogador escolhe o personagem e entra', async () => {
    const chamadas = apiFalsa(
      quando('GET', '/convites/ABCD2345', {
        corpo: { campanhaId: 3, nome: 'A Mina Perdida', mestre: 'Ana', sistema: 'DND_5E', jaParticipo: false },
      }),
      quando('GET', '/personagens', {
        corpo: [{ id: 7, nome: 'Thorin', classe: { codigo: 'guerreiro', nome: 'Guerreiro' }, nivel: 1 }],
      }),
      quando('POST', '/convites/ABCD2345', { corpo: { ...MINA, meuPapel: 'JOGADOR', codigoDeConvite: null } }),
      quando('GET', '/campanhas/3', { corpo: { ...MINA, meuPapel: 'JOGADOR', codigoDeConvite: null } }),
    )
    abrir('/convite/ABCD2345')

    await userEvent.selectOptions(await screen.findByLabelText('Personagem'), '7')
    await userEvent.click(screen.getByRole('button', { name: 'Entrar na campanha' }))

    expect(await screen.findByRole('heading', { name: 'Quem está na mesa' })).toBeInTheDocument()
    expect(chamadas.find((c) => c.metodo === 'POST')?.corpo).toEqual({ personagemId: 7 })
    expect(screen.queryByText('Convidar jogadores')).not.toBeInTheDocument()
  })
})
