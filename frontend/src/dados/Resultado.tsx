import type { Rolagem } from '../api/tipos'
import { sinal } from '../util/formato'
import estilo from './Resultado.module.css'

/** O total, os dados que caíram e o que foi rolado. */
export function Resultado({ rolagem }: { rolagem: Rolagem }) {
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
