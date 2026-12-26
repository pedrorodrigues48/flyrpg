import { useEffect, useRef, useState, type FormEvent } from 'react'
import { combate as api } from '../../api/fly'
import type {
  Combatente, DanoNoAlvo, HabilidadeRolada, QualidadeDoGolpe, QuandoDoDano, TipoDeDano, TipoDeDefesa,
} from '../../api/tipos'
import { QUANDO_DO_DANO, salvaguardaDaHabilidade } from '../../componentes/conteudo/monstros'
import { opcoesDe } from '../../componentes/conteudo/campos'
import { Erro } from '../../componentes/Erro'
import { TIPOS_DE_DANO } from '../../util/formato'
import { useAcao } from '../../util/usarDados'
import estilo from './AplicarDano.module.css'

type Parte = { usar: boolean; valor: string; tipo: TipoDeDano | ''; metade: boolean; quando: QuandoDoDano }

const QUALIDADES: Record<QualidadeDoGolpe, string> = {
  MAGICO: 'Arma mágica',
  PRATA: 'De prata',
  ADAMANTE: 'De adamante',
  DE_MAGIA: 'É uma magia',
  DE_CRIATURA_BOA: 'De criatura boa',
}
const VAZIA: Parte = { usar: true, valor: '', tipo: '', metade: false, quando: 'SEMPRE' }

/** O que vale sempre já vem marcado; o que depende do caso, o mestre marca. */
function partesDe(rolada: HabilidadeRolada | undefined): Parte[] {
  if (!rolada) return [VAZIA]
  const daArma = rolada.danos.find((d) => d.tipo)?.tipo ?? ''
  return rolada.danos.map((d) => ({
    usar: d.quando === 'SEMPRE' || d.quando === 'SALVAGUARDA',
    valor: String(d.valor),
    tipo: d.tipo ?? daArma,
    metade: false,
    quando: d.quando,
  }))
}

type Props = {
  campanhaId: number
  combatentes: Combatente[]
  /** O que o monstro rolou. Sem isto, o mestre digita o dano. */
  rolada?: HabilidadeRolada
  depois: () => void
  fechar: () => void
}

