import { useState, type FormEvent } from 'react'
import { Link, useParams } from 'react-router'
import { calendario as api, campanhas } from '../../api/fly'
import type { Calendario, DataDoMundo, MesDoMundo, NotaDoCalendario } from '../../api/tipos'
import { Carregando } from '../../componentes/Carregando'
import { Erro } from '../../componentes/Erro'
import { useAoVivo } from '../../mesa/contextoDaMesa'
import { ProvedorDaMesa } from '../../mesa/ProvedorDaMesa'
import { temaDoSistema, useTema } from '../../tema/tema'
import { useAcao, useCarregar } from '../../util/usarDados'
import folha from './Campanha.module.css'
import estilo from './CalendarioDoMundo.module.css'

export function CalendarioDoMundo() {
  const campanhaId = Number(useParams().id)
  const campanha = useCarregar(() => campanhas.ver(campanhaId), `campanha-${campanhaId}`)
  useTema(temaDoSistema(campanha.dados?.sistema))
  if (!campanha.dados) return campanha.erro ? <Erro erro={campanha.erro} /> : <Carregando />
  return (
    <ProvedorDaMesa campanhaId={campanhaId}>
      <div className={folha.pagina}>
        <div className={folha.cabecalho}>
          <h1>Calendário do mundo</h1>
          <Link to={`/campanhas/${campanhaId}`} className="ds-botao ds-botao--contorno ds-botao--pequeno">
            Voltar à campanha
          </Link>
        </div>
        <CalendarioAberto campanhaId={campanhaId} souMestre={campanha.dados.meuPapel === 'MESTRE'} />
      </div>
    </ProvedorDaMesa>
  )
}

function CalendarioAberto({ campanhaId, souMestre }: { campanhaId: number; souMestre: boolean }) {
  /** null = o mês de hoje no mundo. */
  const [mes, setMes] = useState<DataDoMundo | null>(null)
  const [dia, setDia] = useState<number | null>(null)
  const [montando, setMontando] = useState(false)
  const pagina = useCarregar(() => api.ver(campanhaId, mes), `calendario-${campanhaId}-${mes ? `${mes.ano}-${mes.mes}` : 'hoje'}`)
  const acao = useAcao()
  useAoVivo(['calendario', 'reconectou'], pagina.recarregar)

  const c = pagina.dados
  if (!c) return pagina.erro ? <Erro erro={pagina.erro} /> : <Carregando />
  if (!c.montado && !souMestre) return <p>O mestre ainda não montou o calendário deste mundo.</p>

  async function mudar(chamada: () => Promise<unknown>, voltarParaHoje = false) {
    const feito = await acao.executar(async () => {
      await chamada()
      return true
    })
    if (!feito) return false
    if (voltarParaHoje) irPara(null)
    pagina.recarregar()
    return true
  }

  function irPara(novo: DataDoMundo | null) {
    setMes(novo)
    setDia(null)
  }

  if (!c.montado || montando) {
    return (
      <Montar
        calendario={c}
        erro={acao.erro}
        ocupado={acao.ocupado}
        salvar={async (pedido) => {
          if (await mudar(() => api.montar(campanhaId, pedido), true)) setMontando(false)
        }}
        cancelar={c.montado ? () => setMontando(false) : null}
      />
    )
  }

  const { vendo } = c
  const ehHoje = (d: number) => c.hoje.ano === vendo.ano && c.hoje.mes === vendo.mes && c.hoje.dia === d
  const notasDe = (d: number) => c.notas.filter((n) => n.data.dia === d)
  const escolhido = dia ?? (ehHoje(c.hoje.dia) ? c.hoje.dia : null)

  return (
    <section className={`ds-folha ${folha.folha}`} aria-label="Calendário">
      <p>
        Hoje: <strong>{c.hojeEscrito}</strong>
      </p>
      <Erro erro={acao.erro} />
      {souMestre && <PassarDias ocupado={acao.ocupado} passar={(dias) => void mudar(() => api.avancar(campanhaId, dias), true)} />}

      <div className={estilo.navegar}>
        <button type="button" className="ds-botao ds-botao--contorno ds-botao--pequeno" disabled={!vendo.anterior} onClick={() => irPara(vendo.anterior)}>
          Mês anterior
        </button>
        <h2 className="ds-titulo">
          {vendo.nome}, ano {vendo.ano}
        </h2>
        <button type="button" className="ds-botao ds-botao--contorno ds-botao--pequeno" disabled={!vendo.proximo} onClick={() => irPara(vendo.proximo)}>
          Próximo mês
        </button>
      </div>

      <div className={estilo.mes} style={{ gridTemplateColumns: `repeat(${c.semana.length || 7}, minmax(0, 1fr))` }}>
        {c.semana.map((s, i) => (
          <span key={i} className={estilo.semana} title={s}>
            {s}
          </span>
        ))}
        {Array.from({ length: Math.max(0, vendo.comecaEm) }, (_, i) => (
          <span key={`vazio-${i}`} />
        ))}
        {Array.from({ length: vendo.dias }, (_, i) => i + 1).map((d) => {
          const quantas = notasDe(d).length
          return (
            <button
              key={d}
              type="button"
              className={estilo.dia}
              data-hoje={ehHoje(d) || undefined}
              aria-pressed={d === escolhido}
              aria-label={`Dia ${d}${ehHoje(d) ? ', hoje' : ''}${quantas ? `, ${quantas} ${quantas === 1 ? 'nota' : 'notas'}` : ''}`}
              onClick={() => setDia(d)}
            >
              {d}
              {quantas > 0 && <span className={estilo.marca} />}
            </button>
          )
        })}
      </div>

      {escolhido && (
        <Dia
          key={`${vendo.ano}-${vendo.mes}-${escolhido}`}
          data={{ ano: vendo.ano, mes: vendo.mes, dia: escolhido }}
          titulo={`${escolhido} de ${vendo.nome}`}
          notas={notasDe(escolhido)}
          souMestre={souMestre}
          ocupado={acao.ocupado}
          campanhaId={campanhaId}
          mudar={mudar}
        />
      )}
      {!escolhido && <p className="ds-rotulo">Toque num dia para ver as notas dele.</p>}

      {souMestre && (
        <button type="button" className={`ds-botao ds-botao--contorno ${estilo.aEsquerda}`} onClick={() => setMontando(true)}>
          Mudar os meses, a semana ou a data
        </button>
      )}
    </section>
  )
}

