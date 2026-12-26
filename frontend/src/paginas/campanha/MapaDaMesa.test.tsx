import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { afterEach, describe, expect, it, vi } from 'vitest'
import type { Mapa } from '../../api/tipos'
import { apiFalsa, quando } from '../../testes/apiFalsa'
import { iniciais } from '../../util/mapa'
import { MapaDaMesa } from './MapaDaMesa'

const THORIN = { id: 1, nome: 'Thorin Escudo', tipo: 'PERSONAGEM', personagemId: 5, dono: 'Pedro', x: 2, y: 1, podeMover: true, tamanho: 1, faixa: null, daVez: false, escondida: false } as const
const GOBLIN = { id: 2, nome: 'Goblin', tipo: 'MARCA', personagemId: null, dono: null, x: 4, y: 4, podeMover: false, tamanho: 1, faixa: null, daVez: false, escondida: false } as const
const MAPA: Mapa = {
  largura: 20, altura: 15, metrosPorCasa: 1.5, fichas: [THORIN, GOBLIN], foraDoMapa: [], monstrosFora: [],
  nevoa: false, reveladas: null, imagem: null,
}
const casa = (x: number, y: number) => document.querySelector(`[data-x="${x}"][data-y="${y}"]`)!

afterEach(() => vi.unstubAllGlobals())

describe('mapa da mesa', () => {
  it('desenha a grade e as fichas com iniciais', async () => {
    apiFalsa(quando('GET', '/campanhas/3/mapa', { corpo: MAPA }))
    render(<MapaDaMesa campanhaId={3} souMestre={false} membros={[]} sistema="DND_5E" />)

    expect(await screen.findByRole('button', { name: 'Thorin Escudo, coluna 3, linha 2' })).toHaveTextContent('TE')
    expect(screen.getByRole('button', { name: /Goblin/ })).toHaveTextContent('Go')
    expect(document.querySelectorAll('[data-x]')).toHaveLength(300)
  })

  it('escolher a própria ficha e tocar numa casa vazia move', async () => {
    const chamadas = apiFalsa(
      quando('PUT', '/campanhas/3/mapa/fichas/1', { corpo: { ...MAPA, fichas: [{ ...THORIN, x: 7, y: 6 }, GOBLIN] } }),
      quando('GET', '/campanhas/3/mapa', { corpo: MAPA }),
    )
    render(<MapaDaMesa campanhaId={3} souMestre={false} membros={[]} sistema="DND_5E" />)

    await userEvent.click(await screen.findByRole('button', { name: /Thorin/ }))
    await userEvent.click(document.querySelector('[data-x="7"][data-y="6"]')!)

    await vi.waitFor(() => expect(chamadas.find((c) => c.metodo === 'PUT')?.corpo).toEqual({ x: 7, y: 6 }))
    expect(await screen.findByRole('button', { name: 'Thorin Escudo, coluna 8, linha 7' })).toBeInTheDocument()
  })

  it('a ficha dos outros não se move', async () => {
    const chamadas = apiFalsa(quando('GET', '/campanhas/3/mapa', { corpo: MAPA }))
    render(<MapaDaMesa campanhaId={3} souMestre={false} membros={[]} sistema="DND_5E" />)

    await userEvent.click(await screen.findByRole('button', { name: /Goblin/ }))
    expect(screen.getByText('Quem move é o mestre.')).toBeInTheDocument()
    await userEvent.click(document.querySelector('[data-x="9"][data-y="9"]')!)
    expect(chamadas.some((c) => c.metodo === 'PUT')).toBe(false)
  })

  it('as setas movem a ficha escolhida', async () => {
    const chamadas = apiFalsa(
      quando('PUT', '/campanhas/3/mapa/fichas/1', { corpo: MAPA }),
      quando('GET', '/campanhas/3/mapa', { corpo: MAPA }),
    )
    render(<MapaDaMesa campanhaId={3} souMestre={false} membros={[]} sistema="DND_5E" />)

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
    render(<MapaDaMesa campanhaId={3} souMestre membros={[]} sistema="DND_5E" />)

    await userEvent.type(await screen.findByLabelText(/Nova marca/), 'Orc')
    await userEvent.click(screen.getByRole('button', { name: 'Pôr marca' }))
    await vi.waitFor(() => expect(chamadas.find((c) => c.metodo === 'POST')?.corpo).toEqual({ nome: 'Orc' }))

    await userEvent.click(await screen.findByRole('button', { name: 'Pôr Thorin' }))
    await vi.waitFor(() => expect(chamadas.filter((c) => c.metodo === 'POST')).toHaveLength(2))
  })

  it('a régua mede em metros, com a diagonal valendo uma casa', async () => {
    const chamadas = apiFalsa(quando('GET', '/campanhas/3/mapa', { corpo: MAPA }))
    render(<MapaDaMesa campanhaId={3} souMestre={false} membros={[]} sistema="DND_5E" />)
    await userEvent.click(await screen.findByRole('button', { name: 'Régua' }))
    await userEvent.click(screen.getByRole('button', { name: /Thorin/ })) // medir a partir de uma ficha não a escolhe
    await userEvent.click(casa(6, 3))
    expect(screen.getByText('6 m')).toBeInTheDocument()
    expect(chamadas.some((c) => c.metodo !== 'GET')).toBe(false)
  })

  it('o mestre revela uma área com dois toques e vê o que está na névoa', async () => {
    const naNevoa: Mapa = { ...MAPA, nevoa: true, reveladas: '1'.repeat(40) + '0'.repeat(260), fichas: [{ ...GOBLIN, tipo: 'MONSTRO', escondida: true, podeMover: true }] }
    const chamadas = apiFalsa(
      quando('PUT', '/campanhas/3/mapa/nevoa', { corpo: naNevoa }),
      quando('GET', '/campanhas/3/mapa', { corpo: naNevoa }),
    )
    render(<MapaDaMesa campanhaId={3} souMestre membros={[]} sistema="DND_5E" />)
    expect(await screen.findByRole('button', { name: 'Goblin, coluna 5, linha 5, na névoa' })).toBeInTheDocument()
    expect(document.querySelectorAll('[data-nevoa]')).toHaveLength(260)

    await userEvent.click(screen.getByRole('button', { name: 'Revelar' }))
    await userEvent.click(casa(5, 5))
    await userEvent.click(casa(2, 3))
    await vi.waitFor(() => expect(chamadas.find((c) => c.metodo === 'PUT')?.corpo).toEqual({ revelar: true, area: { x1: 5, y1: 5, x2: 2, y2: 3 } }))
  })

  it('o jogador não tem as ferramentas do mestre', async () => {
    apiFalsa(quando('GET', '/campanhas/3/mapa', { corpo: { ...MAPA, nevoa: true, reveladas: '1'.repeat(300) } }))
    render(<MapaDaMesa campanhaId={3} souMestre={false} membros={[]} sistema="DND_5E" />)
    expect(await screen.findByRole('button', { name: 'Marcar ponto' })).toBeInTheDocument()
    expect(screen.queryByRole('button', { name: 'Revelar' })).not.toBeInTheDocument()
    expect(screen.queryByText('Preparar o mapa')).not.toBeInTheDocument()
  })

  it('iniciais de um ou mais nomes', () => {
    expect(iniciais('Thorin')).toBe('Th')
    expect(iniciais('Thorin Escudo de Carvalho')).toBe('TE')
    expect(iniciais('  ')).toBe('?')
  })
})
