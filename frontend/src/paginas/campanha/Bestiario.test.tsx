import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter, Route, Routes } from 'react-router'
import { afterEach, describe, expect, it, vi } from 'vitest'
import type { Campanha, Monstro } from '../../api/tipos'
import { apiFalsa, quando } from '../../testes/apiFalsa'
import { Bestiario } from './Bestiario'

const ATRIBUTOS = { forca: 8, destreza: 14, constituicao: 10, inteligencia: 10, sabedoria: 8, carisma: 8 }

const GOBLIN: Monstro = {
  codigo: 'goblin', id: null, proprio: false, origem: 'SRD', nome: 'Goblin', tamanho: 'Pequeno', tipo: 'Humanoide (goblinoide)',
  alinhamento: 'Neutro e mau', classeDeArmadura: 15, pv: 7, dadosDeVida: '2d6', deslocamento: 30,
  atributos: ATRIBUTOS, nd: '1/4', xp: 50, acoes: 'Cimitarra. +4, 1d6+2.', fonte: 'SRD 5.1',
  armadura: 'couro, escudo', voo: null, salvaguardas: {}, pericias: { FURTIVIDADE: 6 }, condicoesImunes: ['CEGO'],
  defesas: [{ tipo: 'RESISTENTE', danos: ['CORTANTE'], quando: 'SO_NAO_MAGICO' }], sentidos: 'Visão no escuro 18 m', percepcaoPassiva: 9,
  habilidades: [{
    nome: 'Cimitarra', onde: 'ACAO', uso: null, descricao: 'Ataque corpo a corpo.', ataque: 4, salvaguarda: null,
    danos: [{ dados: '1d6+2', tipo: 'CORTANTE', quando: 'SEMPRE' }],
  }],
}
const CARNICAL: Monstro = { ...GOBLIN, codigo: 'ghoul', nome: 'Carniçal', tipo: 'Morto-vivo', nd: '1', xp: 200 }
const MEU: Monstro = { ...GOBLIN, codigo: null, id: 9, proprio: true, origem: 'MEU', nome: 'Goblin Chefe', nd: '1', xp: 200, fonte: '' }

const CAMPANHA = {
  id: 3, nome: 'Mina', descricao: '', sistema: 'DND_5E', meuPapel: 'MESTRE', codigoDeConvite: 'X', membros: [],
} as Campanha

function abrir(proprios: Monstro[] = []) {
  const chamadas = apiFalsa(
    quando('GET', '/campanhas/3/monstros', { corpo: proprios }),
    quando('GET', '/campanhas/3', { corpo: CAMPANHA }),
    quando('GET', '/compendio/monstros', { corpo: [GOBLIN, CARNICAL] }),
    quando('POST', '/campanhas/3/monstros', { status: 201, corpo: MEU }),
  )
  render(
    <MemoryRouter initialEntries={['/campanhas/3/bestiario']}>
      <Routes>
        <Route path="/campanhas/:id/bestiario" element={<Bestiario />} />
      </Routes>
    </MemoryRouter>,
  )
  return chamadas
}

afterEach(() => vi.unstubAllGlobals())

