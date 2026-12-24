import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { useState } from 'react'
import { MemoryRouter, Outlet, Route, Routes } from 'react-router'
import { afterEach, describe, expect, it, vi } from 'vitest'
import type { Caracteristicas as Dados, Conteudo, ContadorDeUso, DadosDeSubclasse, OpcoesDaCaracteristica } from '../../api/tipos'
import { apiFalsa, quando } from '../../testes/apiFalsa'
import { Caracteristicas } from './Caracteristicas'
import { UsosNaFicha } from './UsosNaFicha'

const FURIA: ContadorDeUso = {
  chave: 'barbaro/furia', nome: 'Fúria', total: 3, restantes: 2, pontos: false, descanso: 'LONGO', ativavel: true, ativa: false,
}
const DADOS: Dados = {
  classes: [{
    classe: { codigo: 'barbaro', nome: 'Bárbaro' }, nivel: 3, nomeDaSubclasse: 'Caminho Primitivo', subclasseNoNivel: 3,
    subclasse: null, escolherSubclasse: true,
    caracteristicas: [
      { chave: 'barbaro/furia', nome: 'Fúria', nivel: 1, descricao: 'Você luta com ferocidade.', daSubclasse: false, contadores: [FURIA], escolha: null },
      {
        chave: 'barbaro/estilo', nome: 'Estilo de Luta', nivel: 2, descricao: 'Escolha um estilo.', daSubclasse: false, contadores: [],
        escolha: { tipo: 'OPCAO', quantas: 1, faltam: 1, escolhidas: [] },
      },
    ],
  }],
  talentos: [],
  daOrigem: [],
  pendencias: ['Escolha o Caminho Primitivo'],
  foraDaConta: [],
}
const comFuria = (novo: Partial<ContadorDeUso>): Dados => {
  const [classe] = DADOS.classes
  const [furia, ...resto] = classe!.caracteristicas
  return { ...DADOS, classes: [{ ...classe!, caracteristicas: [{ ...furia!, contadores: [{ ...FURIA, ...novo }] }, ...resto] }] }
}
const FURIOSO: Conteudo<DadosDeSubclasse> = {
  id: 7, tipo: 'SUBCLASSE', codigo: 'furioso', nome: 'Caminho do Furioso', origem: 'SRD', fonte: 'SRD 5.1', efeitos: [],
  dados: { classe: 'barbaro', descricao: 'A fúria é um fim.', caracteristicas: [], magias: {}, soNaLista: false },
}

function abrir(tela: 'aba' | 'ficha', inicial: Dados, ...rotas: Parameters<typeof apiFalsa>) {
  const chamadas = apiFalsa(...rotas)
  function Pagina() {
    const [dados, trocarCaracteristicas] = useState(inicial)
    return <Outlet context={{ id: 5, caracteristicas: { dados }, trocarCaracteristicas }} />
  }
  render(
    <MemoryRouter>
      <Routes>
        <Route element={<Pagina />}>
          <Route path="/" element={tela === 'aba' ? <Caracteristicas /> : <UsosNaFicha />} />
        </Route>
      </Routes>
    </MemoryRouter>,
  )
  return chamadas
}

const enviado = (chamadas: ReturnType<typeof apiFalsa>, trecho: string) =>
  chamadas.find((c) => c.metodo !== 'GET' && c.url.includes(trecho))?.corpo

afterEach(() => vi.unstubAllGlobals())

describe('usos na ficha', () => {
  it('avisa o que falta escolher e gasta um uso com um clique', async () => {
    const chamadas = abrir('ficha', DADOS, quando('POST', '/caracteristicas/usar', { corpo: comFuria({ restantes: 1, ativa: true }) }))
    expect(screen.getByRole('note')).toHaveTextContent('Escolha o Caminho Primitivo')
    expect(screen.getByRole('link', { name: 'Escolher agora' })).toHaveAttribute('href', '/personagens/5/caracteristicas')

    const furia = screen.getByRole('group', { name: 'Fúria' })
    expect(furia).toHaveTextContent('2 de 3')
    await userEvent.click(within(furia).getByRole('button', { name: 'Usar Fúria' }))
    expect(enviado(chamadas, '/usar')).toEqual({ chave: 'barbaro/furia', quantidade: 1 })
    expect(await within(furia).findByRole('button', { name: 'Encerrar' })).toBeInTheDocument()
    expect(furia).toHaveTextContent('1 de 3')
  })

  it('os pontos perguntam quantos, e sem uso não dá para gastar', async () => {
    const chamadas = abrir('ficha', comFuria({ pontos: true, ativavel: false }), quando('POST', '/usar', { corpo: comFuria({ restantes: 0 }) }))
    const quantos = screen.getByLabelText('Pontos de Fúria')
    await userEvent.clear(quantos)
    await userEvent.type(quantos, '2')
    await userEvent.click(screen.getByRole('button', { name: 'Usar Fúria' }))
    expect(enviado(chamadas, '/usar')).toEqual({ chave: 'barbaro/furia', quantidade: 2 })
    expect(await screen.findByRole('button', { name: 'Usar Fúria' })).toBeDisabled()
  })

  it('o personagem antigo só muda de números quando a pessoa manda', async () => {
    const chamadas = abrir('ficha', { ...DADOS, foraDaConta: ['Defesa sem Armadura'] }, quando('POST', '/caracteristicas/aplicar', { corpo: DADOS }))
    expect(screen.getByText(/Defesa sem Armadura/)).toBeInTheDocument()
    expect(chamadas).toHaveLength(0)
    await userEvent.click(screen.getByRole('button', { name: 'Pôr na conta' }))
    expect(screen.queryByText(/Defesa sem Armadura/)).not.toBeInTheDocument()
  })
})

