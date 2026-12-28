import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter, useLocation } from 'react-router'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { guardarToken } from './api/cliente'
import { App } from './App'
import { ProvedorDeSessao } from './sessao/ProvedorDeSessao'
import { guardarNomes } from './sistemas/nomes'
import { apiFalsa, quando } from './testes/apiFalsa'

const SISTEMAS = [
  { sistema: 'DND_5E', nome: 'D&D 5e', personagens: 3, campanhas: 1 },
  { sistema: 'OP', nome: 'OP 1.3', personagens: 0, campanhas: 0 },
]
const EU = quando('GET', '/contas/eu', { corpo: { id: 1, nome: 'Caio', email: 'caio@exemplo.dev' } })

function Onde() {
  const { pathname, search } = useLocation()
  return <output data-testid="onde">{pathname + search}</output>
}

function abrir(endereco: string) {
  render(
    <MemoryRouter initialEntries={[endereco]}>
      <ProvedorDeSessao>
        <App />
        <Onde />
      </ProvedorDeSessao>
    </MemoryRouter>,
  )
}

const tema = () => document.documentElement.dataset.theme

beforeEach(() => guardarToken('token'))

describe('a escolha do sistema', () => {
  it('mostra o que a pessoa tem em cada um, no visual neutro, e entra no D&D', async () => {
    apiFalsa(EU, quando('GET', '/inicio/sistemas', { corpo: SISTEMAS }), quando('GET', '/personagens', { corpo: [] }))
    abrir('/')
    expect(await screen.findByRole('heading', { name: 'O que vamos jogar?' })).toBeInTheDocument()
    expect(await screen.findByText('3 personagens, 1 campanha')).toBeInTheDocument()
    expect(tema()).toBe('flyrpg')
    expect(screen.queryByRole('navigation', { name: 'Principal' })).not.toBeInTheDocument()

    await userEvent.click(screen.getByRole('link', { name: 'Entrar em D&D 5e' }))
    expect(screen.getByTestId('onde')).toHaveTextContent('/dnd5e')
    expect(tema()).toBe('dnd5e')
    const menu = screen.getByRole('navigation', { name: 'Principal' })
    expect(within(menu).getByRole('link', { name: 'Campanhas' })).toHaveAttribute('href', '/dnd5e/campanhas')

    await userEvent.click(screen.getByRole('link', { name: /D&D 5e: trocar de sistema/ }))
    expect(screen.getByTestId('onde')).toHaveTextContent(/^\/$/)
    expect(tema()).toBe('flyrpg')
  })

  it('quem não tem nada vê um convite para começar', async () => {
    apiFalsa(EU, quando('GET', '/inicio/sistemas', { corpo: SISTEMAS.map((s) => ({ ...s, personagens: 0, campanhas: 0 })) }))
    abrir('/')
    expect(await screen.findByText('Crie o seu primeiro personagem')).toBeInTheDocument()
  })

  it('o OP mostra o selo, a frase da licença e o aviso', async () => {
    apiFalsa(EU, quando('GET', '/inicio/sistemas', { corpo: SISTEMAS }))
    abrir('/')
    expect(await screen.findByRole('img', { name: /Selo da licença/ })).toBeInTheDocument()
    expect(screen.getByText(/conteúdo não oficial, publicado sob a Licença da Comunidade/)).toBeInTheDocument()
    expect(screen.getByText('Contém material gerado por inteligência artificial. Contém violência e terror.')).toBeInTheDocument()
  })

  it('os créditos das imagens abrem pelo teclado, com autor, licença e origem', async () => {
    apiFalsa(EU, quando('GET', '/inicio/sistemas', { corpo: SISTEMAS }))
    abrir('/')
    const titulo = await screen.findByText('Créditos das imagens')
    // O <details> do navegador já abre com Enter e Espaço: basta ser ele
    expect(titulo.tagName).toBe('SUMMARY')
    const caixa = within(titulo.closest('details')!)
    for (const autor of ['Emilien Rotival', 'Pratap Sankar', 'Steven Valkenberg']) expect(caixa.getByText(new RegExp(autor))).toBeInTheDocument()
    expect(caixa.getAllByRole('link', { name: 'CC BY 2.0', hidden: true })).toHaveLength(3)
    expect(caixa.getByRole('link', { name: /GPL v2 ou posterior/, hidden: true })).toHaveAttribute('href', expect.stringContaining('gnu.org'))
    expect(caixa.getByText(/foram cortadas/)).toBeInTheDocument()
  })

  it('o link perto do selo abre as licenças, com a OGL inteira, pelo teclado', async () => {
    apiFalsa(EU, quando('GET', '/inicio/sistemas', { corpo: SISTEMAS }))
    abrir('/')
    const link = await screen.findByRole('link', { name: 'Licenças e créditos' })
    link.focus()
    await userEvent.keyboard('{Enter}')
    expect(screen.getByTestId('onde')).toHaveTextContent('/op/licencas')
    expect(await screen.findByRole('heading', { name: 'Licenças e créditos' })).toBeInTheDocument()
    expect(screen.getByText(/FlyRPG, Copyright 2026, Pedro Rodrigues/)).toHaveTextContent(/OPEN GAME LICENSE.*15\. COPYRIGHT NOTICE.*é Conteúdo Open Game/i)
    expect(screen.getByText(/publicado sob a Licença da Comunidade de Ordem Paranormal/)).toBeInTheDocument()
    expect(screen.getByText('Contém material gerado por inteligência artificial. Contém violência e terror.')).toBeInTheDocument()
    expect(screen.getByRole('link', { name: 'CC BY 3.0' })).toHaveAttribute('href', 'https://creativecommons.org/licenses/by/3.0/')
    expect(screen.getByRole('link', { name: 'ISC' })).toBeInTheDocument()
  })

  it('dentro do OP não tem selo: só uma linha com o caminho para as licenças', async () => {
    apiFalsa(EU, quando('GET', '/inicio/sistemas', { corpo: SISTEMAS }))
    abrir('/op/licencas')
    const pe = within(await screen.findByRole('contentinfo'))
    expect(pe.getByText(/^Conteúdo não oficial\./)).toBeInTheDocument()
    expect(pe.queryByText(/inteligência artificial/)).not.toBeInTheDocument()
    expect(pe.getByRole('link', { name: 'Licenças e créditos' })).toHaveAttribute('href', '/op/licencas')
    expect(screen.queryByRole('img', { name: /Selo da licença/ })).not.toBeInTheDocument()
  })

  it('o nome do OP é o que a API manda', async () => {
    apiFalsa(EU, quando('GET', '/inicio/sistemas', { corpo: [SISTEMAS[0], { ...SISTEMAS[1], nome: 'Meu nome' }] }))
    abrir('/')
    expect(await screen.findByRole('heading', { name: 'Meu nome' })).toBeInTheDocument()
  })
})

