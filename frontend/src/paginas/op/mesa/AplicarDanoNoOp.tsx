import { useEffect, useRef, useState, type FormEvent, type ReactNode } from 'react'
import { mesaDoOp, type DanoNoAlvoDoOp } from '../../../api/mesaDoOp'
import type { CatalogoDoOp } from '../../../api/op'
import type { Combatente } from '../../../api/tipos'
import { Erro } from '../../../componentes/Erro'
import { useAcao } from '../../../util/usarDados'
import estilo from '../../campanha/AplicarDano.module.css'
import { useCatalogoDoOp } from '../usarCatalogo'

/** Não é um tipo de dano, por isso não vem no catálogo: a API não desconta resistência nenhuma dela. */
const PERDA = { codigo: 'PERDA_DE_VIDA', nome: 'Perda de vida' }

type Parte = { valor: string; tipo: string }
type Props = {
  campanhaId: number
  combatentes: Combatente[]
  /** O que a ameaça rolou. Sem isto, o mestre digita o dano. */
  rolado?: { nome: string; danos: Parte[]; alvos?: number[] }
  /** O que apareceu nos dados, acima dos alvos. */
  children?: ReactNode
  depois: () => void
  fechar: () => void
}

/** Escolhe os alvos e manda o dano. A conta (metade, resistência, o que sai da Sanidade) é da API. */
export function AplicarDanoNoOp({ campanhaId, combatentes, rolado, children, depois, fechar }: Props) {
  const catalogo = useCatalogoDoOp().dados
  const [partes, setPartes] = useState<Parte[]>(rolado?.danos ?? [{ valor: '', tipo: '' }])
  const [alvos, setAlvos] = useState<Record<number, 'TUDO' | 'METADE'>>(() => Object.fromEntries((rolado?.alvos ?? []).map((id) => [id, 'TUDO'])))
  const [conta, setConta] = useState<DanoNoAlvoDoOp[] | null>(null)
  const acao = useAcao()
  // A rolagem aparece longe do botão de rolar: leva o mestre até ela
  const titulo = useRef<HTMLHeadingElement>(null)
  useEffect(() => titulo.current?.focus(), [])

  const vivos = combatentes.filter((c) => c.faixa !== 'MORTO' || alvos[c.id])
  const escolhidos = combatentes.filter((c) => alvos[c.id])
  const mudarParte = (i: number, novo: Partial<Parte>) => setPartes((atual) => atual.map((p, j) => (i === j ? { ...p, ...novo } : p)))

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
      mesaDoOp.aplicarDano(campanhaId, {
        alvos: escolhidos.map((c) => ({ combatenteId: c.id, metade: alvos[c.id] === 'METADE' })),
        danos: partes.map((p) => ({ valor: Number(p.valor), tipo: p.tipo || null })),
      }),
    )
    if (!feito) return
    setConta(feito.alvos)
    depois()
  }

  return (
    <form className={estilo.golpe} onSubmit={(e) => void aplicar(e)} aria-label={rolado ? `Resultado de ${rolado.nome}` : 'Aplicar dano'}>
      <div className={estilo.topo}>
        <h4 ref={titulo} tabIndex={-1}>
          {rolado?.nome ?? 'Aplicar dano'}
        </h4>
        <button type="button" className="ds-botao ds-botao--contorno ds-botao--pequeno" onClick={fechar}>
          Fechar
        </button>
      </div>
      {children}

      {conta && <Conta alvos={conta} catalogo={catalogo} />}
      {!conta && partes.length > 0 && (
        <>
          {partes.map((p, i) => (
            <div key={i} className={estilo.parte} role="group" aria-label={`Dano ${i + 1}`}>
              <label className="ds-campo">
                <span>Dano</span>
                <input type="number" inputMode="numeric" min={0} max={9999} required value={p.valor} onChange={(e) => mudarParte(i, { valor: e.target.value })} />
              </label>
              <label className="ds-campo">
                <span>Tipo</span>
                <select value={p.tipo} onChange={(e) => mudarParte(i, { tipo: e.target.value })}>
                  <option value="">Sem tipo</option>
                  {catalogo?.danos.map((d) => <option key={d.codigo} value={d.codigo}>{d.nome}</option>)}
                  <option value={PERDA.codigo}>{PERDA.nome}</option>
                </select>
              </label>
            </div>
          ))}
          {partes.some((p) => p.tipo === 'MENTAL') && <p className="ds-rotulo">Nos agentes, o dano mental sai da Sanidade.</p>}
          {partes.some((p) => p.tipo === PERDA.codigo) && <p className="ds-rotulo">Perda de vida não é dano: nenhuma resistência reduz.</p>}
          {partes.length < 6 && (
            <div>
              <button type="button" className="ds-botao ds-botao--contorno ds-botao--pequeno" onClick={() => setPartes([...partes, { valor: '', tipo: '' }])}>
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
                    {c.nome}{' '}
                    <span className="ds-rotulo">
                      Defesa {c.classeDeArmadura ?? '?'}, PV {c.pvAtual ?? '?'}
                    </span>
                  </span>
                </label>
                {alvos[c.id] && (
                  <select aria-label={`Quanto ${c.nome} sofre`} value={alvos[c.id]} onChange={(e) => setAlvos({ ...alvos, [c.id]: e.target.value as 'TUDO' | 'METADE' })}>
                    <option value="TUDO">Tudo</option>
                    <option value="METADE">Metade</option>
                  </select>
                )}
              </div>
            ))}
          </fieldset>
          <p className="ds-rotulo">As resistências de cada um já entram na conta.</p>
          <Erro erro={acao.erro} />
          <div>
            <button className="ds-botao" disabled={acao.ocupado || escolhidos.length === 0}>
              {escolhidos.length === 0 ? 'Escolha um alvo' : 'Aplicar o dano'}
            </button>
          </div>
        </>
      )}
    </form>
  )
}

function Conta({ alvos, catalogo }: { alvos: DanoNoAlvoDoOp[]; catalogo?: CatalogoDoOp }) {
  const nomeDo = (tipo: string | null) => (tipo ? ` ${([...(catalogo?.danos ?? []), PERDA].find((d) => d.codigo === tipo)?.nome ?? tipo).toLowerCase()}` : '')
  return (
    <div role="status">
      <ul className={estilo.conta} aria-label="Dano aplicado">
        {alvos.map((a) => (
          <li key={a.combatenteId}>
            <strong>{a.nome}</strong> perdeu{' '}
            <span className="ds-numero">{[(a.pv > 0 || a.sanidade === 0) && `${a.pv} PV`, a.sanidade > 0 && `${a.sanidade} de Sanidade`].filter(Boolean).join(' e ')}</span>
            <span className="ds-rotulo">
              {': '}
              {a.danos.map((d) => `${d.sofrido}${nomeDo(d.tipo)}${d.valor === d.sofrido ? '' : ` (de ${d.valor})`}`).join(' + ')}
            </span>
            {a.aviso && <p>{a.aviso}.</p>}
          </li>
        ))}
      </ul>
    </div>
  )
}
