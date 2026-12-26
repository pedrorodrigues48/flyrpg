import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter, Outlet, Route, Routes } from 'react-router'
import { afterEach, describe, expect, it, vi } from 'vitest'
import type { Estado as EstadoDoPersonagem, FichaCompleta, ResultadoDoDano, Rolagem } from '../../api/tipos'
import { ProvedorDaBandeja } from '../../dados/ProvedorDaBandeja'
import { apiFalsa, quando } from '../../testes/apiFalsa'
import type { DoPersonagem } from './contexto'
import { Estado } from './Estado'

const ELARA: EstadoDoPersonagem = {
  pv: {
    atual: 7,
    maximo: 7,
    temporarios: 0,
    caido: false,
    estavel: false,
    morto: false,
    sucessosContraMorte: 0,
    falhasContraMorte: 0,
  },
  dadosDeVida: [{ faces: 6, total: 1, disponiveis: 1 }],
  inspiracao: false,
  condicoes: [],
  exaustao: 0,
  incapacitado: false,
  deslocamento: 30,
  modos: {
    ataques: 'NORMAL',
    testes: 'NORMAL',
    ataquesContraDePerto: 'NORMAL',
    ataquesContraDeLonge: 'NORMAL',
    acertoDePertoViraCritico: false,
  },
}

const SALVAGUARDA: Rolagem = {
  id: 9,
  personagemId: 1,
  descricao: 'Salvaguarda de concentração (CD 10)',
  expressao: '1d20+1',
  modo: 'NORMAL',
  dados: [{ faces: 20, valor: 2, sinal: 1, descartado: false }],
  bonus: 1,
  total: 3,
  vinteNatural: false,
  umNatural: false,
  criadoEm: '2026-12-21T04:00:00Z',
}

function abrir(espioes: Partial<DoPersonagem> = {}) {
  const contexto: DoPersonagem = {
    id: 1,
    ficha: {} as FichaCompleta,
    estado: ELARA,
    magias: { dados: undefined, erro: undefined },
    caracteristicas: { dados: undefined, erro: undefined },
    recarregarCaracteristicas: () => {},
    trocarCaracteristicas: () => {},
    recarregarFicha: () => {},
    recarregarEstado: () => {},
    recarregarMagias: () => {},
    trocarEstado: () => {},
    trocarMagias: () => {},
    verMagiasDe: () => {},
    ...espioes,
  }
  return render(
    <MemoryRouter>
      <ProvedorDaBandeja>
        <Routes>
          <Route element={<Outlet context={contexto} />}>
            <Route index element={<Estado />} />
          </Route>
        </Routes>
      </ProvedorDaBandeja>
    </MemoryRouter>,
  )
}

afterEach(() => vi.unstubAllGlobals())

describe('PV e condições', () => {
  it('diz o nome da magia que caiu com o dano', async () => {
    const resposta: ResultadoDoDano = {
      estado: { ...ELARA, pv: { ...ELARA.pv, atual: 4 } },
      salvaguardaDeConcentracao: SALVAGUARDA,
      concentracaoEncerrada: {
        codigo: 'detectar-magia',
        nome: 'Detectar Magia',
      },
    }
    apiFalsa(
      quando('GET', '/api/rolagens', { corpo: [] }),
      quando('GET', '/api/compendio/condicoes', { corpo: [] }),
      quando('POST', '/dano', { corpo: resposta }),
    )
    abrir()

    await userEvent.type(screen.getByLabelText('Quanto'), '3')
    await userEvent.click(screen.getByRole('button', { name: 'Sofrer dano' }))

    expect(await screen.findByRole('status')).toHaveTextContent(
      'Salvaguarda de concentração (CD 10): tirou 3. Perdeu a concentração em Detectar Magia.',
    )
  })

  it('o descanso curto busca de novo os espaços de pacto e os usos das características', async () => {
    const recarregarMagias = vi.fn()
    const recarregarCaracteristicas = vi.fn()
    apiFalsa(
      quando('GET', '/api/rolagens', { corpo: [] }),
      quando('GET', '/api/compendio/condicoes', { corpo: [] }),
      quando('POST', '/descansos/curto', { corpo: { estado: ELARA, rolagens: [], pvRecuperados: 0 } }),
    )
    abrir({ recarregarMagias, recarregarCaracteristicas })

    await userEvent.click(screen.getByRole('button', { name: 'Fazer descanso curto' }))

    expect(await screen.findByRole('status')).toHaveTextContent('Descanso curto feito')
    expect(recarregarMagias).toHaveBeenCalled()
    expect(recarregarCaracteristicas).toHaveBeenCalled()
  })
})
