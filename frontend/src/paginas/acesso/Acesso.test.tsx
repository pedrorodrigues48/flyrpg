import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router'
import { afterEach, describe, expect, it, vi } from 'vitest'
import { ProvedorDeSessao } from '../../sessao/ProvedorDeSessao'
import { apiFalsa, quando } from '../../testes/apiFalsa'
import { Acesso } from './Acesso'

function abrir(modo: 'entrar' | 'cadastrar') {
  return render(
    <MemoryRouter>
      <ProvedorDeSessao>
        <Acesso modo={modo} />
      </ProvedorDeSessao>
    </MemoryRouter>,
  )
}

afterEach(() => vi.unstubAllGlobals())

describe('Acesso', () => {
  it('mostra o recado da API quando a senha está errada', async () => {
    apiFalsa(quando('POST', '/api/contas/login', { status: 401, corpo: { detail: 'E-mail ou senha errados' } }))
    abrir('entrar')

    await userEvent.type(screen.getByLabelText('E-mail'), 'pedro@flyrpg.dev')
    await userEvent.type(screen.getByLabelText('Senha'), 'senha-errada')
    await userEvent.click(screen.getByRole('button', { name: 'Entrar' }))

    expect(await screen.findByRole('alert')).toHaveTextContent('E-mail ou senha errados')
  })

  it('mostra cada campo inválido do cadastro embaixo do próprio campo', async () => {
    apiFalsa(
      quando('POST', '/api/contas', {
        status: 400,
        corpo: { title: 'Dados inválidos', campos: { senha: 'A senha precisa ter de 8 a 72 caracteres' } },
      }),
    )
    abrir('cadastrar')

    await userEvent.type(screen.getByLabelText('Nome'), 'Pedro')
    await userEvent.type(screen.getByLabelText('E-mail'), 'pedro@flyrpg.dev')
    await userEvent.type(screen.getByLabelText(/^Senha/), 'curta')
    await userEvent.click(screen.getByRole('button', { name: 'Criar conta' }))

    expect(await screen.findByText('A senha precisa ter de 8 a 72 caracteres')).toBeInTheDocument()
    expect(screen.getByLabelText(/^Senha/)).toHaveAttribute('aria-invalid', 'true')
  })
})
