import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { afterEach, describe, expect, it, vi } from 'vitest'
import type { Mapa } from '../../api/tipos'
import { apiFalsa, quando } from '../../testes/apiFalsa'
import { iniciais } from '../../util/mapa'
import { MapaDaMesa } from './MapaDaMesa'

const THORIN = { id: 1, nome: 'Thorin Escudo', tipo: 'PERSONAGEM', personagemId: 5, dono: 'Pedro', x: 2, y: 1, podeMover: true } as const
const GOBLIN = { id: 2, nome: 'Goblin', tipo: 'MARCA', personagemId: null, dono: null, x: 4, y: 4, podeMover: false } as const
const MAPA: Mapa = { largura: 20, altura: 15, fichas: [THORIN, GOBLIN], foraDoMapa: [] }

afterEach(() => vi.unstubAllGlobals())

describe('mapa da mesa', () => {
  it('desenha a grade e as fichas com iniciais', async () => {
    apiFalsa(quando('GET', '/campanhas/3/mapa', { corpo: MAPA }))
    render(<MapaDaMesa campanhaId={3} souMestre={false} />)

    expect(await screen.findByRole('button', { name: 'Thorin Escudo, coluna 3, linha 2' })).toHaveTextContent('TE')
    expect(screen.getByRole('button', { name: /Goblin/ })).toHaveTextContent('Go')
    expect(document.querySelectorAll('[data-x]')).toHaveLength(300)
  })

  it('escolher a própria ficha e tocar numa casa vazia move', async () => {
    const chamadas = apiFalsa(
      quando('PUT', '/campanhas/3/mapa/fichas/1', { corpo: { ...MAPA, fichas: [{ ...THORIN, x: 7, y: 6 }, GOBLIN] } }),
      quando('GET', '/campanhas/3/mapa', { corpo: MAPA }),
    )
    render(<MapaDaMesa campanhaId={3} souMestre={false} />)

    await userEvent.click(await screen.findByRole('button', { name: /Thorin/ }))
    await userEvent.click(document.querySelector('[data-x="7"][data-y="6"]')!)

    await vi.waitFor(() => expect(chamadas.find((c) => c.metodo === 'PUT')?.corpo).toEqual({ x: 7, y: 6 }))
    expect(await screen.findByRole('button', { name: 'Thorin Escudo, coluna 8, linha 7' })).toBeInTheDocument()
  })

  it('a ficha dos outros não se move', async () => {
    const chamadas = apiFalsa(quando('GET', '/campanhas/3/mapa', { corpo: MAPA }))
    render(<MapaDaMesa campanhaId={3} souMestre={false} />)

    await userEvent.click(await screen.findByRole('button', { name: /Goblin/ }))
    expect(screen.getByText(/Personagem de/)).toBeInTheDocument()
    await userEvent.click(document.querySelector('[data-x="9"][data-y="9"]')!)
    expect(chamadas.some((c) => c.metodo === 'PUT')).toBe(false)
  })

  it('as setas movem a ficha escolhida', async () => {
    const chamadas = apiFalsa(
      quando('PUT', '/campanhas/3/mapa/fichas/1', { corpo: MAPA }),
      quando('GET', '/campanhas/3/mapa', { corpo: MAPA }),
    )
    render(<MapaDaMesa campanhaId={3} souMestre={false} />)

    await userEvent.click(await screen.findByRole('button', { name: /Thorin/ }))
    await userEvent.keyboard('{ArrowRight}')

    await vi.waitFor(() => expect(chamadas.find((c) => c.metodo === 'PUT')?.corpo).toEqual({ x: 3, y: 1 }))
  })

  it('o mestre põe uma marca e quem está fora do mapa entra por botão', async () => {
    const comForaDoMapa: Mapa = {
      ...MAPA,
      fichas: [],
      foraDoMapa: [{ personagemId: 5, nome: 'Thorin', dono: 'Pedro', meu: false }],
    }
    const chamadas = apiFalsa(
      quando('POST', '/campanhas/3/mapa/fichas', { status: 201, corpo: comForaDoMapa }),
      quando('GET', '/campanhas/3/mapa', { corpo: comForaDoMapa }),
    )
    render(<MapaDaMesa campanhaId={3} souMestre />)

    await userEvent.type(await screen.findByLabelText(/Nova marca/), 'Orc')
    await userEvent.click(screen.getByRole('button', { name: 'Pôr marca' }))
    await vi.waitFor(() => expect(chamadas.find((c) => c.metodo === 'POST')?.corpo).toEqual({ nome: 'Orc' }))

    await userEvent.click(await screen.findByRole('button', { name: 'Pôr Thorin' }))
    await vi.waitFor(() => expect(chamadas.filter((c) => c.metodo === 'POST')).toHaveLength(2))
  })

  it('iniciais de um ou mais nomes', () => {
    expect(iniciais('Thorin')).toBe('Th')
    expect(iniciais('Thorin Escudo de Carvalho')).toBe('TE')
    expect(iniciais('  ')).toBe('?')
  })
})
