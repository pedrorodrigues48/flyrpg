import type { PropsDaCarta } from '../sistemas'
import { ENVELOPE, LACRE } from './desenhos'
import estilo from './Envelope.module.css'

/** O handout fechado: um envelope pardo com lacre de cera. */
export function Envelope({ titulo, aoAbrir }: PropsDaCarta) {
  return (
    <button type="button" className={estilo.carta} aria-label={`Abrir ${titulo}`} onClick={aoAbrir}>
      <svg className={estilo.envelope} viewBox="0 62 512 388" aria-hidden="true">
        <path className={estilo.papel} d={ENVELOPE} />
        <circle className={estilo.fundoDoLacre} cx="256" cy="253" r="46" />
        <path className={estilo.lacre} transform="translate(189 186) scale(.262)" d={LACRE} />
      </svg>
      <span className={estilo.titulo}>{titulo}</span>
      <span className={estilo.dica}>Toque no envelope para abrir</span>
    </button>
  )
}
