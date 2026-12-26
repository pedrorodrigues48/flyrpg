import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter, Outlet, Route, Routes } from 'react-router'
import { afterEach, describe, expect, it, vi } from 'vitest'
import type { Ataque, Ataques as DadosDosAtaques, Rolagem } from '../../api/tipos'
import { ProvedorDaBandeja } from '../../dados/ProvedorDaBandeja'
import { apiFalsa, quando } from '../../testes/apiFalsa'
import { Ataques } from './Ataques'

const forma = {
  atributo: 'FORCA', bonus: 4, danoCritico: '2d6+2', danoSegundaMao: '1d6', danoCriticoSegundaMao: '2d6', tipoDeDano: 'CORTANTE',
  dano: '1d6+2', alcance: 5, alcanceLongo: null,
} as const
const MACHADINHA: Ataque = {
  codigo: 'machadinha', nome: 'Machadinha', proficiente: true, modo: 'DESVANTAGEM', segundaMao: true,
  propriedades: ['Arremesso', 'Leve'], especial: null, avisos: [], criticoEm: 20, extras: [], jeitosDaDestruicao: ['CORPO_A_CORPO'],
  formas: [{ ...forma, jeito: 'CORPO_A_CORPO' }, { ...forma, jeito: 'ARREMESSO', alcance: 20, alcanceLongo: 60 }],
}
const LISTA: DadosDosAtaques = { porAcao: 2, modo: 'DESVANTAGEM', incapacitado: false, ataques: [MACHADINHA], destruicaoDivina: null }

const rolagem = (id: number, total: number): Rolagem => ({
  id, personagemId: 5, descricao: 'Ataque: Machadinha', expressao: '1d20+4', modo: 'NORMAL', dados: [], bonus: 4, total,
  vinteNatural: false, umNatural: false, criadoEm: '2026-12-24T12:00:00Z',
})

function abrir(lista = LISTA) {
  const chamadas = apiFalsa(
    quando('POST', '/ataques/machadinha/rolagens', {
      status: 201,
      corpo: { nome: 'Machadinha', ataque: rolagem(2, 24), dano: rolagem(1, 9), danoTotal: 9, tipoDeDano: 'CORTANTE', critico: true, extras: [], soma: 9 },
    }),
    quando('POST', '/ataques/machadinha/destruicao-divina', { status: 201, corpo: { ...rolagem(3, 31), descricao: 'Destruição Divina' } }),
    quando('GET', '/personagens/5/ataques', { corpo: lista }),
    quando('GET', '/rolagens', { corpo: [] }),
    quando('POST', '/conteudos', { status: 201, corpo: { codigo: 'proprio-gancho' } }),
    quando('POST', '/personagens/5/inventario/itens', { corpo: {} }),
  )
  render(
    <MemoryRouter>
      <ProvedorDaBandeja>
        <Routes>
          <Route element={<Outlet context={{ id: 5, estado: undefined, caracteristicas: {}, recarregarMagias: () => {} }} />}>
            <Route path="/" element={<Ataques />} />
          </Route>
        </Routes>
      </ProvedorDaBandeja>
    </MemoryRouter>,
  )
  return chamadas
}

afterEach(() => vi.unstubAllGlobals())

