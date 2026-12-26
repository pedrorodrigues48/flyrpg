import { render, screen } from '@testing-library/react'
import { readdirSync, readFileSync } from 'node:fs'
import { afterEach, beforeAll, describe, expect, it } from 'vitest'
import { IconeD20 } from '../componentes/icones/Icones'
import { TEMA_NEUTRO, temaDoEndereco, temaDoSistema, useTema } from './tema'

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
const base = css('estilo/base.css')
const flyrpg = css('styles/temas/flyrpg.css')
const dnd5e = css('styles/temas/dnd5e.css')
const op = css('styles/temas/op.css')

function tokensDefinidos(css: string) {
  return new Set([...css.matchAll(/(--ds-[a-z0-9-]+)\s*:/g)].map((m) => m[1]))
}

describe('temas', () => {
  it('o tema de um sistema só troca tokens que existem no do portal', () => {
    const doPortal = tokensDefinidos(flyrpg)
    for (const tema of [dnd5e, op]) expect([...tokensDefinidos(tema)].filter((t) => !doPortal.has(t))).toEqual([])
  })

  it('todo token que as telas usam existe em todos os temas', () => {
    const comuns = tokensDefinidos(tokens + componentes)
    for (const [arquivo, css] of Object.entries(TODO_CSS)) {
      for (const [, token] of css.matchAll(/var\((--ds-[a-z0-9-]+)/g)) {
        // Os temas de sistema herdam do portal, então basta existir lá
        const existe = comuns.has(token!) || tokensDefinidos(flyrpg).has(token!)
        expect(existe, `${token} (usado em ${arquivo}) não existe`).toBe(true)
      }
    }
  })

  it('os tokens só do OP existem no tema dele, e só as telas dele usam', () => {
    const doOp = new Set([...op.matchAll(/(--op-[a-z0-9-]+)\s*:/g)].map((m) => m[1]))
    for (const [arquivo, css] of Object.entries(TODO_CSS)) {
      for (const [, token] of css.matchAll(/var\((--op-[a-z0-9-]+)/g)) {
        expect(doOp.has(token!), `${token} (usado em ${arquivo}) não existe`).toBe(true)
        expect(arquivo, `${token} fora das telas do OP`).toMatch(/(^|\/)op[/.]/)
      }
    }
  })

  it('nenhuma tela tem cor ou fonte fixa: só os arquivos de tema', () => {
    for (const [arquivo, css] of Object.entries(TODO_CSS)) {
      if (arquivo.startsWith('styles/temas/') || arquivo === 'styles/fontes.css') continue
      expect(css, `cor fixa em ${arquivo}`).not.toMatch(/#[0-9a-f]{3,8}\b|\brgba?\(|\bhsla?\(/i)
      expect(css, `fonte fixa em ${arquivo}`).not.toMatch(/'(Alegreya( Sans)?|Special Elite|IBM Plex Sans|Kalam|Inter|EB Garamond|Georgia|Barlow)'/)
    }
  })

  it('o sistema do personagem escolhe o tema; sem sistema, o neutro', () => {
    expect(temaDoSistema('DND_5E')).toBe('dnd5e')
    expect(temaDoSistema('OP')).toBe('op')
    expect(temaDoSistema(undefined)).toBe(TEMA_NEUTRO)
  })

  it('o endereço diz o tema: o mapa é só do D&D e da tela de entrar', () => {
    expect(['/', '/conta', '/convite/ABCD2345', '/dnd5estranho'].map(temaDoEndereco)).toEqual(Array(4).fill(TEMA_NEUTRO))
    expect(['/dnd5e', '/dnd5e/campanhas/3', '/entrar', '/cadastrar'].map(temaDoEndereco)).toEqual(Array(4).fill('dnd5e'))
    expect(['/op', '/op/personagens/7'].map(temaDoEndereco)).toEqual(['op', 'op'])
  })
})

/** Um sistema que não existe, com cor e letra próprias: prova que um novo entra só com um arquivo de tema. */
const SISTEMA_INVENTADO = `
:root[data-theme='inventado'] {
  --ds-mesa: #101010; --ds-folha: #202020; --ds-tinta: #f0f0f0; --ds-acento: #c04000; --ds-mesa-botao: #c04000;
  --ds-mesa-texto-fraco: #c0c0c0; --ds-fonte-titulo: 'Courier New', monospace; --ds-icone-traco: 3;
}`

describe('trocar o data-theme', () => {
  beforeAll(() => {
    const estilo = document.createElement('style')
    estilo.textContent = [base, tokens, flyrpg, dnd5e, SISTEMA_INVENTADO, componentes].join('\n')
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
    const doPortal = medir()
    document.documentElement.dataset.theme = 'inventado'
    const outro = medir()

    for (const medida of [doPortal, outro]) {
      for (const [nome, valor] of Object.entries(medida)) {
        expect(valor, `${nome} ficou sem valor`).toBeTruthy()
        expect(valor, `${nome} não resolveu a variável`).not.toContain('var(')
      }
    }
    for (const nome of Object.keys(doPortal) as (keyof typeof doPortal)[]) {
      expect(outro[nome], `${nome} não mudou com o tema`).not.toBe(doPortal[nome])
    }
    expect(outro.titulo).toContain('Courier New')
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
