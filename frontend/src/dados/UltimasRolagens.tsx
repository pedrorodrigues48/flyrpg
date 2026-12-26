import type { Rolagem } from '../api/tipos'
import { horario, nomeDoModo } from '../util/formato'
import estilo from './Bandeja.module.css'

export function UltimasRolagens({ historico }: { historico: Rolagem[] }) {
  if (historico.length === 0) return null
  return (
    <div>
      <h3 className={estilo.subtitulo}>Últimas rolagens</h3>
      <ol className={estilo.historico}>
        {historico.map((r) => (
          <li key={r.id}>
            <span className={`numero ${estilo.totalPequeno} ${r.umNatural ? estilo.falha : ''}`}>{r.total}</span>
            <span className={estilo.oQue}>
              {r.descricao ?? r.expressao}
              {nomeDoModo(r.modo) && <span className="discreto"> ({nomeDoModo(r.modo)})</span>}
            </span>
            <time className="discreto" dateTime={r.criadoEm}>
              {horario(r.criadoEm)}
            </time>
          </li>
        ))}
      </ol>
    </div>
  )
}
