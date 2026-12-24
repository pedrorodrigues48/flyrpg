import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter, Route, Routes } from 'react-router'
import { afterEach, describe, expect, it, vi } from 'vitest'
import { apiFalsa, quando } from '../../testes/apiFalsa'
import { Lojas } from './Lojas'

const LOJA = {
  id: 7, nome: 'Ferraria do Osk', descricao: '', aberta: true, compraPor: 50,
  itens: [
    { id: 1, codigo: 'adaga', nome: 'Adaga', descricao: null, preco: { quantidade: 2, moeda: 'PO' }, estoque: 3 },
    { id: 2, codigo: 'clava', nome: 'Clava', descricao: null, preco: { quantidade: 1, moeda: 'PP' }, estoque: 0 },
  ],
  vende: [{ codigo: 'tocha', nome: 'Tocha', quantidade: 4, paga: '1 pc' }],
}
const BOLSA = { pc: 0, pp: 0, pe: 0, po: 12, pl: 0 }

function abrir(papel: 'MESTRE' | 'JOGADOR') {
  const corpo = papel === 'MESTRE' ? { lojas: [{ ...LOJA, vende: [] }], personagem: null, bolsa: null } : { lojas: [LOJA], personagem: 'Thorin', bolsa: BOLSA }
  const chamadas = apiFalsa(
    quando('GET', '/campanhas/3/lojas', { corpo }),
    quando('GET', '/campanhas/3', { corpo: { id: 3, nome: 'Mina', sistema: 'DND_5E', meuPapel: papel, membros: [] } }),
    quando('GET', '/conteudos?tipo=ITEM', { corpo: [] }),
    quando('POST', '/campanhas/3/lojas/7/compras', { corpo: { ...corpo, bolsa: { ...BOLSA, po: 8 } } }),
    quando('PUT', '/campanhas/3/lojas/7', { corpo }),
  )
  render(
    <MemoryRouter initialEntries={['/campanhas/3/lojas']}>
      <Routes>
        <Route path="/campanhas/:id/lojas" element={<Lojas />} />
      </Routes>
    </MemoryRouter>,
  )
  return chamadas
}

afterEach(() => vi.unstubAllGlobals())

describe('lojas', () => {
  it('o jogador compra com a própria bolsa e vê o que sobrou', async () => {
    const chamadas = abrir('JOGADOR')
    const quantos = await screen.findByLabelText('Comprar quantos: Adaga')
    await userEvent.clear(quantos)
    await userEvent.type(quantos, '2')
    await userEvent.click(screen.getByRole('button', { name: 'Comprar Adaga' }))
    expect(await screen.findByText('Comprou 2× Adaga.')).toBeInTheDocument()
    expect(screen.getByText(/8 po/)).toBeInTheDocument()
    expect(chamadas.find((c) => c.metodo === 'POST')?.corpo).toEqual({ codigo: 'adaga', quantidade: 2 })
    expect(screen.getByRole('button', { name: 'Comprar Clava' })).toBeDisabled() // acabou
    expect(screen.queryByText('Nova loja')).not.toBeInTheDocument()
  })

  it('o mestre fecha a loja e não compra nela', async () => {
    const chamadas = abrir('MESTRE')
    const loja = within(await screen.findByRole('region', { name: 'Ferraria do Osk' }))
    expect(loja.queryByRole('button', { name: /Comprar/ })).not.toBeInTheDocument()
    await userEvent.click(loja.getByRole('button', { name: 'Fechar a loja' }))
    await vi.waitFor(() => expect(chamadas.find((c) => c.metodo === 'PUT')?.corpo).toMatchObject({ nome: 'Ferraria do Osk', aberta: false, compraPor: 50 }))
  })
})
