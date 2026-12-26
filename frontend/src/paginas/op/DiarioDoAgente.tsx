import { Diario } from '../personagem/Diario'
import dossie from './Dossie.module.css'

export function DiarioDoAgente() {
  return (
    <div className={`ds-folha ${dossie.folha}`}>
      <Diario />
    </div>
  )
}
