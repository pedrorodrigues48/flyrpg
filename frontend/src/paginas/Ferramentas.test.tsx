import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { afterEach, describe, expect, it, vi } from 'vitest'
import { apiFalsa, quando } from '../testes/apiFalsa'
import { Ferramentas } from './Ferramentas'

afterEach(() => vi.unstubAllGlobals())

describe('ferramentas do mestre', () => {
  it('mostra as tabelas e sorteia com o gerador escolhido', async () => {
    const chamadas = apiFalsa(
      quando('GET', '/compendio/geradores/TAVERNA', { corpo: ['O Gato Preto: a cerveja é ruim.'] }),
      quando('GET', '/compendio/geradores', { corpo: [{ codigo: 'TAVERNA', nome: 'Taverna' }] }),
      quando('GET', '/compendio/tabelas', {
        corpo: [{ codigo: 'cd', titulo: 'Classes de Dificuldade típicas', nota: 'x', colunas: ['Tarefa', 'CD'], linhas: [['Média', '15']] }],
      }),
    )
    render(<Ferramentas />)

    expect(await screen.findByRole('heading', { name: 'Classes de Dificuldade típicas' })).toBeInTheDocument()
    expect(screen.getByRole('rowheader', { name: 'Média' })).toBeInTheDocument()

    await userEvent.click(screen.getByRole('button', { name: 'Taverna' }))
    expect(await screen.findByText('O Gato Preto: a cerveja é ruim.')).toBeInTheDocument()
    expect(chamadas.some((c) => c.url.includes('/geradores/TAVERNA'))).toBe(true)
  })
})
