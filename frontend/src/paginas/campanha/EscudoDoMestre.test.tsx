import { render, screen, within } from '@testing-library/react'
import { MemoryRouter } from 'react-router'
import { afterEach, describe, expect, it, vi } from 'vitest'
import type { Escudo } from '../../api/tipos'
import { apiFalsa, quando } from '../../testes/apiFalsa'
import { EscudoDoMestre } from './EscudoDoMestre'

const GRUPO: Escudo = {
  grupo: [
    {
      membroId: 5, jogador: 'Pedro', personagemId: 1, nome: 'Thorin', classe: 'Guerreiro', codigoDaClasse: 'guerreiro',
      nivel: 1, pvAtual: 5, pvMaximo: 14, pvTemporarios: 0, faixa: 'BAIXO', classeDeArmadura: 10, iniciativa: 0,
      deslocamento: 7.5, percepcaoPassiva: 14, cdDeMagia: null, condicoes: ['Envenenado'],
      semAprovacao: [{ tipo: 'ITEM', nome: 'Anel do Cais', pendente: false }, { tipo: 'RACA', nome: 'Povo do Sal', pendente: true }],
    },
    {
      membroId: 6, jogador: 'Bia', personagemId: 2, nome: 'Elara', classe: 'Mago', codigoDaClasse: 'mago',
      nivel: 1, pvAtual: 7, pvMaximo: 7, pvTemporarios: 0, faixa: 'CHEIO', classeDeArmadura: 12, iniciativa: 2,
      deslocamento: 9, percepcaoPassiva: 11, cdDeMagia: 13, condicoes: [], semAprovacao: [],
    },
  ],
}

const SEM_COMBATE = [
  quando('GET', '/campanhas/3/combate', { corpo: { ativo: false, rodada: 0, turnoAtualId: null, combatentes: [] } }),
  quando('GET', '/campanhas/3/encontros', { corpo: [] }),
]

function abrir() {
  render(
    <MemoryRouter>
      <EscudoDoMestre campanhaId={3} />
    </MemoryRouter>,
  )
}

afterEach(() => vi.unstubAllGlobals())

describe('Escudo do Mestre', () => {
  it('mostra PV, CA, percepção passiva, CD de magia e condições de cada um', async () => {
    apiFalsa(quando('GET', '/campanhas/3/escudo', { corpo: GRUPO }), ...SEM_COMBATE)
    abrir()

    const thorin = (await screen.findByRole('link', { name: 'Thorin' })).closest('tr')!
    expect(within(thorin).getByText('Envenenado')).toBeInTheDocument()
    expect(within(thorin).getByText('14', { selector: 'td' })).toBeInTheDocument()
    expect(within(thorin).getByText('—')).toBeInTheDocument()
    expect(within(thorin).getByText('Não aprovado: Anel do Cais (item), Povo do Sal (raça, pediu)')).toBeInTheDocument()

    const elara = screen.getByRole('link', { name: 'Elara' }).closest('tr')!
    expect(within(elara).getByText('13')).toBeInTheDocument()
    expect(within(elara).getByText('Nenhuma')).toBeInTheDocument()
    expect(within(elara).queryByText(/Não aprovado/)).not.toBeInTheDocument()
  })

  it('o link do personagem abre a ficha em leitura', async () => {
    apiFalsa(quando('GET', '/campanhas/3/escudo', { corpo: GRUPO }), ...SEM_COMBATE)
    abrir()

    expect(await screen.findByRole('link', { name: 'Thorin' })).toHaveAttribute('href', '/campanhas/3/membros/5')
  })

  it('sem personagens, diz o que esperar', async () => {
    apiFalsa(quando('GET', '/campanhas/3/escudo', { corpo: { grupo: [] } }), ...SEM_COMBATE)
    abrir()

    expect(await screen.findByText(/Nenhum jogador escolheu personagem/)).toBeInTheDocument()
  })
})
