import { Link } from 'react-router'
import { personagens } from '../api/fly'
import { Carregando } from '../componentes/Carregando'
import { Erro } from '../componentes/Erro'
import { classesENivel } from '../util/formato'
import { useCarregar } from '../util/usarDados'
import estilo from './Personagens.module.css'

export function Personagens() {
  const lista = useCarregar(personagens.listar, 'personagens')

  return (
    <div className={estilo.pagina}>
      <div className={estilo.cabecalho}>
        <h1>Seus personagens</h1>
        <Link to="/personagens/novo" className="botao">
          Criar personagem
        </Link>
      </div>

      <Erro erro={lista.erro} />
      {!lista.dados && lista.carregando && <Carregando />}

      {lista.dados?.length === 0 && (
        <div className={`folha ${estilo.vazio}`}>
          <h2>Nenhum personagem ainda</h2>
          <p>Escolha raça, classe e atributos, e a ficha se calcula sozinha: modificadores, CA, PV e perícias.</p>
          <Link to="/personagens/novo" className="botao">
            Criar o primeiro personagem
          </Link>
        </div>
      )}

      {lista.dados && lista.dados.length > 0 && (
        <ul className={estilo.lista}>
          {lista.dados.map((p) => (
            <li key={p.id}>
              <Link to={`/personagens/${p.id}`} className={estilo.linha}>
                <span className={estilo.nome}>{p.nome}</span>
                <span className={estilo.descricao}>
                  {p.raca.nome}, {classesENivel(p)}
                </span>
                <span className={estilo.pv} data-zerado={p.pvAtual === 0 || undefined}>
                  <span className="numero">{p.pvAtual}</span> PV
                </span>
              </Link>
            </li>
          ))}
        </ul>
      )}
    </div>
  )
}
