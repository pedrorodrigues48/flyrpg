import type { Bolsa } from '../../api/tipos'
import { MOEDAS } from '../../util/formato'
import estilo from './Tesouros.module.css'

type Props = { valor: Bolsa; aoMudar: (moedas: Bolsa) => void }

/** Um campo por moeda, da platina ao cobre. */
export function CamposDeMoedas({ valor, aoMudar }: Props) {
  return (
    <div className={estilo.moedas}>
      {MOEDAS.map((m) => (
        <label key={m.codigo} className="ds-campo">
          <span>{m.nome}</span>
          <input
            type="number"
            min={0}
            max={1000000}
            value={valor[m.chave] || ''}
            placeholder="0"
            onChange={(e) => aoMudar({ ...valor, [m.chave]: Math.max(0, Math.floor(Number(e.target.value)) || 0) })}
          />
        </label>
      ))}
    </div>
  )
}
