import { useState, type FormEvent } from 'react'
import { compendio } from '../../api/fly'
import type { Combatente } from '../../api/tipos'
import { useCarregar } from '../../util/usarDados'
import estilo from './RastreadorDeIniciativa.module.css'

type Props = {
  combatente: Combatente
  dar: (condicao: string, rodadas: number | null) => void
  concentrar: (magia: string) => void
}

/** O mestre põe uma condição, com prazo ou não, e diz em que magia o monstro se concentra. */
export function CondicaoNoCombate({ combatente: c, dar, concentrar }: Props) {
  const condicoes = useCarregar(compendio.condicoes, 'condicoes')
  const [condicao, setCondicao] = useState('')
  const [rodadas, setRodadas] = useState('')
  const [magia, setMagia] = useState(c.concentracao ?? '')

  function enviar(evento: FormEvent) {
    evento.preventDefault()
    dar(condicao, rodadas === '' ? null : Number(rodadas))
    setCondicao('')
    setRodadas('')
  }

  return (
    <div className={estilo.condicionar}>
      <form className={estilo.emLinha} onSubmit={enviar} aria-label={`Condição em ${c.nome}`}>
        <label className="ds-campo">
          <span>Condição</span>
          <select value={condicao} required onChange={(e) => setCondicao(e.target.value)}>
            <option value="">Escolha</option>
            {condicoes.dados?.map((o) => (
              <option key={o.codigo} value={o.codigo}>
                {o.nome}
              </option>
            ))}
          </select>
        </label>
        <label className={`ds-campo ${estilo.curto}`}>
          <span>Rodadas</span>
          <input type="number" min={1} max={100} value={rodadas} placeholder="sem prazo" onChange={(e) => setRodadas(e.target.value)} />
        </label>
        <button className="ds-botao" disabled={condicao === ''}>
          Pôr
        </button>
      </form>
      <p className="ds-rotulo">Com prazo, a conta desce no fim de cada turno de {c.nome}. 1 minuto são 10 rodadas.</p>
      {c.tipo === 'MONSTRO' && (
        <form
          className={estilo.emLinha}
          aria-label={`Concentração de ${c.nome}`}
          onSubmit={(e) => {
            e.preventDefault()
            concentrar(magia)
          }}
        >
          <label className="ds-campo">
            <span>Concentrado em</span>
            <input value={magia} maxLength={60} placeholder="Nome da magia" onChange={(e) => setMagia(e.target.value)} />
          </label>
          <button className="ds-botao ds-botao--contorno">Marcar</button>
        </form>
      )}
    </div>
  )
}
