import type { AtributosDoOp } from '../../api/op'
import { ATRIBUTOS_DO_OP } from './nomes'
import estilo from './Pentagono.module.css'

/** O maior valor que um atributo alcança: é a borda do desenho. */
const NA_BORDA = 5
const ANGULOS = [-90, -18, 54, 126, 198]

function ponto(i: number, raio: number) {
  const r = (ANGULOS[i]! * Math.PI) / 180
  return { x: 50 + raio * Math.cos(r), y: 52 + raio * Math.sin(r) }
}
const linha = (raios: number[]) => raios.map((r, i) => `${ponto(i, r).x},${ponto(i, r).y}`).join(' ')

type Props = {
  atributos: AtributosDoOp
  /** Com ela, cada atributo é um botão que rola o teste. */
  aoRolar?: (indice: number) => void
  /** O que o teste rola ("2d20"), para o leitor de tela e a dica. */
  teste?: (indice: number) => string
  pequeno?: boolean
}

/** Os cinco atributos nas pontas e, no meio, o desenho de onde o agente é forte. */
export function Pentagono({ atributos, aoRolar, teste, pequeno }: Props) {
  return (
    <div className={estilo.pentagono} data-pequeno={pequeno || undefined}>
      <svg viewBox="0 0 100 100" aria-hidden="true">
        <polygon className={estilo.borda} points={linha([38, 38, 38, 38, 38])} />
        <path className={estilo.raios} d={ANGULOS.map((_, i) => `M50 52L${ponto(i, 38).x} ${ponto(i, 38).y}`).join('')} />
        <polygon className={estilo.forma} points={linha(ATRIBUTOS_DO_OP.map((a) => 3 + (Math.max(0, atributos[a.chave]) / NA_BORDA) * 32))} />
      </svg>
      {ATRIBUTOS_DO_OP.map((a, i) => {
        const { x, y } = ponto(i, 38)
        const conteudo = (
          <>
            <span className="ds-numero">{atributos[a.chave]}</span>
            <abbr title={a.nome}>{a.sigla}</abbr>
          </>
        )
        const lugar = { left: `${x}%`, top: `${y}%` }
        return aoRolar ? (
          <button key={a.codigo} type="button" className={estilo.atributo} style={lugar} title={teste?.(i)} aria-label={`${a.nome} ${atributos[a.chave]}: rolar ${teste?.(i) ?? ''}`} onClick={() => aoRolar(i)}>
            {conteudo}
          </button>
        ) : (
          <span key={a.codigo} className={estilo.atributo} style={lugar}>
            {conteudo}
          </span>
        )
      })}
    </div>
  )
}
