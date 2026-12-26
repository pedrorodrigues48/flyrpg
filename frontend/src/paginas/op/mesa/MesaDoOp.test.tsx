import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter, Route, Routes } from 'react-router'
import { afterEach, describe, expect, it, vi } from 'vitest'
import type { AcaoRolada, AgenteNoEscudo, PresencaRolada } from '../../../api/mesaDoOp'
import type { Ameaca, CatalogoDoOp } from '../../../api/op'
import type { Combate, Combatente, MembroDaCampanha, Rolagem } from '../../../api/tipos'
import { apiFalsa, quando } from '../../../testes/apiFalsa'
import { RastreadorDeIniciativa } from '../../campanha/RastreadorDeIniciativa'
import { DarNex } from './DarNex'
import { EncontrosDoOp } from './EncontrosDoOp'
import { EscudoDoOp } from './EscudoDoOp'

const COISA: Ameaca = {
  codigo: 'c1', nome: 'Vulto do Porão', vd: 40, tamanho: 'MEDIO', tipo: 'CRIATURA', elemento: 'MEDO', defesa: 18, pv: 60, deslocamento: 9,
  atributos: { agilidade: 2, forca: 3, intelecto: 1, presenca: 2, vigor: 3 }, pericias: {}, defesas: [], descricao: null,
  presenca: { dt: 20, dano: '2d6', nexImune: 40 },
  acoes: [
    { nome: 'Espreitar', execucao: null, ataque: null, dano: null, tipoDeDano: null, descricao: 'Some na sombra.' },
    { nome: 'Garra', execucao: 'Padrão', ataque: { dados: 3, bonus: 10, margem: 19, multiplicador: 2, alcance: null }, dano: '2d8+5', tipoDeDano: 'CORTE', descricao: null },
  ],
}
const CATALOGO = {
  danos: [{ codigo: 'CORTE', nome: 'Corte' }, { codigo: 'MENTAL', nome: 'Mental' }], tamanhos: [{ codigo: 'MEDIO', nome: 'Médio' }],
  condicoes: [{ codigo: 'ABALADO', nome: 'Abalado', descricao: '' }], pericias: [], ameacas: [COISA], proprios: [], efeitos: [], classes: [],
} as unknown as CatalogoDoOp

const quem = (id: number, nome: string, mais: Partial<Combatente>): Combatente => ({
  id, nome, tipo: 'PERSONAGEM', personagemId: id, iniciativa: 12, pvAtual: 20, pvMaximo: 20, faixa: 'CHEIO', classeDeArmadura: 15, condicoes: [],
  codigosDasCondicoes: [], rodadasDasCondicoes: [], concentracao: null, meu: false, ...mais,
}) as Combatente
const COMBATE: Combate = {
  ativo: true, rodada: 1, turnoAtualId: 3,
  combatentes: [
    quem(1, 'Rui', { condicoes: ['Morrendo'], codigosDasCondicoes: [null as unknown as string], rodadasDasCondicoes: [null] }),
    quem(2, 'Teresa', {}),
    quem(3, 'Vulto do Porão', { tipo: 'MONSTRO', personagemId: null, temFicha: true, pvAtual: 60, pvMaximo: 60 }),
  ],
}
const rolagem = (total: number) => ({ id: total, expressao: 'x', total, bonus: 0, dados: [{ faces: 20, valor: total, sinal: 1, descartado: false }] }) as unknown as Rolagem

function mesa(...mais: Parameters<typeof apiFalsa>) {
  const chamadas = apiFalsa(
    ...mais,
    quando('GET', '/op/catalogo', { corpo: CATALOGO }),
    quando('GET', '/combatentes/3/ameaca', { corpo: COISA }),
    quando('GET', '/combate/registro', { corpo: [] }),
    quando('GET', '/campanhas/3/combate', { corpo: COMBATE }),
  )
  render(<RastreadorDeIniciativa campanhaId={3} sistema="OP" souMestre />)
  return chamadas
}

afterEach(() => vi.unstubAllGlobals())

