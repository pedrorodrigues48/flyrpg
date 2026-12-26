import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter, Route, Routes } from 'react-router'
import { afterEach, describe, expect, it, vi } from 'vitest'
import { apiFalsa, quando } from '../../testes/apiFalsa'
import { ATRIBUTOS, PERICIAS } from '../../util/formato'
import { FichaEmLeitura } from '../campanha/FichaEmLeitura'
import { FichaDeImpressao } from './FichaDeImpressao'

const bonus = { valor: 2, proficiente: true, especialista: false }
const FICHA = {
  personagem: {
    id: 7, sistema: 'DND_5E', nome: 'Bento', raca: { codigo: 'humano', nome: 'Humano' }, nomeDasClasses: 'Guerreiro', classes: [{}], nivel: 1,
    antecedente: { codigo: 'acolito', nome: 'Acólito' },
  },
  ficha: {
    classeDeArmadura: 18, iniciativa: 2, deslocamento: 30, bonusDeProficiencia: 2, percepcaoPassiva: 13, pvMaximo: 12, resistencias: [],
    atributos: Object.fromEntries(ATRIBUTOS.map((a) => [a.codigo, { valor: 14, modificador: 2, teste: 2 }])),
    salvaguardas: Object.fromEntries(ATRIBUTOS.map((a) => [a.codigo, bonus])),
    pericias: Object.fromEntries(Object.keys(PERICIAS).map((p) => [p, bonus])),
  },
}
const FOLEGO = {
  chave: 'guerreiro/retomar-o-folego', nome: 'Retomar o Fôlego', nivel: 1, descricao: 'Você recupera o ar no meio da luta.', daSubclasse: false,
  contadores: [{ chave: 'guerreiro/retomar-o-folego', nome: 'Retomar o Fôlego', total: 1, restantes: 0 }], escolha: null,
}

function api() {
  apiFalsa(
    quando('GET', '/personagens/7/ficha', { corpo: FICHA }),
    quando('GET', '/personagens/7/estado', { corpo: { pv: { maximo: 12 }, dadosDeVida: [{ faces: 10, total: 1, disponiveis: 1 }] } }),
    quando('GET', '/personagens/7/ataques', {
      corpo: { porAcao: 1, ataques: [{ codigo: 'x', nome: 'Espada longa', formas: [{ jeito: 'CORPO_A_CORPO', bonus: 5, dano: '1d8+3', tipoDeDano: 'CORTANTE' }] }] },
    }),
    quando('GET', '/personagens/7/inventario', {
      corpo: { itens: [{ nome: 'Escudo', quantidade: 1 }], bolsa: { pc: 0, pp: 0, pe: 0, po: 15, pl: 0 }, peso: { texto: '3 kg' } },
    }),
    quando('GET', '/personagens/7/caracteristicas', {
      corpo: { classes: [{ subclasse: null, caracteristicas: [FOLEGO] }], talentos: [], daOrigem: [] },
    }),
    quando('GET', '/personagens/7/saberes', { corpo: { idiomas: [{ nome: 'Comum' }], ferramentas: [] } }),
    quando('GET', '/personagens/7/magias', { status: 422, corpo: { erros: ['Guerreiro não conjura magias'] } }),
    quando('GET', '/campanhas/3/membros/5/ficha', { corpo: FICHA }),
  )
}

afterEach(() => vi.restoreAllMocks())

describe('ficha em PDF', () => {
  it('mostra os números, deixa os textos para quem pede e chama a impressão do navegador', async () => {
    api()
    const imprimir = vi.fn()
    vi.stubGlobal('print', imprimir)
    // O título vira o nome do arquivo: tem de estar certo no mesmo instante em que a ficha aparece
    let tituloAoAparecer: string | undefined
    const olheiro = new MutationObserver(() => {
      if (screen.queryByRole('heading', { name: 'Bento' })) tituloAoAparecer ??= document.title
    })
    olheiro.observe(document.body, { childList: true, subtree: true })
    render(
      <MemoryRouter initialEntries={['/personagens/7/imprimir']}>
        <Routes>
          <Route path="/personagens/:id/imprimir" element={<FichaDeImpressao />} />
        </Routes>
      </MemoryRouter>,
    )
    expect(await screen.findByRole('heading', { name: 'Bento' })).toBeInTheDocument()
    expect(screen.getByText('9 m')).toBeInTheDocument()
    expect(screen.getByRole('row', { name: /Espada longa \+5 1d8\+3/ })).toBeInTheDocument()
    expect(screen.getByText(/15 PO/)).toBeInTheDocument()
    expect(screen.queryByText('Magias')).not.toBeInTheDocument()
    olheiro.disconnect()
    expect(tituloAoAparecer).toBe('Bento - ficha')

    expect(screen.queryByText('Você recupera o ar no meio da luta.')).not.toBeInTheDocument()
    await userEvent.click(screen.getByRole('checkbox', { name: /textos/ }))
    expect(screen.getByText('Você recupera o ar no meio da luta.')).toBeInTheDocument()

    await userEvent.click(screen.getByRole('button', { name: 'Salvar em PDF ou imprimir' }))
    expect(imprimir).toHaveBeenCalledOnce()
  })
})

it('na ficha que o mestre lê, o deslocamento está em metros', async () => {
  api()
  render(
    <MemoryRouter initialEntries={['/campanhas/3/membros/5']}>
      <Routes>
        <Route path="/campanhas/:id/membros/:membroId" element={<FichaEmLeitura />} />
      </Routes>
    </MemoryRouter>,
  )
  expect(await screen.findByText('9 m')).toBeInTheDocument()
})
