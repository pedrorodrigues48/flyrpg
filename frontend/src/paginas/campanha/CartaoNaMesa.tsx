import { useEffect, useState, type ReactNode } from 'react'
import { campanhas } from '../../api/fly'
import type { FaixaDePv, MembroDaCampanha, PvNaMesa } from '../../api/tipos'
import { IconeDaClasse } from '../../componentes/icones/Icones'
import estilo from './CartaoNaMesa.module.css'

const FAIXAS: Record<FaixaDePv, string> = {
  CHEIO: 'Bem',
  BAIXO: 'Ferido',
  CRITICO: 'Muito ferido',
  CAIDO: 'Caído',
  MORTO: 'Morto',
}

/** Sem o número exato, a barra só mostra mais ou menos quanto resta. */
const LARGURAS: Record<FaixaDePv, number> = { CHEIO: 100, BAIXO: 50, CRITICO: 25, CAIDO: 0, MORTO: 0 }

type Props = { campanhaId: number; membro: MembroDaCampanha; children?: ReactNode }

/** O personagem de alguém da mesa: retrato, nome, PV, CA e condições. `children` são as ações do cartão. */
export function CartaoNaMesa({ campanhaId, membro, children }: Props) {
  const personagem = membro.personagem

  return (
    <li className={estilo.cartao} aria-label={personagem?.nome ?? membro.nome}>
      <div className={estilo.topo}>
        <Retrato campanhaId={campanhaId} membro={membro} />
        <div className={estilo.quem}>
          <strong>{personagem?.nome ?? membro.nome}</strong>
          <span className="ds-rotulo">
            {personagem ? `${personagem.raca}, ${personagem.classe.toLowerCase()}, nível ${personagem.nivel}` : 'Ainda sem personagem'}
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
            <span className="ds-rotulo">CA</span>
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
  const largura = temNumeros ? (pv.maximo! > 0 ? (pv.atual! / pv.maximo!) * 100 : 0) : LARGURAS[pv.faixa]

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
      <div className={estilo.barra} aria-hidden="true">
        <span style={{ width: `${Math.min(100, Math.max(0, largura))}%` }} />
      </div>
    </div>
  )
}

function Retrato({ campanhaId, membro }: { campanhaId: number; membro: MembroDaCampanha }) {
  const [url, setUrl] = useState<string | null>(null)
  const temRetrato = membro.personagem?.temRetrato ?? false
  const personagemId = membro.personagem?.id

  useEffect(() => {
    if (!temRetrato) return
    let ativo = true
    let criada: string | null = null
    campanhas
      .retratoNaMesa(campanhaId, membro.id)
      .then((imagem) => {
        if (!ativo || !imagem) return
        criada = URL.createObjectURL(imagem)
        setUrl(criada)
      })
      .catch(() => undefined)
    return () => {
      ativo = false
      if (criada) URL.revokeObjectURL(criada)
      setUrl(null)
    }
  }, [campanhaId, membro.id, personagemId, temRetrato])

  return (
    <span className={estilo.retrato}>
      {url ? (
        <img src={url} alt="" />
      ) : (
        membro.personagem && <IconeDaClasse classe={membro.personagem.codigoDaClasse} />
      )}
    </span>
  )
}
