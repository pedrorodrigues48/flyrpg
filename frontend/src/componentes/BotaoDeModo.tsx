import { mudarAparencia, useAparencia } from '../tema/aparencia'
import { IconeLua, IconeSol } from './icones/Icones'
import estilo from './BotaoDeModo.module.css'

/** O sol e a lua do topo: troca entre dia e noite neste aparelho. O desenho é para onde o toque leva. */
export function BotaoDeModo({ className = '' }: { className?: string }) {
  const { modo } = useAparencia()
  const noite = modo === 'escuro'
  const nome = noite ? 'Mudar para o dia' : 'Mudar para a noite'
  return (
    <button type="button" className={`${estilo.modo} ${className}`} aria-label={nome} title={nome} onClick={() => mudarAparencia({ modo: noite ? 'claro' : 'escuro' })}>
      {noite ? <IconeSol /> : <IconeLua />}
    </button>
  )
}
