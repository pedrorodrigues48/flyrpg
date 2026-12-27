import Pin from 'lucide-react/icons/pin'
import X from 'lucide-react/icons/x'
import { sessoes } from '../../api/fly'
import { useSistema } from '../../sistemas/endereco'
import { plural } from '../../util/formato'
import { useCarregar } from '../../util/usarDados'
import quadro from '../../sistemas/op/QuadroDePistas.module.css'
import { curva, montarTrilha, type Ponto } from './ordemDaTrilha'
import estilo from './TrilhaCurta.module.css'
import caminho from './Trilha.module.css'

const PASSO = 58
const PONTOS: Ponto[] = [{ x: 34, y: 38 }, { x: 34 + PASSO, y: 24 }, { x: 34 + 2 * PASSO, y: 42 }, { x: 34 + 3 * PASSO, y: 26 }]
const FIM: Ponto = { x: 34 + 4 * PASSO + 8, y: 34 }

/** As últimas sessões e o X da próxima, só para ver. Sem nenhuma sessão, não ocupa espaço. */
export function TrilhaCurta({ campanhaId }: { campanhaId: number }) {
  const lista = useCarregar(() => sessoes.listar(campanhaId), `sessoes-${campanhaId}`)
  const paradas = montarTrilha(lista.dados ?? [])
  const noQuadro = useSistema() === 'OP'
  if (paradas.length === 0) return null
  const jogadas = paradas.filter((p) => p.situacao === 'jogada').length
  const temProxima = paradas.some((p) => p.situacao === 'proxima')
  const pontos = PONTOS.slice(PONTOS.length - Math.min(jogadas, PONTOS.length))
  const comeco: Ponto = pontos.length === PONTOS.length ? { x: 2, y: 30 } : PONTOS[PONTOS.length - pontos.length - 1] ?? PONTOS[0]!
  const trechos = [comeco, ...pontos, FIM]
  return (
    <svg
      className={`${caminho.caminho} ${estilo.curta}`}
      viewBox="0 0 304 66"
      role="img"
      aria-label={`${plural(jogadas, 'sessão jogada', 'sessões jogadas')}${temProxima ? ' e a próxima marcada' : ''}`}
    >
      {trechos.slice(1).map((p, i) => (
        <path key={i} d={curva(trechos[i]!, p, 0)} data-adiante={(p === FIM && !temProxima) || undefined} />
      ))}
      {pontos.map((p) =>
        noQuadro ? (
          <Pin key={p.x} className={quadro.alfinete} x={p.x - 12} y={p.y - 14} width={24} height={24} />
        ) : (
          <circle key={p.x} cx={p.x} cy={p.y} r="8" />
        ),
      )}
      {temProxima && noQuadro && <X className={quadro.xis} x={FIM.x - 18} y={FIM.y - 18} width={36} height={36} />}
      {temProxima && !noQuadro && <path className={caminho.alvo} d={`M${FIM.x - 13} ${FIM.y - 13}c8 7 17 15 26 26m0-28c-9 9-18 18-26 28`} />}
    </svg>
  )
}