function PassarDias({ ocupado, passar }: { ocupado: boolean; passar: (dias: number) => void }) {
  const [dias, setDias] = useState('7')
  return (
    <form
      className={estilo.passar}
      onSubmit={(e) => {
        e.preventDefault()
        passar(Number(dias) || 0)
      }}
    >
      <button type="button" className="ds-botao" disabled={ocupado} onClick={() => passar(1)}>
        Passar 1 dia
      </button>
      <label className="ds-campo">
        <span>Dias (negativo volta)</span>
        <input type="number" min={-100000} max={100000} value={dias} onChange={(e) => setDias(e.target.value)} />
      </label>
      <button className="ds-botao ds-botao--contorno" disabled={ocupado}>
        Passar
      </button>
    </form>
  )
}

type DoDia = {
  campanhaId: number
  data: DataDoMundo
  titulo: string
  notas: NotaDoCalendario[]
  souMestre: boolean
  ocupado: boolean
  mudar: (chamada: () => Promise<unknown>) => Promise<boolean>
}

function Dia({ campanhaId, data, titulo, notas, souMestre, ocupado, mudar }: DoDia) {
  const [texto, setTexto] = useState('')
  const [revelada, setRevelada] = useState(false)

  async function anotar(evento: FormEvent) {
    evento.preventDefault()
    if (await mudar(() => api.anotar(campanhaId, { data, texto, revelada }))) setTexto('')
  }

  return (
    <div className={estilo.doDia}>
      <h3>{titulo}</h3>
      {notas.length === 0 && <p>Nenhuma nota neste dia.</p>}
      <ul className={folha.linhas}>
        {notas.map((n) => (
          <li key={n.id}>
            <span className={folha.principal}>{n.texto}</span>
            {souMestre && (
              <>
                <span className="ds-etiqueta">{n.revelada ? 'Revelada' : 'Só você vê'}</span>
                <button
                  type="button"
                  className="ds-botao ds-botao--contorno ds-botao--pequeno"
                  disabled={ocupado}
                  onClick={() => void mudar(() => api.mudarNota(campanhaId, n.id, { data: n.data, texto: n.texto, revelada: !n.revelada }))}
                >
                  {n.revelada ? 'Esconder' : 'Revelar'}
                </button>
                <button
                  type="button"
                  className="ds-botao ds-botao--perigo ds-botao--pequeno"
                  disabled={ocupado}
                  onClick={() => void mudar(() => api.apagarNota(campanhaId, n.id))}
                >
                  Apagar
                </button>
              </>
            )}
          </li>
        ))}
      </ul>
      {souMestre && (
        <form className={folha.formulario} onSubmit={(e) => void anotar(e)}>
          <label className="ds-campo">
            <span>Nova nota</span>
            <input value={texto} maxLength={300} required placeholder="Festa da colheita" onChange={(e) => setTexto(e.target.value)} />
          </label>
          <label className={estilo.marcar}>
            <input type="checkbox" checked={revelada} onChange={(e) => setRevelada(e.target.checked)} />
            Os jogadores veem
          </label>
          <button className="ds-botao ds-botao--contorno" disabled={ocupado}>
            Anotar
          </button>
        </form>
      )}
    </div>
  )
}

