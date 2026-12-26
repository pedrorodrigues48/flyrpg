import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter, Route, Routes } from 'react-router'
import { afterEach, describe, expect, it, vi } from 'vitest'
import type { Campanha } from '../../api/tipos'
import { ProvedorDaBandeja } from '../../dados/ProvedorDaBandeja'
import { apiFalsa, quando } from '../../testes/apiFalsa'
import { useTemaDoEndereco } from '../../tema/tema'
import { Campanhas } from './Campanhas'
import { Grupo } from './Grupo'
import { Mesa } from './Mesa'
import { PaginaDaCampanha } from './PaginaDaCampanha'
import { PaginaDoConvite } from './PaginaDoConvite'
import { Preparar } from './Preparar'

const MINA: Campanha = {
  id: 3,
  nome: 'A Mina Perdida',
  descricao: '',
  sistema: 'DND_5E',
  meuPapel: 'MESTRE',
  codigoDeConvite: 'ABCD2345',
  membros: [{ id: 1, nome: 'Ana', papel: 'MESTRE', souEu: true, personagem: null }],
}

function TemaDoEndereco() {
  useTemaDoEndereco()
  return null
}

function abrir(rota: string) {
  render(
    <MemoryRouter initialEntries={[rota]}>
    <ProvedorDaBandeja>
      <TemaDoEndereco />
      <Routes>
        <Route path="/dnd5e/campanhas" element={<Campanhas />} />
        <Route path="/:sistema/campanhas/:id" element={<PaginaDaCampanha />}>
          <Route index element={<Mesa />} />
          <Route path="grupo" element={<Grupo />} />
          <Route path="preparar" element={<Preparar />} />
        </Route>
        <Route path="/convite/:codigo" element={<PaginaDoConvite />} />
      </Routes>
    </ProvedorDaBandeja>
    </MemoryRouter>,
  )
}

afterEach(() => vi.unstubAllGlobals())

const MAPA_VAZIO = { largura: 20, altura: 15, metrosPorCasa: 1.5, fichas: [], foraDoMapa: [], monstrosFora: [], nevoa: false, reveladas: null, imagem: null }

