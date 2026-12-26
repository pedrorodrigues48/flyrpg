import { useEffect, useRef, useState, type ReactNode } from 'react'
import { combate as api, encontros } from '../../api/fly'
import type { Combatente, Modo, MudancaDeCombatente, Sistema } from '../../api/tipos'
import { BarraDePv } from '../../componentes/BarraDePv'
import { Erro } from '../../componentes/Erro'
import { FAIXAS } from '../../componentes/faixas'
import { PALAVRAS } from '../../sistemas/palavras'
import { AmeacaNoCombate } from '../op/mesa/AmeacaNoCombate'
import { AplicarDanoNoOp } from '../op/mesa/AplicarDanoNoOp'
import { CondicaoNoOp } from '../op/mesa/CondicaoNoOp'
import { IniciativaNoOp } from '../op/mesa/IniciativaNoOp'
import { AplicarDano } from './AplicarDano'
import { CondicaoNoCombate } from './CondicaoNoCombate'
import { FichaNoCombate } from './FichaNoCombate'
import { RegistroDoCombate } from './RegistroDoCombate'
import { useAoVivo, useBuscaDeReserva } from '../../mesa/contextoDaMesa'
import { useAcao, useCarregar } from '../../util/usarDados'
import estilo from './RastreadorDeIniciativa.module.css'

/** Até a mesa ao vivo (WebSocket) chegar, o combate é buscado de novo de tempos em tempos. */
const SEGUNDOS_ENTRE_BUSCAS = 4

/** O que cada sistema faz do seu jeito no combate. A ordem, a vez, o PV e o registro são iguais. */
const PARTES = {
  DND_5E: { Dano: AplicarDano, Ficha: FichaNoCombate, Condicao: CondicaoNoCombate, Iniciativa: MinhaIniciativa },
  OP: { Dano: AplicarDanoNoOp, Ficha: AmeacaNoCombate, Condicao: CondicaoNoOp, Iniciativa: IniciativaNoOp },
}

