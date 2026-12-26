import { act, render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import type { Handout } from '../../api/tipos'
import { ContextoDaMesa, type Ouvinte } from '../../mesa/contextoDaMesa'
import { apiFalsa, quando } from '../../testes/apiFalsa'
import { CartasNovas } from './CartasNovas'

const carta = (id: number, titulo: string): Handout => ({
  id,
  titulo,
  texto: `Texto de ${titulo}`,
  temImagem: false,
  revelado: true,
  reveladoEm: '2026-12-21T22:00:00Z',
  criadoEm: '2026-12-21T22:00:00Z',
})

const ouvintes = new Set<Ouvinte>()
const mesa = {
  conectado: true,
  presentes: [],
  ouvir: (o: Ouvinte) => {
    ouvintes.add(o)
    return () => ouvintes.delete(o)
  },
}

/** Abre a tela com uma carta antiga e depois o mestre revela outra. */
async function comUmaCartaChegando(noMundo = false) {
  const lista = [carta(1, 'Mapa velho')]
  apiFalsa(quando('GET', '/campanhas/3/handouts', { corpo: lista }))
  render(
    <ContextoDaMesa value={mesa}>
      <CartasNovas campanhaId={3} sistema="DND_5E" noMundo={noMundo} />
    </ContextoDaMesa>,
  )
  expect(await screen.findByRole('img', { name: '1 carta para abrir' })).toBeInTheDocument()
  // A que já estava lá só conta no número
  expect(screen.queryByRole('button')).not.toBeInTheDocument()
  lista.push(carta(2, 'Carta queimada'))
  act(() => ouvintes.forEach((o) => o({ tipo: 'handout', dados: null })))
  expect(await screen.findByRole('img', { name: '2 cartas para abrir' })).toBeInTheDocument()
}

beforeEach(() => {
  HTMLDialogElement.prototype.showModal = function () {
    this.open = true
  }
  HTMLDialogElement.prototype.close = function () {
    this.open = false
    this.dispatchEvent(new Event('close'))
  }
})
afterEach(() => {
  vi.unstubAllGlobals()
  ouvintes.clear()
})

describe('a carta que chega no meio do jogo', () => {
  it('chega lacrada, abre com um clique e sai do número', async () => {
    await comUmaCartaChegando()
    expect(screen.queryByText('Texto de Carta queimada')).not.toBeInTheDocument()
    await userEvent.click(screen.getByRole('button', { name: 'Abrir Carta queimada' }))
    expect(screen.getByRole('dialog', { name: 'Carta queimada' })).toHaveTextContent('Texto de Carta queimada')
    await userEvent.click(screen.getByRole('button', { name: 'Fechar' }))
    expect(screen.queryByRole('dialog')).not.toBeInTheDocument()
    expect(screen.getByRole('img', { name: '1 carta para abrir' })).toBeInTheDocument()
  })

  it('deixar para depois tira a carta da frente e mantém o número', async () => {
    await comUmaCartaChegando()
    await userEvent.click(screen.getByRole('button', { name: 'Abrir depois' }))
    expect(screen.queryByRole('button')).not.toBeInTheDocument()
    expect(screen.getByRole('img', { name: '2 cartas para abrir' })).toBeInTheDocument()
  })

  it('na aba Mundo mostra só o número: as cartas já estão na página', async () => {
    await comUmaCartaChegando(true)
    expect(screen.queryByRole('button')).not.toBeInTheDocument()
  })
})
