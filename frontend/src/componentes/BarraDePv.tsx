import type { FaixaDePv } from '../api/tipos'
import estilo from './BarraDePv.module.css'

/** Só a barra: quem usa escreve os números, que é o que o leitor de tela lê. */
export function BarraDePv({ faixa, atual, maximo }: { faixa: FaixaDePv; atual: number; maximo: number }) {
  const cheia = maximo > 0 ? Math.min(100, (atual / maximo) * 100) : 0
  return (
    <span className={estilo.barra} data-faixa={faixa} aria-hidden="true">
      <span style={{ width: `${cheia}%` }} />
    </span>
  )
}
