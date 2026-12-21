import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { afterEach, describe, expect, it, vi } from 'vitest'
import type { MensagemDoChat } from '../../api/tipos'
import { apiFalsa, quando } from '../../testes/apiFalsa'
import { ChatDaMesa } from './ChatDaMesa'

const OI: MensagemDoChat = { id: 1, quem: 'Ana', souEu: false, texto: 'Bem-vindos!', criadoEm: '2026-12-21T22:00:00Z' }

afterEach(() => vi.unstubAllGlobals())

describe('chat da mesa', () => {
  it('mostra as mensagens com quem escreveu', async () => {
    apiFalsa(quando('GET', '/campanhas/3/chat', { corpo: [OI] }))
    render(<ChatDaMesa campanhaId={3} />)

    expect(await screen.findByText('Bem-vindos!')).toBeInTheDocument()
    expect(screen.getByText(/Ana/)).toBeInTheDocument()
  })

  it('avisa quando ninguém escreveu', async () => {
    apiFalsa(quando('GET', '/campanhas/3/chat', { corpo: [] }))
    render(<ChatDaMesa campanhaId={3} />)
    expect(await screen.findByText(/Diga olá/)).toBeInTheDocument()
  })

  it('envia a mensagem e limpa o campo', async () => {
    const chamadas = apiFalsa(
      quando('POST', '/campanhas/3/chat', { status: 201, corpo: { ...OI, id: 2, souEu: true, texto: 'Oi' } }),
      quando('GET', '/campanhas/3/chat', { corpo: [] }),
    )
    render(<ChatDaMesa campanhaId={3} />)

    await userEvent.type(await screen.findByLabelText('Mensagem'), 'Oi')
    await userEvent.click(screen.getByRole('button', { name: 'Enviar' }))

    await vi.waitFor(() =>
      expect(chamadas.find((c) => c.metodo === 'POST')?.corpo).toEqual({ texto: 'Oi' }),
    )
    await vi.waitFor(() => expect(screen.getByLabelText('Mensagem')).toHaveValue(''))
  })

  it('não deixa enviar mensagem em branco', async () => {
    apiFalsa(quando('GET', '/campanhas/3/chat', { corpo: [] }))
    render(<ChatDaMesa campanhaId={3} />)
    await screen.findByText(/Diga olá/)
    expect(screen.getByRole('button', { name: 'Enviar' })).toBeDisabled()
  })
})
