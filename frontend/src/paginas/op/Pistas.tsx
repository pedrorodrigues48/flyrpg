import { diario } from '../../api/fly'
import { Link } from '../../sistemas/navegacao'
import { useCarregar } from '../../util/usarDados'
import estilo from './Dossie.module.css'

/** O bilhete com a última anotação do diário: o que a mesa estava investigando. */
export function Pistas({ id }: { id: number }) {
  const { dados } = useCarregar(() => diario.listar(id), `diario-${id}`)
  if (!dados) return null
  const ultima = [...dados].sort((a, b) => b.atualizadoEm.localeCompare(a.atualizadoEm))[0]
  return (
    <section className={`ds-folha ${estilo.pistas}`} aria-labelledby="titulo-pistas">
      <h2 id="titulo-pistas" className={estilo.titulo}>
        Pistas
      </h2>
      {ultima ? (
        <div className={estilo.bilhete}>
          <p>{ultima.titulo}</p>
          {ultima.texto && <p>{ultima.texto}</p>}
        </div>
      ) : (
        <p>Nada anotado. Escreva nomes, horários e o que não bate.</p>
      )}
      <Link to={`/personagens/${id}/diario`} className="ds-botao ds-botao--contorno">
        Abrir o diário
      </Link>
    </section>
  )
}
