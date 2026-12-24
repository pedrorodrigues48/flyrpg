import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter, Outlet, Route, Routes } from 'react-router'
import { afterEach, describe, expect, it, vi } from 'vitest'
import type { Conteudo, DadosDeItem } from '../../api/tipos'
import { apiFalsa, quando } from '../../testes/apiFalsa'
import { Inventario } from './Inventario'
import { ProvedorDoSalvamento } from './Salvamento'

const TOCHA: Conteudo<DadosDeItem> = {
  id: 1, tipo: 'ITEM', codigo: 'tocha', nome: 'Tocha', origem: 'SRD', fonte: 'SRD 5.1', efeitos: [],
  dados: { categoria: 'EQUIPAMENTO', pesoEmLibras: 1, pesoEmQuilos: 0.5, preco: { quantidade: 1, moeda: 'PC' } },
}
const CONCHA: Conteudo<DadosDeItem> = {
  id: 9, tipo: 'ITEM', codigo: 'proprio-concha-azul', nome: 'Concha Azul', origem: 'MEU', fonte: '', efeitos: [],
  dados: { categoria: 'PROPRIO', pesoEmLibras: 2, pesoEmQuilos: 1, preco: null },
}
const VAZIO = {
  itens: [], bolsa: { pc: 0, pp: 0, pe: 0, po: 0, pl: 0 }, valorEmPc: 0, unidade: 'KG', peso: { valor: 0, texto: '0 kg' },
  carga: { estado: 'LIVRE', capacidade: 100, limiteDeEmpurrar: 200, cabeAinda: 100, deslocamento: 30, desvantagem: false, regraVariante: false },
  armaduraVestida: null, escudo: false,
}

function abrir() {
  const guardados = [TOCHA]
  const chamadas = apiFalsa(
    (url, init) => {
      if (init.method !== 'POST' || !url.includes('/conteudos?tipo=ITEM')) return undefined
      guardados.push(CONCHA)
      return { status: 201, corpo: CONCHA }
    },
    (url, init) => ((init.method ?? 'GET') === 'GET' && url.includes('/conteudos?tipo=ITEM') ? { corpo: guardados } : undefined),
    quando('GET', '/compendio/armaduras', { corpo: [] }),
    quando('POST', '/personagens/5/inventario/itens', { corpo: VAZIO }),
    quando('GET', '/personagens/5/inventario', { corpo: VAZIO }),
  )
  render(
    <ProvedorDoSalvamento>
      <MemoryRouter>
        <Routes>
          <Route element={<Outlet context={{ id: 5, recarregarFicha: () => {} }} />}>
            <Route path="/" element={<Inventario />} />
          </Route>
        </Routes>
      </MemoryRouter>
    </ProvedorDoSalvamento>,
  )
  return chamadas
}

afterEach(() => vi.unstubAllGlobals())

describe('inventário', () => {
  it('ganha um item do SRD achado pela busca', async () => {
    const chamadas = abrir()
    await userEvent.type(await screen.findByLabelText('Buscar'), 'toch')
    await userEvent.click(screen.getByRole('button', { name: /Tocha/ }))
    await userEvent.click(screen.getByRole('button', { name: 'Ganhar' }))

    expect(await screen.findByText('Ganhou 1 Tocha.')).toBeInTheDocument()
    expect(chamadas.find((c) => c.metodo === 'POST')?.corpo).toEqual({ codigo: 'tocha', quantidade: 1 })
  })

  it('cria um item sem sair da tela: ele aparece aberto na lista, pronto para ganhar', async () => {
    const chamadas = abrir()
    await userEvent.type(await screen.findByLabelText('Buscar'), 'Concha Azul')
    await userEvent.click(screen.getByRole('button', { name: 'Criar "Concha Azul"' }))
    const formulario = screen.getByRole('form', { name: 'Criar item' })
    await userEvent.clear(within(formulario).getByLabelText('Peso (kg)'))
    await userEvent.type(within(formulario).getByLabelText('Peso (kg)'), '1')
    await userEvent.click(within(formulario).getByRole('button', { name: 'Salvar item' }))

    expect(await screen.findByRole('button', { name: /Concha Azul.*Meu/ })).toHaveAttribute('aria-expanded', 'true')
    expect(screen.getByRole('button', { name: 'Ganhar' })).toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Editar' })).toBeInTheDocument()
    expect(chamadas.find((c) => c.metodo === 'POST')?.corpo).toMatchObject({ nome: 'Concha Azul', dados: { pesoEmQuilos: 1 } })
  })
})