describe('os endereços', () => {
  it('quem entra direto no OP troca o nome antigo guardado pelo novo', async () => {
    guardarNomes([{ ...SISTEMAS[1]!, sistema: 'OP', nome: 'OP' }])
    apiFalsa(EU, quando('GET', '/inicio/sistemas', { corpo: SISTEMAS }))
    abrir('/op')
    expect(await screen.findByRole('link', { name: 'OP 1.3: trocar de sistema' })).toBeInTheDocument()
    expect(localStorage.getItem('flyrpg.sistemas')).toContain('OP 1.3')
  })

  it.each([
    ['/personagens/7', '/dnd5e/personagens/7'],
    ['/personagens/7/diario', '/dnd5e/personagens/7/diario'],
    ['/campanhas/3/grupo', '/dnd5e/campanhas/3/grupo'],
    ['/campanhas', '/dnd5e/campanhas'],
    ['/dados', '/dnd5e/dados'],
  ])('o link antigo %s abre em %s, já com a cara do D&D', async (antigo, novo) => {
    vi.spyOn(console, 'error').mockImplementation(() => undefined)
    apiFalsa(EU)
    abrir(antigo)
    await vi.waitFor(() => expect(screen.getByTestId('onde').textContent).toBe(novo))
    expect(tema()).toBe('dnd5e')
  })

  it('o sol e a lua trocam o modo em qualquer tela', async () => {
    apiFalsa(EU, quando('GET', '/inicio/sistemas', { corpo: SISTEMAS }))
    abrir('/')
    await userEvent.click(await screen.findByRole('button', { name: 'Mudar para a noite' }))
    expect(document.documentElement).toHaveAttribute('data-modo', 'escuro')
    await userEvent.click(screen.getByRole('button', { name: 'Mudar para o dia' }))
    expect(document.documentElement).toHaveAttribute('data-modo', 'claro')
  })
})
