import type { PropsDaCarta } from '../sistemas'
import estilo from './CartaLacrada.module.css'

/** Um envelope de pergaminho com lacre de cera. A cera tem a marca do X, a mesma do mapa. */
export function CartaLacrada({ titulo, aoAbrir }: PropsDaCarta) {
  return (
    <button type="button" className={estilo.carta} aria-label={`Abrir ${titulo}`} onClick={aoAbrir}>
      <svg className={estilo.envelope} viewBox="0 0 300 180" aria-hidden="true">
        <path className={estilo.papel} d="M3 3H297V177H3Z" />
        <path className={estilo.dobra} d="M3 177L122 78M297 177L178 78" />
        <path className={estilo.aba} d="M3 3H297L158 101Q150 107 142 101Z" />
        <g className={estilo.lacre}>
          <path
            className={estilo.cera}
            d="M150 72C160 69 166 75 173 78C181 82 180 90 181 97C184 105 179 111 174 116C170 124 162 124 155 125C147 129 141 125 134 122C126 120 123 113 121 106C116 99 119 92 123 86C125 77 133 76 139 74C143 71 146 73 150 72Z"
          />
          <circle className={estilo.sinete} cx="150" cy="99" r="18" />
          <path className={estilo.marca} d="M142.5 91.5L157.5 106.5M157.5 91.5L142.5 106.5" />
        </g>
      </svg>
      <span className={estilo.titulo}>{titulo}</span>
      <span className={estilo.dica}>Clique no lacre para abrir</span>
    </button>
  )
}
