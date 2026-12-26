import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router'
import { useState } from 'react'
import { afterEach, describe, expect, it, vi } from 'vitest'
import type { Estado } from '../../api/tipos'
import { ProvedorDaBandeja } from '../../dados/ProvedorDaBandeja'
import { apiFalsa, quando } from '../../testes/apiFalsa'
import { ControleDePv } from './ControleDePv'
import { ProvedorDoSalvamento } from './Salvamento'

const PV: Estado['pv'] = {
  atual: 10,
  maximo: 14,
  temporarios: 0,
  caido: false,
  estavel: false,
  morto: false,
  sucessosContraMorte: 0,
  falhasContraMorte: 0,
}

const ESTADO = { pv: PV } as Estado

function Tela({ inicial }: { inicial: Estado }) {
  const [estado, setEstado] = useState(inicial)
  const [aviso, setAviso] = useState('')
  return (
    <>
      <ControleDePv id={1} pv={estado.pv} trocarEstado={setEstado} anunciar={setAviso} aoPerderConcentracao={() => {}} />
      <p role="status">{aviso}</p>
    </>
  )
}

function abrir(inicial = ESTADO) {
  render(
    <MemoryRouter>
      <ProvedorDaBandeja>
        <ProvedorDoSalvamento>
          <Tela inicial={inicial} />
        </ProvedorDoSalvamento>
      </ProvedorDaBandeja>
    </MemoryRouter>,
  )
}

afterEach(() => vi.unstubAllGlobals())

describe('controle de PV', () => {
  it('clicar no número de temporários, digitar e dar Enter salva e fecha o campo', async () => {
    const chamadas = apiFalsa(
      quando('GET', '/api/rolagens', { corpo: [] }),
      quando('POST', '/pv-temporarios', { corpo: { ...ESTADO, pv: { ...PV, temporarios: 7 } } }),
    )
    abrir()

    await userEvent.click(screen.getByRole('button', { name: /pv temporários/i }))
    const campo = screen.getByLabelText('PV temporários')
    await userEvent.clear(campo)
    await userEvent.type(campo, '7{Enter}')

    expect(screen.queryByLabelText('PV temporários')).not.toBeInTheDocument()
    expect(await screen.findByRole('button', { name: /^7 pv temporários/i })).toBeInTheDocument()
    expect(chamadas.find((c) => c.url.includes('/pv-temporarios'))?.corpo).toEqual({ valor: 7 })
  })

  it('baixar o número de PV vira dano', async () => {
    const chamadas = apiFalsa(
      quando('GET', '/api/rolagens', { corpo: [] }),
      quando('POST', '/dano', { corpo: { estado: { ...ESTADO, pv: { ...PV, atual: 6 } } } }),
    )
    abrir()

    await userEvent.click(screen.getByRole('button', { name: /pontos de vida atuais/i }))
    const campo = screen.getByLabelText('Pontos de vida atuais')
    await userEvent.clear(campo)
    await userEvent.type(campo, '6')
    await userEvent.tab()

    expect(await screen.findByRole('button', { name: /^6 pontos de vida atuais/i })).toBeInTheDocument()
    expect(chamadas.find((c) => c.url.includes('/dano'))?.corpo).toMatchObject({ valor: 4 })
  })

  it('avisa quando os temporários absorvem o dano digitado', async () => {
    const comTemporarios = { pv: { ...PV, temporarios: 5 } } as Estado
    apiFalsa(
      quando('GET', '/api/rolagens', { corpo: [] }),
      quando('POST', '/dano', { corpo: { estado: { pv: { ...PV, temporarios: 2 } } } }),
    )
    abrir(comTemporarios)

    await userEvent.click(screen.getByRole('button', { name: /pontos de vida atuais/i }))
    const campo = screen.getByLabelText('Pontos de vida atuais')
    await userEvent.clear(campo)
    await userEvent.type(campo, '7{Enter}')

    expect(
      await screen.findByText('Os PV temporários absorveram 3 do dano.', { selector: '[role=status]' }),
    ).toBeInTheDocument()
  })

  it('Esc desiste sem salvar', async () => {
    const chamadas = apiFalsa(quando('GET', '/api/rolagens', { corpo: [] }))
    abrir()

    await userEvent.click(screen.getByRole('button', { name: /pontos de vida atuais/i }))
    await userEvent.type(screen.getByLabelText('Pontos de vida atuais'), '{Escape}')

    expect(screen.getByRole('button', { name: /^10 pontos de vida atuais/i })).toBeInTheDocument()
    expect(chamadas.filter((c) => c.metodo === 'POST')).toHaveLength(0)
  })
})
