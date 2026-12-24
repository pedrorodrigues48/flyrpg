import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter, Outlet, Route, Routes } from 'react-router'
import { afterEach, describe, expect, it, vi } from 'vitest'
import type { Conteudo, DadosDeItem } from '../../api/tipos'
import { ProvedorDaBandeja } from '../../dados/ProvedorDaBandeja'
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
  armaduraVestida: null, escudo: false, sintonias: { usadas: 0, maximo: 3 },
}
const ANEL = {
  codigo: 'anel-da-protecao', nome: 'Anel da Proteção', categoria: 'EQUIPAMENTO', quantidade: 1, pesoUnitario: 0, pesoTotal: 0,
  vestido: false, usavel: true, sintonizado: false, grupo: 'MAGICO', descricao: 'Você tem +1 de bônus na CA.', pacote: false,
  magico: { tipo: 'ANEL', raridade: 'RARO', sintonia: { quem: null, classes: [], raca: null }, bases: [], variantes: [] },
  efeitos: [{ tipo: 'CA', alvo: null, valor: 1 }, { tipo: 'SALVAGUARDA', alvo: null, valor: 1 }],
}
const ARMA_1: Conteudo<DadosDeItem> = {
  id: 2, tipo: 'ITEM', codigo: 'arma-1', nome: 'Arma +1', origem: 'SRD', fonte: 'SRD 5.1', efeitos: [],
  dados: {
    categoria: 'EQUIPAMENTO', grupo: 'MAGICO', pesoEmLibras: 0, pesoEmQuilos: 0, preco: null,
    magico: { tipo: 'ARMA', raridade: 'INCOMUM', sintonia: null, bases: ['tocha', 'espada'], variantes: [] },
  },
}

function abrir(inventario: object = VAZIO) {
  const guardados = [TOCHA, ARMA_1]
  const chamadas = apiFalsa(
    (url, init) => {
      if (init.method !== 'POST' || !url.includes('/conteudos?tipo=ITEM')) return undefined
      guardados.push(CONCHA)
      return { status: 201, corpo: CONCHA }
    },
    (url, init) => ((init.method ?? 'GET') === 'GET' && url.includes('/conteudos?tipo=ITEM') ? { corpo: guardados } : undefined),
    quando('GET', '/rolagens', { corpo: [] }),
    quando('POST', '/pocao/beber', { corpo: { nome: 'Poção de Cura', rolagem: null, pvRecuperados: 7, inventario } }),
    quando('PUT', '/varinha/cargas', { corpo: inventario }),
    quando('PUT', '/uso', { corpo: inventario }),
    quando('POST', '/personagens/5/inventario/itens', { corpo: VAZIO }),
    quando('GET', '/personagens/5/inventario', { corpo: inventario }),
  )
  render(
    <ProvedorDaBandeja>
    <ProvedorDoSalvamento>
      <MemoryRouter>
        <Routes>
          <Route element={<Outlet context={{ id: 5, recarregarFicha: () => {}, recarregarEstado: () => {}, recarregarMagias: () => {} }} />}>
            <Route path="/" element={<Inventario />} />
          </Route>
        </Routes>
      </MemoryRouter>
    </ProvedorDoSalvamento>
    </ProvedorDaBandeja>,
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

  it('sintoniza e mostra o que o item faz', async () => {
    const chamadas = abrir({ ...VAZIO, itens: [ANEL] })
    await userEvent.click(await screen.findByRole('button', { name: /^Anel da Proteção/ }))
    expect(screen.getByText('+1 na CA e +1 nas salvaguardas')).toBeInTheDocument()
    expect(screen.getByText('Sintonia: 0 de 3')).toBeInTheDocument()

    await userEvent.click(screen.getByRole('button', { name: 'Sintonizar Anel da Proteção' }))
    expect(chamadas.find((c) => c.metodo === 'PUT')?.corpo).toEqual({ emUso: false, sintonizado: true })
  })

  it('a arma mágica pergunta de que arma ela é', async () => {
    const chamadas = abrir()
    await userEvent.type(await screen.findByLabelText('Buscar'), 'arma')
    await userEvent.click(screen.getByRole('button', { name: /Arma \+1/ }))
    await userEvent.selectOptions(screen.getByLabelText('Feito de'), 'tocha')
    await userEvent.click(screen.getByRole('button', { name: 'Ganhar' }))

    await screen.findByText('Ganhou 1 Arma +1.')
    expect(chamadas.find((c) => c.metodo === 'POST')?.corpo).toEqual({ codigo: 'arma-1:tocha', quantidade: 1 })
  })

  it('bebe a poção e gasta as cargas da varinha', async () => {
    const chamadas = abrir({
      ...VAZIO,
      itens: [
        { ...ANEL, codigo: 'pocao', nome: 'Poção de Cura', usavel: false, cargas: null, magico: { ...ANEL.magico, tipo: 'POCAO', sintonia: null, cura: '2d4+2' } },
        { ...ANEL, codigo: 'varinha', nome: 'Varinha', cargas: { restantes: 7, total: 7, recarga: '1d6+1' } },
      ],
    })
    await userEvent.click(await screen.findByRole('button', { name: 'Beber Poção de Cura' }))
    expect(await screen.findByText('Bebeu Poção de Cura: recuperou 7 PV.')).toBeInTheDocument()
    expect(screen.queryByRole('button', { name: 'Beber Varinha' })).not.toBeInTheDocument()

    const cargas = screen.getByRole('group', { name: 'Cargas de Varinha' })
    expect(cargas).toHaveTextContent('7 de 7 cargas')
    expect(cargas).toHaveTextContent('1d6+1 voltam ao amanhecer')
    expect(within(cargas).getByRole('button', { name: 'Devolver 1 carga' })).toBeDisabled()
    await userEvent.click(within(cargas).getByRole('button', { name: 'Gastar 1 carga' }))
    expect(chamadas.find((c) => c.url.includes('/varinha/cargas'))?.corpo).toEqual({ restantes: 6 })
  })
})
