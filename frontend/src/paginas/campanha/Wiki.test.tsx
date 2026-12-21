import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter, Route, Routes } from 'react-router'
import { afterEach, describe, expect, it, vi } from 'vitest'
import type { Campanha, EntradaDaWiki } from '../../api/tipos'
import { apiFalsa, quando } from '../../testes/apiFalsa'
import { Wiki } from './Wiki'

const NPC: EntradaDaWiki = {
  id: 1, tipo: 'NPC', titulo: 'Gundren', texto: 'Anão ferreiro.', notasDoMestre: 'É o vilão.', revelada: true,
  quando: '', ordem: null, atualizadoEm: '2026-12-21T04:00:00Z',
}
const campanha = (papel: 'MESTRE' | 'JOGADOR') =>
  ({ id: 3, nome: 'Mina', descricao: '', sistema: 'DND_5E', meuPapel: papel, codigoDeConvite: null, membros: [] }) as Campanha

function abrir(papel: 'MESTRE' | 'JOGADOR', entradas: EntradaDaWiki[]) {
  const chamadas = apiFalsa(
    quando('GET', '/campanhas/3/wiki', { corpo: entradas }),
    quando('GET', '/campanhas/3', { corpo: campanha(papel) }),
    quando('PUT', '/campanhas/3/wiki/1', { corpo: NPC }),
  )
  render(
    <MemoryRouter initialEntries={['/campanhas/3/wiki']}>
      <Routes>
        <Route path="/campanhas/:id/wiki" element={<Wiki />} />
      </Routes>
    </MemoryRouter>,
  )
  return chamadas
}

afterEach(() => vi.unstubAllGlobals())

describe('wiki da campanha', () => {
  it('o mestre vê os segredos e pode esconder uma entrada', async () => {
    const chamadas = abrir('MESTRE', [NPC])

    expect(await screen.findByText('É o vilão.')).toBeInTheDocument()
    await userEvent.click(screen.getByRole('button', { name: 'Esconder' }))

    expect(chamadas.find((c) => c.metodo === 'PUT')?.corpo).toMatchObject({ revelada: false, titulo: 'Gundren' })
  })

  it('o jogador só lê, sem botões nem segredos', async () => {
    abrir('JOGADOR', [{ ...NPC, notasDoMestre: null }])

    expect(await screen.findByText('Anão ferreiro.')).toBeInTheDocument()
    expect(screen.queryByText('Segredos')).not.toBeInTheDocument()
    expect(screen.queryByRole('button', { name: 'Nova entrada' })).not.toBeInTheDocument()
  })

  it('cada aba mostra o seu assunto e diz quando está vazia', async () => {
    abrir('JOGADOR', [{ ...NPC, notasDoMestre: null }])
    await screen.findByText('Gundren')

    await userEvent.click(screen.getByRole('tab', { name: 'Lugares' }))

    expect(screen.queryByText('Gundren')).not.toBeInTheDocument()
    expect(screen.getByText(/nenhum lugar/)).toBeInTheDocument()
  })
})
