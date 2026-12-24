import { useState, type ReactNode } from 'react'
import { Link, useParams } from 'react-router'
import { campanhas } from '../../api/fly'
import type { ConteudoDaCampanha, Mudanca, QualquerConteudo } from '../../api/tipos'
import { Carregando } from '../../componentes/Carregando'
import { DetalheDoConteudo } from '../../componentes/conteudo/DetalheDoConteudo'
import { NOME_DO_TIPO } from '../../componentes/conteudo/tipos'
import { Erro } from '../../componentes/Erro'
import { temaDoSistema, useTema } from '../../tema/tema'
import { useAcao, useCarregar } from '../../util/usarDados'
import folha from './Campanha.module.css'
import estilo from './ConteudoDaMesa.module.css'

/** O mestre lê o que os jogadores pediram para liberar e decide o que entra na mesa. */
export function ConteudoDaMesa() {
  const campanhaId = Number(useParams().id)
  const campanha = useCarregar(() => campanhas.ver(campanhaId), `campanha-${campanhaId}`)
  const lista = useCarregar(() => campanhas.conteudos(campanhaId), `conteudo-da-campanha-${campanhaId}`)
  const acao = useAcao()
  useTema(temaDoSistema(campanha.dados?.sistema))

  const erro = campanha.erro ?? lista.erro
  if (erro) return <Erro erro={erro} />
  if (!campanha.dados || !lista.dados) return <Carregando />

  const pedidos = lista.dados.filter((c) => c.situacao === 'PENDENTE')
  const editados = lista.dados.filter((c) => c.mudancas.length > 0)
  const aprovados = lista.dados.filter((c) => c.situacao === 'APROVADO' && c.mudancas.length === 0)

  async function mudar(fazer: () => Promise<ConteudoDaCampanha[]>) {
    const nova = await acao.executar(fazer)
    if (nova) lista.trocar(nova)
  }
  const tirar = (id: number) => void mudar(() => campanhas.tirarConteudo(campanhaId, id))
  const aprovar = (id: number) => void mudar(() => campanhas.aprovarConteudo(campanhaId, id))
  const botaoTirar = (c: QualquerConteudo) => (
    <button
      type="button"
      className="ds-botao ds-botao--contorno ds-botao--pequeno"
      aria-label={`Tirar ${c.nome}`}
      disabled={acao.ocupado}
      onClick={() => {
        if (window.confirm(`Tirar ${c.nome} da campanha? Quem já usa continua com ele.`)) tirar(c.id)
      }}
    >
      Tirar
    </button>
  )

  return (
    <div className={folha.pagina}>
      <div className={folha.cabecalho}>
        <h1>Conteúdo da campanha</h1>
        <Link to={`/campanhas/${campanhaId}`} className="ds-botao ds-botao--contorno ds-botao--pequeno">
          Voltar à campanha
        </Link>
      </div>
      <Erro erro={acao.erro} />

      <section className={`ds-folha ${folha.folha}`} aria-labelledby="pedidos">
        <h2 id="pedidos" className="ds-titulo">
          Esperando você
        </h2>
        {pedidos.length === 0 ? (
          <p>Nenhum pedido. Quando um jogador pedir para liberar algo que criou, aparece aqui.</p>
        ) : (
          <Lista conteudos={pedidos}>
            {(c) => (
              <>
                <button
                  type="button"
                  className="ds-botao ds-botao--pequeno"
                  aria-label={`Aprovar ${c.nome}`}
                  disabled={acao.ocupado}
                  onClick={() => aprovar(c.id)}
                >
                  Aprovar
                </button>
                <button
                  type="button"
                  className="ds-botao ds-botao--contorno ds-botao--pequeno"
                  aria-label={`Recusar ${c.nome}`}
                  disabled={acao.ocupado}
                  onClick={() => tirar(c.id)}
                >
                  Recusar
                </button>
              </>
            )}
          </Lista>
        )}
      </section>

      {editados.length > 0 && (
        <section className={`ds-folha ${folha.folha}`} aria-labelledby="editados">
          <h2 id="editados" className="ds-titulo">
            Editado depois da aprovação
          </h2>
          <p className="ds-rotulo">O jogador já usa a versão nova. Você mantém como está ou tira da campanha.</p>
          <Lista conteudos={editados}>
            {(c) => (
              <>
                <button
                  type="button"
                  className="ds-botao ds-botao--pequeno"
                  aria-label={`Manter ${c.nome}`}
                  disabled={acao.ocupado}
                  onClick={() => aprovar(c.id)}
                >
                  Manter
                </button>
                {botaoTirar(c)}
              </>
            )}
          </Lista>
        </section>
      )}

      <section className={`ds-folha ${folha.folha}`} aria-labelledby="aprovados">
        <h2 id="aprovados" className="ds-titulo">
          Na mesa
        </h2>
        <p className="ds-rotulo">Todos da campanha veem nas listas, menos os monstros: esses só você vê, no bestiário.</p>
        {aprovados.length === 0 ? (
          <p>Nada liberado ainda. O que é seu, você libera no próprio item, em "Liberar para a campanha".</p>
        ) : (
          <Lista conteudos={aprovados}>
            {botaoTirar}
          </Lista>
        )}
      </section>
    </div>
  )
}

function Lista({ conteudos, children }: { conteudos: ConteudoDaCampanha[]; children: (c: QualquerConteudo) => ReactNode }) {
  const [aberto, setAberto] = useState<number | null>(null)
  return (
    <ul className={folha.linhas}>
      {conteudos.map(({ conteudo: c, dono, mudancas }) => {
        const estaAberto = aberto === c.id
        return (
          <li key={c.id}>
            <span className={folha.principal}>
              <strong>{c.nome}</strong>
              <span className="ds-rotulo">
                {NOME_DO_TIPO[c.tipo]} · {c.origem === 'MEU' ? 'seu' : `de ${dono}`}
                {c.fonte && ` · ${c.fonte}`}
              </span>
            </span>
            <button
              type="button"
              className="ds-botao ds-botao--contorno ds-botao--pequeno"
              aria-label={`Ler ${c.nome}`}
              aria-expanded={estaAberto}
              onClick={() => setAberto(estaAberto ? null : c.id)}
            >
              {estaAberto ? 'Fechar' : 'Ler'}
            </button>
            {children(c)}
            {mudancas.length > 0 && <OQueMudou mudancas={mudancas} />}
            {estaAberto && (
              <div className={estilo.detalhe}>
                <DetalheDoConteudo conteudo={c} />
              </div>
            )}
          </li>
        )
      })}
    </ul>
  )
}

function OQueMudou({ mudancas }: { mudancas: Mudanca[] }) {
  return (
    <dl className={estilo.mudancas}>
      {mudancas.map((m) => (
        <div key={m.campo}>
          <dt className="ds-rotulo">{m.campo}</dt>
          <dd>
            {m.antes ? <del>{m.antes}</del> : <span className="ds-rotulo">não tinha</span>}
            <span aria-hidden="true"> → </span>
            {m.depois ? <ins>{m.depois}</ins> : <span className="ds-rotulo">tirou</span>}
          </dd>
        </div>
      ))}
    </dl>
  )
}
