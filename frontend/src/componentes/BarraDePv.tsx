import type { FaixaDePv } from '../api/tipos'
import estilo from './BarraDePv.module.css'

/** Sem o número exato, a barra só mostra mais ou menos quanto resta. */
const LARGURAS: Record<FaixaDePv, number> = { CHEIO: 100, BAIXO: 50, CRITICO: 25, CAIDO: 0, MORTO: 0 }

/** Só a barra: quem usa escreve os números, que é o que o leitor de tela lê. */
export function BarraDePv({ faixa, atual, maximo }: { faixa: FaixaDePv; atual: number | null; maximo: number | null }) {
  const cheia = atual === null || maximo === null ? LARGURAS[faixa] : maximo > 0 ? (atual / maximo) * 100 : 0
  return (
    <span className={estilo.barra} data-faixa={faixa} aria-hidden="true">
      <span style={{ width: `${Math.min(100, Math.max(0, cheia))}%` }} />
    </span>
  )
}
