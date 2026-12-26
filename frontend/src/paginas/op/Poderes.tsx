import { useDoAgente } from './contexto'
import dossie from './Dossie.module.css'
import estilo from './Poderes.module.css'

/** Tudo o que o agente sabe fazer, junto por onde aprendeu. */
export function Poderes() {
  const { agente } = useDoAgente()
  const grupos = new Map<string, typeof agente.habilidades>()
  for (const h of agente.habilidades) grupos.set(h.de, [...(grupos.get(h.de) ?? []), h])
  return (
    <div className={dossie.folhas}>
      {[...grupos].map(([de, habilidades]) => (
        <section key={de} className={`ds-folha ${dossie.folha}`} aria-label={de}>
          <h2 className={dossie.titulo}>{de}</h2>
          <ul className={estilo.lista}>
            {habilidades.map((h, i) => (
              <li key={`${h.nome}-${i}`}>
                <h3>{h.nome}</h3>
                {h.custo && <span className={estilo.custo}>{h.custo}</span>}
                <p>{h.descricao}</p>
              </li>
            ))}
          </ul>
        </section>
      ))}
    </div>
  )
}
