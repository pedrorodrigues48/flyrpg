import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router'
import { afterEach, describe, expect, it, vi } from 'vitest'
import type { Rolagem } from '../api/tipos'
import { apiFalsa, quando } from '../testes/apiFalsa'
import { Bandeja } from './Bandeja'
import { ProvedorDaBandeja } from './ProvedorDaBandeja'

const VINTE: Rolagem = {
  id: 7,
  personagemId: null,
  descricao: null,
  expressao: '1d20',
  modo: 'NORMAL',
  dados: [{ faces: 20, valor: 20, sinal: 1, descartado: false }],
  bonus: 0,
  total: 20,
  vinteNatural: true,
  umNatural: false,
  criadoEm: '2026-12-21T04:00:00Z',
}

function abrir() {
  return render(
    <MemoryRouter>
      <ProvedorDaBandeja>
        <Bandeja />
      </ProvedorDaBandeja>
    </MemoryRouter>,
  )
}

afterEach(() => vi.unstubAllGlobals())

describe('Bandeja de dados', () => {
  it('destaca o 20 natural', async () => {
    apiFalsa(quando('GET', '/api/rolagens', { corpo: [] }), quando('POST', '/api/rolagens', { status: 201, corpo: VINTE }))
    abrir()

    await userEvent.click(screen.getByRole('button', { name: 'd20' }))

    expect(await screen.findByText('20 natural')).toBeInTheDocument()
  })

  it('mostra os dois dados da vantagem, com o descartado riscado, e o 1 natural', async () => {
    const UM: Rolagem = {
      ...VINTE,
      modo: 'DESVANTAGEM',
      dados: [
        { faces: 20, valor: 1, sinal: 1, descartado: false },
        { faces: 20, valor: 14, sinal: 1, descartado: true },
      ],
      total: 1,
      vinteNatural: false,
      umNatural: true,
    }
    apiFalsa(quando('GET', '/api/rolagens', { corpo: [] }), quando('POST', '/api/rolagens', { status: 201, corpo: UM }))
    abrir()

    await userEvent.click(screen.getByRole('button', { name: 'd20' }))

    expect(await screen.findByText('1 natural')).toBeInTheDocument()
    expect(screen.getByTitle('d20, descartado')).toHaveTextContent('14')
  })

  it('manda vantagem num d20, mas não num 2d6', async () => {
    const chamadas = apiFalsa(
      quando('GET', '/api/rolagens', { corpo: [] }),
      quando('POST', '/api/rolagens', { status: 201, corpo: VINTE }),
    )
    abrir()
    await userEvent.click(screen.getByRole('radio', { name: 'Vantagem' }))

    await userEvent.click(screen.getByRole('button', { name: 'd20' }))
    const expressao = screen.getByLabelText('Expressão')
    await userEvent.clear(expressao)
    await userEvent.type(expressao, '2d6+3')
    await userEvent.click(screen.getByRole('button', { name: 'Rolar' }))

    const rolagens = chamadas.filter((c) => c.metodo === 'POST')
    expect(rolagens.map((c) => (c.corpo as { modo: string }).modo)).toEqual(['VANTAGEM', 'NORMAL'])
  })
})
