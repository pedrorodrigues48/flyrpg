import { useEffect, useRef, useState, type FormEvent } from 'react'
import { chat, rolagens } from '../../api/fly'
import type { MensagemDoChat, RolagemNaMesa, Sistema } from '../../api/tipos'
import { Erro } from '../../componentes/Erro'
import { BotoesDeDado } from '../../dados/BotoesDeDado'
import { useBandeja, useDestinoDaRolagem } from '../../dados/contexto'
import { ModoDoD20 } from '../../dados/ModoDoD20'
import { Resultado } from '../../dados/Resultado'
import { useAoVivo, useBuscaDeReserva } from '../../mesa/contextoDaMesa'
import { ResultadoDoOp } from '../../sistemas/op/BandejaDoOp'
import { TesteLivre } from '../../sistemas/op/TesteLivre'
import { horario, sinal } from '../../util/formato'
import { useAcao, useCarregar } from '../../util/usarDados'
import estilo from './DadosDaMesa.module.css'

/** Sem a mesa ao vivo (WebSocket), a conversa e as rolagens são buscadas de novo de tempos em tempos. */
const SEGUNDOS_ENTRE_BUSCAS = 5

type Props = {
  campanhaId: number
  sistema?: Sistema
  souMestre: boolean
  className?: string
  /** No celular, se este é o painel na tela. */
  aberto?: boolean
}

/** Rolar na mesa, ver o que todo mundo rolou e conversar, numa coluna só. */
export function DadosDaMesa({ campanhaId, sistema = 'DND_5E', souMestre, className, aberto = true }: Props) {
  useDestinoDaRolagem(undefined, campanhaId)
  const bandeja = useBandeja()
  const roladas = useCarregar(() => rolagens.daMesa(campanhaId), `rolagens-${campanhaId}`)
  const mensagens = useCarregar(() => chat.listar(campanhaId), `chat-${campanhaId}`)
  const [expressao, setExpressao] = useState('1d20')
  const [descricao, setDescricao] = useState('')
  const [secreta, setSecreta] = useState(false)

  const recarregar = useRef({ rolagens: roladas.recarregar, conversa: mensagens.recarregar })
  useEffect(() => {
    recarregar.current = { rolagens: roladas.recarregar, conversa: mensagens.recarregar }
  })
  useBuscaDeReserva(() => {
    recarregar.current.rolagens()
    recarregar.current.conversa()
  }, SEGUNDOS_ENTRE_BUSCAS)
  useAoVivo(['rolagem', 'reconectou'], () => recarregar.current.rolagens())
  useAoVivo(['chat', 'reconectou'], () => recarregar.current.conversa())

  // Quem rolou vê a própria rolagem na hora
  const minha = bandeja.ultima?.id
  useEffect(() => {
    recarregar.current.rolagens()
  }, [minha])

  function rolar(evento: FormEvent) {
    evento.preventDefault()
    void bandeja.rolar(expressao.trim(), descricao.trim() || undefined, secreta)
  }

  const ultima = roladas.dados?.[0]
  // A que já estava lá quando a tela abriu não gira de novo
  const [noComeco, setNoComeco] = useState<number | null>()
  if (noComeco === undefined && roladas.dados) setNoComeco(ultima?.rolagem.id ?? null)
  return (
    <section className={`ds-folha ${estilo.dados} ${className ?? ''}`} aria-labelledby="dados-da-mesa">
      <h2 id="dados-da-mesa" className="so-leitor">
        Dados, conversa e rolagens
      </h2>

      <output className={estilo.resultado} aria-live="polite">
        {ultima ? (
          <>
            <span className={estilo.quem}>
              {ultima.personagem ?? ultima.quem}
              {ultima.secreta && ' (só você vê)'}
            </span>
            {sistema === 'OP' ? (
              <ResultadoDoOp rolagem={ultima.rolagem} parada={ultima.rolagem.id === noComeco} />
            ) : (
              <Resultado rolagem={ultima.rolagem} parada={ultima.rolagem.id === noComeco} />
            )}
          </>
        ) : (
          <p className="ds-rotulo">Role um dado: o resultado aparece aqui para a mesa toda.</p>
        )}
      </output>

      {sistema === 'OP' ? <TesteLivre secreta={secreta} /> : <ModoDoD20 />}
      <BotoesDeDado secreta={secreta} />
      {souMestre && (
        <label className={estilo.secreta}>
          <input type="checkbox" className="ds-marca" checked={secreta} onChange={(e) => setSecreta(e.target.checked)} />
          Rolagem secreta
        </label>
      )}
      <details className={estilo.outra}>
        <summary>Escrever a rolagem</summary>
        <form className={estilo.formulario} onSubmit={rolar}>
          <label className="ds-campo">
            <span>Dados</span>
            <input value={expressao} onChange={(e) => setExpressao(e.target.value)} required spellCheck={false} autoComplete="off" />
          </label>
          <label className="ds-campo">
            <span>Para quê</span>
            <input value={descricao} onChange={(e) => setDescricao(e.target.value)} maxLength={80} />
          </label>
          <button className="ds-botao" disabled={bandeja.ocupado}>
            Rolar na mesa
          </button>
        </form>
      </details>
      <Erro erro={bandeja.erro ?? roladas.erro ?? null} />

      <Conversa
        campanhaId={campanhaId}
        mensagens={mensagens.dados}
        roladas={roladas.dados}
        erro={mensagens.erro ?? null}
        aberto={aberto}
        aoEnviar={mensagens.recarregar}
      />
    </section>
  )
}

