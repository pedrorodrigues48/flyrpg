import { render, screen, waitFor, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { afterEach, describe, expect, it, vi } from 'vitest'
import type { Combate, HabilidadeRolada, Monstro, PedidoDeDano } from '../../api/tipos'
import { apiFalsa, quando } from '../../testes/apiFalsa'
import { RastreadorDeIniciativa } from './RastreadorDeIniciativa'

const COMBATE: Combate = {
  ativo: true,
  rodada: 2,
  turnoAtualId: 2,
  combatentes: [
    { id: 1, nome: 'Thorin', tipo: 'PERSONAGEM', personagemId: 5, iniciativa: 15, pvAtual: 14, pvMaximo: 14, faixa: 'CHEIO', classeDeArmadura: 10, condicoes: [], codigosDasCondicoes: [], rodadasDasCondicoes: [], concentracao: null, meu: false },
    { id: 2, nome: 'Goblin 1', tipo: 'MONSTRO', personagemId: null, iniciativa: 12, pvAtual: 7, pvMaximo: 7, faixa: 'CHEIO', classeDeArmadura: 15, condicoes: ['Envenenado'], codigosDasCondicoes: ['ENVENENADO'], rodadasDasCondicoes: [3], concentracao: null, meu: false },
  ],
}
const VISTO_PELO_JOGADOR: Combate = {
  ...COMBATE,
  combatentes: [
    COMBATE.combatentes[0]!,
    { ...COMBATE.combatentes[1]!, pvAtual: null, pvMaximo: null, classeDeArmadura: null, faixa: 'BAIXO' },
  ],
}
const SEM_REGISTRO = quando('GET', '/combate/registro', { corpo: [] })
const CONDICOES = quando('GET', '/compendio/condicoes', { corpo: [{ codigo: 'CEGO', nome: 'Cego' }] })

afterEach(() => vi.unstubAllGlobals())

const LOBO = {
  tamanho: 'Médio', tipo: 'Fera', classeDeArmadura: 13, pv: 11, dadosDeVida: '2d8+2', deslocamento: 40, nd: '1/4', xp: 50,
  atributos: { forca: 12, destreza: 15, constituicao: 12, inteligencia: 3, sabedoria: 12, carisma: 6 },
  habilidades: [
    { nome: 'Faro', onde: 'TRACO', uso: null, descricao: 'Fareja bem.', ataque: null, salvaguarda: null, danos: [] },
    {
      nome: 'Mordida', onde: 'ACAO', uso: null, descricao: 'Morde.', ataque: 4,
      salvaguarda: { atributo: 'CONSTITUICAO', cd: 11, aoPassar: 'METADE' },
      danos: [{ dados: '2d4+2', tipo: 'PERFURANTE', quando: 'SEMPRE' }, { dados: '2d6', tipo: 'VENENO', quando: 'SALVAGUARDA' }],
    },
  ],
} as unknown as Monstro
const d20 = (total: number) => ({ id: 1, dados: [{ faces: 20, valor: total - 4, sinal: 1, descartado: false }], total }) as HabilidadeRolada['ataque']
const MORDEU: HabilidadeRolada = {
  combatenteId: 2, nome: 'Mordida', ataque: d20(17), critico: false, errou: false, salvaguarda: LOBO.habilidades![1]!.salvaguarda,
  danos: [
    { tipo: 'PERFURANTE', quando: 'SEMPRE', expressao: '2d4+2', valor: 6, rolagem: null },
    { tipo: 'VENENO', quando: 'SALVAGUARDA', expressao: '2d6', valor: 7, rolagem: null },
  ],
}
const COM_FICHA: Combate = { ...COMBATE, combatentes: [COMBATE.combatentes[0]!, { ...COMBATE.combatentes[1]!, temFicha: true }] }

function comMonstro(rolou: HabilidadeRolada) {
  const chamadas = apiFalsa(
    quando('GET', '/combatentes/2/monstro', { corpo: LOBO }),
    quando('POST', '/combatentes/2/habilidades/1/rolar', { corpo: rolou }),
    quando('POST', '/combate/dano', {
      corpo: {
        combate: COM_FICHA,
        alvos: [{
          combatenteId: 1, nome: 'Thorin', total: 6, salvaguardaDeConcentracao: null, concentracaoEncerrada: null, concentracaoDoMonstro: null,
          danos: [
            { valor: 6, tipo: 'PERFURANTE', sofrido: 6, defesas: [] },
            { valor: 3, tipo: 'VENENO', sofrido: 0, defesas: ['IMUNE'] },
          ],
        }],
      },
    }),
    SEM_REGISTRO,
    quando('GET', '/campanhas/3/combate', { corpo: COM_FICHA }),
    CONDICOES,
  )
  render(<RastreadorDeIniciativa campanhaId={3} souMestre />)
  return chamadas
}
const danoEnviado = (chamadas: { url: string; corpo: unknown }[]) => chamadas.find((c) => c.url.endsWith('/dano'))?.corpo as PedidoDeDano

describe('ações dos monstros no rastreador', () => {
  it('o mestre rola a ação, diz quem passou na salvaguarda e vê a conta', async () => {
    const chamadas = comMonstro(MORDEU)
    await userEvent.click(await screen.findByRole('button', { name: 'Ações de Goblin 1' }))
    // O traço não tem o que rolar
    expect(await screen.findByRole('button', { name: 'Rolar Mordida' })).toBeInTheDocument()
    expect(screen.queryByRole('button', { name: 'Rolar Faro' })).not.toBeInTheDocument()

    await userEvent.selectOptions(screen.getByLabelText('Ataque'), 'VANTAGEM')
    await userEvent.click(screen.getByRole('button', { name: 'Rolar Mordida' }))
    const painel = await screen.findByRole('form', { name: 'Resultado de Mordida' })
    expect(chamadas.find((c) => c.url.endsWith('/rolar'))?.corpo).toEqual({ modo: 'VANTAGEM', naVistaDaMesa: false })
    expect(within(painel).getByText('17')).toBeInTheDocument()
    expect(within(painel).getByRole('button', { name: 'Escolha um alvo' })).toBeDisabled()

    await userEvent.click(within(painel).getByLabelText('Passou: metade'))
    await userEvent.click(within(painel).getByRole('checkbox', { name: /Thorin/ }))
    await userEvent.click(within(painel).getByRole('button', { name: 'Aplicar o dano' }))

    expect(await screen.findByRole('list', { name: 'Dano aplicado' })).toHaveTextContent('Thorin sofreu 6: 6 perfurante + 0 veneno (de 3, imune)')
    expect(danoEnviado(chamadas)).toEqual({
      alvos: [{ combatenteId: 1, metade: false, ajuste: null }],
      danos: [{ valor: 6, tipo: 'PERFURANTE', metade: false }, { valor: 7, tipo: 'VENENO', metade: true }],
      golpe: [], critico: false,
    })
  })

  it('numa explosão, a metade é de cada alvo', async () => {
    const chamadas = comMonstro({ ...MORDEU, nome: 'Sopro', ataque: null, danos: [MORDEU.danos[1]!] })
    await userEvent.click(await screen.findByRole('button', { name: 'Ações de Goblin 1' }))
    await userEvent.click(await screen.findByRole('button', { name: 'Rolar Mordida' }))
    await userEvent.click(await screen.findByRole('checkbox', { name: /Thorin/ }))
    await userEvent.selectOptions(screen.getByLabelText('Quanto Thorin sofre'), 'METADE')
    await userEvent.click(screen.getByRole('button', { name: 'Aplicar o dano' }))

    await waitFor(() => expect(danoEnviado(chamadas).alvos).toEqual([{ combatenteId: 1, metade: true, ajuste: null }]))
    expect(danoEnviado(chamadas).danos).toEqual([{ valor: 7, tipo: 'VENENO', metade: false }])
  })

  it('duas mãos troca o dano de uma', async () => {
    const [perfura] = MORDEU.danos
    comMonstro({ ...MORDEU, danos: [perfura!, { ...perfura!, valor: 9, quando: 'ALTERNATIVA' }] })
    await userEvent.click(await screen.findByRole('button', { name: 'Ações de Goblin 1' }))
    await userEvent.click(await screen.findByRole('button', { name: 'Rolar Mordida' }))

    const sempre = await screen.findByRole('checkbox', { name: 'Sempre' })
    const outro = screen.getByRole('checkbox', { name: 'No lugar do primeiro' })
    expect(outro).not.toBeChecked()
    await userEvent.click(outro)
    expect(outro).toBeChecked()
    expect(sempre).not.toBeChecked()
  })

  it('com 1 natural não há dano para aplicar', async () => {
    comMonstro({ ...MORDEU, ataque: d20(5), errou: true, danos: [] })
    await userEvent.click(await screen.findByRole('button', { name: 'Ações de Goblin 1' }))
    await userEvent.click(await screen.findByRole('button', { name: 'Rolar Mordida' }))

    expect(await screen.findByText(/1 natural: errou/)).toBeInTheDocument()
    expect(screen.queryByRole('button', { name: /alvo|Aplicar o dano/ })).not.toBeInTheDocument()
  })

  it('o mestre também aplica o dano dos jogadores, com o tipo do golpe', async () => {
    const chamadas = comMonstro(MORDEU)
    await userEvent.click(await screen.findByRole('button', { name: 'Aplicar dano' }))
    await userEvent.type(screen.getByLabelText('Dano'), '8')
    await userEvent.selectOptions(screen.getByLabelText('Tipo'), 'CORTANTE')
    await userEvent.click(screen.getByRole('checkbox', { name: /Goblin 1/ }))
    await userEvent.click(screen.getByText('Tipo do golpe e ajustes'))
    await userEvent.click(screen.getByRole('checkbox', { name: 'Arma mágica' }))
    await userEvent.click(screen.getByRole('button', { name: 'Aplicar o dano' }))

    await waitFor(() => expect(danoEnviado(chamadas)).toEqual({
      alvos: [{ combatenteId: 2, metade: false, ajuste: null }],
      danos: [{ valor: 8, tipo: 'CORTANTE', metade: false }],
      golpe: ['MAGICO'], critico: false,
    }))
  })
})

describe('rastreador de iniciativa', () => {
  it('o mestre põe uma condição com prazo, tira outra e desfaz a última ação', async () => {
    const linha = { id: 9, rodada: 2, texto: 'Goblin 1 sofreu 4 (PV 3)', secreta: false, desfazivel: true, criadoEm: '2026-12-24T12:00:00Z' }
    const chamadas = apiFalsa(
      quando('GET', '/combate/registro', { corpo: [linha, { ...linha, id: 8, texto: 'Goblin 1: concentrando em Teia', secreta: true }] }),
      quando('POST', '/combate/desfazer', { corpo: { combate: COMBATE, texto: linha.texto, avisos: ['Thorin mudou a ficha depois disso'] } }),
      quando('PUT', '/combatentes/1/condicoes/CEGO', { corpo: COMBATE }),
      quando('DELETE', '/combatentes/2/condicoes/ENVENENADO', { corpo: COMBATE }),
      quando('GET', '/campanhas/3/combate', { corpo: COMBATE }),
      CONDICOES,
    )
    render(<RastreadorDeIniciativa campanhaId={3} souMestre />)
    // Quem não está na vez abre os botões com um toque
    await userEvent.click(await screen.findByRole('button', { name: 'Opções de Thorin' }))
    await userEvent.click(screen.getByRole('button', { name: 'Condição em Thorin' }))
    const form = within(screen.getByRole('form', { name: 'Condição em Thorin' }))
    await form.findByRole('option', { name: 'Cego' })
    await userEvent.selectOptions(form.getByLabelText('Condição'), 'CEGO')
    await userEvent.type(form.getByLabelText('Rodadas'), '2')
    await userEvent.click(form.getByRole('button', { name: 'Pôr' }))
    expect(chamadas.find((c) => c.metodo === 'PUT')?.corpo).toEqual({ rodadas: 2 })

    const tirar = screen.getByRole('button', { name: 'Tirar Envenenado de Goblin 1' })
    expect(tirar).toHaveTextContent('Envenenado (3)')
    await userEvent.click(tirar)
    expect(chamadas.some((c) => c.metodo === 'DELETE')).toBe(true)

    await userEvent.click(await screen.findByRole('button', { name: 'Desfazer' }))
    expect(await screen.findByText('Thorin mudou a ficha depois disso')).toBeInTheDocument()
    expect(within(screen.getByRole('list', { name: 'Registro do combate' })).getByText(/só você vê/)).toBeInTheDocument()
  })

  it('o jogador rola a própria iniciativa', async () => {
    const semIniciativa = { ...COMBATE, combatentes: [{ ...COMBATE.combatentes[0]!, iniciativa: null, meu: true }, COMBATE.combatentes[1]!] }
    const chamadas = apiFalsa(
      quando('GET', '/combate/registro', { corpo: [] }),
      quando('POST', '/combate/minha-iniciativa', { corpo: COMBATE }),
      quando('GET', '/campanhas/3/combate', { corpo: semIniciativa }),
    )
    render(<RastreadorDeIniciativa campanhaId={3} souMestre={false} />)
    await userEvent.selectOptions(await screen.findByLabelText('Como'), 'VANTAGEM')
    await userEvent.click(screen.getByRole('button', { name: 'Rolar iniciativa' }))
    expect(chamadas.find((c) => c.metodo === 'POST')?.corpo).toEqual({ modo: 'VANTAGEM' })
  })

  it('o mestre vê PV e CA dos monstros e ajusta o PV', async () => {
    const chamadas = apiFalsa(
      SEM_REGISTRO,
      quando('GET', '/campanhas/3/combate', { corpo: COMBATE }),
      quando('PUT', '/campanhas/3/combate/combatentes/2', { corpo: COMBATE }),
      CONDICOES,
    )
    render(<RastreadorDeIniciativa campanhaId={3} souMestre />)

    expect(await screen.findByText('Iniciativa, rodada 2')).toBeInTheDocument()
    expect(screen.getByText(/CA 15/)).toBeInTheDocument()
    await userEvent.click(screen.getByRole('button', { name: '−5' }))

    const envio = chamadas.find((c) => c.metodo === 'PUT')
    expect(envio?.corpo).toEqual({ pvAtual: 2 })
  })

  it('o jogador vê só a faixa do monstro, sem botões', async () => {
    apiFalsa(quando('GET', '/campanhas/3/combate', { corpo: VISTO_PELO_JOGADOR }), SEM_REGISTRO, CONDICOES)
    render(<RastreadorDeIniciativa campanhaId={3} souMestre={false} />)

    expect(await screen.findByText('Ferido')).toBeInTheDocument()
    expect(screen.queryByText(/CA 15/)).not.toBeInTheDocument()
    expect(screen.queryByRole('button')).not.toBeInTheDocument()
  })

  it('marca de quem é a vez', async () => {
    apiFalsa(quando('GET', '/campanhas/3/combate', { corpo: COMBATE }), SEM_REGISTRO, CONDICOES)
    render(<RastreadorDeIniciativa campanhaId={3} souMestre={false} />)

    const itens = await screen.findAllByRole('listitem')
    const daVez = itens.filter((li) => li.getAttribute('aria-current') === 'true')
    expect(daVez).toHaveLength(1)
    expect(daVez[0]).toHaveTextContent('Goblin 1')
  })

  it('sem combate, o jogador não vê nada e o mestre pode começar um', async () => {
    const nenhum = quando('GET', '/campanhas/3/combate', { corpo: { ativo: false, rodada: 0, turnoAtualId: null, combatentes: [] } })
    apiFalsa(nenhum, SEM_REGISTRO)
    const { container } = render(<RastreadorDeIniciativa campanhaId={3} souMestre={false} />)
    await vi.waitFor(() => expect(container).toBeEmptyDOMElement())

    const chamadas = apiFalsa(nenhum, SEM_REGISTRO, quando('GET', '/campanhas/3/encontros', { corpo: [] }), quando('POST', '/campanhas/3/combate', { status: 201, corpo: COMBATE }))
    render(<RastreadorDeIniciativa campanhaId={3} souMestre />)
    await userEvent.click(await screen.findByRole('button', { name: 'Começar combate' }))
    expect(chamadas.find((c) => c.metodo === 'POST')?.corpo).toEqual({ encontroId: null, incluirGrupo: true })
  })
})
