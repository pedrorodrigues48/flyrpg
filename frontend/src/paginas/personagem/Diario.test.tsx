import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter, Outlet, Route, Routes } from 'react-router'
import { afterEach, describe, expect, it, vi } from 'vitest'
import type { Anotacao, FichaCompleta } from '../../api/tipos'
import { apiFalsa, quando } from '../../testes/apiFalsa'
import type { DoPersonagem } from './contexto'
import { Diario } from './Diario'
import { ProvedorDoSalvamento } from './Salvamento'

const SALVA: Anotacao = {
  id: 5,
  titulo: 'Sessão 1',
  texto: '',
  criadoEm: '2026-12-21T04:00:00Z',
  atualizadoEm: '2026-12-21T04:00:00Z',
}

function abrir() {
  const contexto = { id: 1, ficha: {} as FichaCompleta } as DoPersonagem
  render(
    <MemoryRouter>
      <ProvedorDoSalvamento>
        <Routes>
          <Route element={<Outlet context={contexto} />}>
            <Route index element={<Diario />} />
          </Route>
        </Routes>
      </ProvedorDoSalvamento>
    </MemoryRouter>,
  )
}

afterEach(() => vi.unstubAllGlobals())

describe('diário', () => {
  it('salva sozinho: cria a anotação uma vez e depois só atualiza', async () => {
    const chamadas = apiFalsa(
      quando('GET', '/diario', { corpo: [] }),
      quando('POST', '/diario', { corpo: SALVA }),
      quando('PUT', '/diario/5', { corpo: { ...SALVA, texto: 'O anão sumiu.' } }),
    )
    abrir()

    await userEvent.type(await screen.findByLabelText('Título'), 'Sessão 1')
    await waitFor(() => expect(chamadas.filter((c) => c.metodo === 'POST')).toHaveLength(1), { timeout: 2000 })

    await userEvent.type(screen.getByLabelText('Texto'), 'O anão sumiu.')
    await waitFor(() => expect(chamadas.some((c) => c.metodo === 'PUT')).toBe(true), { timeout: 2000 })

    expect(chamadas.filter((c) => c.metodo === 'POST')).toHaveLength(1)
    expect(chamadas.find((c) => c.metodo === 'PUT')?.corpo).toEqual({ titulo: 'Sessão 1', texto: 'O anão sumiu.' })
    expect(screen.queryByRole('button', { name: /salvar/i })).not.toBeInTheDocument()
  })
})
