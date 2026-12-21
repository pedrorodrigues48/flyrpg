import { useState, type FormEvent } from 'react'
import { Link, useParams } from 'react-router'
import { campanhas, wiki } from '../../api/fly'
import type { EntradaDaWiki, TipoDeEntrada } from '../../api/tipos'
import { Carregando } from '../../componentes/Carregando'
import { Erro } from '../../componentes/Erro'
import { temaDoSistema, useTema } from '../../tema/tema'
import { useAcao, useCarregar } from '../../util/usarDados'
import folha from './Campanha.module.css'
import estilo from './Wiki.module.css'

const ABAS: { tipo: TipoDeEntrada; nome: string; vazio: string }[] = [
  { tipo: 'NPC', nome: 'NPCs', vazio: 'nenhum NPC' },
  { tipo: 'LUGAR', nome: 'Lugares', vazio: 'nenhum lugar' },
  { tipo: 'FACCAO', nome: 'Facções', vazio: 'nenhuma facção' },
  { tipo: 'EVENTO', nome: 'Linha do tempo', vazio: 'nenhum evento' },
]

type Rascunho = {
  id: number | null
  tipo: TipoDeEntrada
  titulo: string
  texto: string
  notas: string
  revelada: boolean
  quando: string
  ordem: string
}

const nova = (tipo: TipoDeEntrada): Rascunho => ({ id: null, tipo, titulo: '', texto: '', notas: '', revelada: false, quando: '', ordem: '' })

