import { useEffect, useRef, useState, type FormEvent, type RefObject } from 'react'
import type { Rolagem } from '../api/tipos'
import { Erro } from '../componentes/Erro'
import { horario } from '../util/formato'
import { useAparencia } from '../tema/aparencia'
import estilo from './Bandeja.module.css'
import { BotoesDeDado } from './BotoesDeDado'
import { modoPara, useBandeja } from './contexto'
import { ModoDoD20 } from './ModoDoD20'
import { CorDoDado } from './CorDoDado'
import { Resultado } from './Resultado'

/** Quanto tempo o resultado fica boiando no pé da tela quando a bandeja está fora de vista. */
const SEGUNDOS_BOIANDO = 6

/** A bandeja de dados: rola qualquer expressão e guarda o histórico. */
export function Bandeja() {
  const bandeja = useBandeja()
  const [expressao, setExpressao] = useState('1d20')
  const [descricao, setDescricao] = useState('')
  const resultado = useRef<HTMLOutputElement>(null)
  const resultadoVisivel = useVisivel(resultado)
  // A rolagem que já estava na bandeja quando a tela abriu não precisa boiar.
  const [noComeco] = useState(bandeja.ultima?.id ?? null)
  const [jaVista, setJaVista] = useState(noComeco)
  const { ultima } = bandeja

  useEffect(() => {
    if (!ultima) return
    const tempo = setTimeout(() => setJaVista(ultima.id), SEGUNDOS_BOIANDO * 1000)
    return () => clearTimeout(tempo)
  }, [ultima])

  const { atalhos } = useAparencia()

  const boiando = ultima && ultima.id !== jaVista && !resultadoVisivel ? ultima : null

  function enviar(evento: FormEvent) {
    evento.preventDefault()
    void bandeja.rolar(expressao.trim(), descricao.trim() || undefined)
  }

  const modoAplicado = modoPara(expressao, bandeja.modo)

  return (
    <section id="bandeja" className={`ds-folha ${estilo.bandeja}`} aria-labelledby="titulo-dados">
      <h2 id="titulo-dados" className="so-leitor">
        Dados
      </h2>

      <output ref={resultado} className={estilo.resultado} aria-live="polite">
        {ultima ? <Resultado rolagem={ultima} parada={ultima.id === noComeco} /> : <p className="discreto">Role um dado para começar.</p>}
      </output>

      <ModoDoD20 />
      <BotoesDeDado />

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

      {boiando && <Boiando rolagem={boiando} />}
      {!boiando && !resultadoVisivel && (
        <a href="#bandeja" className={`ds-botao ${estilo.irParaOsDados}`}>
          Dados
        </a>
      )}

      <CorDoDado />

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
    <div key={rolagem.id} className={`ds-folha ${estilo.boiando}`} aria-hidden="true">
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
