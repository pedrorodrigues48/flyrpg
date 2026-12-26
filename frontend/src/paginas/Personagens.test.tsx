import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter, Route, Routes } from 'react-router'
import { describe, expect, it } from 'vitest'
import { apiFalsa, quando } from '../testes/apiFalsa'
import { EscolherPronto } from './criar/EscolherPronto'
import { Personagens } from './Personagens'

const BENTO = { codigo: 'guerreiro', nome: 'Bento', raca: 'Humano', classe: 'Guerreiro', resumo: 'O mais fácil para começar.' }
const THORIN = { id: 7, nome: 'Thorin', raca: { codigo: 'x', nome: 'Anão' }, nomeDasClasses: 'Guerreiro', classes: [{}], nivel: 1, pvAtual: 14 }

function abrir(caminho: string) {
  render(
    <MemoryRouter initialEntries={[caminho]}>
      <Routes>
        <Route path="/" element={<Personagens />} />
        <Route path="/personagens/prontos" element={<EscolherPronto />} />
        <Route path="/personagens/:id" element={<p>Ficha aberta</p>} />
      </Routes>
    </MemoryRouter>,
  )
}

describe('começar com um personagem pronto', () => {
  it('escolher, trocar o nome e começar abre a ficha', async () => {
    const chamadas = apiFalsa(
      quando('GET', '/compendio/personagens-prontos', { corpo: [BENTO] }),
      quando('POST', '/personagens/prontos/guerreiro', { status: 201, corpo: { ...THORIN, id: 9 } }),
    )
    abrir('/personagens/prontos')
    await userEvent.click(await screen.findByRole('button', { name: /Guerreiro/ }))
    const nome = screen.getByLabelText('Nome do personagem')
    expect(nome).toHaveValue('Bento')
    await userEvent.clear(nome)
    await userEvent.type(nome, 'Anselmo')
    await userEvent.click(screen.getByRole('button', { name: 'Começar a jogar' }))
    expect(await screen.findByText('Ficha aberta')).toBeInTheDocument()
    expect(chamadas.at(-1)?.corpo).toEqual({ nome: 'Anselmo' })
  })
})

describe('importar um personagem', () => {
  const arquivo = new File(['{ "personagem": {} }'], 'thorin.json', { type: 'application/json' })

  it('mostra o que precisa ser escolhido de novo', async () => {
    apiFalsa(
      quando('GET', '/personagens', { corpo: [] }),
      quando('POST', '/personagens/importacao', {
        status: 201,
        corpo: { personagem: THORIN, conteudosNovos: ['Povo do Sal'], avisos: ['Escolha as magias de novo (motivo)'] },
      }),
    )
    abrir('/')
    await userEvent.upload(screen.getByLabelText('Arquivo de personagem para importar'), arquivo)
    expect(await screen.findByText('Escolha as magias de novo (motivo)')).toBeInTheDocument()
    expect(screen.getByRole('link', { name: 'Thorin' })).toHaveAttribute('href', '/personagens/7')
    expect(screen.getByText(/agora são seus: Povo do Sal/)).toBeInTheDocument()
  })

  it('com erro no arquivo, diz o que arrumar e que nada entrou', async () => {
    apiFalsa(
      quando('GET', '/personagens', { corpo: [] }),
      quando('POST', '/personagens/importacao', { status: 422, corpo: { erros: ['Cada atributo vai de 1 a 30'] } }),
    )
    abrir('/')
    await userEvent.upload(screen.getByLabelText('Arquivo de personagem para importar'), arquivo)
    expect(await screen.findByText('Cada atributo vai de 1 a 30')).toBeInTheDocument()
    expect(screen.getByText(/Nada entrou/)).toBeInTheDocument()
  })
})

describe('os cartões', () => {
  it('mostram PV, campanha e a mesa para continuar', async () => {
    apiFalsa(
      quando('GET', '/personagens', { corpo: [{ ...THORIN, sistema: 'DND_5E', classe: { codigo: 'guerreiro', nome: 'Guerreiro' } }] }),
      quando('GET', '/inicio', {
        corpo: {
          personagens: [{ personagemId: 7, pvMaximo: 20, faixa: 'CHEIO', temRetrato: false, campanhas: [{ id: 3, nome: 'A Mina' }] }],
          continuar: { campanhaId: 3, nome: 'A Mina', sistema: 'DND_5E', meuPapel: 'JOGADOR', personagem: 'Thorin', proxima: null },
        },
      }),
    )
    abrir('/')
    const cartao = await screen.findByRole('link', { name: /Thorin.*14 \/ 20.*A Mina/ })
    expect(cartao).toHaveAttribute('href', '/personagens/7')
    expect(screen.getByText('Nenhuma sessão marcada, com Thorin')).toBeInTheDocument()
    expect(screen.getByRole('link', { name: 'Abrir a mesa' })).toHaveAttribute('href', '/campanhas/3')
  })
})
