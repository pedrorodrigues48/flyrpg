import { render } from '@testing-library/react'
import { MemoryRouter } from 'react-router'
import { describe, expect, it } from 'vitest'
import { Dado } from './Dado'

function desenho(endereco: string, faces: number, valor?: number) {
  const { container } = render(
    <MemoryRouter initialEntries={[endereco]}>
      <Dado faces={faces} valor={valor} />
    </MemoryRouter>,
  )
  return container.querySelector('svg')!
}

describe('o desenho do dado', () => {
  it.each([[4, 'triangle'], [6, 'square'], [8, 'diamond'], [10, 'diamond'], [12, 'pentagon'], [20, 'hexagon'], [100, 'circle'], [3, 'square']])(
    'no OP o d%i é o contorno %s', (faces, forma) => {
      expect(desenho('/op/dados', faces)).toHaveClass(`lucide-${forma}`)
    },
  )

  it('no OP o número vai no meio; sem número, o leitor de tela pula o desenho', () => {
    const comNumero = desenho('/op/dados', 20, 17)
    expect(comNumero).toHaveTextContent('17')
    expect(comNumero).not.toHaveAttribute('aria-hidden', 'true')
    expect(desenho('/op/dados', 20)).toHaveAttribute('aria-hidden', 'true')
  })

  it('no D&D continua a forma com as arestas', () => {
    const d20 = desenho('/dnd5e/dados', 20, 17)
    expect(d20).toHaveAttribute('viewBox', '0 0 40 40')
    expect(d20.querySelectorAll('path')).toHaveLength(2)
  })
})