describe('o combate do OP', () => {
  it('fala de ameaça e Defesa, e o que vem sozinho não tem botão de tirar', async () => {
    mesa()
    expect(await screen.findByText('Ameaça, Defesa 15')).toBeInTheDocument()
    expect(screen.queryByText(/CA 15|Monstro/)).not.toBeInTheDocument()
    expect(screen.getByText('Morrendo')).toBeInTheDocument()
    expect(screen.queryByRole('button', { name: /Tirar Morrendo/ })).not.toBeInTheDocument()
  })

  it('rola a ação com dados a mais e aplica o dano com o tipo dela', async () => {
    const rolou: AcaoRolada = { combatenteId: 3, nome: 'Garra', teste: rolagem(19), critico: true, dano: rolagem(27), tipoDeDano: 'CORTE' }
    const chamadas = mesa(
      quando('POST', '/combatentes/3/acoes/1/rolar', { corpo: rolou }),
      quando('POST', '/op/campanhas/3/combate/dano', {
        corpo: { combate: COMBATE, alvos: [{ combatenteId: 2, nome: 'Teresa', danos: [{ tipo: 'CORTE', valor: 27, sofrido: 22, naSanidade: false }], pv: 22, sanidade: 0, aviso: 'Morrendo' }] },
      }),
    )
    await userEvent.click(await screen.findByRole('button', { name: 'Ações de Vulto do Porão' }))
    await userEvent.click(await screen.findByRole('button', { name: 'Aumentar Dados a mais no ataque' }))
    // "Espreitar" não tem dado nenhum: não ganha botão
    expect(screen.queryByRole('button', { name: 'Rolar Espreitar' })).not.toBeInTheDocument()
    await userEvent.click(screen.getByRole('button', { name: 'Rolar Garra' }))

    const painel = within(await screen.findByRole('form', { name: 'Resultado de Garra' }))
    expect(chamadas.find((c) => c.url.endsWith('/rolar'))?.corpo).toEqual({ dadosAMais: 1, naVistaDaMesa: false })
    expect(painel.getByText(/Crítico/)).toBeInTheDocument()
    expect(painel.getByLabelText('Dano')).toHaveValue(27)
    await userEvent.click(painel.getByRole('checkbox', { name: /Teresa/ }))
    await userEvent.selectOptions(painel.getByLabelText('Quanto Teresa sofre'), 'METADE')
    await userEvent.click(painel.getByRole('button', { name: 'Aplicar o dano' }))
    expect(await screen.findByRole('list', { name: 'Dano aplicado' })).toHaveTextContent('Teresa perdeu 22 PV: 22 corte (de 27)Morrendo.')
    expect(chamadas.find((c) => c.url.endsWith('/combate/dano'))?.corpo).toEqual({
      alvos: [{ combatenteId: 2, metade: true }], danos: [{ valor: 27, tipo: 'CORTE' }],
    })
  })

  it('o mestre pode aplicar perda de vida, que nenhuma resistência reduz', async () => {
    const chamadas = mesa(
      quando('POST', '/op/campanhas/3/combate/dano', {
        corpo: { combate: COMBATE, alvos: [{ combatenteId: 2, nome: 'Teresa', danos: [{ tipo: 'PERDA_DE_VIDA', valor: 6, sofrido: 6, naSanidade: false }], pv: 6, sanidade: 0, aviso: null }] },
      }),
    )
    await userEvent.click(await screen.findByRole('button', { name: 'Aplicar dano' }))
    const painel = within(await screen.findByRole('form', { name: 'Aplicar dano' }))
    await userEvent.type(painel.getByLabelText('Dano'), '6')
    await userEvent.selectOptions(painel.getByLabelText('Tipo'), 'Perda de vida')
    expect(painel.getByText(/nenhuma resistência reduz/)).toBeInTheDocument()
    await userEvent.click(painel.getByRole('checkbox', { name: /Teresa/ }))
    await userEvent.click(painel.getByRole('button', { name: 'Aplicar o dano' }))
    expect(await screen.findByRole('list', { name: 'Dano aplicado' })).toHaveTextContent('6 perda de vida')
    expect(chamadas.find((c) => c.url.endsWith('/combate/dano'))?.corpo).toMatchObject({ danos: [{ valor: 6, tipo: 'PERDA_DE_VIDA' }] })
  })

  it('o susto já marca só quem não passou, com dano mental', async () => {
    const susto: PresencaRolada = {
      combatenteId: 3, nome: 'Vulto do Porão', dt: 20, dano: rolagem(9),
      grupo: [{ combatenteId: 1, nome: 'Rui', imune: false, vontade: rolagem(8), passou: false }, { combatenteId: 2, nome: 'Teresa', imune: false, vontade: rolagem(20), passou: true }],
    }
    mesa(quando('POST', '/combatentes/3/presenca', { corpo: susto }))
    await userEvent.click(await screen.findByRole('button', { name: 'Ações de Vulto do Porão' }))
    await userEvent.click(await screen.findByRole('button', { name: 'Rolar o susto de quem vê' }))
    const painel = within(await screen.findByRole('form', { name: 'Resultado de Ver Vulto do Porão' }))
    expect(painel.getByRole('checkbox', { name: /Rui/ })).toBeChecked()
    expect(painel.getByRole('checkbox', { name: /Teresa/ })).not.toBeChecked()
    expect(await painel.findByRole('option', { name: 'Mental', selected: true })).toBeInTheDocument()
    expect(painel.getByText(/sai da Sanidade/)).toBeInTheDocument()
  })

  it('quem joga rola a iniciativa com dados a mais, sem vantagem', async () => {
    const chamadas = apiFalsa(
      quando('POST', '/combate/minha-iniciativa', { corpo: COMBATE }),
      quando('GET', '/combate/registro', { corpo: [] }),
      quando('GET', '/campanhas/3/combate', { corpo: { ...COMBATE, combatentes: [quem(1, 'Rui', { meu: true, iniciativa: null })] } }),
    )
    render(<RastreadorDeIniciativa campanhaId={3} sistema="OP" souMestre={false} />)
    await userEvent.click(await screen.findByRole('button', { name: 'Aumentar Dados a mais' }))
    expect(screen.queryByText('Vantagem')).not.toBeInTheDocument()
    await userEvent.click(screen.getByRole('button', { name: 'Rolar iniciativa' }))
    expect(chamadas.find((c) => c.metodo === 'POST')?.corpo).toEqual({ dadosAMais: 1 })
  })
})

