import { useEffect, useRef, useState, type FormEvent } from 'react'
import { chat } from '../../api/fly'
import { Erro } from '../../componentes/Erro'
import { useAoVivo, useBuscaDeReserva } from '../../mesa/contextoDaMesa'
import { horario } from '../../util/formato'
import { useAcao, useCarregar } from '../../util/usarDados'
import folha from './Campanha.module.css'
import estilo from './ChatDaMesa.module.css'

const SEGUNDOS_ENTRE_BUSCAS = 5

/** A conversa da mesa: chega para todos na hora quando a mesa ao vivo está conectada. */
export function ChatDaMesa({ campanhaId }: { campanhaId: number }) {
  const lista = useCarregar(() => chat.listar(campanhaId), `chat-${campanhaId}`)
  const acao = useAcao()
  const [texto, setTexto] = useState('')
  const rolagem = useRef<HTMLOListElement>(null)

  const recarregar = useRef(lista.recarregar)
  useEffect(() => {
    recarregar.current = lista.recarregar
  })
  useBuscaDeReserva(() => recarregar.current(), SEGUNDOS_ENTRE_BUSCAS)
  useAoVivo(['chat', 'reconectou'], () => recarregar.current())

  const total = lista.dados?.length ?? 0
  // Mostra a mensagem mais nova rolando só a lista do chat, nunca a página inteira
  useEffect(() => {
    const caixa = rolagem.current
    if (caixa) caixa.scrollTop = caixa.scrollHeight
  }, [total])

  async function enviar(evento: FormEvent) {
    evento.preventDefault()
    if (!texto.trim()) return
    const enviada = await acao.executar(() => chat.enviar(campanhaId, texto.trim()))
    if (enviada) {
      setTexto('')
      lista.recarregar()
    }
  }

  return (
    <section className={`ds-folha ${folha.folha}`} aria-labelledby="chat">
      <h2 id="chat" className="ds-titulo">
        Chat da mesa
      </h2>
      {lista.dados?.length === 0 && <p>Ninguém escreveu ainda. Diga olá para a mesa.</p>}
      {lista.dados && lista.dados.length > 0 && (
        <ol ref={rolagem} className={estilo.lista} aria-label="Mensagens da mesa">
          {lista.dados.map((m) => (
            <li key={m.id} className={`${estilo.mensagem} ${m.souEu ? estilo.minha : ''}`}>
              <span className="ds-rotulo">
                {m.quem} · <time dateTime={m.criadoEm}>{horario(m.criadoEm)}</time>
              </span>
              <span className={estilo.texto}>{m.texto}</span>
            </li>
          ))}
        </ol>
      )}
      <Erro erro={acao.erro ?? lista.erro ?? null} />
      <form className={estilo.formulario} onSubmit={(e) => void enviar(e)}>
        <label className="ds-campo">
          <span>Mensagem</span>
          <input value={texto} onChange={(e) => setTexto(e.target.value)} maxLength={1000} autoComplete="off" />
        </label>
        <button className="ds-botao" disabled={acao.ocupado || !texto.trim()}>
          Enviar
        </button>
      </form>
    </section>
  )
}
