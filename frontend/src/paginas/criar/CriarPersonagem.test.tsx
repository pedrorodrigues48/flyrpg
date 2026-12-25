import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter, Route, Routes } from 'react-router'
import { afterEach, describe, expect, it, vi } from 'vitest'
import type { Conteudo, DadosDeAntecedente, DadosDeRaca, Previa } from '../../api/tipos'
import { apiFalsa, quando } from '../../testes/apiFalsa'
import { CriarPersonagem } from './CriarPersonagem'

const ANAO: Conteudo<DadosDeRaca> = {
  id: 1, tipo: 'RACA', codigo: 'anao-da-colina', nome: 'Anão da Colina', origem: 'SRD', fonte: 'SRD 5.1', efeitos: [],
  dados: {
    tamanho: 'MEDIO', deslocamento: 25, bonusDeAtributo: { CONSTITUICAO: 2 }, atributosAEscolher: 0, atributosProibidosNaEscolha: [],
    pericias: [], periciasAEscolher: 0, pvExtraPorNivel: 1, semPenalidadeDeArmaduraPesada: true, armas: ['machadinha'], criticoExtra: false,
    descricao: '', usos: null, ativavel: false, ensina: 'Anão, Comum',
  },
}
const SAL: Conteudo<DadosDeRaca> = {
  ...ANAO, id: 9, codigo: 'proprio-povo-do-sal', nome: 'Povo do Sal', origem: 'MEU', fonte: '',
  dados: { ...ANAO.dados, bonusDeAtributo: { FORCA: 2 }, pericias: ['PERCEPCAO'] },
}
const ACOLITO: Conteudo<DadosDeAntecedente> = {
  id: 2, tipo: 'ANTECEDENTE', codigo: 'acolito', nome: 'Acólito', origem: 'SRD', fonte: 'SRD 5.1', efeitos: [],
  dados: { pericias: ['ATLETISMO', 'RELIGIAO'], descricao: '', usos: null, ativavel: false, ensina: '2 idiomas à escolha' },
}
const GUERREIRO = {
  codigo: 'guerreiro', nome: 'Guerreiro', dadoDeVida: 10, salvaguardas: ['FORCA'], periciasAEscolher: 2,
  opcoesDePericia: ['ATLETISMO', 'PERCEPCAO', 'HISTORIA'],
}

const DO_GUERREIRO = {
  equipamento: {
    itens: [{ codigo: 'mochila', quantidade: 1 }], po: 0,
    escolhas: [
      [
        { itens: [{ codigo: 'escudo', quantidade: 1 }], livre: { quantidade: 1, nome: 'uma arma marcial', codigos: ['malho', 'alabarda'] }, seSouberUsar: false },
        { itens: [{ codigo: 'machadinha', quantidade: 2 }], livre: null, seSouberUsar: true },
      ],
    ],
  },
  nomes: { mochila: 'Mochila', escudo: 'Escudo', malho: 'Malho', alabarda: 'Alabarda', machadinha: 'Machadinha' },
}
const DO_ACOLITO = {
  equipamento: {
    itens: [], po: 15,
    escolhas: [[{ itens: [], livre: { quantidade: 1, nome: 'um símbolo sagrado', codigos: ['amuleto'] }, seSouberUsar: false }]],
  },
  nomes: { amuleto: 'Amuleto' },
}

const PREVIA: Previa = {
  bonusDaRaca: { CONSTITUICAO: 2 }, atributos: { FORCA: { valor: 15, modificador: 2, teste: 2 } }, numeros: null, deslocamento: 25,
  salvaguardas: ['FORCA', 'CONSTITUICAO'], pericias: [{ pericia: 'ATLETISMO', valor: 4 }, { pericia: 'RELIGIAO', valor: null }],
  ganhos: ['Estilo de Luta'],
}

function abrir(...rotas: Parameters<typeof apiFalsa>) {
  const chamadas = apiFalsa(
    ...rotas,
    quando('GET', '/conteudos?tipo=RACA', { corpo: [ANAO] }), quando('GET', '/conteudos?tipo=ANTECEDENTE', { corpo: [ACOLITO] }),
    quando('GET', '/equipamento-inicial/guerreiro', { corpo: DO_GUERREIRO }), quando('GET', '/equipamento-inicial/acolito', { corpo: DO_ACOLITO }),
    quando('GET', '/personagens/previa', { corpo: PREVIA }), quando('GET', '/compendio/classes', { corpo: [GUERREIRO] }), quando('GET', '/compendio/idiomas', { corpo: [{ codigo: 'comum', nome: 'Comum' }] }),
    quando('GET', '/compendio/ferramentas', { corpo: [{ codigo: 'lira', nome: 'Lira' }] }),
  )
  render(
    <MemoryRouter initialEntries={['/criar']}>
      <Routes>
        <Route path="/criar" element={<CriarPersonagem />} />
        <Route path="/personagens/:id" element={<p>Ficha aberta</p>} />
      </Routes>
    </MemoryRouter>,
  )
  return chamadas
}
const clicar = async (nome: string | RegExp) => userEvent.click(await screen.findByRole('button', { name: nome }))

