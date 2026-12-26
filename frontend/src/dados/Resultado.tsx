import { useState } from 'react'
import type { Rolagem } from '../api/tipos'
import { sinal } from '../util/formato'
import { Dado } from './Dado'
import estilo from './Resultado.module.css'

type Props = {
  rolagem: Rolagem
  /** Uma rolagem de antes de a tela abrir aparece pronta, sem o dado girar de novo. */
  parada?: boolean
}

/** O total, os dados que caíram e o que foi rolado. Cada rolagem nova começa o giro do zero. */
export function Resultado(props: Props) {
  return <Caindo key={props.rolagem.id} {...props} />
}

function Caindo({ rolagem: r, parada }: Props) {
  const [pulou, setPulou] = useState(false)
  const muitos = r.dados.length > 6
  return (
    // O clique só adianta a animação: quem usa teclado ou leitor de tela não perde nada
    <div className={estilo.resultado} data-parado={parada || pulou || undefined} data-natural={r.vinteNatural ? '20' : r.umNatural ? '1' : undefined} onClick={() => setPulou(true)}>
      <p className={estilo.linhaDoTotal}>
        {r.vinteNatural && <span className={estilo.raios} aria-hidden="true" />}
        <span className={`ds-numero ${estilo.total}`}>{r.total}</span>
      </p>
      {r.vinteNatural && <p className={estilo.selo}>20 natural</p>}
      {r.umNatural && <p className={estilo.selo}>1 natural</p>}
      <p className={estilo.legenda}>{r.descricao ?? r.expressao}</p>
      <p className={`${estilo.conta} ${muitos ? estilo.muitos : ''}`}>
        {r.dados.map((d, i) => (
          <span key={i} className={`${estilo.dado} ${d.descartado ? estilo.descartado : ''}`} title={`d${d.faces}${d.descartado ? ', descartado' : ''}`}>
            {d.sinal < 0 && '−'}
            <Dado faces={d.faces} valor={d.valor} rachado={r.umNatural && d.valor === 1 && !d.descartado} className={estilo.forma} />
          </span>
        ))}
        {r.bonus !== 0 && <span className={estilo.bonus}>{sinal(r.bonus)}</span>}
        {r.descricao && <span className={estilo.expressao}>{r.expressao}</span>}
      </p>
    </div>
  )
}
