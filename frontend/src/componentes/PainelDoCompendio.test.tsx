import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { afterEach, describe, expect, it, vi } from 'vitest'
import { apiFalsa, quando } from '../testes/apiFalsa'
import { CompendioLateral } from './PainelDoCompendio'

const magia = (codigo: string, nome: string, circulo: number, escola: string) => ({
  id: 1, tipo: 'MAGIA', codigo, nome, origem: 'SRD', fonte: 'SRD 5.1', efeitos: [],
  dados: {
    circulo, escola, concentracao: false, ritual: false, classes: ['mago'], tempo: '1 ação', alcance: '27 m', duracao: '1 minuto',
    componentes: 'V, S', material: null, descricao: `**Efeito.** Texto de ${nome}.`, emCirculosMaiores: null, ataque: null,
    salvaguarda: null, area: null, rolagens: [], projeteis: null, rolaDepois: false,
  },
})
const MAGIAS = [magia('bola-de-fogo', 'Bola de Fogo', 3, 'EVOCACAO'), magia('sono', 'Sono', 1, 'ENCANTAMENTO')]

afterEach(() => vi.unstubAllGlobals())

describe('compêndio lateral', () => {
  it('abre sem sair da página, busca na hora e mostra os detalhes', async () => {
    apiFalsa(
      quando('GET', '/conteudos?tipo=MAGIA', { corpo: MAGIAS }),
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
    expect(screen.getByText('1º círculo, encantamento')).toBeInTheDocument()
    expect(screen.getByText('Efeito.').closest('p')).toHaveTextContent('Efeito. Texto de Sono.')
    expect(screen.getByRole('button', { name: 'Criar magia' })).toBeInTheDocument()
  })

  it('todos os tipos têm lista e "Criar" no painel', async () => {
    const vazios = ['MAGIA', 'ITEM', 'MONSTRO', 'RACA', 'ANTECEDENTE', 'SUBCLASSE', 'TALENTO']
      .map((tipo) => quando('GET', `/conteudos?tipo=${tipo}`, { corpo: [] }))
    apiFalsa(
      ...vazios, quando('GET', '/compendio/classes', { corpo: [{ codigo: 'mago', nome: 'Mago' }] }),
      quando('GET', '/compendio/idiomas', { corpo: [] }), quando('GET', '/compendio/ferramentas', { corpo: [] }),
    )
    render(<CompendioLateral />)
    await userEvent.click(screen.getByRole('button', { name: 'Compêndio' }))
    for (const [aba, singular] of [
      ['Magias', 'magia'], ['Itens', 'item'], ['Monstros', 'monstro'], ['Raças', 'raça'], ['Antecedentes', 'antecedente'],
      ['Subclasses', 'subclasse'], ['Talentos', 'talento'],
    ]) {
      await userEvent.click(screen.getByRole('tab', { name: aba }))
      expect(await screen.findByRole('button', { name: `Criar ${singular}` })).toBeInTheDocument()
    }
  })

  it('fecha com Esc', async () => {
    apiFalsa(quando('GET', '/conteudos?tipo=MAGIA', { corpo: MAGIAS }))
    render(<CompendioLateral />)
    await userEvent.click(screen.getByRole('button', { name: 'Compêndio' }))
    await screen.findByRole('button', { name: /Bola de Fogo/ })

    await userEvent.keyboard('{Escape}')

    expect(screen.queryByRole('complementary', { name: 'Compêndio' })).not.toBeInTheDocument()
  })
})
