import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { useState } from 'react'
import { MemoryRouter, Outlet, Route, Routes } from 'react-router'
import { afterEach, describe, expect, it, vi } from 'vitest'
import type { Conteudo, DadosDeMagia, MagiaConhecida, Magias as MagiasDoPersonagem, Rolagem, TextoDeMagia } from '../../api/tipos'
import { ProvedorDaBandeja } from '../../dados/ProvedorDaBandeja'
import { apiFalsa, quando } from '../../testes/apiFalsa'
import { Magias } from './Magias'

const TEXTO: TextoDeMagia = {
  circulo: 1, escola: 'EVOCACAO', concentracao: false, ritual: false, tempo: '1 ação', alcance: '18 m', duracao: 'Instantânea',
  componentes: 'V, S', material: null, descricao: 'Cada criatura no cone queima.', emCirculosMaiores: null, ataque: null,
  salvaguarda: null, area: null, rolaDepois: false,
}
const MAOS: MagiaConhecida = {
  ...TEXTO, codigo: 'maos-flamejantes', nome: 'Mãos Flamejantes', salvaguarda: { atributo: 'DESTREZA', aoPassar: 'METADE' },
  formas: [
    { circulo: 1, vezes: 1, rolagens: [{ oQue: 'DANO', dados: '3d6', tipo: 'FOGO' }] },
    { circulo: 2, vezes: 1, rolagens: [{ oQue: 'DANO', dados: '4d6', tipo: 'FOGO' }] },
  ],
}
const NUVEM: MagiaConhecida = {
  ...TEXTO, codigo: 'proprio-nuvem', nome: 'Nuvem de Giz', duracao: 'Concentração, até 1 minuto', concentracao: true,
  formas: [{ circulo: 1, vezes: 1, rolagens: [{ oQue: 'DANO', dados: '1d4', tipo: null }] }],
}
const FICHA: MagiasDoPersonagem = {
  classes: [{ codigo: 'mago', nome: 'Mago' }], pacto: null, circuloMaximo: 2,
  classe: 'mago', atributo: 'INTELIGENCIA', cd: 13, bonusDeAtaque: 5, prepara: true, limiteDeTruques: 3, limiteDeMagias: 6,
  truques: [], magias: [MAOS, NUVEM], sempre: [], semEspaco: [], naLista: [],
  espacos: [{ circulo: 1, maximo: 4, disponiveis: 1 }, { circulo: 2, maximo: 2, disponiveis: 2 }],
  dePacto: false, concentrandoEm: null,
}
const rolagem = (total: number): Rolagem => ({
  id: total, personagemId: 5, descricao: 'Dano: Mãos Flamejantes', expressao: '3d6', modo: 'NORMAL', dados: [], bonus: 0, total,
  vinteNatural: false, umNatural: false, criadoEm: '2026-12-24T12:00:00Z',
})
const ROLADA = {
  codigo: MAOS.codigo, nome: MAOS.nome, cd: 13, salvaguarda: MAOS.salvaguarda,
  golpes: [{ ataque: null, critico: false, valores: [{ oQue: 'DANO', tipo: 'FOGO', rolagem: rolagem(11), total: 11, metade: 5 }] }],
}

function doCompendio(codigo: string, nome: string, mudancas: Partial<DadosDeMagia> = {}): Conteudo<DadosDeMagia> {
  return {
    id: 1, tipo: 'MAGIA', codigo, nome, origem: 'SRD', fonte: 'SRD 5.1', efeitos: [],
    dados: { ...TEXTO, classes: ['mago'], rolagens: [], projeteis: null, ...mudancas },
  }
}

function abrir(...rotas: Parameters<typeof apiFalsa>) {
  return abrirCom(FICHA, ...rotas)
}

const verMagiasDe = vi.fn()

