import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter, Route, Routes } from 'react-router'
import { afterEach, describe, expect, it, vi } from 'vitest'
import type { Campanha, Encontro, Monstro } from '../../api/tipos'
import { apiFalsa, quando } from '../../testes/apiFalsa'
import { Encontros } from './Encontros'

const GOBLIN = {
  codigo: 'goblin', id: null, proprio: false, origem: 'SRD', nome: 'Goblin', tamanho: 'Pequeno', tipo: 'Humanoide', alinhamento: '',
  classeDeArmadura: 15, pv: 7, dadosDeVida: '2d6', deslocamento: 30,
  atributos: { forca: 8, destreza: 14, constituicao: 10, inteligencia: 10, sabedoria: 8, carisma: 8 },
  nd: '1/4', xp: 50, acoes: 'x',
} as Monstro
const CAMPANHA = { id: 3, nome: 'Mina', descricao: '', sistema: 'DND_5E', meuPapel: 'MESTRE', codigoDeConvite: 'X', membros: [] } as Campanha

const MEDIDO: Encontro = {
  id: null, nome: '', xpTotal: 100,
  criaturas: [{ codigo: 'goblin', monstroId: null, nome: 'Goblin', nd: '1/4', xp: 50, quantidade: 2 }],
  avaliacao: { xpTotal: 100, orcamento: { baixa: 50, moderada: 75, alta: 100 }, dificuldade: 'ALTA' },
}

function abrir(medido: Encontro = MEDIDO) {
  const chamadas = apiFalsa(
    quando('GET', '/campanhas/3/monstros', { corpo: [] }),
    quando('GET', '/campanhas/3/encontros', { corpo: [] }),
    quando('GET', '/campanhas/3', { corpo: CAMPANHA }),
    quando('GET', '/compendio/monstros', { corpo: [GOBLIN] }),
    quando('POST', '/campanhas/3/monstros', { status: 201, corpo: { ...GOBLIN, codigo: null, id: 9, proprio: true, origem: 'MEU', nome: 'Sapo' } }),
    quando('POST', '/campanhas/3/encontros/avaliar', { corpo: medido }),
    quando('POST', '/campanhas/3/encontros', { status: 201, corpo: { ...medido, id: 1, nome: 'Emboscada' } }),
  )
  render(
    <MemoryRouter initialEntries={['/campanhas/3/encontros']}>
      <Routes>
        <Route path="/campanhas/:id/encontros" element={<Encontros />} />
      </Routes>
    </MemoryRouter>,
  )
  return chamadas
}

afterEach(() => vi.unstubAllGlobals())

describe('construtor de encontros', () => {
  it('mostra a dificuldade conforme os monstros entram', async () => {
    const chamadas = abrir()
    await userEvent.type(await screen.findByLabelText('Adicionar monstro'), 'gob')
    await userEvent.click(await screen.findByRole('button', { name: /Goblin/ }))
    await userEvent.click(screen.getByRole('button', { name: 'Mais um Goblin' }))

    expect(await screen.findByText('Dificuldade: Alta')).toBeInTheDocument()
    const ultima = chamadas.filter((c) => c.metodo === 'POST').at(-1)?.corpo
    expect(ultima).toEqual([{ codigo: 'goblin', monstroId: null, quantidade: 2 }])
  })

  it('criar um monstro que a busca não achou já põe ele no encontro', async () => {
    const chamadas = abrir()
    await userEvent.type(await screen.findByLabelText('Adicionar monstro'), 'Sapo')
    await userEvent.click(screen.getByRole('button', { name: 'Criar "Sapo"' }))
    expect(screen.getByLabelText('Nome')).toHaveValue('Sapo')
    await userEvent.type(screen.getByLabelText('Tipo'), 'Fera')
    await userEvent.click(screen.getByRole('button', { name: 'Salvar monstro' }))

    expect(await screen.findByLabelText('Quantidade de Sapo')).toHaveTextContent('1')
    const medida = chamadas.filter((c) => c.url.endsWith('/avaliar')).at(-1)?.corpo
    expect(medida).toEqual([{ codigo: null, monstroId: 9, quantidade: 1 }])
  })

  it('sem personagens na mesa, avisa que não dá para medir', async () => {
    abrir({ ...MEDIDO, avaliacao: null })
    await userEvent.type(await screen.findByLabelText('Adicionar monstro'), 'gob')
    await userEvent.click(await screen.findByRole('button', { name: /Goblin/ }))

    expect(await screen.findByText(/não dá para medir a dificuldade/)).toBeInTheDocument()
  })

  it('salva o encontro com o nome', async () => {
    const chamadas = abrir()
    await userEvent.type(await screen.findByLabelText('Adicionar monstro'), 'gob')
    await userEvent.click(await screen.findByRole('button', { name: /Goblin/ }))
    await userEvent.type(screen.getByLabelText('Nome do encontro'), 'Emboscada')
    await userEvent.click(screen.getByRole('button', { name: 'Salvar encontro' }))

    const salvo = chamadas.find((c) => c.metodo === 'POST' && (c.corpo as { nome?: string })?.nome)
    expect(salvo?.corpo).toMatchObject({ nome: 'Emboscada' })
  })
})
