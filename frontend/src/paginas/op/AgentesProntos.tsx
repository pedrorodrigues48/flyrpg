import { useState } from 'react'
import { agentes, type AgentePronto } from '../../api/op'
import { Carregando } from '../../componentes/Carregando'
import { Emblema } from '../../componentes/Emblema'
import { Erro } from '../../componentes/Erro'
import { Link, useNavigate } from '../../sistemas/navegacao'
import { useAcao, useCarregar } from '../../util/usarDados'
import estilo from './Agentes.module.css'

/** Um de cada classe, com tudo escolhido: dois toques e a pasta está aberta. */
export function AgentesProntos() {
  const lista = useCarregar(agentes.prontos, 'agentes-prontos')
  return (
    <div className={estilo.pagina}>
      <div className={estilo.cabecalho}>
        <h1>Agentes prontos</h1>
        <Link to="/personagens/novo" className="ds-botao ds-botao--contorno">
          Criar do zero
        </Link>
      </div>
      <p>Todos estão no NEX 5%, com perícias e equipamento escolhidos. Troque o nome se quiser; o resto muda depois, na ficha.</p>
      <Erro erro={lista.erro} />
      {!lista.dados && lista.carregando && <Carregando />}
      <ul className={estilo.pastas}>
        {lista.dados?.map((p, i) => (
          <li key={p.codigo}>
            <Pronto pronto={p} indice={i} />
          </li>
        ))}
      </ul>
    </div>
  )
}

function Pronto({ pronto: p, indice }: { pronto: AgentePronto; indice: number }) {
  const navegar = useNavigate()
  const criacao = useAcao()
  const [nome, setNome] = useState(p.nome)
  return (
    <article className={estilo.pasta}>
      <span className={estilo.aba}>{p.nomeDaClasse}</span>
      <div className={`ds-folha ${estilo.folha}`}>
        <Emblema sistema="OP" id={indice} papel={p.classe} nome={p.nome} className={estilo.foto} />
        <div className={estilo.quem}>
          <h2>{p.nome}</h2>
          <p>{p.origem}</p>
        </div>
        <p className={estilo.inteira}>{p.resumo}</p>
        <form
          className={`${estilo.inteira} ${estilo.comecar}`}
          onSubmit={(e) => {
            e.preventDefault()
            void criacao.executar(() => agentes.criarPronto(p.codigo, nome.trim())).then((criado) => criado && navegar(`/personagens/${criado.id}`))
          }}
        >
          <label className="ds-campo">
            <span>Nome</span>
            <input value={nome} maxLength={60} required autoComplete="off" onChange={(e) => setNome(e.target.value)} />
          </label>
          <button type="submit" className="ds-botao" disabled={criacao.ocupado} aria-label={`Jogar com ${p.nome}, ${p.nomeDaClasse.toLowerCase()}`}>
            Jogar com este
          </button>
          <Erro erro={criacao.erro} />
        </form>
      </div>
    </article>
  )
}
