import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter, Route, Routes } from 'react-router'
import { afterEach, describe, expect, it, vi } from 'vitest'
import type { Calendario } from '../../api/tipos'
import { apiFalsa, quando } from '../../testes/apiFalsa'
import { CalendarioDoMundo } from './CalendarioDoMundo'

const MUNDO: Calendario = {
  montado: true,
  meses: [{ nome: 'Degelo', dias: 10 }, { nome: 'Brasa', dias: 12 }],
  semana: ['Um', 'Dois', 'Três'],
  hoje: { ano: 5, mes: 1, dia: 9 },
  hojeEscrito: 'Três, 9 de Degelo de 5',
  vendo: { ano: 5, mes: 1, nome: 'Degelo', dias: 10, comecaEm: 1, anterior: { ano: 4, mes: 2, dia: 1 }, proximo: { ano: 5, mes: 2, dia: 1 } },
  notas: [{ id: 1, data: { ano: 5, mes: 1, dia: 10 }, texto: 'Eclipse', revelada: true }],
}

function abrir(papel: 'MESTRE' | 'JOGADOR', calendario = MUNDO) {
  const chamadas = apiFalsa(
    quando('GET', '/campanhas/3/calendario', { corpo: calendario }),
    quando('PUT', '/campanhas/3/calendario', { corpo: MUNDO }),
    quando('POST', '/campanhas/3/calendario/avanco', { corpo: MUNDO }),
    quando('GET', '/campanhas/3', { corpo: { id: 3, nome: 'Mina', sistema: 'DND_5E', meuPapel: papel, membros: [] } }),
  )
  render(
    <MemoryRouter initialEntries={['/campanhas/3/calendario']}>
      <Routes>
        <Route path="/campanhas/:id/calendario" element={<CalendarioDoMundo />} />
      </Routes>
    </MemoryRouter>,
  )
  return chamadas
}

afterEach(() => vi.unstubAllGlobals())

describe('calendário do mundo', () => {
  it('o jogador vê o dia de hoje e a nota revelada, sem os botões do mestre', async () => {
    abrir('JOGADOR')
    expect(await screen.findByText('Três, 9 de Degelo de 5')).toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Dia 9, hoje' })).toBeInTheDocument()
    await userEvent.click(screen.getByRole('button', { name: 'Dia 10, 1 nota' }))
    expect(screen.getByText('Eclipse')).toBeInTheDocument()
    expect(screen.queryByRole('button', { name: 'Passar 1 dia' })).not.toBeInTheDocument()
    expect(screen.queryByLabelText('Nova nota')).not.toBeInTheDocument()
  })

  it('o mestre monta escrevendo um mês por linha', async () => {
    const chamadas = abrir('MESTRE', { ...MUNDO, montado: false, hoje: { ano: 1, mes: 1, dia: 1 } })
    const meses = await screen.findByLabelText(/Meses, um por linha/)
    await userEvent.clear(meses)
    await userEvent.type(meses, 'Lua Alta 28{enter}Cinza: 5{enter}Vazio')
    await userEvent.click(screen.getByRole('button', { name: 'Salvar o calendário' }))
    await vi.waitFor(() =>
      expect(chamadas.find((c) => c.metodo === 'PUT')?.corpo).toEqual({
        meses: [{ nome: 'Lua Alta', dias: 28 }, { nome: 'Cinza', dias: 5 }, { nome: 'Vazio', dias: 30 }],
        semana: ['Um', 'Dois', 'Três'],
        hoje: { ano: 1, mes: 1, dia: 1 },
      }),
    )
  })
})
