import { useEffect, useRef, useState, type FormEvent } from 'react'
import { rolagens } from '../../api/fly'
import type { Modo, RolagemNaMesa } from '../../api/tipos'
import { Erro } from '../../componentes/Erro'
import { modoPara, useBandeja, useDestinoDaRolagem } from '../../dados/contexto'
import { useAoVivo, useBuscaDeReserva } from '../../mesa/contextoDaMesa'
import { horario, sinal } from '../../util/formato'
import { useCarregar } from '../../util/usarDados'
import folha from './Campanha.module.css'
import estilo from './RolagensDaMesa.module.css'

/** Sem a mesa ao vivo (WebSocket), o histórico é buscado de novo de tempos em tempos. */
const SEGUNDOS_ENTRE_BUSCAS = 5

const MODOS: { valor: Modo; nome: string }[] = [
  { valor: 'NORMAL', nome: 'Normal' },
  { valor: 'VANTAGEM', nome: 'Vantagem' },
  { valor: 'DESVANTAGEM', nome: 'Desvantagem' },
]

/** Rolar na mesa e ver o que todo mundo rolou. */
export function RolagensDaMesa({ campanhaId, souMestre }: { campanhaId: number; souMestre: boolean }) {
  useDestinoDaRolagem(undefined, campanhaId)
  const bandeja = useBandeja()
  const lista = useCarregar(() => rolagens.daMesa(campanhaId), `rolagens-${campanhaId}`)
  const [expressao, setExpressao] = useState('1d20')
  const [descricao, setDescricao] = useState('')
  const [secreta, setSecreta] = useState(false)

  const recarregar = useRef(lista.recarregar)
  useEffect(() => {
    recarregar.current = lista.recarregar
  })
  useBuscaDeReserva(() => recarregar.current(), SEGUNDOS_ENTRE_BUSCAS)
  useAoVivo(['rolagem', 'reconectou'], () => recarregar.current())

  // Quem rolou vê a própria rolagem na hora
  const ultima = bandeja.ultima?.id
  useEffect(() => {
    recarregar.current()
  }, [ultima])

  function rolar(evento: FormEvent) {
    evento.preventDefault()
    void bandeja.rolar(expressao.trim(), descricao.trim() || undefined, secreta)
  }

  return (
    <section className={`ds-folha ${folha.folha}`} aria-labelledby="rolagens">
      <h2 id="rolagens" className="ds-titulo">
        Rolagens da mesa
      </h2>

      <form className={estilo.formulario} onSubmit={rolar}>
        <label className="ds-campo">
          <span>Dados</span>
          <input value={expressao} onChange={(e) => setExpressao(e.target.value)} required spellCheck={false} />
        </label>
        <label className="ds-campo">
          <span>Para quê</span>
          <input value={descricao} onChange={(e) => setDescricao(e.target.value)} maxLength={80} />
        </label>
        <label className="ds-campo">
          <span>Modo do d20</span>
          <select
            value={bandeja.modo}
            onChange={(e) => bandeja.trocarModo(e.target.value as Modo)}
            disabled={modoPara(expressao, 'VANTAGEM') === 'NORMAL'}
          >
            {MODOS.map((m) => (
              <option key={m.valor} value={m.valor}>
                {m.nome}
              </option>
            ))}
          </select>
        </label>
        <button className="ds-botao" disabled={bandeja.ocupado}>
          Rolar na mesa
        </button>
        {souMestre && (
          <label className={estilo.secreta}>
            <input type="checkbox" checked={secreta} onChange={(e) => setSecreta(e.target.checked)} />
            Rolagem secreta (só você vê)
          </label>
        )}
      </form>
      <Erro erro={bandeja.erro ?? lista.erro ?? null} />

      {lista.dados?.length === 0 && <p>Ninguém rolou nada ainda. O que for rolado nas fichas também aparece aqui.</p>}
      {lista.dados && lista.dados.length > 0 && (
        <ol className={estilo.lista} aria-label="Histórico da mesa">
          {lista.dados.map((linha) => (
            <Linha key={linha.rolagem.id} linha={linha} />
          ))}
        </ol>
      )}
    </section>
  )
}

function Linha({ linha: { quem, personagem, secreta, rolagem } }: { linha: RolagemNaMesa }) {
  return (
    <li className={estilo.linha}>
      <span
        className={`ds-numero ${estilo.total} ${rolagem.vinteNatural ? estilo.critico : ''} ${rolagem.umNatural ? estilo.falha : ''}`}
        title={rolagem.vinteNatural ? '20 natural' : rolagem.umNatural ? '1 natural' : undefined}
      >
        {rolagem.total}
      </span>
      <span className={estilo.oQue}>
        <strong>{personagem ?? quem}</strong> · {rolagem.descricao ?? rolagem.expressao}
        <span className={estilo.dados}>
          {rolagem.dados.map((d, i) => (
            <span key={i} className={d.descartado ? estilo.descartado : undefined}>
              {d.sinal < 0 ? '−' : ''}
              {d.valor}
            </span>
          ))}
          {rolagem.bonus !== 0 && <span>{sinal(rolagem.bonus)}</span>}
          <span className="ds-rotulo">{rolagem.expressao}</span>
        </span>
      </span>
      <span className={estilo.lado}>
        {secreta && <span className="ds-etiqueta">Secreta</span>}
        <time className="ds-rotulo" dateTime={rolagem.criadoEm}>
          {horario(rolagem.criadoEm)}
        </time>
      </span>
    </li>
  )
}
