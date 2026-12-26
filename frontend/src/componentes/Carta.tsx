import type { Sistema } from '../api/tipos'
import { VISUAIS, type PropsDaCarta } from '../sistemas/sistemas'

/** Um handout que a pessoa ainda não abriu, como o sistema dele desenha; sem desenho, um botão comum. */
export function Carta({ sistema, ...props }: PropsDaCarta & { sistema: Sistema }) {
  const Desenho = VISUAIS[sistema]?.Carta
  if (Desenho) return <Desenho {...props} />
  return (
    <button type="button" className="ds-botao" onClick={props.aoAbrir}>
      Abrir {props.titulo}
    </button>
  )
}
