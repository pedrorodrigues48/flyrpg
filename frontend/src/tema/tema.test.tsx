import { render, screen } from '@testing-library/react'
import { readdirSync, readFileSync } from 'node:fs'
import { afterEach, beforeAll, describe, expect, it } from 'vitest'
import { IconeD20 } from '../componentes/icones/Icones'
import { TEMA_NEUTRO, temaDoSistema, useTema, type Tema } from './tema'

/*
  Todo CSS das telas, cru, lido do disco. (Nos testes o Vitest entrega os imports
  de CSS vazios, até com ?raw; por isso a leitura direta.)
  O Vitest roda de dentro de frontend/, então os caminhos são a partir de lá.
*/
const SRC = 'src/'
const TODO_CSS: Record<string, string> = Object.fromEntries(
  readdirSync(SRC, { recursive: true })
    .map((arquivo) => arquivo.replaceAll('\\', '/'))
    .filter((arquivo) => arquivo.endsWith('.css'))
    .map((arquivo) => [arquivo, readFileSync(SRC + arquivo, 'utf8')]),
)
const css = (arquivo: string) => {
  const texto = TODO_CSS[arquivo]
  if (!texto) throw new Error(`Não achei ${arquivo}`)
  return texto
}
const tokens = css('styles/tokens.css')
const componentes = css('styles/componentes.css')
const legado = css('styles/legado.css')
const base = css('estilo/base.css')
const flyrpg = css('styles/temas/flyrpg.css')
const dnd5e = css('styles/temas/dnd5e.css')
const TEMAS: Record<Tema, string> = { flyrpg, dnd5e }

function tokensDefinidos(css: string) {
  return new Set([...css.matchAll(/(--ds-[a-z0-9-]+)\s*:/g)].map((m) => m[1]))
}

describe('temas', () => {
  it('os dois temas definem exatamente os mesmos tokens', () => {
    expect([...tokensDefinidos(dnd5e)].sort()).toEqual([...tokensDefinidos(flyrpg)].sort())
  })

  it('todo token que as telas usam existe em todos os temas', () => {
    const comuns = tokensDefinidos(tokens + componentes)
    for (const [arquivo, css] of Object.entries(TODO_CSS)) {
      for (const [, token] of css.matchAll(/var\((--ds-[a-z0-9-]+)/g)) {
        for (const [tema, cssDoTema] of Object.entries(TEMAS)) {
          const existe = comuns.has(token!) || tokensDefinidos(cssDoTema).has(token!)
          expect(existe, `${token} (usado em ${arquivo}) falta no tema ${tema}`).toBe(true)
        }
      }
    }
  })

  it('nenhuma tela tem cor ou fonte fixa: só os arquivos de tema', () => {
    for (const [arquivo, css] of Object.entries(TODO_CSS)) {
      if (arquivo.startsWith('styles/temas/') || arquivo === 'styles/fontes.css') continue
      expect(css, `cor fixa em ${arquivo}`).not.toMatch(/#[0-9a-f]{3,8}\b|\brgba?\(|\bhsla?\(/i)
      expect(css, `fonte fixa em ${arquivo}`).not.toMatch(/'(Inter|EB Garamond|Georgia|Barlow)'/)
    }
  })

  it('o sistema do personagem escolhe o tema; sem sistema, o neutro', () => {
    expect(temaDoSistema('DND_5E')).toBe('dnd5e')
    expect(temaDoSistema(undefined)).toBe(TEMA_NEUTRO)
  })
})

describe('trocar o data-theme', () => {
  beforeAll(() => {
    const estilo = document.createElement('style')
    estilo.textContent = [tokens, flyrpg, dnd5e, componentes, legado, base].join('\n')
    document.head.appendChild(estilo)
  })

  afterEach(() => {
    document.documentElement.dataset.theme = TEMA_NEUTRO
  })

  function Componentes() {
    return (
      <>
        <button type="button" className="ds-botao">
          Rolar
        </button>
        <p className="discreto">Antigo</p>
        <div className="ds-folha" data-testid="folha">
          <h2 className="ds-titulo">Perícias</h2>
          <span className="ds-etiqueta">Envenenado</span>
          <IconeD20 />
        </div>
      </>
    )
  }

  function medir() {
    const estilo = (el: Element) => getComputedStyle(el)
    const icone = screen.getByTestId('folha').querySelector('svg')!
    return {
      botao: estilo(screen.getByRole('button', { name: 'Rolar' })).backgroundColor,
      antigo: estilo(screen.getByText('Antigo')).color,
      folha: estilo(screen.getByTestId('folha')).backgroundColor,
      tinta: estilo(screen.getByTestId('folha')).color,
      etiqueta: estilo(screen.getByText('Envenenado')).color,
      titulo: estilo(screen.getByRole('heading', { name: 'Perícias' })).fontFamily,
      corpo: estilo(document.body).backgroundColor,
      traco: estilo(icone).strokeWidth,
    }
  }

  it('os componentes mudam de cor e de fonte com o tema, sem ficar sem valor', () => {
    render(<Componentes />)

    document.documentElement.dataset.theme = 'flyrpg'
    const neutro = medir()
    document.documentElement.dataset.theme = 'dnd5e'
    const fantasia = medir()

    for (const medida of [neutro, fantasia]) {
      for (const [nome, valor] of Object.entries(medida)) {
        expect(valor, `${nome} ficou sem valor`).toBeTruthy()
        expect(valor, `${nome} não resolveu a variável`).not.toContain('var(')
      }
    }
    expect(fantasia.botao).not.toBe(neutro.botao)
    expect(fantasia.antigo).not.toBe(neutro.antigo)
    expect(fantasia.folha).not.toBe(neutro.folha)
    expect(fantasia.tinta).not.toBe(neutro.tinta)
    expect(fantasia.etiqueta).not.toBe(neutro.etiqueta)
    expect(fantasia.corpo).not.toBe(neutro.corpo)
    expect(fantasia.titulo).toContain('EB Garamond')
    expect(neutro.titulo).not.toContain('EB Garamond')
  })

  it('a tela liga o tema dela na raiz e devolve o neutro quando sai', () => {
    function TelaDeFantasia() {
      useTema('dnd5e')
      return <p>ficha</p>
    }
    const tela = render(<TelaDeFantasia />)
    expect(document.documentElement).toHaveAttribute('data-theme', 'dnd5e')
    tela.unmount()
    expect(document.documentElement).toHaveAttribute('data-theme', 'flyrpg')
  })
})
