import { useEffect, useRef, useState } from 'react'
import { combate as api, encontros } from '../../api/fly'
import type { Combatente, FaixaDePv, Modo, MudancaDeCombatente } from '../../api/tipos'
import { Erro } from '../../componentes/Erro'
import { AplicarDano } from './AplicarDano'
import { CondicaoNoCombate } from './CondicaoNoCombate'
import { FichaNoCombate } from './FichaNoCombate'
import { RegistroDoCombate } from './RegistroDoCombate'
import { useAoVivo, useBuscaDeReserva } from '../../mesa/contextoDaMesa'
import { useAcao, useCarregar } from '../../util/usarDados'
import estilo from './RastreadorDeIniciativa.module.css'

const FAIXAS: Record<FaixaDePv, string> = {
  CHEIO: 'Bem',
  BAIXO: 'Ferido',
  CRITICO: 'Muito ferido',
  CAIDO: 'Caído',
  MORTO: 'Morto',
}

/** Até a mesa ao vivo (WebSocket) chegar, o combate é buscado de novo de tempos em tempos. */
const SEGUNDOS_ENTRE_BUSCAS = 4

/** A ordem de iniciativa. O mestre conduz; os jogadores só acompanham (sem os números dos monstros). */
export function RastreadorDeIniciativa({
  campanhaId,
  souMestre,
  emFolha = false,
}: {
  campanhaId: number
  souMestre: boolean
  /** Desenha o rastreador como uma folha própria (na tela dos jogadores, onde ele só aparece durante o combate). */
  emFolha?: boolean
}) {
  const atual = useCarregar(() => api.ver(campanhaId), `combate-${campanhaId}`)
  const acao = useAcao()
  const [aplicando, setAplicando] = useState(false)

  const recarregar = useRef(atual.recarregar)
  useEffect(() => {
    recarregar.current = atual.recarregar
  })
  useBuscaDeReserva(() => recarregar.current(), SEGUNDOS_ENTRE_BUSCAS)
  useAoVivo(['combate', 'reconectou'], () => recarregar.current())

  const combate = atual.dados
  if (!combate) return atual.erro ? <Erro erro={atual.erro} /> : null

  async function executar(chamada: () => Promise<unknown>) {
    await acao.executar(chamada)
    atual.recarregar()
  }

  const meu = combate.combatentes.find((c) => c.meu)

  if (!combate.ativo) {
    return souMestre ? (
      <div className={estilo.rastreador}>
        <NovoCombate campanhaId={campanhaId} depois={atual.recarregar} />
        <RegistroDoCombate campanhaId={campanhaId} souMestre emAndamento={false} />
      </div>
    ) : null
  }

  return (
    <section className={`${estilo.rastreador} ${emFolha ? `ds-folha ${estilo.folha}` : ''}`} aria-labelledby="iniciativa">
      <div className={estilo.topo}>
        <h3 id="iniciativa" className="ds-titulo">
          Iniciativa · rodada {combate.rodada}
        </h3>
        {souMestre && (
          <div className={estilo.botoes}>
            <button type="button" className="ds-botao ds-botao--contorno ds-botao--pequeno" onClick={() => void executar(() => api.rolarIniciativa(campanhaId))}>
              Rolar iniciativa
            </button>
            <button type="button" className="ds-botao ds-botao--pequeno" onClick={() => void executar(() => api.proximoTurno(campanhaId))}>
              Próximo turno
            </button>
            <button type="button" className="ds-botao ds-botao--contorno ds-botao--pequeno" aria-expanded={aplicando} onClick={() => setAplicando((a) => !a)}>
              Aplicar dano
            </button>
            <button
              type="button"
              className="ds-botao ds-botao--perigo ds-botao--pequeno"
              onClick={() => {
                if (window.confirm('Encerrar o combate? A ordem e os PV dos monstros somem.')) void executar(() => api.encerrar(campanhaId))
              }}
            >
              Encerrar
            </button>
          </div>
        )}
      </div>
      <Erro erro={acao.erro} />
      {souMestre && aplicando && (
        <AplicarDano campanhaId={campanhaId} combatentes={combate.combatentes} depois={atual.recarregar} fechar={() => setAplicando(false)} />
      )}

      {meu && meu.iniciativa === null && (
        <MinhaIniciativa nome={meu.nome} ocupado={acao.ocupado} rolar={(modo) => void executar(() => api.minhaIniciativa(campanhaId, modo))} />
      )}
      {meu && meu.id === combate.turnoAtualId && <p className={estilo.suaVez}>É a sua vez, {meu.nome}.</p>}

      <ol className={estilo.ordem} aria-label="Ordem de iniciativa">
        {combate.combatentes.map((c) => (
          <Linha
            key={c.id}
            campanhaId={campanhaId}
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
    </section>
  )
}

/** Quem joga rola a própria iniciativa. O servidor soma o bônus da ficha e o que as condições mudam. */
function MinhaIniciativa({ nome, ocupado, rolar }: { nome: string; ocupado: boolean; rolar: (modo: Modo) => void }) {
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
        <button type="button" className="ds-botao" disabled={ocupado} onClick={() => rolar(modo)}>
          Rolar iniciativa
        </button>
      </div>
    </div>
  )
}

function NovoCombate({ campanhaId, depois }: { campanhaId: number; depois: () => void }) {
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
      <h3 id="novo-combate" className="ds-titulo">
        Iniciativa
      </h3>
      <p>Nenhum combate em andamento.</p>
      <div className={estilo.novo}>
        <label className="ds-campo">
          <span>Encontro</span>
          <select value={encontroId} onChange={(e) => setEncontroId(e.target.value)}>
            <option value="">Sem monstros (adiciono depois)</option>
            {salvos.dados?.map((e) => (
              <option key={e.id} value={e.id ?? ''}>
                {e.nome}
              </option>
            ))}
          </select>
        </label>
        <label className={estilo.marcar}>
          <input type="checkbox" checked={grupo} onChange={(e) => setGrupo(e.target.checked)} />
          Incluir os personagens da mesa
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

function Linha({ campanhaId, todos, recarregar, combatente: c, daVez, souMestre, mudar, darCondicao, tirarCondicao, tirar }: LinhaProps) {
  const [ficha, setFicha] = useState(false)
  const [condicionando, setCondicionando] = useState(false)
  const monstro = c.tipo === 'MONSTRO'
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
          {monstro ? 'Monstro' : 'Personagem'}
          {souMestre && c.classeDeArmadura !== null && ` · CA ${c.classeDeArmadura}`}
        </span>
        {c.concentracao && <span className="ds-rotulo">Concentração: {c.concentracao}</span>}
        {c.condicoes.length > 0 && (
          <ul className={estilo.condicoes} aria-label={`Condições de ${c.nome}`}>
            {c.condicoes.map((nome, i) => (
              <li key={nome}>
                {souMestre ? (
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
      </div>

      <div className={estilo.vida}>
        {comNumeros ? (
          <span>
            <span className="ds-numero">{c.pvAtual}</span> / {c.pvMaximo}
          </span>
        ) : (
          <span className={estilo.faixa}>{FAIXAS[c.faixa]}</span>
        )}
        {souMestre && monstro && c.pvAtual !== null && (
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
      </div>

      {souMestre && (
        <div className={estilo.acoes}>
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
      {souMestre && condicionando && (
        <div className={estilo.aberta}>
          <CondicaoNoCombate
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
      {souMestre && ficha && c.temFicha && (
        <div className={estilo.aberta}>
          <FichaNoCombate campanhaId={campanhaId} combatente={c} todos={todos} recarregar={recarregar} />
        </div>
      )}
    </li>
  )
}

/** " (3)": quantos turnos dela ainda faltam. */
function prazo(rodadas: number | null | undefined): string {
  return rodadas ? ` (${rodadas})` : ''
}
