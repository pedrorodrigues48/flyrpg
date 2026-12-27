import { useSistema } from '../sistemas/endereco'
import { DadoDoOp } from '../sistemas/op/DadoDoOp'
import estilo from './Dado.module.css'

/** O contorno de cada dado e as arestas que aparecem de frente, numa caixa de 40 por 40. */
const FORMAS: Record<number, { contorno: string; arestas?: string }> = {
  4: { contorno: 'M20 3L38 35H2Z' },
  6: { contorno: 'M8 5H32Q35 5 35 8V32Q35 35 32 35H8Q5 35 5 32V8Q5 5 8 5Z' },
  8: { contorno: 'M20 2L37 20L20 38L3 20Z', arestas: 'M3 20L20 29L37 20' },
  10: { contorno: 'M20 2L37 17V23L20 38L3 23V17Z', arestas: 'M20 2L30 22L20 28L10 22ZM30 22L37 20M10 22L3 20M20 28V38' },
  12: { contorno: 'M20 2L32 6L38 16V26L31 35L20 38L9 35L2 26V16L8 6Z', arestas: 'M20 8L31 16L27 29H13L9 16ZM20 8V2M31 16L38 16M27 29L31 35M13 29L9 35M9 16H2' },
  20: { contorno: 'M20 2L36 11V29L20 38L4 29V11Z', arestas: 'M20 8L32 28H8ZM20 8V2M20 8L36 11M20 8L4 11M32 28L36 11M32 28L36 29M32 28L20 38M8 28L4 11M8 28L4 29M8 28L20 38' },
  100: { contorno: 'M20 2A18 18 0 1 1 20 38A18 18 0 1 1 20 2Z', arestas: 'M20 6A14 14 0 1 1 20 34A14 14 0 1 1 20 6Z' },
}
/** Onde o número fica: no triângulo do d4 e do d20 ele desce um pouco. */
const ALTURA_DO_NUMERO: Record<number, number> = { 4: 29, 20: 25.5 }

type Props = { faces: number; valor?: string | number; rachado?: boolean; className?: string }

/** Um dado visto de cima, na forma dele e na cor que a pessoa escolheu. O OP tem o desenho dele. Dado fora do comum (d3, d7) usa a forma do d6. */
export function Dado({ faces, valor, rachado, className }: Props) {
  const sistema = useSistema()
  if (sistema === 'OP') return <DadoDoOp faces={faces} valor={valor} className={className} />
  const forma = FORMAS[faces] ?? FORMAS[6]!
  const texto = valor === undefined ? '' : String(valor)
  return (
    <svg className={`${estilo.dado} ${className ?? ''}`} viewBox="0 0 40 40" aria-hidden={texto ? undefined : true}>
      <path className={estilo.contorno} d={forma.contorno} />
      {forma.arestas && <path className={estilo.arestas} d={forma.arestas} />}
      {rachado && <path className={estilo.rachadura} d="M25 1L20 12L27 18L19 26L23 39" />}
      {texto && (
        <text className={estilo.numero} x="20" y={ALTURA_DO_NUMERO[faces] ?? 25.5} fontSize={texto.length > 2 ? 12 : faces === 4 ? 14 : 16}>
          {texto}
        </text>
      )}
    </svg>
  )
}
