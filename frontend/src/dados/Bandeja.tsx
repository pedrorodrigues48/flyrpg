import { useEffect, useRef, useState, type FormEvent, type RefObject } from 'react'
import type { Modo, Rolagem } from '../api/tipos'
import { Erro } from '../componentes/Erro'
import { horario, sinal } from '../util/formato'
import { useAparencia } from '../tema/aparencia'
import { useAtalhos } from '../util/usarAtalhos'
import estilo from './Bandeja.module.css'
import { modoPara, useBandeja } from './contexto'

const DADOS = [4, 6, 8, 10, 12, 20, 100]
/** Quanto tempo o resultado fica boiando no pé da tela quando a bandeja está fora de vista. */
const SEGUNDOS_BOIANDO = 6

const MODOS: { valor: Modo; nome: string }[] = [
  { valor: 'NORMAL', nome: 'Normal' },
  { valor: 'VANTAGEM', nome: 'Vantagem' },
  { valor: 'DESVANTAGEM', nome: 'Desvantagem' },
]

/** 1 é o d4, 2 é o d6... na ordem dos botões. */
const teclaDoDado = (indice: number) => String(indice + 1)

/** A bandeja de dados: rola qualquer expressão e guarda o histórico. */
export function Bandeja() {
  const bandeja = useBandeja()
  const [expressao, setExpressao] = useState('1d20')
  const [descricao, setDescricao] = useState('')
  const resultado = useRef<HTMLOutputElement>(null)
  const resultadoVisivel = useVisivel(resultado)
  // A rolagem que já estava na bandeja quando a tela abriu não precisa boiar.
  const [jaVista, setJaVista] = useState(bandeja.ultima?.id ?? null)
  const { ultima } = bandeja

  useEffect(() => {
    if (!ultima) return
    const tempo = setTimeout(() => setJaVista(ultima.id), SEGUNDOS_BOIANDO * 1000)
    return () => clearTimeout(tempo)
  }, [ultima])

  const rolarDado = (faces: number) => {
    if (!bandeja.ocupado) void bandeja.rolar(`1d${faces}`)
  }
  useAtalhos({
    ...Object.fromEntries(DADOS.map((faces, i) => [teclaDoDado(i), () => rolarDado(faces)])),
    n: () => bandeja.trocarModo('NORMAL'),
    v: () => bandeja.trocarModo('VANTAGEM'),
    d: () => bandeja.trocarModo('DESVANTAGEM'),
  })
  const { atalhos } = useAparencia()

  const boiando = ultima && ultima.id !== jaVista && !resultadoVisivel ? ultima : null

  function enviar(evento: FormEvent) {
    evento.preventDefault()
    void bandeja.rolar(expressao.trim(), descricao.trim() || undefined)
  }

  const modoAplicado = modoPara(expressao, bandeja.modo)

  return (
    <section className={`ds-folha ${estilo.bandeja}`} aria-labelledby="titulo-dados">
      <h2 id="titulo-dados" className={estilo.titulo}>
        Dados
      </h2>

      <fieldset className={estilo.modos}>
        <legend className="so-leitor">Modo do d20</legend>
        {MODOS.map((m) => (
          <label key={m.valor} className={bandeja.modo === m.valor ? estilo.modoAtivo : undefined}>
            <input
              type="radio"
              name="modo"
              value={m.valor}
              checked={bandeja.modo === m.valor}
              onChange={() => bandeja.trocarModo(m.valor)}
            />
            {m.nome}
          </label>
        ))}
      </fieldset>

      <div className={estilo.atalhos} role="group" aria-label="Rolar um dado">
        {DADOS.map((faces, i) => (
          <button
            key={faces}
            type="button"
            className={estilo.atalho}
            disabled={bandeja.ocupado}
            title={atalhos ? `Tecla ${teclaDoDado(i)}` : undefined}
            onClick={() => rolarDado(faces)}
          >
            d{faces}
          </button>
        ))}
      </div>

      <form className={estilo.formulario} onSubmit={enviar}>
        <label className="campo">
          <span>Expressão</span>
          <input
            value={expressao}
            onChange={(e) => setExpressao(e.target.value)}
            placeholder="2d6+3"
            autoComplete="off"
            spellCheck={false}
            required
          />
        </label>
        <label className="campo">
          <span>Para quê</span>
          <input value={descricao} onChange={(e) => setDescricao(e.target.value)} placeholder="Ataque com o machado" />
        </label>
        <button className="botao" disabled={bandeja.ocupado}>
          {modoAplicado === 'NORMAL' ? 'Rolar' : `Rolar com ${modoAplicado === 'VANTAGEM' ? 'vantagem' : 'desvantagem'}`}
        </button>
      </form>

      <Erro erro={bandeja.erro} />

      <output ref={resultado} className={estilo.resultado} aria-live="polite">
        {ultima ? <Resultado rolagem={ultima} /> : <p className="discreto">Role um dado para começar.</p>}
      </output>

      {boiando && <Boiando rolagem={boiando} />}
      {!boiando && !resultadoVisivel && (
        <a href="#titulo-dados" className={`ds-botao ${estilo.irParaOsDados}`}>
          Dados
        </a>
      )}

      {atalhos && (
        <p className={`discreto ${estilo.teclas}`}>
          Teclado: <kbd>1</kbd> a <kbd>7</kbd> rolam do d4 ao d100; <kbd>N</kbd>, <kbd>V</kbd> e <kbd>D</kbd> trocam para
          normal, vantagem e desvantagem.
        </p>
      )}

      {bandeja.historico.length > 0 && (
        <div>
          <h3 className={estilo.subtitulo}>Últimas rolagens</h3>
          <ol className={estilo.historico}>
            {bandeja.historico.map((r) => (
              <li key={r.id}>
                <span className={`numero ${estilo.totalPequeno} ${r.umNatural ? estilo.falha : ''}`}>{r.total}</span>
                <span className={estilo.oQue}>
                  {r.descricao ?? r.expressao}
                  {r.modo !== 'NORMAL' && <span className="discreto"> ({r.modo === 'VANTAGEM' ? 'vantagem' : 'desvantagem'})</span>}
                </span>
                <time className="discreto" dateTime={r.criadoEm}>
                  {horario(r.criadoEm)}
                </time>
              </li>
            ))}
          </ol>
        </div>
      )}
    </section>
  )
}