/** A ordem de iniciativa. O mestre conduz; os jogadores só acompanham (sem os números dos monstros). */
export function RastreadorDeIniciativa({
  campanhaId,
  sistema = 'DND_5E',
  souMestre,
  semCombate,
  aoChamar,
}: {
  campanhaId: number
  sistema?: Sistema
  souMestre: boolean
  /** O que ocupa o lugar enquanto ninguém luta. */
  semCombate?: ReactNode
  /** Avisa quando o combate espera por quem está olhando: é a vez dele ou falta rolar a iniciativa. */
  aoChamar?: (chamando: boolean) => void
}) {
  const atual = useCarregar(() => api.ver(campanhaId), `combate-${campanhaId}`)
  const acao = useAcao()
  const [aplicando, setAplicando] = useState(false)
  const { Dano, Iniciativa } = PARTES[sistema]
  const palavras = PALAVRAS[sistema]

  const recarregar = useRef(atual.recarregar)
  useEffect(() => {
    recarregar.current = atual.recarregar
  })
  useBuscaDeReserva(() => recarregar.current(), SEGUNDOS_ENTRE_BUSCAS)
  useAoVivo(['combate', 'reconectou'], () => recarregar.current())

  const combate = atual.dados
  const meu = combate?.ativo ? combate.combatentes.find((c) => c.meu) : undefined
  const chamando = !!meu && (meu.iniciativa === null || meu.id === combate?.turnoAtualId)
  const chamar = useRef(aoChamar)
  useEffect(() => {
    chamar.current = aoChamar
  })
  useEffect(() => chamar.current?.(chamando), [chamando])

  if (!combate) {
    if (!atual.erro) return null
    return (
      <div className={estilo.rastreador}>
        <Erro erro={atual.erro} />
        {semCombate}
      </div>
    )
  }

  async function executar(chamada: () => Promise<unknown>) {
    await acao.executar(chamada)
    atual.recarregar()
  }

  if (!combate.ativo) {
    if (!souMestre) return semCombate ? <div className={estilo.rastreador}>{semCombate}</div> : null
    return (
      <div className={estilo.rastreador}>
        {semCombate}
        <NovoCombate campanhaId={campanhaId} sistema={sistema} depois={atual.recarregar} />
        <RegistroDoCombate campanhaId={campanhaId} souMestre emAndamento={false} />
      </div>
    )
  }

  return (
    <section className={estilo.rastreador} aria-labelledby="iniciativa" data-em-combate="">
      <div className={estilo.topo}>
        <h2 id="iniciativa" className="ds-titulo">
          Iniciativa, rodada {combate.rodada}
        </h2>
        {souMestre && (
          <div className={estilo.botoes}>
            <button type="button" className="ds-botao ds-botao--contorno ds-botao--pequeno" onClick={() => void executar(() => api.rolarIniciativa(campanhaId))}>
              Rolar iniciativa
            </button>
            <button
              type="button"
              className="ds-botao ds-botao--perigo ds-botao--pequeno"
              onClick={() => {
                if (window.confirm(`Encerrar o combate? A ordem e os PV ${palavras.adversario === 'Monstro' ? 'dos monstros' : 'das ameaças'} somem.`)) void executar(() => api.encerrar(campanhaId))
              }}
            >
              Encerrar
            </button>
          </div>
        )}
      </div>
      <Erro erro={acao.erro} />
      {souMestre && aplicando && (
        <div data-painel-largo="">
          <Dano campanhaId={campanhaId} combatentes={combate.combatentes} depois={atual.recarregar} fechar={() => setAplicando(false)} />
        </div>
      )}

      {meu && meu.iniciativa === null && (
        <Iniciativa nome={meu.nome} ocupado={acao.ocupado} rolar={(como) => void executar(() => api.minhaIniciativa(campanhaId, como))} />
      )}
      {meu && meu.id === combate.turnoAtualId && <p className={estilo.suaVez}>É a sua vez, {meu.nome}.</p>}

      <ol className={estilo.ordem} aria-label="Ordem de iniciativa">
        {combate.combatentes.map((c) => (
          <Linha
            key={c.id}
            campanhaId={campanhaId}
            sistema={sistema}
            combatente={c}
            todos={combate.combatentes}
            recarregar={atual.recarregar}
            daVez={c.id === combate.turnoAtualId}
            souMestre={souMestre}
            mudar={(mudanca) => void executar(() => api.mudar(campanhaId, c.id, mudanca))}
            darCondicao={(condicao, rodadas) => void executar(() => api.darCondicao(campanhaId, c.id, condicao, rodadas))}
            tirarCondicao={(condicao) => void executar(() => api.tirarCondicao(campanhaId, c.id, condicao))}
            tirar={() => void executar(() => api.tirar(campanhaId, c.id))}
          />
        ))}
      </ol>
      <RegistroDoCombate campanhaId={campanhaId} souMestre={souMestre} emAndamento aoDesfazer={atual.recarregar} />
      {souMestre && (
        <div className={estilo.pe}>
          <button type="button" className="ds-botao ds-botao--contorno" aria-expanded={aplicando} onClick={() => setAplicando((a) => !a)}>
            Aplicar dano
          </button>
          <button type="button" className="ds-botao" onClick={() => void executar(() => api.proximoTurno(campanhaId))}>
            Próximo turno
          </button>
        </div>
      )}
    </section>
  )
}

/** Quem joga rola a própria iniciativa. O servidor soma o bônus da ficha e o que as condições mudam. */
function MinhaIniciativa({ nome, ocupado, rolar }: { nome: string; ocupado: boolean; rolar: (como: { modo: Modo }) => void }) {
  const [modo, setModo] = useState<Modo>('NORMAL')
  return (
    <div className={estilo.minha} role="group" aria-label="A sua iniciativa">
      <strong>O combate começou. Role a iniciativa de {nome}.</strong>
      <div className={estilo.emLinha}>
        <label className="ds-campo">
          <span>Como</span>
          <select value={modo} onChange={(e) => setModo(e.target.value as Modo)}>
            <option value="NORMAL">Normal</option>
            <option value="VANTAGEM">Vantagem</option>
            <option value="DESVANTAGEM">Desvantagem</option>
          </select>
        </label>
        <button type="button" className="ds-botao" disabled={ocupado} onClick={() => rolar({ modo })}>
          Rolar iniciativa
        </button>
      </div>
    </div>
  )
}