/** A wiki da campanha: NPCs, lugares, facções e a linha do tempo. O mestre escolhe o que os jogadores veem. */
export function Wiki() {
  const campanhaId = Number(useParams().id)
  const campanha = useCarregar(() => campanhas.ver(campanhaId), `campanha-${campanhaId}`)
  const lista = useCarregar(() => wiki.listar(campanhaId), `wiki-${campanhaId}`)
  const acao = useAcao()
  useTema(temaDoSistema(campanha.dados?.sistema))
  const [tipo, setTipo] = useState<TipoDeEntrada>('NPC')
  const [rascunho, setRascunho] = useState<Rascunho | null>(null)

  const erro = campanha.erro ?? lista.erro
  if (erro) return <Erro erro={erro} />
  if (!campanha.dados || !lista.dados) return <Carregando />
  const souMestre = campanha.dados.meuPapel === 'MESTRE'
  const aba = ABAS.find((a) => a.tipo === tipo)!
  const entradas = lista.dados.filter((e) => e.tipo === tipo)

  async function salvar(evento: FormEvent) {
    evento.preventDefault()
    if (!rascunho) return
    const pedido = {
      tipo: rascunho.tipo,
      titulo: rascunho.titulo,
      texto: rascunho.texto,
      notasDoMestre: rascunho.notas,
      revelada: rascunho.revelada,
      quando: rascunho.quando,
      ordem: rascunho.ordem === '' ? null : Number(rascunho.ordem),
    }
    const salva = await acao.executar(() =>
      rascunho.id === null ? wiki.criar(campanhaId, pedido) : wiki.editar(campanhaId, rascunho.id, pedido),
    )
    if (salva) {
      setRascunho(null)
      lista.recarregar()
    }
  }

  async function apagar(e: EntradaDaWiki) {
    if (!window.confirm(`Apagar "${e.titulo}" da wiki?`)) return
    const feito = await acao.executar(async () => {
      await wiki.apagar(campanhaId, e.id)
      return true
    })
    if (feito) lista.recarregar()
  }

  async function revelar(e: EntradaDaWiki) {
    const feito = await acao.executar(() =>
      wiki.editar(campanhaId, e.id, {
        tipo: e.tipo,
        titulo: e.titulo,
        texto: e.texto,
        notasDoMestre: e.notasDoMestre ?? '',
        revelada: !e.revelada,
        quando: e.quando,
        ordem: e.ordem,
      }),
    )
    if (feito) lista.recarregar()
  }

  return (
    <div className={folha.pagina}>
      <div className={folha.cabecalho}>
        <h1>Wiki de {campanha.dados.nome}</h1>
        <Link to={`/campanhas/${campanhaId}`} className="ds-botao ds-botao--contorno ds-botao--pequeno">
          Voltar à campanha
        </Link>
      </div>

      <div role="tablist" aria-label="Assuntos da wiki" className={estilo.abas}>
        {ABAS.map((a) => (
          <button
            key={a.tipo}
            type="button"
            role="tab"
            aria-selected={a.tipo === tipo}
            className={estilo.aba}
            onClick={() => {
              setTipo(a.tipo)
              setRascunho(null)
            }}
          >
            {a.nome}
          </button>
        ))}
      </div>

      <section className={`ds-folha ${folha.folha}`} role="tabpanel" aria-label={aba.nome}>
        {souMestre && !rascunho && (
          <button type="button" className="ds-botao" onClick={() => setRascunho(nova(tipo))}>
            Nova entrada
          </button>
        )}

        {rascunho && (
          <form className={estilo.formulario} onSubmit={(e) => void salvar(e)} aria-label="Entrada da wiki">
            <label className="ds-campo">
              <span>Título</span>
              <input value={rascunho.titulo} required maxLength={120} onChange={(e) => setRascunho({ ...rascunho, titulo: e.target.value })} />
            </label>
            {rascunho.tipo === 'EVENTO' && (
              <div className={estilo.duas}>
                <label className="ds-campo">
                  <span>Quando (como no mundo do jogo)</span>
                  <input value={rascunho.quando} maxLength={80} placeholder="Ano 1492, outono" onChange={(e) => setRascunho({ ...rascunho, quando: e.target.value })} />
                </label>
                <label className="ds-campo">
                  <span>Posição na linha do tempo</span>
                  <input type="number" value={rascunho.ordem} placeholder="1, 2, 3..." onChange={(e) => setRascunho({ ...rascunho, ordem: e.target.value })} />
                </label>
              </div>
            )}
            <label className="ds-campo">
              <span>Texto (os jogadores leem, se estiver revelada)</span>
              <textarea rows={5} value={rascunho.texto} maxLength={20000} onChange={(e) => setRascunho({ ...rascunho, texto: e.target.value })} />
            </label>
            <label className="ds-campo">
              <span>Segredos (só você lê)</span>
              <textarea rows={3} value={rascunho.notas} maxLength={20000} onChange={(e) => setRascunho({ ...rascunho, notas: e.target.value })} />
            </label>
            <label className={estilo.marcar}>
              <input type="checkbox" checked={rascunho.revelada} onChange={(e) => setRascunho({ ...rascunho, revelada: e.target.checked })} />
              Revelada aos jogadores
            </label>
            <Erro erro={acao.erro} />
            <div className={folha.acoes}>
              <button className="ds-botao" disabled={acao.ocupado}>
                Salvar entrada
              </button>
              <button type="button" className="ds-botao ds-botao--contorno" onClick={() => setRascunho(null)}>
                Cancelar
              </button>
            </div>
          </form>
        )}

        {!rascunho && <Erro erro={acao.erro} />}
        {entradas.length === 0 ? (
          <p>
            Ainda {aba.vazio} por aqui.
            {souMestre ? ' Crie a primeira entrada; os jogadores só veem o que você revelar.' : ' O mestre mostra o que os personagens descobrem.'}
          </p>
        ) : (
          <ol className={tipo === 'EVENTO' ? estilo.tempo : estilo.lista}>
            {entradas.map((e) => (
              <li key={e.id} className={estilo.entrada}>
                <div className={estilo.titulo}>
                  <strong>{e.titulo}</strong>
                  {e.quando && <span className="ds-rotulo">{e.quando}</span>}
                  {souMestre && <span className="ds-etiqueta">{e.revelada ? 'Revelada' : 'Escondida'}</span>}
                </div>
                {e.texto && <p className={estilo.texto}>{e.texto}</p>}
                {souMestre && e.notasDoMestre && (
                  <div className={estilo.segredo}>
                    <span className="ds-etiqueta">Segredos</span>
                    <p className={estilo.texto}>{e.notasDoMestre}</p>
                  </div>
                )}
                {souMestre && (
                  <div className={folha.acoes}>
                    <button type="button" className="ds-botao ds-botao--contorno ds-botao--pequeno" onClick={() => void revelar(e)}>
                      {e.revelada ? 'Esconder' : 'Revelar'}
                    </button>
                    <button
                      type="button"
                      className="ds-botao ds-botao--contorno ds-botao--pequeno"
                      onClick={() =>
                        setRascunho({ id: e.id, tipo: e.tipo, titulo: e.titulo, texto: e.texto, notas: e.notasDoMestre ?? '', revelada: e.revelada, quando: e.quando, ordem: e.ordem === null ? '' : String(e.ordem) })
                      }
                    >
                      Editar
                    </button>
                    <button type="button" className="ds-botao ds-botao--perigo ds-botao--pequeno" onClick={() => void apagar(e)}>
                      Apagar
                    </button>
                  </div>
                )}
              </li>
            ))}
          </ol>
        )}
      </section>
    </div>
  )
}