/** Escolhe os alvos e manda o dano. A conta (metade, resistência, imunidade) é da API, que conhece as defesas. */
export function AplicarDano({ campanhaId, combatentes, rolada, depois, fechar }: Props) {
  const [partes, setPartes] = useState(() => partesDe(rolada))
  const [alvos, setAlvos] = useState<Record<number, 'TUDO' | 'METADE'>>({})
  const [golpe, setGolpe] = useState<QualidadeDoGolpe[]>([])
  const [ajuste, setAjuste] = useState<TipoDeDefesa | ''>('')
  const [critico, setCritico] = useState(rolada?.critico ?? false)
  const [conta, setConta] = useState<DanoNoAlvo[] | null>(null)
  const acao = useAcao()

  // A rolagem aparece longe do botão de rolar: leva o mestre até ela
  const titulo = useRef<HTMLHeadingElement>(null)
  useEffect(() => titulo.current?.focus(), [])

  const vivos = combatentes.filter((c) => c.faixa !== 'MORTO' || alvos[c.id])
  const escolhidos = combatentes.filter((c) => alvos[c.id])
  const usadas = partes.filter((p) => p.usar)
  const temDano = partes.length > 0 && !rolada?.errou
  /** Numa explosão, cada alvo passa ou falha. Numa mordida venenosa, a metade é só do veneno. */
  const metadePorAlvo = !rolada?.ataque && rolada?.salvaguarda?.aoPassar !== 'NADA'
  const mudarParte = (i: number, novo: Partial<Parte>) => setPartes((atual) => atual.map((p, j) => (i === j ? { ...p, ...novo } : p)))

  /** Com as duas mãos troca o dano com uma: marcar um desmarca o outro. */
  function usar(i: number, sim: boolean) {
    if (partes[i]!.quando !== 'ALTERNATIVA') return mudarParte(i, { usar: sim })
    setPartes((atual) =>
      atual.map((p, j) => {
        if (j === i) return { ...p, usar: sim }
        if (p.quando === 'ALTERNATIVA') return { ...p, usar: false }
        return j === 0 ? { ...p, usar: !sim } : p
      }),
    )
  }

  function alvejar(id: number, sim: boolean) {
    setAlvos((atual) => {
      const novos = { ...atual, [id]: 'TUDO' as const }
      if (!sim) delete (novos as typeof atual)[id]
      return novos
    })
  }

  async function aplicar(evento: FormEvent) {
    evento.preventDefault()
    const feito = await acao.executar(() =>
      api.aplicarDano(campanhaId, {
        alvos: escolhidos.map((c) => ({ combatenteId: c.id, metade: alvos[c.id] === 'METADE', ajuste: ajuste || null })),
        danos: usadas.map((p) => ({ valor: Number(p.valor), tipo: p.tipo || null, metade: p.metade })),
        golpe,
        critico,
      }),
    )
    if (feito) {
      setConta(feito.alvos)
      depois()
    }
  }

  return (
    <form className={estilo.golpe} onSubmit={(e) => void aplicar(e)} aria-label={rolada ? `Resultado de ${rolada.nome}` : 'Aplicar dano'}>
      <div className={estilo.topo}>
        <h4 ref={titulo} tabIndex={-1}>
          {rolada?.nome ?? 'Aplicar dano'}
        </h4>
        <button type="button" className="ds-botao ds-botao--contorno ds-botao--pequeno" onClick={fechar}>
          Fechar
        </button>
      </div>
      {rolada && <Rolou rolada={rolada} />}

      {conta && <Conta alvos={conta} />}
      {temDano && !conta && (
        <>
          {partes.map((p, i) => (
            <div key={i} className={estilo.parte} role="group" aria-label={`Dano ${i + 1}`}>
              {partes.length > 1 && (
                <label className={estilo.marcar}>
                  <input type="checkbox" checked={p.usar} onChange={(e) => usar(i, e.target.checked)} />
                  {QUANDO_DO_DANO[p.quando]}
                </label>
              )}
              <label className="ds-campo">
                <span>Dano</span>
                <input
                  type="number" inputMode="numeric" min={0} max={9999} required={p.usar} disabled={!p.usar}
                  value={p.valor} onChange={(e) => mudarParte(i, { valor: e.target.value })}
                />
              </label>
              <label className="ds-campo">
                <span>Tipo</span>
                <select value={p.tipo} disabled={!p.usar} onChange={(e) => mudarParte(i, { tipo: e.target.value as TipoDeDano | '' })}>
                  <option value="">Sem tipo</option>
                  {opcoesDe(TIPOS_DE_DANO).map((o) => <option key={o.valor} value={o.valor}>{o.nome}</option>)}
                </select>
              </label>
              {!metadePorAlvo && p.quando === 'SALVAGUARDA' && rolada?.salvaguarda?.aoPassar === 'METADE' && (
                <label className={estilo.marcar}>
                  <input type="checkbox" checked={p.metade} disabled={!p.usar} onChange={(e) => mudarParte(i, { metade: e.target.checked })} />
                  Passou: metade
                </label>
              )}
            </div>
          ))}
          {!rolada && partes.length < 6 && (
            <div>
              <button type="button" className="ds-botao ds-botao--contorno ds-botao--pequeno" onClick={() => setPartes([...partes, VAZIA])}>
                Somar outro tipo de dano
              </button>
            </div>
          )}

          <fieldset className={estilo.alvos}>
            <legend>Em quem</legend>
            {vivos.length === 0 && <p>Não há mais ninguém no combate.</p>}
            {vivos.map((c) => (
              <div key={c.id} className={estilo.alvo}>
                <label className={estilo.marcar}>
                  <input type="checkbox" checked={!!alvos[c.id]} onChange={(e) => alvejar(c.id, e.target.checked)} />
                  <span>
                    {c.nome} <span className="ds-rotulo">CA {c.classeDeArmadura ?? '?'} · PV {c.pvAtual ?? '?'}</span>
                  </span>
                </label>
                {alvos[c.id] && metadePorAlvo && (
                  <select aria-label={`Quanto ${c.nome} sofre`} value={alvos[c.id]} onChange={(e) => setAlvos({ ...alvos, [c.id]: e.target.value as 'TUDO' | 'METADE' })}>
                    <option value="TUDO">{rolada ? 'Falhou: tudo' : 'Tudo'}</option>
                    <option value="METADE">{rolada ? 'Passou: metade' : 'Metade'}</option>
                  </select>
                )}
              </div>
            ))}
          </fieldset>

          <details className={estilo.mais}>
            <summary>Tipo do golpe e ajustes</summary>
            <div className={estilo.painel}>
              <p>As defesas dos monstros já entram na conta. Marque só o que o golpe tem de especial.</p>
              <div className={estilo.linha}>
                {(Object.keys(QUALIDADES) as QualidadeDoGolpe[]).map((q) => (
                  <label key={q} className={estilo.marcar}>
                    <input
                      type="checkbox" checked={golpe.includes(q)}
                      onChange={(e) => setGolpe(e.target.checked ? [...golpe, q] : golpe.filter((x) => x !== q))}
                    />
                    {QUALIDADES[q]}
                  </label>
                ))}
                <label className={estilo.marcar}>
                  <input type="checkbox" checked={critico} onChange={(e) => setCritico(e.target.checked)} />
                  Foi um acerto crítico
                </label>
              </div>
              <label className="ds-campo">
                <span>Uma defesa que o sistema não sabe (fúria, magia)</span>
                <select value={ajuste} onChange={(e) => setAjuste(e.target.value as TipoDeDefesa | '')}>
                  <option value="">Nenhuma</option>
                  <option value="RESISTENTE">Os alvos resistem</option>
                  <option value="IMUNE">Os alvos são imunes</option>
                  <option value="VULNERAVEL">Os alvos são vulneráveis</option>
                </select>
              </label>
            </div>
          </details>
          <Erro erro={acao.erro} />
          <div>
            <button className="ds-botao" disabled={acao.ocupado || escolhidos.length === 0 || usadas.length === 0}>
              {escolhidos.length === 0 ? 'Escolha um alvo' : 'Aplicar o dano'}
            </button>
          </div>
        </>
      )}
    </form>
  )
}

