import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it } from 'vitest'
import type { CatalogoDoOp, Ritual, TrilhaDoAgente } from '../../api/op'
import { DetalheDaTrilha, DetalheDoRitual } from './Detalhes'
import { TextoDaRegra } from './TextoDaRegra'

const RITUAL: Ritual = {
  codigo: 'sopro', nome: 'Sopro', elemento: 'ENERGIA', circulo: 1, execucao: 'Padrão', alcance: 'Curto', alvo: null, duracao: 'Cena',
  resistencia: null, dano: null, discente: 2, verdadeiro: null, descricao: '',
}

describe('a descrição que falta', () => {
  it('no que já vem pronto, manda ler no livro e mantém os números', () => {
    render(<DetalheDoRitual ritual={RITUAL} />)
    expect(screen.getByText('Descrição no livro')).toBeInTheDocument()
    expect(screen.getByText('Curto')).toBeInTheDocument()
  })

  it('no que alguém criou, não aparece nada no lugar', () => {
    render(<DetalheDoRitual ritual={{ ...RITUAL, codigo: 'proprio-ritual-vela' }} />)
    expect(screen.queryByText('Descrição no livro')).not.toBeInTheDocument()
  })

  it('a habilidade sem texto continua na trilha', () => {
    const trilha = {
      codigo: 'graduado', nome: 'Graduado', classe: 'OCULTISTA', descricao: '', habilidades: [{ nex: 10, nome: 'Saber', custo: null, descricao: '', efeitos: [] }],
    } satisfies TrilhaDoAgente & { classe: CatalogoDoOp['classes'][number]['codigo'] }
    render(<DetalheDaTrilha trilha={trilha} />)
    expect(screen.getByText('10%: Saber')).toBeInTheDocument()
    expect(screen.getAllByText('Descrição no livro')).toHaveLength(2)
  })
})

describe('o texto comprido numa lista', () => {
  it('começa recolhido e abre com um toque', async () => {
    render(<TextoDaRegra texto={'Uma regra. '.repeat(30)} doSistema recolher />)
    const botao = screen.getByRole('button', { name: 'Ler tudo' })
    expect(botao).toHaveAttribute('aria-expanded', 'false')
    await userEvent.click(botao)
    expect(screen.getByRole('button', { name: 'Recolher' })).toHaveAttribute('aria-expanded', 'true')
  })

  it('o curto aparece inteiro', () => {
    render(<TextoDaRegra texto="Você recebe +2 em Defesa." doSistema recolher />)
    expect(screen.queryByRole('button')).not.toBeInTheDocument()
  })
})