describe('aba de características', () => {
  it('escolhe uma opção; com uma vaga, marcar outra troca, e o que não dá diz por quê', async () => {
    const opcao = { descricao: '', circulo: null, escolhida: false, motivo: null }
    const opcoes: OpcoesDaCaracteristica = {
      chave: 'barbaro/estilo', nome: 'Estilo de Luta', quantas: 1,
      opcoes: [
        { ...opcao, codigo: 'defesa', nome: 'Defesa' }, { ...opcao, codigo: 'duelo', nome: 'Duelo' },
        { ...opcao, codigo: 'arquearia', nome: 'Arquearia', motivo: 'Já escolhida em outra classe' },
      ],
    }
    const chamadas = abrir('aba', DADOS, quando('GET', '/caracteristicas/opcoes', { corpo: opcoes }), quando('PUT', '/escolhas', { corpo: DADOS }))
    await userEvent.click(screen.getByRole('button', { name: 'Escolher Estilo de Luta' }))
    await userEvent.click(await screen.findByRole('checkbox', { name: 'Defesa' }))
    await userEvent.click(screen.getByRole('checkbox', { name: 'Duelo' }))
    expect(screen.getByRole('checkbox', { name: 'Defesa' })).not.toBeChecked()
    expect(screen.getByRole('checkbox', { name: /Arquearia/ })).toBeDisabled()
    expect(screen.getByText('Já escolhida em outra classe')).toBeInTheDocument()
    await userEvent.click(screen.getByRole('button', { name: 'Salvar escolha' }))
    expect(enviado(chamadas, '/escolhas')).toEqual({ chave: 'barbaro/estilo', opcoes: ['duelo'] })
  })

  it('mostra o que a raça faz, e o uso dela também fica na ficha', async () => {
    const maresia: ContadorDeUso = { ...FURIA, chave: 'raca/proprio-sal', nome: 'Povo do Sal', ativavel: false }
    const dados: Dados = {
      ...DADOS,
      daOrigem: [{ chave: 'raca/proprio-sal', nome: 'Povo do Sal', nivel: 1, descricao: 'Pele que brilha.', daSubclasse: true, contadores: [maresia], escolha: null }],
    }
    abrir('aba', dados)
    const secao = within(screen.getByRole('region', { name: 'Raça e antecedente' }))
    expect(secao.getByText('raça')).toBeInTheDocument()
    expect(secao.getByText('Pele que brilha.')).toBeInTheDocument()
    abrir('ficha', dados)
    expect(screen.getAllByRole('group', { name: 'Povo do Sal' }).length).toBeGreaterThan(0)
  })

  it('escolhe a subclasse, só entre as da classe', async () => {
    const doMago = { ...FURIOSO, id: 8, codigo: 'evocacao', nome: 'Evocação', dados: { ...FURIOSO.dados, classe: 'mago' } }
    const chamadas = abrir('aba', DADOS, quando('GET', '/conteudos', { corpo: [FURIOSO, doMago] }), quando('PUT', '/subclasse', { corpo: DADOS }))
    await userEvent.click(screen.getByRole('button', { name: 'Escolher' }))
    await userEvent.click(await screen.findByRole('button', { name: /^Caminho do Furioso/ }))
    expect(screen.queryByText('Evocação')).not.toBeInTheDocument()
    await userEvent.click(screen.getByRole('button', { name: 'Escolher Caminho do Furioso' }))
    expect(enviado(chamadas, '/subclasse')).toEqual({ subclasse: 'furioso' })
  })

  it('cria uma subclasse da classe em que está, com efeito e usos', async () => {
    const chamadas = abrir('aba', DADOS, quando('GET', '/conteudos', { corpo: [FURIOSO] }), quando('POST', '/conteudos', { status: 201, corpo: FURIOSO }))
    await userEvent.click(screen.getByRole('button', { name: 'Escolher' }))
    await userEvent.type(await screen.findByLabelText(/Buscar/), 'Caminho do Trovão')
    await userEvent.click(screen.getByRole('button', { name: /Criar "?Caminho do Trovão/ }))
    await userEvent.type(screen.getByLabelText('Nome da característica'), 'Trovoada')
    await userEvent.type(screen.getByLabelText('O que faz'), 'Um estrondo.')
    await userEvent.click(screen.getByText('Na ficha: efeitos, usos e dano'))
    await userEvent.click(screen.getByRole('button', { name: 'Somar um efeito' }))
    await userEvent.selectOptions(screen.getByLabelText('Usos'), 'NUMERO')
    await userEvent.selectOptions(screen.getByLabelText('Volta no descanso'), 'CURTO')
    await userEvent.click(screen.getByRole('button', { name: 'Salvar subclasse' }))
    expect(enviado(chamadas, '/conteudos')).toMatchObject({
      nome: 'Caminho do Trovão',
      dados: {
        classe: 'barbaro',
        caracteristicas: [{
          nome: 'Trovoada', nivel: 3, descricao: 'Um estrondo.', usos: { faixas: { 3: 1 }, descanso: 'CURTO', atributo: null },
          efeitos: [{ nivel: 3, efeitos: [{ tipo: 'CA', valor: 1 }] }],
        }],
      },
    })
  })
})