function NovoCombate({ campanhaId, sistema, depois }: { campanhaId: number; sistema: Sistema; depois: () => void }) {
  const palavras = PALAVRAS[sistema]
  const salvos = useCarregar(() => encontros.listar(campanhaId), `encontros-${campanhaId}`)
  const acao = useAcao()
  const [encontroId, setEncontroId] = useState('')
  const [grupo, setGrupo] = useState(true)

  async function comecar() {
    const feito = await acao.executar(() => api.comecar(campanhaId, encontroId ? Number(encontroId) : null, grupo))
    if (feito) depois()
  }

  return (
    <section className={estilo.rastreador} aria-labelledby="novo-combate">
      <h2 id="novo-combate" className="ds-titulo">
        Combate
      </h2>
      <p>Nenhum combate em andamento.</p>
      <div className={estilo.novo}>
        <label className="ds-campo">
          <span>Encontro</span>
          <select value={encontroId} onChange={(e) => setEncontroId(e.target.value)}>
            <option value="">Sem {palavras.adversarios.toLowerCase()}, só o grupo</option>
            {salvos.dados?.map((e) => (
              <option key={e.id} value={e.id ?? ''}>
                {e.nome}
              </option>
            ))}
          </select>
        </label>
        <label className={estilo.marcar}>
          <input type="checkbox" checked={grupo} onChange={(e) => setGrupo(e.target.checked)} />
          Incluir os {palavras.personagens.toLowerCase()} da mesa
        </label>
        <button type="button" className="ds-botao" disabled={acao.ocupado} onClick={() => void comecar()}>
          Começar combate
        </button>
      </div>
      <Erro erro={acao.erro} />
    </section>
  )
}

type LinhaProps = {
  campanhaId: number
  sistema: Sistema
  todos: Combatente[]
  recarregar: () => void
  combatente: Combatente
  daVez: boolean
  souMestre: boolean
  mudar: (mudanca: MudancaDeCombatente) => void
  darCondicao: (condicao: string, rodadas: number | null) => void
  tirarCondicao: (condicao: string) => void
  tirar: () => void
}

