import Pin from 'lucide-react/icons/pin'
import X from 'lucide-react/icons/x'
import { useEffect, useRef, useState } from 'react'
import { useSistema } from '../../sistemas/endereco'
import { quandoVai } from '../../util/quando'
import quadro from '../../sistemas/op/QuadroDePistas.module.css'
import { curva, ondeFica, type Medidas, type Parada } from './ordemDaTrilha'
import estilo from './Trilha.module.css'

const LINHAS_DE_COMECO = 3
const ALTURA = 128
const TOPO = 34
/** Espaço dos lados para a volta do caminho passar por fora dos nomes. */
const MARGEM = 14
const diaCurto = new Intl.DateTimeFormat('pt-BR', { day: 'numeric', month: 'short' })
const comAno = new Intl.DateTimeFormat('pt-BR', { day: 'numeric', month: 'short', year: '2-digit' })

function dataDaParada({ sessao, situacao }: Parada): string {
  if (!sessao.agendadaPara) return 'Sem data'
  const data = new Date(sessao.agendadaPara)
  if (situacao === 'proxima') return quandoVai(data)
  return (data.getFullYear() === new Date().getFullYear() ? diaCurto : comAno).format(data)
}

type Props = { paradas: Parada[]; escolhida: number | null; aoEscolher: (id: number) => void }

/** As sessões como pontos num caminho desenhado, até o X da próxima. Tocar num ponto abre o resumo. */
export function Trilha({ paradas, escolhida, aoEscolher }: Props) {
  const [largura, letra, caixa] = useMedidas()
  const [inteira, setInteira] = useState(false)
  const colunas = Math.max(2, Math.floor((largura - 2 * MARGEM) / (124 * letra)))
  const cabem = colunas * LINHAS_DE_COMECO
  const proxima = paradas.findIndex((p) => p.situacao === 'proxima')
  // Numa campanha comprida, começa pelas mais novas; o resto abre com um toque
  const corte = inteira || paradas.length <= cabem ? 0 : Math.min(paradas.length - cabem, Math.max(0, (proxima < 0 ? paradas.length : proxima) - colunas))
  const visiveis = paradas.slice(corte)
  // Com poucas sessões, elas se espalham pela linha inteira
  const medidas: Medidas = { colunas, largura: (largura - 2 * MARGEM) / Math.min(colunas, visiveis.length), altura: ALTURA * letra, topo: TOPO, margem: MARGEM }
  const pontos = visiveis.map((_, i) => ondeFica(i, medidas))
  const altura = TOPO + (Math.ceil(visiveis.length / colunas) - 1) * ALTURA * letra + 84 * letra
  const primeiro = pontos[0]!
  const ultimo = pontos.at(-1)!
  const paraOLado = Math.floor((visiveis.length - 1) / colunas) % 2 ? -1 : 1

  return (
    <div className={`${estilo.trilha} ${quadro.quadro}`}>
      {corte > 0 && (
        <button type="button" className="ds-botao ds-botao--contorno ds-botao--pequeno" onClick={() => setInteira(true)}>
          Mostrar as {corte} mais antigas
        </button>
      )}
      <div ref={caixa} className={estilo.mapa} style={{ height: altura }}>
        <svg className={estilo.caminho} width={largura} height={altura} aria-hidden="true">
          <path d={curva({ x: 0, y: primeiro.y + 10 }, primeiro, 0)} />
          {proxima < 0 && visiveis.at(-1)!.situacao === 'jogada' && (
            <path d={curva(ultimo, { x: ultimo.x + (paraOLado * medidas.largura) / 2, y: ultimo.y - 8 }, 0)} data-adiante />
          )}
          {pontos.slice(1).map((ponto, i) => {
            const linha = Math.floor(i / colunas)
            const volta = (linha % 2 ? -0.76 : 0.76) * medidas.largura
            return <path key={i} d={curva(pontos[i]!, ponto, volta)} data-adiante={adiante(visiveis[i + 1]!) || undefined} />
          })}
        </svg>
        <ol className={estilo.paradas}>
          {visiveis.map((p, i) => (
            <li key={p.sessao.id} style={{ left: pontos[i]!.x, top: pontos[i]!.y, width: medidas.largura - 8 }}>
              <button
                type="button"
                className={estilo.parada}
                data-situacao={p.situacao}
                aria-pressed={p.sessao.id === escolhida}
                onClick={() => aoEscolher(p.sessao.id)}
              >
                <Marca proxima={p.situacao === 'proxima'} />
                <span className={estilo.nome}>
                  {p.situacao === 'proxima' && <span className="so-leitor">Próxima: </span>}
                  {p.sessao.titulo}
                </span>
                <span className={estilo.data}>{dataDaParada(p)}</span>
              </button>
            </li>
          ))}
        </ol>
      </div>
    </div>
  )
}

/** O trecho até a próxima já se percorre; o depois dela ainda é plano. */
const adiante = (p: Parada) => p.situacao === 'marcada' || p.situacao === 'semData'

/** Antes da primeira sessão: só o rumo, sem nenhum ponto. */
export function TrilhaVazia() {
  const noQuadro = useSistema() === 'OP'
  return (
    <svg className={`${estilo.caminho} ${estilo.vazia}`} viewBox="0 0 304 66" aria-hidden="true">
      <path d={curva({ x: 4, y: 44 }, { x: 140, y: 26 }, 0)} data-adiante />
      <path d={curva({ x: 140, y: 26 }, { x: 266, y: 34 }, 0)} data-adiante />
      {noQuadro ? (
        <X className={quadro.xis} x={249} y={16} width={36} height={36} />
      ) : (
        <path className={estilo.alvo} d="M254 21c8 7 17 15 26 26m0-28c-9 9-18 18-26 28" />
      )}
    </svg>
  )
}

/** No quadro de pistas, um alfinete; no mapa do D&D, um ponto. A próxima é sempre um X. */
function Marca({ proxima }: { proxima: boolean }) {
  const noQuadro = useSistema() === 'OP'
  if (noQuadro) return proxima ? <X className={quadro.xis} aria-hidden="true" /> : <Pin className={quadro.alfinete} aria-hidden="true" />
  return proxima ? <Xis /> : <span className={estilo.ponto} />
}

function Xis() {
  return (
    <svg className={estilo.xis} viewBox="0 0 32 32" aria-hidden="true">
      <path d="M6 7c6 5 13 11 20 19M26 5C20 12 13 18 6 27" />
    </svg>
  )
}

/** A largura da caixa decide quantos pontos cabem por linha; a letra maior pede linhas mais altas. */
function useMedidas() {
  const caixa = useRef<HTMLDivElement>(null)
  const [largura, setLargura] = useState(640)
  const letra = (parseFloat(getComputedStyle(document.documentElement).fontSize) || 16) / 16
  useEffect(() => {
    if (!caixa.current || !('ResizeObserver' in window)) return
    const olho = new ResizeObserver(([entrada]) => entrada!.contentRect.width && setLargura(Math.floor(entrada!.contentRect.width)))
    olho.observe(caixa.current)
    return () => olho.disconnect()
  }, [])
  return [largura, letra, caixa] as const
}
