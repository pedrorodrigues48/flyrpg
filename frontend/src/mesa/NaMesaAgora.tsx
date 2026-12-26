import { useMesa } from './contextoDaMesa'
import estilo from './NaMesaAgora.module.css'

/** Quem está com a mesa aberta neste momento. */
export function NaMesaAgora() {
  const { conectado, presentes } = useMesa()
  return (
    <p className={estilo.linha} aria-live="polite">
      <span className={`${estilo.luz} ${conectado ? estilo.ligada : ''}`} aria-hidden="true" />
      {conectado ? (
        <>
          <span className="ds-rotulo">Na mesa agora</span>
          {presentes.map((p) => (
            <span key={`${p.nome}-${p.mestre}`} className="ds-etiqueta" title={p.nome}>
              {p.nome}
              {p.mestre ? ' (mestre)' : ''}
            </span>
          ))}
        </>
      ) : (
        <span className="ds-rotulo">Mesa ao vivo desconectada. A tela se atualiza de tempos em tempos.</span>
      )}
    </p>
  )
}