/** Diz se o elemento está na tela. Sem IntersectionObserver (nos testes), conta como visível. */
function useVisivel(ref: RefObject<HTMLElement | null>): boolean {
  const [visivel, setVisivel] = useState(true)
  useEffect(() => {
    const elemento = ref.current
    if (!elemento || typeof IntersectionObserver === 'undefined') return
    const observador = new IntersectionObserver(([entrada]) => setVisivel(entrada?.isIntersecting ?? true), {
      threshold: 0.5,
    })
    observador.observe(elemento)
    return () => observador.disconnect()
  }, [ref])
  return visivel
}

/**
 * No celular a bandeja fica no fim da página: quem rola uma perícia lá em cima
 * vê o resultado aqui, no pé da tela. O leitor de tela já ouve pelo resultado da bandeja.
 */
function Boiando({ rolagem }: { rolagem: Rolagem }) {
  return (
    <div key={rolagem.id} className={`ds-folha ${estilo.boiando} ${estilo.assentar}`} aria-hidden="true">
      <span className={`numero ${estilo.totalBoiando} ${rolagem.umNatural ? estilo.falha : ''}`}>{rolagem.total}</span>
      <span>
        <strong>{rolagem.descricao ?? rolagem.expressao}</strong>
        <span className="discreto">
          {' '}
          {rolagem.vinteNatural ? '20 natural, ' : rolagem.umNatural ? '1 natural, ' : ''}
          {rolagem.expressao}
        </span>
      </span>
    </div>
  )
}

function Resultado({ rolagem }: { rolagem: Rolagem }) {
  const classeDoTotal = [
    'numero',
    estilo.total,
    rolagem.vinteNatural ? estilo.critico : '',
    rolagem.umNatural ? estilo.falha : '',
  ].join(' ')
  return (
    <div key={rolagem.id} className={estilo.assentar}>
      <p className={estilo.linhaDoTotal}>
        <span className={classeDoTotal}>{rolagem.total}</span>
        {rolagem.vinteNatural && <span className={estilo.selo}>20 natural</span>}
        {rolagem.umNatural && <span className={`${estilo.selo} ${estilo.falha}`}>1 natural</span>}
      </p>
      <p className={estilo.legenda}>{rolagem.descricao ?? rolagem.expressao}</p>
      <p className={estilo.conta}>
        {rolagem.dados.map((d, i) => (
          <span
            key={i}
            className={`${estilo.dado} ${d.descartado ? estilo.descartado : ''}`}
            title={`d${d.faces}${d.descartado ? ', descartado' : ''}`}
          >
            {d.sinal < 0 ? '−' : ''}
            {d.valor}
          </span>
        ))}
        {rolagem.bonus !== 0 && <span className={estilo.bonus}>{sinal(rolagem.bonus)}</span>}
        <span className="discreto">{rolagem.expressao}</span>
      </p>
    </div>
  )
}