function Rolou({ rolada: r }: { rolada: HabilidadeRolada }) {
  return (
    <div className={estilo.rolou} role="status">
      {r.ataque && (
        <p data-destaque={r.critico ? 'critico' : r.errou ? 'falha' : undefined}>
          <span className="ds-numero">{r.ataque.total}</span> para acertar
          <span className="ds-rotulo">
            {' '}
            ({r.ataque.dados.map((d) => (d.descartado ? `${d.valor} descartado` : d.valor)).join(', ')} no d20)
          </span>
          {r.critico && <strong> 20 natural: acerto crítico, os dados do dano dobraram.</strong>}
          {r.errou && <strong> 1 natural: errou.</strong>}
        </p>
      )}
      {r.salvaguarda && !r.errou && <p>O alvo faz uma salvaguarda de {salvaguardaDaHabilidade(r.salvaguarda)}.</p>}
    </div>
  )
}

const POR_QUE: Record<TipoDeDefesa, string> = { IMUNE: 'imune', RESISTENTE: 'resiste', VULNERAVEL: 'vulnerável' }

function Conta({ alvos }: { alvos: DanoNoAlvo[] }) {
  return (
    <div role="status">
    <ul className={estilo.conta} aria-label="Dano aplicado">
      {alvos.map((a) => (
        <li key={a.combatenteId}>
          <strong>{a.nome}</strong> sofreu <span className="ds-numero">{a.total}</span>
          <span className="ds-rotulo">
            {': '}
            {a.danos
              .map((d) => {
                const nome = d.tipo ? ` ${TIPOS_DE_DANO[d.tipo].toLowerCase()}` : ''
                const porque = d.defesas.map((x) => POR_QUE[x]).join(', ')
                return d.valor === d.sofrido ? `${d.sofrido}${nome}` : `${d.sofrido}${nome} (de ${d.valor}${porque && `, ${porque}`})`
              })
              .join(' + ')}
          </span>
          {a.salvaguardaDeConcentracao && (
            <p>
              Salvaguarda de concentração: {a.salvaguardaDeConcentracao.total}.{' '}
              {a.concentracaoEncerrada ? `Perdeu ${a.concentracaoEncerrada}.` : 'Manteve a magia.'}
            </p>
          )}
          {a.concentracaoDoMonstro && (
            <p>
              Concentrado em {a.concentracaoDoMonstro.magia}: salvaguarda de Constituição CD {a.concentracaoDoMonstro.cd}, ou perde a magia.
            </p>
          )}
          {!a.salvaguardaDeConcentracao && a.concentracaoEncerrada && <p>Perdeu a concentração em {a.concentracaoEncerrada}.</p>}
        </li>
      ))}
    </ul>
    </div>
  )
}
