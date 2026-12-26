import { useEffect, useEffectEvent, useRef, useState } from 'react'
import { useParams } from 'react-router'
import { diario as api } from '../../api/fly'
import { Carregando } from '../../componentes/Carregando'
import { Erro } from '../../componentes/Erro'
import { quando } from '../../util/formato'
import { useAcao, useCarregar } from '../../util/usarDados'
import { useSalvamento } from './contextoDoSalvamento'
import estilo from './Diario.module.css'
import secoes from './Secoes.module.css'

type Rascunho = { id: number | null; titulo: string; texto: string }

const NOVA: Rascunho = { id: null, titulo: '', texto: '' }

/** Quanto tempo depois da última tecla a anotação salva sozinha. */
const ESPERA = 800

/** Serve ao personagem de qualquer sistema: só precisa saber de quem é. */
export function Diario() {
  const id = Number(useParams().id)
  const anotacoes = useCarregar(() => api.listar(id), `diario-${id}`)
  const acao = useAcao()
  const { salvar } = useSalvamento()
  const [rascunho, setRascunho] = useState<Rascunho>(NOVA)
  const [sujo, setSujo] = useState(false)
  const [salvoAgora, setSalvoAgora] = useState<string | null>(null)
  // Cada anotação aberta tem a sua "aberta": a nova só ganha id quando a API responde, e o próximo
  // salvamento (que já está na fila) lê dali para atualizar em vez de criar outra. Trocar de anotação
  // cria outra "aberta", então um salvamento atrasado nunca cai na anotação errada.
  const aberta = useRef<{ id: number | null }>({ id: null })
  const recarregarLista = anotacoes.recarregar

  function gravar(r: Rascunho) {
    setSujo(false)
    if (!r.titulo.trim()) return
    const esta = aberta.current
    void salvar(() =>
      esta.id === null ? api.criar(id, r.titulo, r.texto) : api.atualizar(id, esta.id, r.titulo, r.texto),
    ).then((salva) => {
      if (!salva) return
      esta.id = salva.id
      if (esta !== aberta.current) return recarregarLista()
      setRascunho((atual) => ({ ...atual, id: salva.id }))
      setSalvoAgora(`Salva às ${new Date(salva.atualizadoEm).toLocaleTimeString('pt-BR', { timeStyle: 'short' })}.`)
      recarregarLista()
    })
  }

  // Salvar automático: espera o jogador parar de digitar.
  const gravarPendente = useEffectEvent(() => gravar(rascunho))
  useEffect(() => {
    if (!sujo) return
    const relogio = setTimeout(gravarPendente, ESPERA)
    return () => clearTimeout(relogio)
  }, [sujo, rascunho])

  if (!anotacoes.dados) return anotacoes.erro ? <Erro erro={anotacoes.erro} /> : <Carregando />

  /** Troca a anotação aberta, salvando antes o que ficou pendente. */
  function trocarPara(novo: Rascunho) {
    if (sujo) gravar(rascunho)
    aberta.current = { id: novo.id }
    setRascunho(novo)
    setSalvoAgora(null)
    acao.limparErro()
  }

  function escrever(mudanca: Partial<Rascunho>) {
    setRascunho({ ...rascunho, ...mudanca })
    setSujo(true)
  }

  async function apagar() {
    if (rascunho.id === null) return
    const anotacaoId = rascunho.id
    const ok = await acao.executar(async () => {
      await api.apagar(id, anotacaoId)
      return true
    })
    if (ok) {
      aberta.current = { id: null }
      setSujo(false)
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
          onClick={() => trocarPara(NOVA)}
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
                  onClick={() => trocarPara({ id: a.id, titulo: a.titulo, texto: a.texto })}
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
          gravar(rascunho)
        }}
        onBlur={() => sujo && gravar(rascunho)}
      >
        <label className="campo">
          <span>Título</span>
          <input
            value={rascunho.titulo}
            maxLength={120}
            onChange={(e) => escrever({ titulo: e.target.value })}
            placeholder="Sessão 1: a mina abandonada"
          />
        </label>
        <label className="campo">
          <span>Texto</span>
          <textarea
            className={estilo.texto}
            value={rascunho.texto}
            maxLength={20000}
            onChange={(e) => escrever({ texto: e.target.value })}
          />
        </label>
        <Erro erro={acao.erro} />
        <div className={secoes.acoes} style={{ justifyContent: 'space-between' }}>
          <span className="discreto" role="status">
            {!rascunho.titulo.trim() && (rascunho.texto.trim() || rascunho.id !== null)
              ? 'Dê um título para a anotação ser salva.'
              : salvoAgora}
          </span>
          <span className={secoes.acoes}>
            {rascunho.id !== null && (
              <button type="button" className="botao botao-perigo" disabled={acao.ocupado} onClick={() => void apagar()}>
                Apagar
              </button>
            )}
          </span>
        </div>
      </form>
    </div>
  )
}
