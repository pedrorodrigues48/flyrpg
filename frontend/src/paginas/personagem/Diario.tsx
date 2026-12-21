import { useState } from 'react'
import { diario as api } from '../../api/fly'
import type { Anotacao } from '../../api/tipos'
import { Carregando } from '../../componentes/Carregando'
import { Erro } from '../../componentes/Erro'
import { quando } from '../../util/formato'
import { useAcao, useCarregar } from '../../util/usarDados'
import { useDoPersonagem } from './contexto'
import estilo from './Diario.module.css'
import secoes from './Secoes.module.css'

type Rascunho = { id: number | null; titulo: string; texto: string }

const NOVA: Rascunho = { id: null, titulo: '', texto: '' }

export function Diario() {
  const { id } = useDoPersonagem()
  const anotacoes = useCarregar(() => api.listar(id), `diario-${id}`)
  const acao = useAcao()
  const [rascunho, setRascunho] = useState<Rascunho>(NOVA)
  const [salvoAgora, setSalvoAgora] = useState<string | null>(null)

  if (!anotacoes.dados) return anotacoes.erro ? <Erro erro={anotacoes.erro} /> : <Carregando />

  function abrir(anotacao: Anotacao) {
    setRascunho({ id: anotacao.id, titulo: anotacao.titulo, texto: anotacao.texto })
    setSalvoAgora(null)
    acao.limparErro()
  }

  async function salvar() {
    const salva = await acao.executar(() =>
      rascunho.id === null
        ? api.criar(id, rascunho.titulo, rascunho.texto)
        : api.atualizar(id, rascunho.id, rascunho.titulo, rascunho.texto),
    )
    if (salva) {
      setRascunho({ id: salva.id, titulo: salva.titulo, texto: salva.texto })
      setSalvoAgora(`Salva às ${new Date(salva.atualizadoEm).toLocaleTimeString('pt-BR', { timeStyle: 'short' })}.`)
      anotacoes.recarregar()
    }
  }

  async function apagar() {
    if (rascunho.id === null) return
    const anotacaoId = rascunho.id
    const ok = await acao.executar(async () => {
      await api.apagar(id, anotacaoId)
      return true
    })
    if (ok) {
      setRascunho(NOVA)
      setSalvoAgora(null)
      anotacoes.recarregar()
    }
  }

  return (
    <div className={estilo.diario}>
      <nav className={`folha ${estilo.indice}`} aria-label="Anotações">
        <button
          type="button"
          className="botao botao-contorno"
          onClick={() => {
            setRascunho(NOVA)
            setSalvoAgora(null)
          }}
        >
          Nova anotação
        </button>
        {anotacoes.dados.length === 0 ? (
          <p className="discreto">Nada escrito ainda. Anote o que aconteceu na sessão, nomes de NPCs e pistas.</p>
        ) : (
          <ul className={estilo.lista}>
            {anotacoes.dados.map((a) => (
              <li key={a.id}>
                <button
                  type="button"
                  className={estilo.item}
                  aria-current={a.id === rascunho.id || undefined}
                  onClick={() => abrir(a)}
                >
                  <span className={estilo.tituloDoItem}>{a.titulo}</span>
                  <span className="discreto">{quando(a.atualizadoEm)}</span>
                </button>
              </li>
            ))}
          </ul>
        )}
      </nav>

      <form
        className={`folha ${secoes.secao}`}
        onSubmit={(e) => {
          e.preventDefault()
          void salvar()
        }}
      >
        <label className="campo">
          <span>Título</span>
          <input
            value={rascunho.titulo}
            maxLength={120}
            onChange={(e) => setRascunho({ ...rascunho, titulo: e.target.value })}
            placeholder="Sessão 1: a mina abandonada"
          />
        </label>
        <label className="campo">
          <span>Texto</span>
          <textarea
            className={estilo.texto}
            value={rascunho.texto}
            maxLength={20000}
            onChange={(e) => setRascunho({ ...rascunho, texto: e.target.value })}
          />
        </label>
        <Erro erro={acao.erro} />
        <div className={secoes.acoes} style={{ justifyContent: 'space-between' }}>
          <span className="discreto" role="status">
            {salvoAgora}
          </span>
          <span className={secoes.acoes}>
            {rascunho.id !== null && (
              <button type="button" className="botao botao-perigo" disabled={acao.ocupado} onClick={() => void apagar()}>
                Apagar
              </button>
            )}
            <button className="botao" disabled={!rascunho.titulo.trim() || acao.ocupado}>
              {rascunho.id === null ? 'Salvar anotação' : 'Salvar mudanças'}
            </button>
          </span>
        </div>
      </form>
    </div>
  )
}
