import type { ReactNode } from 'react'
import type { MembroDaCampanha, PvNaMesa, Sistema } from '../../api/tipos'
import { BarraDePv } from '../../componentes/BarraDePv'
import { FAIXAS } from '../../componentes/faixas'
import { PALAVRAS } from '../../sistemas/palavras'
import { EmblemaDoMembro } from './EmblemaDoMembro'
import estilo from './CartaoNaMesa.module.css'

type Props = { campanhaId: number; sistema: Sistema; membro: MembroDaCampanha; children?: ReactNode }

/** O personagem de alguém da mesa: retrato, nome, PV, defesa e condições. `children` são as ações do cartão. */
export function CartaoNaMesa({ campanhaId, sistema, membro, children }: Props) {
  const personagem = membro.personagem

  return (
    <li className={estilo.cartao} aria-label={personagem?.nome ?? membro.nome}>
      <div className={estilo.topo}>
        <EmblemaDoMembro campanhaId={campanhaId} sistema={sistema} membro={membro} className={estilo.retrato} />
        <div className={estilo.quem}>
          <strong>{personagem?.nome ?? membro.nome}</strong>
          <span className="ds-rotulo">
            {personagem ? PALAVRAS[sistema].quem(personagem) : 'Ainda sem personagem'}
          </span>
          {personagem && (
            <span className="ds-rotulo">
              {membro.nome}
              {membro.souEu && ' · você'}
            </span>
          )}
        </div>
        {personagem && (
          <div className={estilo.escudo}>
            <span className="ds-numero">{personagem.classeDeArmadura}</span>
            <span className="ds-rotulo">{PALAVRAS[sistema].defesa}</span>
          </div>
        )}
      </div>

      {personagem && <Vida pv={personagem.pv} />}

      {personagem && personagem.condicoes.length > 0 && (
        <ul className={estilo.condicoes} aria-label="Condições">
          {personagem.condicoes.map((c) => (
            <li key={c} className="ds-etiqueta">
              {c}
            </li>
          ))}
        </ul>
      )}

      {children && <div className={estilo.acoes}>{children}</div>}
    </li>
  )
}

function Vida({ pv }: { pv: PvNaMesa }) {
  const temNumeros = pv.atual !== null && pv.maximo !== null

  return (
    <div className={estilo.vida} data-faixa={pv.faixa}>
      <div className={estilo.linhaDaVida}>
        <span className="ds-rotulo">PV</span>
        {temNumeros ? (
          <span>
            <span className={`ds-numero ${estilo.pv}`}>{pv.atual}</span> / {pv.maximo}
            {!!pv.temporarios && <span className={estilo.temporarios}> +{pv.temporarios}</span>}
          </span>
        ) : (
          <span className={estilo.faixa}>{FAIXAS[pv.faixa]}</span>
        )}
        {temNumeros && (pv.faixa === 'CAIDO' || pv.faixa === 'MORTO') && (
          <span className={estilo.faixa}>{FAIXAS[pv.faixa]}</span>
        )}
      </div>
      <BarraDePv faixa={pv.faixa} atual={pv.atual} maximo={pv.maximo} />
    </div>
  )
}
