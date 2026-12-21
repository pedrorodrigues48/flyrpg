import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { afterEach, describe, expect, it, vi } from 'vitest'
import type { Agenda } from '../../api/tipos'
import { apiFalsa, quando } from '../../testes/apiFalsa'
import { AgendaDaMesa } from './AgendaDaMesa'

const SEXTA_NOITE = { dia: 'FRIDAY', periodo: 'NOITE' } as const
const AGENDA: Agenda = {
  meus: [],
  celulas: [{ horario: SEXTA_NOITE, quem: ['Ana', 'Pedro'], todos: true }],
  totalDeMembros: 2,
  melhores: [SEXTA_NOITE],
}

afterEach(() => vi.unstubAllGlobals())

describe('agenda da mesa', () => {
  it('mostra o melhor horário e quantos podem', async () => {
    apiFalsa(quando('GET', '/campanhas/3/agenda', { corpo: AGENDA }))
    render(<AgendaDaMesa campanhaId={3} />)

    expect((await screen.findByText(/Melhor para a mesa/)).parentElement).toHaveTextContent('sexta, noite')
    expect(screen.getByText(/2 de 2 podem/)).toBeInTheDocument()
  })

  it('marcar um horário manda a lista inteira e usa a resposta', async () => {
    const chamadas = apiFalsa(
      quando('PUT', '/campanhas/3/agenda', { corpo: { ...AGENDA, meus: [SEXTA_NOITE] } }),
      quando('GET', '/campanhas/3/agenda', { corpo: AGENDA }),
    )
    render(<AgendaDaMesa campanhaId={3} />)

    const caixa = await screen.findByRole('checkbox', { name: /sexta, noite/ })
    expect(caixa).not.toBeChecked()
    await userEvent.click(caixa)

    await vi.waitFor(() => expect(screen.getByRole('checkbox', { name: /sexta, noite/ })).toBeChecked())
    expect(chamadas.find((c) => c.metodo === 'PUT')?.corpo).toEqual({ horarios: [SEXTA_NOITE] })
  })

  it('avisa quando ninguém marcou nada', async () => {
    apiFalsa(quando('GET', '/campanhas/3/agenda', { corpo: { meus: [], celulas: [], totalDeMembros: 2, melhores: [] } }))
    render(<AgendaDaMesa campanhaId={3} />)
    expect(await screen.findByText('Ninguém marcou horário ainda.')).toBeInTheDocument()
  })
})
