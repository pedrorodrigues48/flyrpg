import type { PropsDaCarta } from '../sistemas'
import foto from './envelope.webp'
import estilo from './Envelope.module.css'

/** O handout fechado: a foto de um envelope de verdade, sem mudar nada nela. */
export function Envelope({ titulo, aoAbrir }: PropsDaCarta) {
  return (
    <button type="button" className={estilo.carta} aria-label={`Abrir ${titulo}`} onClick={aoAbrir}>
      <img className={estilo.envelope} src={foto} width="992" height="608" alt="" />
      <span className={estilo.titulo}>{titulo}</span>
      <span className={estilo.dica}>Toque no envelope para abrir</span>
    </button>
  )
}