afterEach(() => vi.unstubAllGlobals())

describe('criar personagem', () => {
  it('cria a raça no meio do caminho, já escolhida, e chega até o fim', async () => {
    const chamadas = abrir(
      quando('POST', '/conteudos?tipo=RACA', { corpo: SAL }), quando('POST', '/personagens', { corpo: { id: 7 } }),
    )
    await userEvent.type(await screen.findByLabelText('Buscar'), 'Povo do Sal')
    await clicar('Criar "Povo do Sal"')
    await userEvent.type(screen.getByLabelText('Bônus em FOR'), '2')
    await clicar('Salvar raça')
    expect(chamadas.find((c) => c.metodo === 'POST')?.corpo).toMatchObject({
      nome: 'Povo do Sal',
      dados: { tamanho: 'MEDIO', deslocamento: 30, bonusDeAtributo: { FORCA: 2 }, saberes: { idiomas: ['comum'], idiomasAEscolher: 0 } },
    })
    expect(await screen.findByText('Povo do Sal', { selector: 'strong' })).toBeInTheDocument()

    await clicar('Continuar')
    await userEvent.click(screen.getByRole('radio', { name: /Guerreiro/ }))
    await clicar('Continuar')
    await clicar(/^Acólito/)
    await clicar('Continuar')
    const valores = screen.getAllByRole('combobox')
    for (const [i, campo] of valores.entries()) await userEvent.selectOptions(campo, String(i))
    await clicar('Continuar')

    // Só sobrava uma da lista do guerreiro: ele passa a escolher entre todas
    expect(screen.getByText('Percepção, Atletismo, Religião')).toBeInTheDocument()
    await userEvent.click(screen.getByRole('checkbox', { name: /História/ }))
    await userEvent.click(screen.getByRole('checkbox', { name: /Medicina/ }))
    await clicar('Continuar')

    const guerreiro = await screen.findByRole('region', { name: 'Equipamento de Guerreiro' })
    expect(within(guerreiro).getByText('Mochila')).toBeInTheDocument()
    expect(within(guerreiro).getByRole('radio', { name: '2 × Machadinha (se souber usar)' })).toBeInTheDocument()
    await userEvent.click(within(guerreiro).getByRole('radio', { name: 'Uma arma marcial + Escudo' }))
    await userEvent.selectOptions(within(guerreiro).getByLabelText('Qual'), 'Malho')
    expect(screen.getByRole('button', { name: 'Continuar' })).toBeDisabled()
    await userEvent.selectOptions(within(await screen.findByRole('region', { name: 'Equipamento de Acólito' })).getByLabelText('Qual'), 'Amuleto')
    await clicar('Continuar')
    await userEvent.type(screen.getByLabelText('Nome do personagem'), 'Marina')
    await clicar('Criar personagem')

    expect(await screen.findByText('Ficha aberta')).toBeInTheDocument()
    expect(chamadas.findLast((c) => c.metodo === 'POST')?.corpo).toMatchObject({
      raca: 'proprio-povo-do-sal', antecedente: 'acolito', periciasDaClasse: ['HISTORIA', 'MEDICINA'],
      equipamento: { classe: [{ opcao: 0, livres: ['malho'] }], antecedente: [{ opcao: 0, livres: ['amuleto'] }] },
    })
  })

  it('ao lado, explica a escolha e mostra a ficha com os números da API', async () => {
    vi.stubGlobal('matchMedia', () => ({ matches: true, addEventListener: vi.fn(), removeEventListener: vi.fn() }))
    const chamadas = abrir()
    await clicar(/^Anão da Colina/)
    const painel = screen.getByRole('complementary', { name: 'Sua escolha e a ficha' })
    expect(within(painel).getByText(/resiste a veneno/)).toBeInTheDocument()
    expect(within(painel).getByText('+2 da raça')).toBeInTheDocument()
    expect(within(painel).getByText('Atletismo +4, Religião')).toBeInTheDocument()
    expect(within(painel).getAllByText('falta escolher')).toHaveLength(8)

    await clicar('Continuar')
    await userEvent.click(screen.getByRole('radio', { name: /Guerreiro/ }))
    expect(within(painel).getByText(/O mais fácil para começar/)).toBeInTheDocument()
    expect(chamadas.findLast((c) => c.url.includes('previa'))?.url).toContain('raca=anao-da-colina&classe=guerreiro')
  })

  it('duplicar uma raça do SRD leva o que o formulário não pergunta', async () => {
    const chamadas = abrir(quando('POST', '/conteudos?tipo=RACA', { corpo: SAL }))
    await clicar(/^Anão da Colina/)
    expect(screen.getByText('machadinha')).toBeInTheDocument()
    await clicar('Duplicar')
    await clicar('Salvar raça')
    expect(chamadas.find((c) => c.metodo === 'POST')?.corpo).toMatchObject({
      nome: 'Anão da Colina (cópia)', dados: { deslocamento: 25, armas: ['machadinha'], semPenalidadeDeArmaduraPesada: true, pvExtraPorNivel: 1 },
    })
  })
})
