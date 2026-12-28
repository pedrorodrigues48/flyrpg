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

  it.each([[true, 'recolhidas'], [false, 'em tabela']])('com celular = %s, as condições vêm %s', async (celular) => {
    vi.stubGlobal('matchMedia', (consulta: string) => ({
      matches: celular && consulta === '(max-width: 600px)', addEventListener: vi.fn(), removeEventListener: vi.fn(),
    }))
    apiFalsa(
      quando('GET', '/op/ferramentas/geradores', { corpo: [] }),
      quando('GET', '/op/ferramentas/tabelas', {
        corpo: [{ codigo: 'condicoes', titulo: 'Condições', nota: '', colunas: ['Condição', 'O que faz'], linhas: [['Cego', 'Não enxerga.']] }],
      }),
      quando('GET', '/api/tabelas', { corpo: [] }),
    )
    render(<Ferramentas sistema="OP" />)
    const nome = await screen.findByText('Cego')
    expect(nome.tagName).toBe(celular ? 'SUMMARY' : 'TH')
    if (!celular) return
    expect(screen.getByText('Não enxerga.')).not.toBeVisible()
    await userEvent.click(nome)
    expect(screen.getByText('Não enxerga.')).toBeVisible()
  })

  it('cria uma tabela própria e sorteia nela', async () => {
    const clima = { id: 4, nome: 'Clima', texto: '1-5: Sol\n6: Chuva', faces: 6 }
    const chamadas = apiFalsa(
      quando('GET', '/compendio/geradores', { corpo: [] }),
      quando('GET', '/compendio/tabelas', { corpo: [] }),
      quando('POST', '/tabelas/4/sorteio', { corpo: { dado: 6, faces: 6, texto: 'Chuva' } }),
      quando('POST', '/tabelas', { status: 201, corpo: clima }),
      quando('GET', '/api/tabelas', { corpo: [clima] }),
    )
    render(<Ferramentas />)
    await userEvent.click(await screen.findByRole('button', { name: 'Criar tabela' }))
    await userEvent.type(screen.getByLabelText('Nome da tabela'), 'Clima')
    await userEvent.type(screen.getByLabelText('Resultados, um por linha'), 'Sol{enter}Chuva')
    await userEvent.click(screen.getByRole('button', { name: 'Salvar tabela' }))
    expect(chamadas.find((c) => c.metodo === 'POST')?.corpo).toEqual({ nome: 'Clima', texto: 'Sol\nChuva' })

    await userEvent.click(await screen.findByRole('button', { name: 'Rolar Clima' }))
    expect(await screen.findByText(/: Chuva/)).toHaveTextContent('6: Chuva')
  })
})
