import { useState } from 'react'
import { mesaDoOp, type AcaoRolada, type PresencaRolada } from '../../../api/mesaDoOp'
import type { Combatente, Rolagem } from '../../../api/tipos'
import { Erro } from '../../../componentes/Erro'
import { Passos } from '../../../sistemas/op/Passos'
import { sinal } from '../../../util/formato'
import { useAcao, useCarregar } from '../../../util/usarDados'
import estilo from '../../campanha/AplicarDano.module.css'
import { DetalheDaAmeaca } from '../DetalheDaAmeaca'
import { useCatalogoDoOp } from '../usarCatalogo'
import { AplicarDanoNoOp } from './AplicarDanoNoOp'

type Props = { campanhaId: number; combatente: Combatente; todos: Combatente[]; recarregar: () => void }
type Rolada = { acao: AcaoRolada } | { presenca: PresencaRolada }

/** A ficha da ameaça dentro do combate: o mestre rola a ação, ou o susto de vê-la, e já aplica o dano. */
export function AmeacaNoCombate({ campanhaId, combatente, todos, recarregar }: Props) {
  const ficha = useCarregar(() => mesaDoOp.ameaca(campanhaId, combatente.id), `ameaca-do-combatente-${combatente.id}`)
  const catalogo = useCatalogoDoOp()
  const acao = useAcao()
  const [dadosAMais, setDadosAMais] = useState(0)
  const [naVistaDaMesa, setNaVistaDaMesa] = useState(false)
  // O número muda a cada rolagem, para o painel do dano começar do zero
  const [rolada, setRolada] = useState<{ vez: number; oQue: Rolada } | null>(null)

  async function rolar(fazer: () => Promise<Rolada>) {
    const oQue = await acao.executar(fazer)
    if (oQue) setRolada((antes) => ({ vez: (antes?.vez ?? 0) + 1, oQue }))
  }

  const erro = ficha.erro ?? catalogo.erro
  if (erro) return <Erro erro={erro} />
  if (!ficha.dados || !catalogo.dados) return <p className="ds-rotulo">Carregando a ficha...</p>
  const painel = { campanhaId, depois: recarregar, fechar: () => setRolada(null) }
  return (
    <div className={estilo.painel}>
      <div className={estilo.linha}>
        <Passos rotulo="Dados a mais no ataque" valor={dadosAMais} minimo={-5} maximo={5} mudar={setDadosAMais} mostrar={dadosAMais === 0 ? '0' : sinal(dadosAMais)} />
        <label className={estilo.marcar}>
          <input type="checkbox" checked={naVistaDaMesa} onChange={(e) => setNaVistaDaMesa(e.target.checked)} />
          Mostrar a rolagem para a mesa
        </label>
      </div>
      {ficha.dados.presenca && (
        <div>
          <button
            type="button" className="ds-botao ds-botao--contorno ds-botao--pequeno" disabled={acao.ocupado}
            onClick={() => void rolar(async () => ({ presenca: await mesaDoOp.presenca(campanhaId, combatente.id, naVistaDaMesa) }))}
          >
            Rolar o susto de quem vê
          </button>
        </div>
      )}
      <Erro erro={acao.erro} />
      {rolada && 'acao' in rolada.oQue && (
        <DanoDaAcao key={rolada.vez} rolada={rolada.oQue.acao} combatentes={todos.filter((c) => c.id !== combatente.id)} {...painel} />
      )}
      {rolada && 'presenca' in rolada.oQue && <Susto key={rolada.vez} rolada={rolada.oQue.presenca} combatentes={todos} {...painel} />}
      <DetalheDaAmeaca
        ameaca={ficha.dados} catalogo={catalogo.dados} ocupado={acao.ocupado}
        aoRolar={(posicao) => void rolar(async () => ({ acao: await mesaDoOp.rolar(campanhaId, combatente.id, posicao, dadosAMais, naVistaDaMesa) }))}
      />
    </div>
  )
}

type PropsDoPainel<T> = { rolada: T; campanhaId: number; combatentes: Combatente[]; depois: () => void; fechar: () => void }

function DanoDaAcao({ rolada: r, ...painel }: PropsDoPainel<AcaoRolada>) {
  return (
    <AplicarDanoNoOp {...painel} rolado={{ nome: r.nome, danos: r.dano ? [{ valor: String(r.dano.total), tipo: r.tipoDeDano ?? '' }] : [] }}>
      {r.teste && (
        <div className={estilo.rolou} role="status">
          <p data-destaque={r.critico ? 'critico' : undefined}>
            <span className="ds-numero">{r.teste.total}</span> para acertar <span className="ds-rotulo">({noDado(r.teste)})</span>
            {r.critico && <strong> Crítico: os dados do dano já vieram multiplicados.</strong>}
          </p>
        </div>
      )}
    </AplicarDanoNoOp>
  )
}

function Susto({ rolada: r, ...painel }: PropsDoPainel<PresencaRolada>) {
  const abalados = r.grupo.filter((g) => !g.passou && !g.imune)
  return (
    <AplicarDanoNoOp
      {...painel}
      rolado={{ nome: `Ver ${r.nome}`, danos: r.dano ? [{ valor: String(r.dano.total), tipo: 'MENTAL' }] : [], alvos: abalados.map((g) => g.combatenteId) }}
    >
      <div role="status">
        <p>Vontade, DT {r.dt}. Quem não passou já vem marcado.</p>
        <ul className={estilo.conta} aria-label="Vontade do grupo">
          {r.grupo.map((g) => (
            <li key={g.combatenteId}>
              <strong>{g.nome}</strong>{' '}
              {g.imune || !g.vontade ? 'não se abala mais' : <><span className="ds-numero">{g.vontade.total}</span> {g.passou ? 'passou' : 'não passou'}</>}
            </li>
          ))}
        </ul>
      </div>
    </AplicarDanoNoOp>
  )
}

const noDado = (r: Rolagem) => r.dados.map((d) => (d.descartado ? `${d.valor} descartado` : d.valor)).join(', ')
