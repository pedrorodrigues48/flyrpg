import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { guardarToken, tokenGuardado } from '../api/cliente'
import { ProvedorDeSessao } from '../sessao/ProvedorDeSessao'
import { apiFalsa, quando } from '../testes/apiFalsa'
import { MinhaConta } from './MinhaConta'

const EU = quando('GET', '/contas/eu', { corpo: { id: 1, nome: 'Pedro', email: 'pedro@flyrpg.dev' } })
const NADA = { personagens: [], mesasSoMinhas: [], mesasComOutros: [], mesasOndeJogo: [], conteudos: 0 }

function abrir() {
  render(
    <MemoryRouter>
      <ProvedorDeSessao>
        <MinhaConta />
      </ProvedorDeSessao>
    </MemoryRouter>,
  )
}

beforeEach(() => guardarToken('token-antigo'))
afterEach(() => vi.unstubAllGlobals())

describe('MinhaConta', () => {
  it('troca a senha e passa a usar o token novo', async () => {
    apiFalsa(EU, quando('PUT', '/contas/eu/senha', { corpo: { token: 'token-novo' } }))
    abrir()

    await userEvent.type(screen.getByLabelText('Senha atual'), 'dado-de-vinte')
    await userEvent.type(screen.getByLabelText(/^Senha nova/), 'dado-de-doze')
    await userEvent.click(screen.getByRole('button', { name: 'Trocar a senha' }))

    expect(await screen.findByText(/Senha trocada/)).toBeInTheDocument()
    expect(tokenGuardado()).toBe('token-novo')
  })

  it('senha atual errada não tira a pessoa da conta', async () => {
    apiFalsa(EU, quando('PUT', '/contas/eu/senha', { status: 403, corpo: { detail: 'A senha atual não confere' } }))
    abrir()

    await userEvent.type(screen.getByLabelText('Senha atual'), 'errada-mesmo')
    await userEvent.type(screen.getByLabelText(/^Senha nova/), 'dado-de-doze')
    await userEvent.click(screen.getByRole('button', { name: 'Trocar a senha' }))

    expect(await screen.findByRole('alert')).toHaveTextContent('A senha atual não confere')
    expect(tokenGuardado()).toBe('token-antigo')
  })

  it('diz o que some antes e só apaga com a senha', async () => {
    const chamadas = apiFalsa(
      EU,
      quando('GET', '/contas/eu/o-que-some', { corpo: { ...NADA, personagens: ['Thorin'], mesasOndeJogo: ['A Mina'], conteudos: 2 } }),
      quando('POST', '/contas/eu/apagar', { status: 200 }),
    )
    abrir()

    await userEvent.click(screen.getByRole('button', { name: 'Ver o que some' }))
    expect(await screen.findByText(/Somem seus personagens.*Thorin/)).toBeInTheDocument()
    expect(screen.getByText(/Continuam, sem você: A Mina/)).toBeInTheDocument()
    const apagar = screen.getByRole('button', { name: 'Apagar minha conta para sempre' })
    expect(apagar).toBeDisabled()

    await userEvent.type(screen.getByLabelText(/Sua senha/), 'dado-de-vinte')
    await userEvent.click(apagar)

    await waitFor(() => expect(tokenGuardado()).toBeNull())
    expect(chamadas.at(-1)).toMatchObject({ metodo: 'POST', corpo: { senha: 'dado-de-vinte' } })
  })

  it('quem mestra para outras pessoas vê as mesas e não vê o botão de apagar', async () => {
    apiFalsa(EU, quando('GET', '/contas/eu/o-que-some', { corpo: { ...NADA, mesasComOutros: [{ id: 3, nome: 'A Mina', jogadores: 2 }] } }))
    abrir()

    await userEvent.click(screen.getByRole('button', { name: 'Ver o que some' }))
    expect(await screen.findByRole('link', { name: 'A Mina' })).toHaveAttribute('href', '/campanhas/3')
    expect(screen.queryByRole('button', { name: /para sempre/ })).not.toBeInTheDocument()
  })
})
