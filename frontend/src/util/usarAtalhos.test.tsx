import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { afterEach, describe, expect, it, vi } from 'vitest'
import { mudarAparencia } from '../tema/aparencia'
import { useAtalhos } from './usarAtalhos'

const rolar = vi.fn()

function Tela({ dialogo = false }: { dialogo?: boolean }) {
  useAtalhos({ '1': rolar })
  return (
    <>
      <input aria-label="Nome" />
      <input type="radio" aria-label="Vantagem" />
      <dialog open={dialogo}>Subir de nível</dialog>
    </>
  )
}

afterEach(() => {
  rolar.mockClear()
  mudarAparencia({ atalhos: true })
})

describe('atalhos de teclado', () => {
  it('a tecla chama a ação, também com o foco num botão de escolha', async () => {
    render(<Tela />)
    await userEvent.keyboard('1')
    await userEvent.click(screen.getByRole('radio'))
    await userEvent.keyboard('1')
    expect(rolar).toHaveBeenCalledTimes(2)
  })

  it('escrevendo num campo, a tecla é só texto', async () => {
    render(<Tela />)
    await userEvent.type(screen.getByLabelText('Nome'), '1')
    expect(rolar).not.toHaveBeenCalled()
    expect(screen.getByLabelText('Nome')).toHaveValue('1')
  })

  it('não vale com diálogo aberto, com Ctrl nem segurando a tecla', async () => {
    const tela = render(<Tela />)
    await userEvent.keyboard('{Control>}1{/Control}')
    window.dispatchEvent(new KeyboardEvent('keydown', { key: '1', repeat: true }))
    tela.rerender(<Tela dialogo />)
    await userEvent.keyboard('1')
    expect(rolar).not.toHaveBeenCalled()
  })

  it('dá para desligar', async () => {
    mudarAparencia({ atalhos: false })
    render(<Tela />)
    await userEvent.keyboard('1')
    expect(rolar).not.toHaveBeenCalled()
  })
})
