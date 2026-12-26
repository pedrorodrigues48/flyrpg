import type { PropsDaCarta } from '../sistemas'
import estilo from './Envelope.module.css'

/** O handout fechado: um envelope pardo, preso com barbante. */
export function Envelope({ titulo, aoAbrir }: PropsDaCarta) {
  return (
    <button type="button" className={estilo.carta} aria-label={`Abrir ${titulo}`} onClick={aoAbrir}>
      <svg className={estilo.envelope} viewBox="0 0 300 180" aria-hidden="true">
        <path className={estilo.papel} d="M3 3H297V177H3Z" />
        <path className={estilo.dobra} d="M3 177L118 92M297 177L182 92" />
        <path className={estilo.aba} d="M3 3H297L262 74H38Z" />
        <path className={estilo.barbante} d="M150 58C139 66 139 86 150 94C161 102 161 112 150 118C139 112 139 102 150 94C161 86 161 66 150 58" />
        <circle className={estilo.botao} cx="150" cy="58" r="10" />
        <circle className={estilo.botao} cx="150" cy="118" r="10" />
        <circle className={estilo.furo} cx="150" cy="58" r="2" />
        <circle className={estilo.furo} cx="150" cy="118" r="2" />
      </svg>
      <span className={estilo.titulo}>{titulo}</span>
      <span className={estilo.dica}>Toque no envelope para abrir</span>
    </button>
  )
}