function Linha({ campanhaId, sistema, todos, recarregar, combatente: c, daVez, souMestre, mudar, darCondicao, tirarCondicao, tirar }: LinhaProps) {
  // Quem está na vez já vem com os botões; os outros abrem com um toque
  const [mexeu, setMexeu] = useState<boolean | null>(null)
  const opcoes = mexeu ?? daVez
  const [ficha, setFicha] = useState(false)
  const [condicionando, setCondicionando] = useState(false)
  const monstro = c.tipo === 'MONSTRO'
  const palavras = PALAVRAS[sistema]
  const { Ficha, Condicao } = PARTES[sistema]
  const comNumeros = c.pvAtual !== null && c.pvMaximo !== null

  return (
    <li className={estilo.linha} data-faixa={c.faixa} aria-current={daVez ? 'true' : undefined}>
      <span className={`ds-numero ${estilo.iniciativa}`} title="Iniciativa">
        {souMestre ? (
          <input
            key={c.iniciativa}
            type="number"
            aria-label={`Iniciativa de ${c.nome}`}
            defaultValue={c.iniciativa ?? ''}
            placeholder="—"
            onBlur={(e) => e.target.value !== '' && Number(e.target.value) !== c.iniciativa && mudar({ iniciativa: Number(e.target.value) })}
            onKeyDown={(e) => e.key === 'Enter' && e.currentTarget.blur()}
          />
        ) : (
          (c.iniciativa ?? '—')
        )}
      </span>

      <div className={estilo.quem}>
        <strong>{c.nome}</strong>
        <span className="ds-rotulo">
          {monstro ? palavras.adversario : palavras.personagem}
          {souMestre && c.classeDeArmadura !== null && `, ${palavras.defesa} ${c.classeDeArmadura}`}
        </span>
        {c.concentracao && <span className="ds-rotulo">Concentração: {c.concentracao}</span>}
      </div>

      <div className={estilo.vida}>
        {comNumeros ? (
          <span>
            <span className="ds-numero">{c.pvAtual}</span> / {c.pvMaximo}
          </span>
        ) : (
          <span className={estilo.faixa}>{FAIXAS[c.faixa]}</span>
        )}
      </div>
      {souMestre && (
        <button type="button" className={estilo.abrir} aria-expanded={opcoes} aria-label={`Opções de ${c.nome}`} onClick={() => setMexeu(!opcoes)} />
      )}
      {c.condicoes.length > 0 && (
        <ul className={estilo.condicoes} aria-label={`Condições de ${c.nome}`}>
          {c.condicoes.map((nome, i) => (
            <li key={nome}>
              {souMestre && c.codigosDasCondicoes[i] ? (
                <button
                  type="button"
                  className="ds-etiqueta"
                  title="Tirar a condição"
                  aria-label={`Tirar ${nome} de ${c.nome}`}
                  onClick={() => tirarCondicao(c.codigosDasCondicoes[i]!)}
                >
                  {nome}
                  {prazo(c.rodadasDasCondicoes[i])} ×
                </button>
              ) : (
                <span className="ds-etiqueta">
                  {nome}
                  {prazo(c.rodadasDasCondicoes[i])}
                </span>
              )}
            </li>
          ))}
        </ul>
      )}
      <div className={estilo.barraDePv}>
        <BarraDePv faixa={c.faixa} atual={c.pvAtual} maximo={c.pvMaximo} />
      </div>

      {souMestre && opcoes && (
        <div className={estilo.acoes}>
          {monstro && c.pvAtual !== null && (
          <span className={estilo.ajustes} role="group" aria-label={`PV de ${c.nome}`}>
            {[-5, -1, 1, 5].map((delta) => (
              <button
                key={delta}
                type="button"
                className="ds-botao ds-botao--contorno ds-botao--pequeno"
                onClick={() => mudar({ pvAtual: Math.max(0, c.pvAtual! + delta) })}
              >
                {delta > 0 ? `+${delta}` : `−${-delta}`}
              </button>
            ))}
          </span>
          )}
          {c.temFicha && (
            <button
              type="button"
              className="ds-botao ds-botao--contorno ds-botao--pequeno"
              aria-expanded={ficha}
              aria-label={`Ações de ${c.nome}`}
              onClick={() => setFicha((f) => !f)}
            >
              Ações
            </button>
          )}
          <button
            type="button"
            className="ds-botao ds-botao--contorno ds-botao--pequeno"
            aria-expanded={condicionando}
            aria-label={`Condição em ${c.nome}`}
            onClick={() => setCondicionando((x) => !x)}
          >
            Condição
          </button>
          <button type="button" className="ds-botao ds-botao--perigo ds-botao--pequeno" onClick={tirar} aria-label={`Tirar ${c.nome} do combate`}>
            Tirar
          </button>
        </div>
      )}
      {souMestre && opcoes && condicionando && (
        <div className={estilo.aberta}>
          <Condicao
            combatente={c}
            dar={(condicao, rodadas) => {
              darCondicao(condicao, rodadas)
              setCondicionando(false)
            }}
            concentrar={(magia) => {
              mudar({ concentracao: magia })
              setCondicionando(false)
            }}
          />
        </div>
      )}
      {souMestre && opcoes && ficha && c.temFicha && (
        <div className={estilo.aberta} data-painel-largo="">
          <Ficha campanhaId={campanhaId} combatente={c} todos={todos} recarregar={recarregar} />
        </div>
      )}
    </li>
  )
}

/** " (3)": quantos turnos dela ainda faltam. */
function prazo(rodadas: number | null | undefined): string {
  return rodadas ? ` (${rodadas})` : ''
}
