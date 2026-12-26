import { caracteristicas as api } from '../../api/fly'
import { Erro } from '../../componentes/Erro'
import { Link } from '../../sistemas/navegacao'
import { Contador } from './Contador'
import { useDoPersonagem } from './contexto'
import estilo from './Caracteristicas.module.css'
import { useMudarCaracteristicas } from './usarCaracteristicas'

/** Na aba da ficha: o que falta escolher e os contadores, a um clique durante o jogo. */
export function UsosNaFicha() {
  const { id, caracteristicas } = useDoPersonagem()
  const { ocupado, erro, mudar, agir } = useMudarCaracteristicas()
  const dados = caracteristicas.dados
  if (!dados) return <Erro erro={caracteristicas.erro ?? null} />
  const contadores = [...dados.classes.flatMap((c) => c.caracteristicas), ...dados.daOrigem, ...dados.talentos].flatMap((c) => c.contadores)
  return (
    <>
      {dados.pendencias.length > 0 && (
        <div className={estilo.aviso} role="note">
          <strong>Falta escolher</strong>
          <ul>
            {dados.pendencias.map((p) => (
              <li key={p}>{p}</li>
            ))}
          </ul>
          <Link to={`/personagens/${id}/caracteristicas`} className="ds-botao ds-botao--pequeno">
            Escolher agora
          </Link>
        </div>
      )}
      {dados.foraDaConta.length > 0 && (
        <div className={estilo.aviso} role="note">
          <strong>Sua ficha é de antes das características</strong>
          <p>
            Os números continuam como estavam. Estas já são suas e ainda não entraram na conta: {dados.foraDaConta.join(', ')}.
          </p>
          <button type="button" className="ds-botao ds-botao--pequeno" disabled={ocupado} onClick={() => void mudar(() => api.aplicar(id))}>
            Pôr na conta
          </button>
        </div>
      )}
      <Erro erro={erro} />
      {contadores.length > 0 && (
        <section aria-labelledby="titulo-usos" className={estilo.usos}>
          <h2 id="titulo-usos" className="ds-titulo">
            Usos
          </h2>
          <div className={estilo.contadores}>
            {contadores.map((c) => (
              <Contador key={c.chave} contador={c} ocupado={ocupado} agir={agir} />
            ))}
          </div>
        </section>
      )}
    </>
  )
}