type Linha = { chave: string; quando: string } & ({ mensagem: MensagemDoChat } | { rolada: RolagemNaMesa })

/** Uma lista só, na ordem em que aconteceu: a mais nova embaixo, perto de onde se escreve. */
function emOrdem(mensagens: MensagemDoChat[], roladas: RolagemNaMesa[]): Linha[] {
  return [
    ...mensagens.map((m) => ({ chave: `m${m.id}`, quando: m.criadoEm, mensagem: m })),
    ...roladas.map((r) => ({ chave: `r${r.rolagem.id}`, quando: r.rolagem.criadoEm, rolada: r })),
  ].sort((a, b) => a.quando.localeCompare(b.quando))
}

type PropsDaConversa = {
  campanhaId: number
  mensagens?: MensagemDoChat[]
  roladas?: RolagemNaMesa[]
  erro: Parameters<typeof Erro>[0]['erro']
  aberto: boolean
  aoEnviar: () => void
}

function Conversa({ campanhaId, mensagens, roladas, erro, aberto, aoEnviar }: PropsDaConversa) {
  const acao = useAcao()
  const [texto, setTexto] = useState('')
  const caixa = useRef<HTMLOListElement>(null)
  const linhas = emOrdem(mensagens ?? [], roladas ?? [])

  // Mostra a mais nova rolando só esta lista, nunca a página inteira
  const nova = linhas.at(-1)?.chave
  useEffect(() => {
    if (caixa.current) caixa.current.scrollTop = caixa.current.scrollHeight
  }, [nova, aberto])

  async function enviar(evento: FormEvent) {
    evento.preventDefault()
    if (!texto.trim()) return
    const enviada = await acao.executar(() => chat.enviar(campanhaId, texto.trim()))
    if (enviada) {
      setTexto('')
      aoEnviar()
    }
  }

  return (
    <div className={estilo.conversa}>
      <h3>Conversa e rolagens</h3>
      {mensagens && linhas.length === 0 && <p>Ninguém escreveu nem rolou ainda. Diga olá para a mesa.</p>}
      {/* Uma lista que rola precisa receber o foco para quem usa só o teclado */}
      <ol ref={caixa} className={estilo.linhas} aria-label="Conversa e rolagens da mesa" tabIndex={linhas.length ? 0 : undefined}>
        {linhas.map((l) => ('mensagem' in l ? <Mensagem key={l.chave} mensagem={l.mensagem} /> : <Rolada key={l.chave} linha={l.rolada} />))}
      </ol>
      <Erro erro={acao.erro ?? erro} />
      <form className={estilo.escrever} onSubmit={(e) => void enviar(e)}>
        <label className="ds-campo">
          <span className="so-leitor">Mensagem</span>
          <input value={texto} onChange={(e) => setTexto(e.target.value)} maxLength={1000} autoComplete="off" placeholder="Escreva para a mesa" />
        </label>
        <button className="ds-botao ds-botao--contorno" disabled={acao.ocupado || !texto.trim()}>
          Enviar
        </button>
      </form>
    </div>
  )
}

const Hora = ({ iso }: { iso: string }) => (
  <time className="ds-rotulo" dateTime={iso}>
    {horario(iso)}
  </time>
)

function Mensagem({ mensagem: m }: { mensagem: MensagemDoChat }) {
  return (
    <li>
      <span className={estilo.cabeca}>
        <strong>{m.quem}</strong>
        <Hora iso={m.criadoEm} />
      </span>
      <span className={estilo.texto}>{m.texto}</span>
    </li>
  )
}

function Rolada({ linha: { quem, personagem, secreta, rolagem: r } }: { linha: RolagemNaMesa }) {
  return (
    <li>
      <span className={estilo.cabeca}>
        <span>
          <strong>{personagem ?? quem}</strong>
          {r.descricao && `: ${r.descricao}`}
        </span>
        <Hora iso={r.criadoEm} />
      </span>
      <span className={estilo.conta}>
        <strong className={r.vinteNatural ? estilo.critico : r.umNatural ? estilo.falha : undefined}>{r.total}</strong>
        <span className="ds-rotulo">
          {r.expressao} (
          {r.dados.map((d, i) => (
            <span key={i}>
              {i > 0 && ', '}
              {d.descartado ? <s>{d.valor}</s> : `${d.sinal < 0 ? '−' : ''}${d.valor}`}
            </span>
          ))}
          {r.bonus !== 0 && `, ${sinal(r.bonus)}`}){r.vinteNatural && ', 20 natural'}
          {r.umNatural && ', 1 natural'}
        </span>
        {secreta && <span className="ds-etiqueta">Secreta</span>}
      </span>
    </li>
  )
}
