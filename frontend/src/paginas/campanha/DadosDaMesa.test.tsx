import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router'
import { afterEach, describe, expect, it, vi } from 'vitest'
import type { MensagemDoChat } from '../../api/tipos'
import { apiFalsa, quando } from '../../testes/apiFalsa'
import { ProvedorDaBandeja } from '../../dados/ProvedorDaBandeja'
import { DadosDaMesa } from './DadosDaMesa'

const OI: MensagemDoChat = { id: 1, quem: 'Ana', souEu: false, texto: 'Bem-vindos!', criadoEm: '2026-12-21T22:00:00Z' }

const SEM_ROLAGENS = quando('GET', '/rolagens', { corpo: [] })
const abrir = () =>
  render(
    <MemoryRouter>
      <ProvedorDaBandeja>
        <DadosDaMesa campanhaId={3} souMestre={false} />
      </ProvedorDaBandeja>
    </MemoryRouter>,
  )

afterEach(() => vi.unstubAllGlobals())

describe('conversa e rolagens da mesa', () => {
  it('mostra as mensagens com quem escreveu', async () => {
    apiFalsa(quando('GET', '/campanhas/3/chat', { corpo: [OI] }), SEM_ROLAGENS)
    abrir()

    expect(await screen.findByText('Bem-vindos!')).toBeInTheDocument()
    expect(screen.getByText(/Ana/)).toBeInTheDocument()
  })

  it('avisa quando ninguém escreveu', async () => {
    apiFalsa(quando('GET', '/campanhas/3/chat', { corpo: [] }), SEM_ROLAGENS)
    abrir()
    expect(await screen.findByText(/Diga olá/)).toBeInTheDocument()
  })

  it('envia a mensagem e limpa o campo', async () => {
    const chamadas = apiFalsa(
      quando('POST', '/campanhas/3/chat', { status: 201, corpo: { ...OI, id: 2, souEu: true, texto: 'Oi' } }),
      quando('GET', '/campanhas/3/chat', { corpo: [] }), SEM_ROLAGENS,
    )
    abrir()

    await userEvent.type(await screen.findByLabelText('Mensagem'), 'Oi')
    await userEvent.click(screen.getByRole('button', { name: 'Enviar' }))

    await vi.waitFor(() =>
      expect(chamadas.find((c) => c.metodo === 'POST')?.corpo).toEqual({ texto: 'Oi' }),
    )
    await vi.waitFor(() => expect(screen.getByLabelText('Mensagem')).toHaveValue(''))
  })

  it('não deixa enviar mensagem em branco', async () => {
    apiFalsa(quando('GET', '/campanhas/3/chat', { corpo: [] }), SEM_ROLAGENS)
    abrir()
    await screen.findByText(/Diga olá/)
    expect(screen.getByRole('button', { name: 'Enviar' })).toBeDisabled()
  })

  it('junta mensagens e rolagens na ordem em que aconteceram, com a última rolagem em destaque', async () => {
    const rolagem = {
      id: 9, personagemId: 7, descricao: 'Percepção', expressao: '1d20+3', modo: 'NORMAL' as const,
      dados: [{ faces: 20, valor: 14, sinal: 1, descartado: false }], bonus: 3, total: 17,
      vinteNatural: false, umNatural: false, criadoEm: '2026-12-21T22:01:00Z',
    }
    apiFalsa(
      quando('GET', '/campanhas/3/chat', { corpo: [OI, { ...OI, id: 2, texto: 'O que eu vejo?', criadoEm: '2026-12-21T22:02:00Z' }] }),
      quando('GET', '/campanhas/3/rolagens', { corpo: [{ quem: 'Caio', personagem: 'Borin', secreta: false, rolagem }] }),
      SEM_ROLAGENS,
    )
    abrir()
    await screen.findAllByText(/Percepção/)
    const linhas = screen.getAllByRole('listitem').map((li) => li.textContent)
    expect(linhas).toEqual([
      expect.stringContaining('Bem-vindos!'),
      expect.stringMatching(/Borin: Percepção.*17.*1d20\+3/),
      expect.stringContaining('O que eu vejo?'),
    ])
    expect(screen.getByRole('region', { name: /rolagens/ }).querySelector('output')).toHaveTextContent('Borin17Percepção')
  })
})