const RUI: AgenteNoEscudo = {
  membroId: 5, jogador: 'Pedro', personagemId: 1, nome: 'Rui', classe: 'Combatente', codigoDaClasse: 'COMBATENTE', nex: 5, nexLiberadoAte: 10, pv: 4, pvMaximo: 22,
  pvTemporarios: 0, faixa: 'CRITICO', sanidade: 9, sanidadeMaxima: 12, pe: 2, peMaximo: 3, limiteDePe: 1, defesa: 14, esquiva: 19, bloqueio: null,
  iniciativa: { dados: 2, ficaOMenor: false, bonus: 5 }, percepcao: { dados: 1, ficaOMenor: false, bonus: 0 }, vontade: { dados: 2, ficaOMenor: true, bonus: 0 },
  deslocamento: 9, prestigio: 20, patente: 'Operador', condicoes: ['Abalado'], semAprovacao: [{ tipo: 'RITUAL', nome: 'Véu', pendente: true }],
}

describe('o mestre do OP', () => {
  it('vê PV, Sanidade, Esforço e Defesa no escudo, e o que falta escolher', async () => {
    apiFalsa(quando('GET', '/op/campanhas/3/escudo', { corpo: [RUI] }))
    render(<EscudoDoOp campanhaId={3} />, { wrapper: MemoryRouter })
    const linha = (await screen.findByRole('link', { name: 'Rui' })).closest('li')!
    for (const texto of ['4 / 22', '9 / 12', '2 / 3', '14', '2d20+5', 'esquiva 19', 'Pode subir até 10% na ficha', 'Não aprovado: Véu (ritual, pediu)']) {
      expect(linha).toHaveTextContent(texto)
    }
    expect(linha).not.toHaveTextContent('bloqueio')
  })

  it('dá NEX e prestígio só a quem ficou marcado', async () => {
    const chamadas = apiFalsa(quando('POST', '/op/campanhas/3/recompensas', { corpo: [RUI, { ...RUI, membroId: 6, nome: 'Teresa' }] }))
    const jogador = (id: number, nome: string) => ({ id, nome: 'Alguém', papel: 'JOGADOR', souEu: false, personagem: { id, nome, nivel: 5 } }) as MembroDaCampanha
    render(<DarNex campanhaId={3} jogadores={[jogador(5, 'Rui'), jogador(6, 'Teresa')]} aoDar={() => undefined} />)
    await userEvent.click(screen.getByRole('checkbox', { name: /Teresa/ }))
    await userEvent.click(screen.getByRole('button', { name: 'Dar ao grupo' }))
    expect(await screen.findByText('Rui: pode subir até 10% na ficha; prestígio 20, operador')).toBeInTheDocument()
    expect(screen.queryByText(/^Teresa:/)).not.toBeInTheDocument()
    expect(chamadas[0]!.corpo).toEqual({ membros: [5], passos: 1, prestigio: 0 })
  })

  it('monta o encontro com as ameaças da campanha, sem falar de XP', async () => {
    const chamadas = apiFalsa(
      quando('GET', '/op/catalogo', { corpo: CATALOGO }),
      quando('GET', '/op/campanhas/3/ameacas', { corpo: [{ id: 9, codigo: 'c1', nome: COISA.nome, origem: 'MEU', fonte: '', dados: COISA }] }),
      quando('POST', '/campanhas/3/encontros', { status: 201, corpo: { id: 1, nome: 'Porão', criaturas: [], xpTotal: 0, avaliacao: null } }),
      quando('GET', '/campanhas/3/encontros', { corpo: [{ id: 2, nome: 'Rua', criaturas: [{ codigo: null, monstroId: 9, nome: COISA.nome, nd: '40', xp: 0, quantidade: 2 }], xpTotal: 0, avaliacao: null }] }),
    )
    render(
      <MemoryRouter initialEntries={['/campanhas/3/encontros']}>
        <Routes>
          <Route path="/campanhas/:id/encontros" element={<EncontrosDoOp />} />
        </Routes>
      </MemoryRouter>,
    )
    await userEvent.click(await screen.findByRole('button', { name: /Vulto do Porão/ }))
    await userEvent.click(screen.getByRole('button', { name: 'Mais um Vulto do Porão' }))
    await userEvent.type(screen.getByLabelText('Nome do encontro'), 'Porão')
    await userEvent.click(screen.getByRole('button', { name: 'Salvar encontro' }))
    expect(chamadas.find((c) => c.metodo === 'POST')?.corpo).toEqual({ nome: 'Porão', criaturas: [{ codigo: null, monstroId: 9, quantidade: 2 }] })
    expect(screen.queryByText(/XP|Dificuldade/)).not.toBeInTheDocument()
  })
})
