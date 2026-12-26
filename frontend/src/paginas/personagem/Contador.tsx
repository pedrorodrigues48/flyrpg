import { useState } from 'react'
import type { ContadorDeUso } from '../../api/tipos'
import estilo from './Caracteristicas.module.css'

export type AcaoDeUso = 'usar' | 'devolver' | 'encerrar'

type Props = { contador: ContadorDeUso; ocupado: boolean; agir: (acao: AcaoDeUso, chave: string, quantidade: number) => void }

/** Quantos usos restam, com o botão de gastar. Os pontos (ki, cura pelas mãos) perguntam quantos. */
export function Contador({ contador: c, ocupado, agir }: Props) {
  const [quantos, setQuantos] = useState(1)
  const acabou = c.restantes === 0
  const quantidade = c.pontos ? quantos : 1
  return (
    <div className={estilo.contador} role="group" aria-label={c.nome} data-ativa={c.ativa || undefined}>
      <span className={estilo.nomeDoContador}>{c.nome}</span>
      <span className={estilo.restam}>
        {c.total === null ? (
          'sem limite'
        ) : (
          <>
            <b>{c.restantes}</b> de {c.total}
          </>
        )}
        <small> · {c.descanso === 'CURTO' ? 'descanso curto ou longo' : 'descanso longo'}</small>
      </span>
      <span className={estilo.botoes}>
        {c.pontos && (
          <input
            type="number"
            inputMode="numeric"
            aria-label={`Pontos de ${c.nome}`}
            min={1}
            max={c.total ?? undefined}
            value={quantos || ''}
            onChange={(e) => setQuantos(Number(e.target.value))}
          />
        )}
        {c.ativa ? (
          <button type="button" className="ds-botao ds-botao--pequeno" disabled={ocupado} onClick={() => agir('encerrar', c.chave, 1)}>
            Encerrar
          </button>
        ) : (
          <button
            type="button"
            className="ds-botao ds-botao--pequeno"
            aria-label={`Usar ${c.nome}`}
            disabled={ocupado || acabou || quantidade < 1}
            onClick={() => agir('usar', c.chave, quantidade)}
          >
            {c.ativavel ? 'Começar' : 'Usar'}
          </button>
        )}
        {c.total !== null && c.restantes! < c.total && !c.ativa && (
          <button
            type="button"
            className="ds-botao ds-botao--contorno ds-botao--pequeno"
            aria-label={`Devolver ${c.nome}`}
            disabled={ocupado || quantidade < 1}
            onClick={() => agir('devolver', c.chave, quantidade)}
          >
            Devolver
          </button>
        )}
      </span>
    </div>
  )
}
