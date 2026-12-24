import { useState, type FormEvent } from 'react'
import { sessoes } from '../../api/fly'
import type { Sessao } from '../../api/tipos'
import { Carregando } from '../../componentes/Carregando'
import { Erro } from '../../componentes/Erro'
import { quando } from '../../util/formato'
import { useAoVivo } from '../../mesa/contextoDaMesa'
import { useAcao, useCarregar } from '../../util/usarDados'
import folha from './Campanha.module.css'
import estilo from './SessoesDaMesa.module.css'

type Rascunho = { id: number | null; titulo: string; quando: string; resumo: string; notas: string }

const NOVA: Rascunho = { id: null, titulo: '', quando: '', resumo: '', notas: '' }

/** O valor de um campo datetime-local (hora do navegador) a partir de um instante ISO. */
function paraCampo(iso: string | null): string {
  if (!iso) return ''
  const d = new Date(iso)
  const dois = (n: number) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${dois(d.getMonth() + 1)}-${dois(d.getDate())}T${dois(d.getHours())}:${dois(d.getMinutes())}`
}

/** A agenda e o diário de sessões da campanha. Todos leem; só o mestre escreve. */
export function SessoesDaMesa({ campanhaId, souMestre }: { campanhaId: number; souMestre: boolean }) {
  const lista = useCarregar(() => sessoes.listar(campanhaId), `sessoes-${campanhaId}`)
  useAoVivo(['sessao', 'reconectou'], lista.recarregar)
  const acao = useAcao()
  const [rascunho, setRascunho] = useState<Rascunho | null>(null)
  const [recado, setRecado] = useState<string | null>(null)

  async function salvar(evento: FormEvent) {
    evento.preventDefault()
    if (!rascunho) return
    const pedido = {
      titulo: rascunho.titulo,
      agendadaPara: rascunho.quando ? new Date(rascunho.quando).toISOString() : null,
      resumo: rascunho.resumo,
      notasDoMestre: rascunho.notas,
    }
    const salva = await acao.executar(() =>
      rascunho.id === null ? sessoes.criar(campanhaId, pedido) : sessoes.editar(campanhaId, rascunho.id, pedido),
    )
    if (salva) {
      setRascunho(null)
      lista.recarregar()
    }
  }

  /** Tesouros, handouts, wiki e combate do dia viram linhas do resumo, para o mestre só ajeitar. */
  async function juntar(id: number) {
    setRecado(null)
    const pronto = await acao.executar(() => sessoes.rascunho(campanhaId, id))
    if (!pronto) return
    if (!pronto.texto) return setRecado('O portal não registrou nada no dia desta sessão.')
    setRascunho((r) => r && { ...r, resumo: [r.resumo.trimEnd(), pronto.texto].filter(Boolean).join('\n') })
  }

  async function apagar(sessao: Sessao) {
    if (!window.confirm(`Apagar "${sessao.titulo}"? O resumo e as notas somem.`)) return
    const feito = await acao.executar(async () => {
      await sessoes.apagar(campanhaId, sessao.id)
      return true
    })
    if (feito) lista.recarregar()
  }

  function editar(s: Sessao) {
    setRecado(null)
    setRascunho({ id: s.id, titulo: s.titulo, quando: paraCampo(s.agendadaPara), resumo: s.resumo, notas: s.notasDoMestre ?? '' })
  }

  return (
    <section className={`ds-folha ${folha.folha}`} aria-labelledby="sessoes">
      <div className={estilo.topo}>
        <h2 id="sessoes" className="ds-titulo">
          Sessões
        </h2>
        {souMestre && !rascunho && (
          <button type="button" className="ds-botao ds-botao--pequeno" onClick={() => setRascunho(NOVA)}>
            Nova sessão
          </button>
        )}
      </div>

      {rascunho && (
        <form className={estilo.formulario} onSubmit={(e) => void salvar(e)} aria-label="Sessão">
          <label className="ds-campo">
            <span>Título</span>
            <input
              value={rascunho.titulo}
              maxLength={120}
              required
              onChange={(e) => setRascunho({ ...rascunho, titulo: e.target.value })}
              placeholder="Sessão 1: a estrada para Pedravila"
            />
          </label>
          <label className="ds-campo">
            <span>Quando (deixe em branco se ainda não combinaram)</span>
            <input
              type="datetime-local"
              value={rascunho.quando}
              onChange={(e) => setRascunho({ ...rascunho, quando: e.target.value })}
            />
          </label>
          <label className="ds-campo">
            <span>Resumo (todos da mesa leem)</span>
            <textarea
              rows={5}
              value={rascunho.resumo}
              maxLength={20000}
              onChange={(e) => setRascunho({ ...rascunho, resumo: e.target.value })}
            />
          </label>
          {rascunho.id !== null && (
            <button type="button" className={`ds-botao ds-botao--contorno ds-botao--pequeno ${estilo.juntar}`} disabled={acao.ocupado} onClick={() => void juntar(rascunho.id!)}>
              Pôr no resumo o que o portal registrou no dia
            </button>
          )}
          {recado && <p role="status">{recado}</p>}
          <label className="ds-campo">
            <span>Notas privadas (só você lê)</span>
            <textarea
              rows={5}
              value={rascunho.notas}
              maxLength={20000}
              onChange={(e) => setRascunho({ ...rascunho, notas: e.target.value })}
            />
          </label>
          <Erro erro={acao.erro} />
          <div className={folha.acoes}>
            <button className="ds-botao" disabled={acao.ocupado}>
              Salvar sessão
            </button>
            <button type="button" className="ds-botao ds-botao--contorno" onClick={() => setRascunho(null)}>
              Cancelar
            </button>
          </div>
        </form>
      )}

      {!rascunho && <Erro erro={lista.erro ?? acao.erro} />}
      {!lista.dados && !lista.erro && <Carregando />}
      {lista.dados?.length === 0 && (
        <p>{souMestre ? 'Nenhuma sessão ainda. Crie a primeira para marcar a data e guardar o resumo.' : 'O mestre ainda não marcou nenhuma sessão.'}</p>
      )}
      {lista.dados && lista.dados.length > 0 && (
        <ol className={estilo.lista}>
          {lista.dados.map((s) => (
            <li key={s.id} className={estilo.sessao}>
              <div className={estilo.cabecalho}>
                <strong>{s.titulo}</strong>
                <span className="ds-rotulo">{s.agendadaPara ? quando(s.agendadaPara) : 'Sem data'}</span>
              </div>
              {s.resumo && <p className={estilo.texto}>{s.resumo}</p>}
              {souMestre && s.notasDoMestre && (
                <div className={estilo.notas}>
                  <span className="ds-etiqueta">Notas privadas</span>
                  <p className={estilo.texto}>{s.notasDoMestre}</p>
                </div>
              )}
              {souMestre && (
                <div className={folha.acoes}>
                  <button type="button" className="ds-botao ds-botao--contorno ds-botao--pequeno" onClick={() => editar(s)}>
                    Editar
                  </button>
                  <button
                    type="button"
                    className="ds-botao ds-botao--perigo ds-botao--pequeno"
                    onClick={() => void apagar(s)}
                  >
                    Apagar
                  </button>
                </div>
              )}
            </li>
          ))}
        </ol>
      )}
    </section>
  )
}
