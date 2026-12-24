import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { afterEach, describe, expect, it, vi } from 'vitest'
import { apiFalsa, quando } from '../testes/apiFalsa'
import { CompendioLateral } from './PainelDoCompendio'

const MAGIAS = [
  { codigo: 'bola-de-fogo', nome: 'Bola de Fogo', circulo: 3, escola: 'EVOCACAO', concentracao: false, ritual: false, classes: ['mago', 'feiticeiro'] },
  { codigo: 'sono', nome: 'Sono', circulo: 1, escola: 'ENCANTAMENTO', concentracao: false, ritual: false, classes: ['mago'] },
]

afterEach(() => vi.unstubAllGlobals())

describe('compêndio lateral', () => {
  it('abre sem sair da página, busca na hora e mostra os detalhes', async () => {
    apiFalsa(
      quando('GET', '/compendio/magias', { corpo: MAGIAS }),
      quando('GET', '/conteudos?tipo=ITEM', { corpo: [] }),
      quando('GET', '/conteudos?tipo=MONSTRO', { corpo: [] }),
    )
    render(<CompendioLateral />)
    expect(screen.queryByRole('complementary', { name: 'Compêndio' })).not.toBeInTheDocument()

    await userEvent.click(screen.getByRole('button', { name: 'Compêndio' }))
    expect(await screen.findByRole('button', { name: /Bola de Fogo/ })).toBeInTheDocument()

    await userEvent.type(screen.getByLabelText('Buscar'), 'sono')
    expect(screen.queryByRole('button', { name: /Bola de Fogo/ })).not.toBeInTheDocument()
    await userEvent.click(screen.getByRole('button', { name: /Sono/ }))
    expect(screen.getByText(/1º círculo de encantamento/)).toBeInTheDocument()
  })

  it('fecha com Esc', async () => {
    apiFalsa(quando('GET', '/compendio/magias', { corpo: MAGIAS }))
    render(<CompendioLateral />)
    await userEvent.click(screen.getByRole('button', { name: 'Compêndio' }))
    await screen.findByRole('button', { name: /Bola de Fogo/ })

    await userEvent.keyboard('{Escape}')

    expect(screen.queryByRole('complementary', { name: 'Compêndio' })).not.toBeInTheDocument()
  })
})