describe('bestiário', () => {
  it('busca sem ligar para acento nem maiúscula', async () => {
    abrir()
    await screen.findByRole('button', { name: /Goblin/ })

    await userEvent.type(screen.getByLabelText('Buscar'), 'carnical')

    expect(screen.getByRole('button', { name: /Carniçal/ })).toBeInTheDocument()
    expect(screen.queryByRole('button', { name: /Goblin/ })).not.toBeInTheDocument()
  })

  it('mostra a ficha do monstro escolhido, com o deslocamento em metros', async () => {
    abrir()

    await userEvent.click(await screen.findByRole('button', { name: /Goblin/ }))

    const ficha = screen.getByRole('region', { name: 'Goblin' })
    expect(within(ficha).getByText('9 m')).toBeInTheDocument()
    expect(within(ficha).getByText('Furtividade +6')).toBeInTheDocument()
    expect(within(ficha).getByText('cortante (só de golpes não mágicos)')).toBeInTheDocument()
    expect(within(ficha).getByRole('region', { name: 'Ações' })).toHaveTextContent('Cimitarra. Ataque corpo a corpo.')
    // No bestiário é só leitura: rolar é no combate
    expect(within(ficha).queryByRole('button', { name: /Rolar/ })).not.toBeInTheDocument()
    expect(within(ficha).getByText(/50 XP/)).toBeInTheDocument()
    expect(within(ficha).queryByRole('button', { name: 'Editar' })).not.toBeInTheDocument()
  })

  it('só os monstros próprios têm Editar e Apagar', async () => {
    abrir([MEU])

    await userEvent.click(await screen.findByRole('button', { name: /Goblin Chefe/ }))

    expect(screen.getByRole('button', { name: 'Editar' })).toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Apagar' })).toBeInTheDocument()
  })

  it('duplicar um monstro do SRD abre o formulário já preenchido, sem perder as ações', async () => {
    const chamadas = abrir()

    await userEvent.click(await screen.findByRole('button', { name: /Goblin/ }))
    await userEvent.click(screen.getByRole('button', { name: 'Duplicar' }))
    expect(screen.getByLabelText('Nome')).toHaveValue('Goblin (cópia)')
    await userEvent.click(screen.getByRole('button', { name: 'Salvar monstro' }))

    const envio = chamadas.find((c) => c.metodo === 'POST')?.corpo as { nome: string; pv: number; nd: string }
    expect(envio).toMatchObject({ nome: 'Goblin (cópia)', pv: 7, nd: '1/4', destreza: 14, deslocamento: 30, fonte: '' })
    expect(envio).toMatchObject({
      acoes: 'Cimitarra. +4, 1d6+2.', armadura: 'couro, escudo', habilidades: GOBLIN.habilidades, defesas: GOBLIN.defesas,
      pericias: { FURTIVIDADE: 6 }, condicoesImunes: ['CEGO'], sentidos: 'Visão no escuro 18 m', percepcaoPassiva: 9,
    })
  })

  it('cria um monstro com uma ação que dá para rolar', async () => {
    const chamadas = abrir()
    await userEvent.click(await screen.findByRole('button', { name: 'Criar monstro' }))
    await userEvent.type(screen.getByLabelText('Nome'), 'Sapo de Brasa')
    await userEvent.type(screen.getByLabelText('Tipo'), 'Fera')
    await userEvent.click(screen.getByRole('button', { name: 'Somar traço ou ação' }))
    await userEvent.type(screen.getByLabelText('Nome da ação'), 'Cuspe')
    await userEvent.selectOptions(screen.getByLabelText('Salvaguarda do alvo'), 'DESTREZA')
    await userEvent.click(screen.getByRole('button', { name: 'Somar dano' }))
    await userEvent.type(screen.getByLabelText('Dano'), '2d6')
    await userEvent.selectOptions(screen.getByLabelText('Tipo de dano'), 'FOGO')
    await userEvent.click(screen.getByRole('button', { name: 'Salvar monstro' }))

    const envio = chamadas.find((c) => c.metodo === 'POST')?.corpo as { habilidades: unknown }
    expect(envio.habilidades).toEqual([{
      nome: 'Cuspe', onde: 'ACAO', uso: null, descricao: '', ataque: null,
      salvaguarda: { atributo: 'DESTREZA', cd: 12, aoPassar: 'METADE' },
      danos: [{ dados: '2d6', tipo: 'FOGO', quando: 'SALVAGUARDA' }],
    }])
  })

  it('se a busca não acha nada, oferece criar com o nome digitado', async () => {
    abrir()
    await userEvent.type(await screen.findByLabelText('Buscar'), 'Sapo de Brasa')

    await userEvent.click(screen.getByRole('button', { name: 'Criar "Sapo de Brasa"' }))

    expect(screen.getByLabelText('Nome')).toHaveValue('Sapo de Brasa')
    expect(screen.getByLabelText('Buscar')).toHaveValue('Sapo de Brasa')
  })
})