function abrirCom(ficha: MagiasDoPersonagem, ...rotas: Parameters<typeof apiFalsa>) {
  const chamadas = apiFalsa(...rotas, quando('GET', '/rolagens', { corpo: [] }))
  function Pagina() {
    const [dados, trocarMagias] = useState(ficha)
    return <Outlet context={{ id: 5, magias: { dados }, trocarMagias, verMagiasDe, recarregarCaracteristicas: () => {} }} />
  }
  render(
    <MemoryRouter>
      <ProvedorDaBandeja>
        <Routes>
          <Route element={<Pagina />}>
            <Route path="/" element={<Magias />} />
          </Route>
        </Routes>
      </ProvedorDaBandeja>
    </MemoryRouter>,
  )
  return chamadas
}

afterEach(() => vi.unstubAllGlobals())

describe('magias na ficha', () => {
  it('a magia que vem da característica conjura sem espaço, e só assim', async () => {
    const chamadas = abrirCom(
      { ...FICHA, magias: [MAOS], sempre: [NUVEM], semEspaco: [NUVEM.codigo] },
      quando('POST', '/magias/conjuracoes', { corpo: { magias: FICHA, circuloGasto: 0, concentracaoEncerrada: null, rolada: null } }),
    )
    expect(screen.queryByRole('button', { name: 'Conjurar Nuvem de Giz' })).not.toBeInTheDocument()
    await userEvent.click(screen.getByRole('button', { name: 'Conjurar Nuvem de Giz sem gastar espaço' }))
    expect(chamadas.find((c) => c.metodo === 'POST')?.corpo).toMatchObject({ circulo: 0 })
    expect(await screen.findByText('Conjurou Nuvem de Giz sem gastar espaço.')).toBeInTheDocument()
  })

  it('mostra o dano do círculo escolhido, conjura e diz a CD e a metade', async () => {
    const chamadas = abrir(
      quando('POST', '/magias/conjuracoes', { corpo: { magias: FICHA, circuloGasto: 2, concentracaoEncerrada: null, rolada: ROLADA } }),
    )
    expect(screen.getByText('CD 13 de Destreza, metade se passar · 3d6 fogo')).toBeInTheDocument()
    await userEvent.selectOptions(screen.getByLabelText('Círculo para Mãos Flamejantes'), '2')
    expect(screen.getByText(/4d6 fogo/)).toBeInTheDocument()

    await userEvent.click(screen.getByRole('button', { name: 'Conjurar Mãos Flamejantes' }))
    expect(await screen.findByText(/5 se passar/)).toHaveTextContent('Dano 11 fogo (5 se passar)')
    expect(screen.getByText(/O alvo rola Destreza contra CD/)).toHaveTextContent('13')
    expect(chamadas.find((c) => c.metodo === 'POST')?.corpo).toEqual({ magia: 'maos-flamejantes', circulo: 2, ritual: false, modo: 'NORMAL', classe: 'mago', dePacto: false })
  })

  it('só a magia que dura rola de novo, sem conjurar', async () => {
    const chamadas = abrir(quando('POST', '/magias/proprio-nuvem/rolagens', { corpo: { ...ROLADA, codigo: 'proprio-nuvem' } }))
    expect(screen.queryByRole('button', { name: /Rolar Mãos Flamejantes/ })).not.toBeInTheDocument()
    await userEvent.click(screen.getByRole('button', { name: /Rolar Nuvem de Giz de novo/ }))

    expect(await screen.findByText(/5 se passar/)).toBeInTheDocument()
    expect(chamadas.filter((c) => c.metodo === 'POST').map((c) => c.corpo)).toEqual([{ circulo: 1, modo: 'NORMAL', classe: 'mago' }])
  })

  it('bruxo com outra classe escolhe o tipo de espaço', async () => {
    const chamadas = abrirCom(
      { ...FICHA, pacto: { circulo: 2, maximo: 2, disponiveis: 1 } },
      quando('POST', '/magias/conjuracoes', { corpo: { magias: FICHA, circuloGasto: 2, concentracaoEncerrada: null, rolada: null } }),
    )
    await userEvent.selectOptions(screen.getByLabelText('Círculo para Mãos Flamejantes'), '2º de pacto')
    await userEvent.click(screen.getByRole('button', { name: 'Conjurar Mãos Flamejantes' }))
    expect(chamadas.find((c) => c.metodo === 'POST')?.corpo).toMatchObject({ circulo: 2, dePacto: true, classe: 'mago' })
    expect(await screen.findByText(/com um espaço de pacto de 2º círculo/)).toBeInTheDocument()
  })

  it('troca de classe pelos botões do topo', async () => {
    abrirCom({ ...FICHA, classes: [{ codigo: 'mago', nome: 'Mago' }, { codigo: 'bruxo', nome: 'Bruxo' }] })
    expect(screen.getByRole('button', { name: 'Mago' })).toHaveAttribute('aria-pressed', 'true')
    await userEvent.click(screen.getByRole('button', { name: 'Bruxo' }))
    expect(verMagiasDe).toHaveBeenCalledWith('bruxo')
  })

  it('abre a descrição na própria linha', async () => {
    abrir()
    await userEvent.click(screen.getByRole('button', { name: /^Mãos Flamejantes/ }))
    expect(screen.getByText('Cada criatura no cone queima.')).toBeInTheDocument()
  })

  it('escolhe só o que a classe alcança, sem perder a que sumiu do compêndio', async () => {
    const chamadas = abrir(
      quando('GET', '/conteudos?tipo=MAGIA', {
        corpo: [
          doCompendio('maos-flamejantes', 'Mãos Flamejantes'),
          doCompendio('raio-de-gelo', 'Raio de Gelo', { circulo: 0 }),
          doCompendio('desejo', 'Desejo', { circulo: 9 }),
          doCompendio('curar-ferimentos', 'Curar Ferimentos', { classes: ['clerigo'] }),
        ],
      }),
      quando('PUT', '/personagens/5/magias', { corpo: FICHA }),
    )
    await userEvent.click(screen.getByRole('button', { name: 'Mudar a lista' }))
    await userEvent.click(await screen.findByRole('checkbox', { name: 'Raio de Gelo' }))

    expect(screen.getByRole('checkbox', { name: 'Nuvem de Giz' })).toBeChecked()
    expect(screen.queryByRole('checkbox', { name: 'Desejo' })).not.toBeInTheDocument()
    expect(screen.queryByRole('checkbox', { name: 'Curar Ferimentos' })).not.toBeInTheDocument()
    expect(screen.getByText('Truques: 1 de 3')).toBeInTheDocument()

    await userEvent.click(screen.getByRole('button', { name: 'Salvar a lista' }))
    expect(chamadas.find((c) => c.metodo === 'PUT')?.corpo).toEqual({
      truques: ['raio-de-gelo'], magias: ['maos-flamejantes', 'proprio-nuvem'],
    })
  })

  it('cria a magia que a busca não achou e ela já entra marcada', async () => {
    const chamadas = abrir(
      quando('GET', '/conteudos?tipo=MAGIA', { corpo: [doCompendio('proprio-chuva', 'Chuva de Giz')] }),
      quando('POST', '/conteudos', { status: 201, corpo: doCompendio('proprio-chuva', 'Chuva de Giz') }),
    )
    await userEvent.click(screen.getByRole('button', { name: 'Mudar a lista' }))
    await userEvent.type(await screen.findByLabelText('Buscar'), 'Chuva preta')
    await userEvent.click(screen.getByRole('button', { name: 'Criar "Chuva preta"' }))

    const formulario = within(screen.getByRole('form', { name: 'Criar magia' }))
    expect(formulario.getByLabelText('Nome')).toHaveValue('Chuva preta')
    expect(formulario.getByLabelText('Mago')).toBeChecked()
    await userEvent.type(formulario.getByLabelText('O que ela faz'), 'Chove giz.')
    await userEvent.selectOptions(formulario.getByLabelText('O que rola'), 'DANO')
    await userEvent.click(formulario.getByRole('button', { name: 'Salvar magia' }))

    expect(await screen.findByRole('checkbox', { name: 'Chuva de Giz' })).toBeChecked()
    expect(chamadas.find((c) => c.metodo === 'POST')?.corpo).toMatchObject({
      nome: 'Chuva preta',
      dados: { circulo: 1, classes: ['mago'], descricao: 'Chove giz.', rolagens: [{ oQue: 'DANO', dados: '2d6', aCada: 1 }] },
    })
  })
})
