import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter, Outlet, Route, Routes } from 'react-router'
import { afterEach, describe, expect, it, vi } from 'vitest'
import type { Saberes as Dados } from '../../api/tipos'
import { ProvedorDaBandeja } from '../../dados/ProvedorDaBandeja'
import { apiFalsa, quando } from '../../testes/apiFalsa'
import { Saberes } from './Saberes'

const DADOS: Dados = {
  idiomas: [{ codigo: 'comum', nome: 'Comum', de: 'Humano' }, { codigo: 'orc', nome: 'Orc', de: null }],
  idiomasFaltando: 1,
  opcoesDeIdioma: ['comum', 'orc', 'goblin'].map((c) => ({ codigo: c, nome: c[0]!.toUpperCase() + c.slice(1), grupo: null, sugerida: true })),
  ferramentas: [{
    codigo: 'ferramentas-de-ladrao', nome: 'Ferramentas de ladrão', de: 'Ladino', especialista: true,
    testes: { FORCA: 4, DESTREZA: 7, CONSTITUICAO: 4, INTELIGENCIA: 4, SABEDORIA: 4, CARISMA: 4 },
  }],
  ferramentasFaltando: 0,
  opcoesDeFerramenta: [{ codigo: 'lira', nome: 'Lira', grupo: 'Instrumentos musicais', sugerida: false }],
}

function abrir(...rotas: Parameters<typeof apiFalsa>) {
  const chamadas = apiFalsa(...rotas, quando('GET', '/saberes', { corpo: DADOS }), quando('GET', '/rolagens', { corpo: [] }))
  render(
    <ProvedorDaBandeja>
      <MemoryRouter>
        <Routes>
          <Route element={<Outlet context={{ id: 5, ficha: { ficha: { atributos: {}, nivel: 1 } }, caracteristicas: {} }} />}>
            <Route path="/" element={<Saberes />} />
          </Route>
        </Routes>
      </MemoryRouter>
    </ProvedorDaBandeja>,
  )
  return chamadas
}
const mudou = (chamadas: ReturnType<typeof apiFalsa>) => chamadas.filter((c) => c.metodo === 'PUT').map((c) => c.corpo)

afterEach(() => vi.unstubAllGlobals())

describe('idiomas e ferramentas', () => {
  it('só dá para tirar o que a pessoa escolheu', async () => {
    const chamadas = abrir(quando('PUT', '/saberes', { corpo: DADOS }))
    expect(await screen.findByText('Comum', { selector: 'li' })).toBeInTheDocument()
    expect(screen.queryByRole('button', { name: 'Tirar Comum' })).not.toBeInTheDocument()
    await userEvent.click(screen.getByRole('button', { name: 'Tirar Orc' }))
    expect(mudou(chamadas)).toEqual([{ idiomas: [], ferramentas: [] }])
  })

  it('avisa quanto falta e aceita um nome escrito', async () => {
    const chamadas = abrir(quando('PUT', '/saberes', { corpo: DADOS }))
    const escolher = await screen.findByLabelText('Falta escolher 1')
    expect(screen.queryByRole('option', { name: 'Comum' })).not.toBeInTheDocument()
    await userEvent.selectOptions(escolher, 'Outro...')
    await userEvent.type(screen.getByLabelText('Nome'), 'Língua dos Sinais')
    await userEvent.click(screen.getByRole('button', { name: 'Somar' }))
    expect(mudou(chamadas)).toEqual([{ idiomas: ['orc', 'Língua dos Sinais'], ferramentas: [] }])
  })

  it('rola a ferramenta com o atributo escolhido', async () => {
    const chamadas = abrir()
    await userEvent.selectOptions(await screen.findByLabelText('Atributo para Ferramentas de ladrão'), 'INTELIGENCIA')
    await userEvent.click(screen.getByRole('button', { name: 'Rolar Ferramentas de ladrão' }))
    expect(chamadas.find((c) => c.metodo === 'POST')?.corpo).toMatchObject({ expressao: '1d20+4', descricao: 'Ferramentas de ladrão' })
  })
})
