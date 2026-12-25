import estilo from './AbrindoOPortal.module.css'
import { TelaDoMapa } from './TelaDoMapa'

/** Enquanto a sessão é conferida. Só aparece se demorar: ao recarregar a página numa rede boa, nem pisca. */
export function AbrindoOPortal() {
  return (
    <div className={estilo.espera}>
      <TelaDoMapa>
        <p className={`ds-folha ${estilo.aviso}`} role="status">
          Carregando…
        </p>
      </TelaDoMapa>
    </div>
  )
}
