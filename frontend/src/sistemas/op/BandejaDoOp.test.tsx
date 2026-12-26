import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router'
import { afterEach, describe, expect, it, vi } from 'vitest'
import type { Rolagem } from '../../api/tipos'
import { Bandeja } from '../../dados/Bandeja'
import { ProvedorDaBandeja } from '../../dados/ProvedorDaBandeja'
import { apiFalsa, quando } from '../../testes/apiFalsa'

const ROLADA: Rolagem = {
  id: 1, personagemId: 4, descricao: 'Investigação', expressao: '3d20+5', modo: 'FICA_O_MAIOR', bonus: 5, total: 23, criadoEm: '2026-12-01T20:00:00Z',
  dados: [7, 18, 11].map((valor) => ({ faces: 20, valor, sinal: 1, descartado: valor !== 18 })), vinteNatural: false, umNatural: false,
}

function abrir(rolagem: Rolagem = ROLADA) {
  const chamadas = apiFalsa(quando('GET', '/api/rolagens', { corpo: [] }), quando('POST', '/api/rolagens', { status: 201, corpo: rolagem }))
  render(
    <MemoryRouter initialEntries={['/op/dados']}>
      <ProvedorDaBandeja>
        <Bandeja />
      </ProvedorDaBandeja>
    </MemoryRouter>,
  )
  return chamadas
}

afterEach(() => vi.unstubAllGlobals())

describe('dados do OP', () => {
  it('mostra todos os d20 e marca os que não valeram', async () => {
    const chamadas = abrir()
    await userEvent.click(screen.getByRole('button', { name: 'Aumentar Quantos d20' }))
    await userEvent.click(screen.getByRole('button', { name: 'Rolar 3d20' }))

    expect(await screen.findAllByText('23')).not.toHaveLength(0)
    for (const valor of ['7', '18', '11']) expect(screen.getByText(valor)).toBeInTheDocument()
    expect(screen.getAllByText('não valeu')).toHaveLength(2)
    expect(screen.getByText(/fica o maior/, { selector: 'p' })).toHaveTextContent('3d20+5')
    expect(chamadas.find((c) => c.metodo === 'POST')?.corpo).toMatchObject({ expressao: '3d20', modo: 'FICA_O_MAIOR' })
  })

  it('com o atributo em zero, vale o menor; o bônus vai junto', async () => {
    const chamadas = abrir()
    await userEvent.selectOptions(screen.getByLabelText('Vale'), 'o menor')
    await userEvent.click(screen.getByRole('button', { name: 'Diminuir Bônus' }))
    await userEvent.click(screen.getByRole('button', { name: 'Rolar 2d20' }))

    expect(chamadas.find((c) => c.metodo === 'POST')?.corpo).toMatchObject({ expressao: '2d20-1', modo: 'FICA_O_MENOR' })
  })

  it('rolar de novo repete a conta e o jeito', async () => {
    const chamadas = abrir()
    await userEvent.click(screen.getByRole('button', { name: 'Rolar 2d20' }))
    await userEvent.click(await screen.findByRole('button', { name: 'Rolar de novo' }))

    expect(chamadas.filter((c) => c.metodo === 'POST').at(-1)?.corpo).toMatchObject({ expressao: '3d20+5', modo: 'FICA_O_MAIOR', descricao: 'Investigação' })
  })
})