describe('ataques na ficha', () => {
  it('o Paladino gasta o espaço depois de ver o golpe, com o crítico dele', async () => {
    const chamadas = abrir({
      ...LISTA,
      destruicaoDivina: [
        { circulo: 1, dePacto: false, disponiveis: 2, dano: '2d8' },
        { circulo: 2, dePacto: false, disponiveis: 0, dano: '3d8' },
      ],
    })
    await userEvent.click(await screen.findByRole('button', { name: 'Atacar com Machadinha, arremessada' }))
    await screen.findByText('Crítico!')
    expect(screen.queryByRole('group', { name: 'Destruição Divina' })).not.toBeInTheDocument()

    await userEvent.click(screen.getByRole('button', { name: 'Atacar com Machadinha, corpo a corpo' }))
    const painel = await screen.findByRole('group', { name: 'Destruição Divina' })
    expect(within(painel).getAllByRole('button')).toHaveLength(1)
    await userEvent.click(within(painel).getByRole('checkbox'))
    await userEvent.click(within(painel).getByRole('button', { name: '1º: 2d8 (restam 2)' }))

    expect(await screen.findByText('31')).toBeInTheDocument()
    expect(chamadas.find((c) => c.url.includes('destruicao-divina'))?.corpo).toEqual({
      circulo: 1, dePacto: false, mortoVivoOuInfero: true, critico: true, jeito: 'CORPO_A_CORPO',
    })
    expect(screen.queryByRole('group', { name: 'Destruição Divina' })).not.toBeInTheDocument()
  })

  it('um clique rola o ataque e o dano e mostra os dois', async () => {
    const chamadas = abrir()
    const botao = await screen.findByRole('button', { name: 'Atacar com Machadinha, corpo a corpo' })
    expect(botao).toHaveTextContent('+4')
    expect(botao).toHaveTextContent('1d6+2 cortante')
    expect(screen.getByText('2 por ação')).toBeInTheDocument()
    expect(screen.getByText('Desvantagem.')).toBeInTheDocument()

    await userEvent.click(botao)
    expect(await screen.findByText('Crítico!')).toBeInTheDocument()
    expect(screen.getByText('24')).toBeInTheDocument()
    expect(screen.getByText('9')).toBeInTheDocument()
    expect(chamadas.find((c) => c.metodo === 'POST')?.corpo).toEqual({ jeito: 'CORPO_A_CORPO', modo: 'NORMAL' })
  })

  it('o dano a mais só vai no pedido se a pessoa marcar, e só no jeito em que vale', async () => {
    const furtivo = {
      chave: 'ladino/ataque-furtivo', nome: 'Ataque Furtivo', dados: '2d6', tipo: null, sempre: false, jeitos: ['ARREMESSO' as const],
    }
    const chamadas = abrir({ ...LISTA, ataques: [{ ...MACHADINHA, criticoEm: 19, extras: [furtivo] }] })
    await userEvent.click(await screen.findByRole('checkbox', { name: 'Ataque Furtivo 2d6' }))
    expect(screen.getByText('Crítico com 19 ou mais')).toBeInTheDocument()
    await userEvent.click(screen.getByRole('button', { name: 'Atacar com Machadinha, corpo a corpo' }))
    await userEvent.click(screen.getByRole('button', { name: 'Atacar com Machadinha, arremessada' }))
    expect(chamadas.filter((c) => c.metodo === 'POST').map((c) => c.corpo)).toEqual([
      { jeito: 'CORPO_A_CORPO', modo: 'NORMAL' },
      { jeito: 'ARREMESSO', extras: ['ladino/ataque-furtivo'], modo: 'NORMAL' },
    ])
  })

  it('a segunda mão e o alcance longo vão no pedido', async () => {
    const chamadas = abrir()
    await userEvent.click(await screen.findByRole('button', { name: 'Segunda mão' }))
    await userEvent.click(screen.getByRole('button', { name: 'Longe, até 18 m' }))

    expect(chamadas.filter((c) => c.metodo === 'POST').map((c) => c.corpo)).toEqual([
      { jeito: 'CORPO_A_CORPO', modo: 'NORMAL', segundaMao: true },
      { jeito: 'ARREMESSO', modo: 'NORMAL', longe: true },
    ])
  })

  it('incapacitado não ataca', async () => {
    abrir({ ...LISTA, incapacitado: true })
    expect(await screen.findByRole('button', { name: /corpo a corpo/ })).toBeDisabled()
  })

  it('cria uma arma ali mesmo e ela já vai para o inventário', async () => {
    const chamadas = abrir()
    await userEvent.click(await screen.findByRole('button', { name: 'Criar arma' }))
    const formulario = within(screen.getByRole('form', { name: 'Criar arma' }))
    await userEvent.type(formulario.getByLabelText('Nome'), 'Gancho')
    expect(formulario.queryByLabelText(/^Alcance \(/)).not.toBeInTheDocument()
    await userEvent.click(formulario.getByLabelText('Arremesso'))
    expect(formulario.getByLabelText(/^Alcance \(/)).toHaveValue(6)
    await userEvent.click(formulario.getByText('Mais opções'))
    await userEvent.click(formulario.getByRole('button', { name: 'Somar um efeito' }))
    await userEvent.click(formulario.getByRole('button', { name: 'Salvar arma' }))

    expect(await screen.findByRole('button', { name: 'Criar arma' })).toBeInTheDocument()
    const [criada, ganha] = chamadas.filter((c) => c.metodo === 'POST')
    expect(criada?.corpo).toMatchObject({
      nome: 'Gancho',
      dados: { arma: { dano: '1d6', tipoDeDano: 'CORTANTE', categoria: 'SIMPLES', aDistancia: false, propriedades: ['ARREMESSO'], alcance: 20, alcanceLongo: 60 } },
      efeitos: [{ tipo: 'ATAQUE', alvo: null, valor: 1 }],
    })
    expect(ganha?.corpo).toEqual({ codigo: 'proprio-gancho', quantidade: 1 })
  })
})
