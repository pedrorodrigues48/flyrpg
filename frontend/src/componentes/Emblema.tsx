import type { Sistema } from '../api/tipos'
import { VISUAIS } from '../sistemas/sistemas'
import estilo from './Emblema.module.css'

type Props = { sistema: Sistema; id: number; papel: string; nome: string; retrato?: string | null; className?: string }

/** Quem é o personagem, num relance: o retrato que a pessoa pôs ou o emblema que o sistema desenha. */
export function Emblema({ sistema, id, papel, nome, retrato, className }: Props) {
  if (retrato) return <img className={`${estilo.retrato} ${className ?? ''}`} src={retrato} alt={`Retrato de ${nome}`} />
  const Desenho = VISUAIS[sistema]?.Emblema
  if (Desenho) return <Desenho semente={id} papel={papel} className={className} />
  return (
    <span className={`${estilo.letra} ${className ?? ''}`} aria-hidden="true">
      {nome.charAt(0)}
    </span>
  )
}