describe('campanhas', () => {
  it('sem campanha nenhuma, a tela diz o que fazer', async () => {
    apiFalsa(quando('GET', '/campanhas', { corpo: [] }))
    abrir('/dnd5e/campanhas')

    expect(await screen.findByText(/ainda não está em nenhuma campanha/)).toBeInTheDocument()
  })

  it('a lista só tem as do sistema em que a pessoa está', async () => {
    const mesa = { meuPapel: 'JOGADOR', mestre: 'Ana', jogadores: 2 }
    apiFalsa(quando('GET', '/campanhas', { corpo: [{ ...mesa, id: 3, nome: 'A Mina', sistema: 'DND_5E' }, { ...mesa, id: 4, nome: 'O Porão', sistema: 'OP' }] }))
    abrir('/dnd5e/campanhas')
    expect(await screen.findByRole('link', { name: /A Mina/ })).toHaveAttribute('href', '/dnd5e/campanhas/3')
    expect(screen.queryByText('O Porão')).not.toBeInTheDocument()
  })

  it('com o endereço de outro sistema, a campanha abre no dela', async () => {
    apiFalsa(quando('GET', '/campanhas/3', { corpo: MINA }))
    abrir('/op/campanhas/3/preparar')
    expect(await screen.findByRole('heading', { name: 'A Mina Perdida' })).toBeInTheDocument()
    expect(screen.getByRole('link', { name: 'Grupo' })).toHaveAttribute('href', '/dnd5e/campanhas/3/grupo')
    expect(document.documentElement).toHaveAttribute('data-theme', 'dnd5e')
  })

  it('criar leva para a campanha nova, no tema do sistema', async () => {
    const chamadas = apiFalsa(
      quando('POST', '/campanhas', { status: 201, corpo: MINA }),
      quando('GET', '/campanhas/3', { corpo: MINA }),
      quando('GET', '/campanhas', { corpo: [] }),
    )
    abrir('/dnd5e/campanhas')

    await userEvent.type(screen.getByLabelText('Nome da campanha'), 'A Mina Perdida')
    await userEvent.click(screen.getByRole('button', { name: 'Criar e ser o mestre' }))

    expect(await screen.findByRole('heading', { name: 'A Mina Perdida' })).toBeInTheDocument()
    expect(document.documentElement).toHaveAttribute('data-theme', 'dnd5e')
    expect(chamadas.find((c) => c.metodo === 'POST')?.corpo).toEqual({ nome: 'A Mina Perdida', descricao: '', sistema: 'DND_5E' })
  })

  it('pelo convite, o jogador escolhe o personagem e entra', async () => {
    const chamadas = apiFalsa(
      quando('GET', '/convites/ABCD2345', {
        corpo: { campanhaId: 3, nome: 'A Mina Perdida', mestre: 'Ana', sistema: 'DND_5E', jaParticipo: false },
      }),
      quando('GET', '/personagens', {
        corpo: [{ id: 7, nome: 'Thorin', classe: { codigo: 'guerreiro', nome: 'Guerreiro' }, nomeDasClasses: 'Guerreiro', classes: [{ codigo: 'guerreiro', nome: 'Guerreiro', nivel: 1 }], nivel: 1 }],
      }),
      quando('POST', '/convites/ABCD2345', { corpo: { ...MINA, meuPapel: 'JOGADOR', codigoDeConvite: null } }),
      quando('GET', '/campanhas/3', { corpo: { ...MINA, meuPapel: 'JOGADOR', codigoDeConvite: null } }),
    )
    abrir('/convite/ABCD2345')

    await userEvent.selectOptions(await screen.findByLabelText('Personagem'), '7')
    await userEvent.click(screen.getByRole('button', { name: 'Entrar na campanha' }))

    expect(await screen.findByRole('heading', { name: 'Quem está na mesa' })).toBeInTheDocument()
    expect(document.documentElement).toHaveAttribute('data-theme', 'dnd5e')
    expect(chamadas.find((c) => c.metodo === 'POST')?.corpo).toEqual({ personagemId: 7 })
    expect(screen.queryByRole('link', { name: 'Preparar' })).not.toBeInTheDocument()
  })

  it('o cartão mostra o PV exato quando a API manda, e só a faixa quando não manda', async () => {
    const thorin = {
      id: 7, nome: 'Thorin', raca: 'Anão da Colina', classe: 'Guerreiro', codigoDaClasse: 'guerreiro', nivel: 1,
      classeDeArmadura: 16, condicoes: ['Envenenado'], temRetrato: false,
      pv: { faixa: 'BAIXO' as const, atual: 5, maximo: 14, temporarios: 0 },
    }
    const elara = {
      ...thorin, id: 8, nome: 'Elara', condicoes: [],
      pv: { faixa: 'CRITICO' as const, atual: null, maximo: null, temporarios: null },
    }
    apiFalsa(
      quando('GET', '/campanhas/3/escudo', { corpo: { grupo: [] } }),
      quando('GET', '/campanhas/3/combate', { corpo: { ativo: false, rodada: 0, turnoAtualId: null, combatentes: [] } }),
      quando('GET', '/campanhas/3/encontros', { corpo: [] }),
      quando('GET', '/campanhas/3/sessoes', { corpo: [] }),
      quando('GET', '/campanhas/3/handouts', { corpo: [] }),
      quando('GET', '/campanhas/3/chat', { corpo: [] }),
      quando('GET', '/campanhas/3/mapa', { corpo: MAPA_VAZIO }),
      quando('GET', '/campanhas/3/agenda', { corpo: { meus: [], celulas: [], totalDeMembros: 1, melhores: [] } }),
      quando('GET', '/campanhas/3/rolagens', { corpo: [] }),
      quando('GET', '/api/rolagens', { corpo: [] }),
      quando('GET', '/campanhas/3', {
        corpo: {
          ...MINA,
          membros: [
            ...MINA.membros,
            { id: 2, nome: 'Pedro', papel: 'JOGADOR', souEu: false, personagem: thorin },
            { id: 3, nome: 'Bia', papel: 'JOGADOR', souEu: false, personagem: elara },
          ],
        },
      }),
    )
    abrir('/dnd5e/campanhas/3/grupo')

    const deThorin = await screen.findByRole('listitem', { name: 'Thorin' })
    expect(deThorin).toHaveTextContent('5 / 14')
    expect(deThorin).toHaveTextContent('16CA')
    expect(deThorin).toHaveTextContent('Envenenado')
    const deElara = screen.getByRole('listitem', { name: 'Elara' })
    expect(deElara).toHaveTextContent('Muito ferido')
    expect(deElara).not.toHaveTextContent('/')
  })

  it('o link do conteúdo diz ao mestre quantos pedidos esperam por ele e quantos foram editados', async () => {
    const pedido = { situacao: 'PENDENTE', mudancas: [] }
    const editado = { situacao: 'APROVADO', mudancas: [{ campo: 'Nome', antes: 'A', depois: 'B' }] }
    apiFalsa(
      quando('GET', '/campanhas/3', { corpo: MINA }),
      quando('GET', '/campanhas/3/conteudos', { corpo: [pedido, pedido, { situacao: 'APROVADO', mudancas: [] }, editado] }),
    )
    abrir('/dnd5e/campanhas/3/preparar')

    expect(await screen.findByRole('link', { name: 'Conteúdo (2 pedidos, 1 editado)' })).toHaveAttribute('href', '/dnd5e/campanhas/3/conteudo')
  })

  it('o mestre rola em segredo na mesa', async () => {
    const chamadas = apiFalsa(
      quando('GET', '/campanhas/3/sessoes', { corpo: [] }),
      quando('GET', '/campanhas/3/handouts', { corpo: [] }),
      quando('GET', '/campanhas/3/chat', { corpo: [] }),
      quando('GET', '/campanhas/3/mapa', { corpo: MAPA_VAZIO }),
      quando('GET', '/campanhas/3/agenda', { corpo: { meus: [], celulas: [], totalDeMembros: 1, melhores: [] } }),
      quando('GET', '/campanhas/3/escudo', { corpo: { grupo: [] } }),
      quando('GET', '/campanhas/3/combate', { corpo: { ativo: false, rodada: 0, turnoAtualId: null, combatentes: [] } }),
      quando('GET', '/campanhas/3/encontros', { corpo: [] }),
      quando('GET', '/campanhas/3/rolagens', { corpo: [] }),
      quando('GET', '/campanhas/3', { corpo: MINA }),
      quando('GET', '/api/rolagens', { corpo: [] }),
      quando('POST', '/api/rolagens', {
        status: 201,
        corpo: {
          id: 1, personagemId: null, descricao: null, expressao: '1d20', modo: 'NORMAL',
          dados: [{ faces: 20, valor: 12, sinal: 1, descartado: false }], bonus: 0, total: 12,
          vinteNatural: false, umNatural: false, criadoEm: '2026-12-21T04:00:00Z',
        },
      }),
    )
    abrir('/dnd5e/campanhas/3')

    await userEvent.click(await screen.findByRole('checkbox', { name: /Rolagem secreta/ }))
    await userEvent.click(screen.getByRole('button', { name: 'Rolar na mesa' }))

    expect(chamadas.find((c) => c.metodo === 'POST')?.corpo).toEqual({
      expressao: '1d20', modo: 'NORMAL', campanhaId: 3, secreta: true,
    })
  })
})
