import { useState, type FormEvent } from 'react'
import { compendio } from '../../api/fly'
import type { Combatente, Opcao } from '../../api/tipos'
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
  const [magia, setMagia] = useState(c.concentracao ?? '')

  return (
    <div className={estilo.condicionar}>
      <EscolherCondicao nome={c.nome} condicoes={condicoes.dados} dar={dar} />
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

type PropsDaEscolha = { nome: string; condicoes?: Opcao[]; dar: (condicao: string, rodadas: number | null) => void }

/** A condição e por quantas rodadas: igual em todo sistema. */
export function EscolherCondicao({ nome, condicoes, dar }: PropsDaEscolha) {
  const [condicao, setCondicao] = useState('')
  const [rodadas, setRodadas] = useState('')

  function enviar(evento: FormEvent) {
    evento.preventDefault()
    dar(condicao, rodadas === '' ? null : Number(rodadas))
    setCondicao('')
    setRodadas('')
  }

  return (
    <>
      <form className={estilo.emLinha} onSubmit={enviar} aria-label={`Condição em ${nome}`}>
        <label className="ds-campo">
          <span>Condição</span>
          <select value={condicao} required onChange={(e) => setCondicao(e.target.value)}>
            <option value="">Escolha</option>
            {condicoes?.map((o) => (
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
      <p className="ds-rotulo">Com prazo, a conta desce no fim de cada turno de {nome}. 1 minuto são 10 rodadas.</p>
    </>
  )
}
