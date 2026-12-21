import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { afterEach, describe, expect, it, vi } from 'vitest'
import type { Handout } from '../../api/tipos'
import { apiFalsa, quando } from '../../testes/apiFalsa'
import { HandoutsDaMesa } from './HandoutsDaMesa'

const CARTA: Handout = {
  id: 1,
  titulo: 'Carta do ferreiro',
  texto: 'Encontre-me na forja.',
  temImagem: false,
  revelado: false,
  reveladoEm: null,
  criadoEm: '2026-12-21T22:00:00Z',
}

afterEach(() => vi.unstubAllGlobals())

describe('handouts da mesa', () => {
  it('o mestre vê os escondidos e revela um', async () => {
    const chamadas = apiFalsa(
      quando('POST', '/handouts/1/revelar', { corpo: { ...CARTA, revelado: true } }),
      quando('GET', '/campanhas/3/handouts', { corpo: [CARTA] }),
    )
    render(<HandoutsDaMesa campanhaId={3} souMestre />)

    expect(await screen.findByText('Carta do ferreiro')).toBeInTheDocument()
    expect(screen.getByText('Escondido')).toBeInTheDocument()
    await userEvent.click(screen.getByRole('button', { name: 'Revelar' }))

    await vi.waitFor(() => expect(chamadas.some((c) => c.metodo === 'POST' && c.url.endsWith('/handouts/1/revelar'))).toBe(true))
  })

  it('o jogador lê o que foi revelado, sem botões', async () => {
    apiFalsa(quando('GET', '/campanhas/3/handouts', { corpo: [{ ...CARTA, revelado: true }] }))
    render(<HandoutsDaMesa campanhaId={3} souMestre={false} />)

    expect(await screen.findByText('Encontre-me na forja.')).toBeInTheDocument()
    expect(screen.queryByRole('button')).not.toBeInTheDocument()
  })

  it('o jogador não vê a seção enquanto nada foi revelado', async () => {
    apiFalsa(quando('GET', '/campanhas/3/handouts', { corpo: [] }))
    const { container } = render(<HandoutsDaMesa campanhaId={3} souMestre={false} />)
    await vi.waitFor(() => expect(container).toBeEmptyDOMElement())
  })

  it('o mestre cria um handout só com título e texto', async () => {
    const chamadas = apiFalsa(
      quando('POST', '/campanhas/3/handouts', { status: 201, corpo: CARTA }),
      quando('GET', '/campanhas/3/handouts', { corpo: [] }),
    )
    render(<HandoutsDaMesa campanhaId={3} souMestre />)

    await userEvent.type(await screen.findByLabelText('Título'), 'Mapa')
    await userEvent.type(screen.getByLabelText('Texto'), 'X marca o local')
    await userEvent.click(screen.getByRole('button', { name: 'Criar handout' }))

    await vi.waitFor(() =>
      expect(chamadas.find((c) => c.metodo === 'POST')?.corpo).toEqual({ titulo: 'Mapa', texto: 'X marca o local' }),
    )
  })
})