type DeMontar = {
  calendario: Calendario
  erro: ReturnType<typeof useAcao>['erro']
  ocupado: boolean
  salvar: (pedido: { meses: MesDoMundo[]; semana: string[]; hoje: DataDoMundo }) => Promise<void>
  cancelar: (() => void) | null
}

/** Os meses num campo só, um por linha: é mais rápido que vinte caixinhas, e dá para colar pronto. */
function Montar({ calendario, erro, ocupado, salvar, cancelar }: DeMontar) {
  const [meses, setMeses] = useState(calendario.meses.map((m) => `${m.nome} ${m.dias}`).join('\n'))
  const [semana, setSemana] = useState(calendario.semana.join('\n'))
  const [hoje, setHoje] = useState({ ano: String(calendario.hoje.ano), mes: calendario.hoje.mes, dia: String(calendario.hoje.dia) })
  const lidos = lerMeses(meses)

  return (
    <form
      className={`ds-folha ${folha.folha}`}
      aria-label="Montar o calendário"
      onSubmit={(e) => {
        e.preventDefault()
        void salvar({
          meses: lidos,
          semana: semana.split('\n').map((s) => s.trim()).filter(Boolean),
          hoje: { ano: Number(hoje.ano), mes: Math.min(hoje.mes, lidos.length), dia: Number(hoje.dia) },
        })
      }}
    >
      {!calendario.montado && <p>Começa com o nosso ano. Troque os nomes e os tamanhos pelos do seu mundo.</p>}
      <div className={estilo.duas}>
        <label className="ds-campo">
          <span>Meses, um por linha: nome e quantos dias</span>
          <textarea rows={12} value={meses} required onChange={(e) => setMeses(e.target.value)} />
        </label>
        <label className="ds-campo">
          <span>Dias da semana, um por linha (vazio = sem semana)</span>
          <textarea rows={12} value={semana} onChange={(e) => setSemana(e.target.value)} />
        </label>
      </div>
      <fieldset className={estilo.hoje}>
        <legend className="ds-rotulo">Que dia é hoje no mundo</legend>
        <label className="ds-campo">
          <span>Dia</span>
          <input type="number" min={1} max={100} required value={hoje.dia} onChange={(e) => setHoje({ ...hoje, dia: e.target.value })} />
        </label>
        <label className="ds-campo">
          <span>Mês</span>
          <select value={Math.min(hoje.mes, lidos.length || 1)} onChange={(e) => setHoje({ ...hoje, mes: Number(e.target.value) })}>
            {lidos.map((m, i) => (
              <option key={i} value={i + 1}>
                {m.nome}
              </option>
            ))}
          </select>
        </label>
        <label className="ds-campo">
          <span>Ano</span>
          <input type="number" min={1} max={99999} required value={hoje.ano} onChange={(e) => setHoje({ ...hoje, ano: e.target.value })} />
        </label>
      </fieldset>
      <Erro erro={erro} />
      <div className={folha.acoes}>
        <button className="ds-botao" disabled={ocupado}>
          Salvar o calendário
        </button>
        {cancelar && (
          <button type="button" className="ds-botao ds-botao--contorno" onClick={cancelar}>
            Cancelar
          </button>
        )}
      </div>
    </form>
  )
}

/** "Lua Alta 28" vira { nome: 'Lua Alta', dias: 28 }. Sem número, 30 dias. Quem confere é a API. */
function lerMeses(texto: string): MesDoMundo[] {
  return texto
    .split('\n')
    .map((l) => l.trim())
    .filter(Boolean)
    .map((l) => {
      const partes = /^(.*?)[\s:,-]+(\d+)$/.exec(l)
      return partes ? { nome: partes[1]!, dias: Number(partes[2]) } : { nome: l, dias: 30 }
    })
}
