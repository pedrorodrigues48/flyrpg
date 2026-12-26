import { Link } from '../../sistemas/navegacao'
import estilo from './Partes.module.css'

type Parte = { caminho: string; nome: string; oQueE: string }

/** As telas que ficam dentro de uma aba, com uma linha dizendo para que servem. */
export function Partes({ campanhaId, partes }: { campanhaId: number; partes: Parte[] }) {
  return (
    <ul className={estilo.partes}>
      {partes.map((p) => (
        <li key={p.caminho} className="ds-folha">
          <Link to={`/campanhas/${campanhaId}/${p.caminho}`}>{p.nome}</Link>
          <p>{p.oQueE}</p>
        </li>
      ))}
    </ul>
  )
}
