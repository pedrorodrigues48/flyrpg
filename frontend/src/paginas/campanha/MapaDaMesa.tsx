import { useEffect, useState, type CSSProperties, type FormEvent, type KeyboardEvent, type ReactNode } from 'react'
import { mapa as api } from '../../api/fly'
import type { FichaNoMapa, MembroDaCampanha, Sistema } from '../../api/tipos'
import { Erro } from '../../componentes/Erro'
import { useAoVivo, useBuscaDeReserva, useMesa } from '../../mesa/contextoDaMesa'
import { PALAVRAS } from '../../sistemas/palavras'
import { formatarNumero } from '../../util/formato'
import { casasEntre, iniciais, type Casa } from '../../util/mapa'
import { useAcao, useCarregar } from '../../util/usarDados'
import { EmblemaDoMembro } from './EmblemaDoMembro'
import { PrepararMapa } from './PrepararMapa'
import estilo from './MapaDaMesa.module.css'

const SEGUNDOS_ENTRE_BUSCAS = 6
const SEGUNDOS_DO_PONTO = 5

/** Fora "FICHAS", tocar numa casa não mexe nas fichas. Régua e névoa pedem dois toques: um em cada canto. */
type Ferramenta = 'FICHAS' | 'REGUA' | 'PONTO' | 'REVELAR' | 'ESCONDER'
const FERRAMENTAS: Record<Ferramenta, { nome: string; ajuda: string }> = {
  FICHAS: { nome: 'Fichas', ajuda: 'Toque numa ficha para escolhê-la.' },
  REGUA: { nome: 'Régua', ajuda: 'Toque onde começa e onde termina.' },
  PONTO: { nome: 'Marcar ponto', ajuda: 'Toque numa casa: todos na mesa veem.' },
  REVELAR: { nome: 'Revelar', ajuda: 'Toque em dois cantos da área que a mesa passa a ver.' },
  ESCONDER: { nome: 'Esconder', ajuda: 'Toque em dois cantos da área que volta para a névoa.' },
}
type PontoMarcado = Casa & { quem: string; vez: number }

const SETAS: Record<string, [number, number]> = {
  ArrowLeft: [-1, 0],
  ArrowRight: [1, 0],
  ArrowUp: [0, -1],
  ArrowDown: [0, 1],
}

type Props = { campanhaId: number; souMestre: boolean; membros: MembroDaCampanha[]; sistema: Sistema; /** Um botão a mais na barra de ferramentas. */ extra?: ReactNode }

/** O mapa simples: toque numa ficha e depois numa casa para mover (ou use as setas do teclado). */
export function MapaDaMesa({ campanhaId, souMestre, membros, sistema, extra }: Props) {
  const lista = useCarregar(() => api.ver(campanhaId), `mapa-${campanhaId}`)
  const acao = useAcao()
  const [escolhida, setEscolhida] = useState<number | null>(null)
  const [marca, setMarca] = useState('')
  const [ferramenta, setFerramenta] = useState<Ferramenta>('FICHAS')
  const [canto, setCanto] = useState<Casa | null>(null)
  const [medida, setMedida] = useState<[Casa, Casa] | null>(null)
  const ponto = usePonto()
  const fundo = useImagemDoMapa(campanhaId, lista.dados?.imagem ?? null)
  // O combate muda quem está na vez e como cada monstro está
  useAoVivo(['mapa', 'combate', 'reconectou'], lista.recarregar)
  useBuscaDeReserva(lista.recarregar, SEGUNDOS_ENTRE_BUSCAS)

  const mapa = lista.dados
  if (!mapa) return lista.erro ? <Erro erro={lista.erro} /> : null

  const selecionada = mapa.fichas.find((f) => f.id === escolhida)
  const naPosicao = new Map(mapa.fichas.map((f) => [`${f.x},${f.y}`, f]))
  /** Um monstro grande ocupa várias casas: tocar em qualquer uma escolhe ele. */
  const porCasa = new Map(
    mapa.fichas.flatMap((f) =>
      Array.from({ length: f.tamanho * f.tamanho }, (_, i) => [`${f.x + (i % f.tamanho)},${f.y + Math.floor(i / f.tamanho)}`, f] as const),
    ),
  )
  const escondida = (x: number, y: number) => mapa.reveladas !== null && mapa.reveladas[y * mapa.largura + x] !== '1'

  async function mudar(chamada: () => Promise<unknown>) {
    const novo = await acao.executar(chamada as () => Promise<typeof mapa>)
    if (novo) lista.trocar(novo)
    else lista.recarregar()
    return novo
  }

  async function mover(ficha: FichaNoMapa, x: number, y: number) {
    if (!mapa || x < 0 || y < 0 || x >= mapa.largura || y >= mapa.altura) return
    await mudar(() => api.mover(campanhaId, ficha.id, x, y))
  }

  function trocarFerramenta(nova: Ferramenta) {
    setFerramenta(nova)
    setCanto(null)
    setMedida(null)
    setEscolhida(null)
  }

  function usarFerramenta(x: number, y: number) {
    if (ferramenta === 'PONTO') {
      void acao.executar(() => api.marcarPonto(campanhaId, x, y))
    } else if (!canto) {
      setCanto({ x, y })
      setMedida(null)
    } else {
      setCanto(null)
      if (ferramenta === 'REGUA') setMedida([canto, { x, y }])
      else void mudar(() => api.mudarNevoa(campanhaId, { revelar: ferramenta === 'REVELAR', area: { x1: canto.x, y1: canto.y, x2: x, y2: y } }))
    }
  }

  function aoClicarNaCasa(x: number, y: number) {
    if (ferramenta !== 'FICHAS') return usarFerramenta(x, y)
    const ali = porCasa.get(`${x},${y}`)
    if (ali) {
      setEscolhida(ali.id === escolhida ? null : ali.id)
    } else if (selecionada?.podeMover) {
      void mover(selecionada, x, y)
    }
  }

  function aoApertar(evento: KeyboardEvent) {
    const seta = SETAS[evento.key]
    if (!seta || !selecionada?.podeMover) return
    evento.preventDefault()
    void mover(selecionada, selecionada.x + seta[0], selecionada.y + seta[1])
  }

  async function porMarca(evento: FormEvent) {
    evento.preventDefault()
    const novo = await mudar(() => api.colocar(campanhaId, { nome: marca.trim() }))
    if (novo) setMarca('')
  }

  async function tirar(ficha: FichaNoMapa) {
    const novo = await mudar(() => api.tirar(campanhaId, ficha.id))
    if (novo) setEscolhida(null)
  }

  const casas = []
  for (let y = 0; y < mapa.altura; y++) {
    for (let x = 0; x < mapa.largura; x++) {
      const ficha = naPosicao.get(`${x},${y}`)
      const membro = ficha?.personagemId ? membros.find((m) => m.personagem?.id === ficha.personagemId) : undefined
      const marcada = (canto?.x === x && canto.y === y) || medida?.some((c) => c.x === x && c.y === y)
      casas.push(
        <div
          key={`${x},${y}`}
          className={estilo.casa}
          onClick={() => aoClicarNaCasa(x, y)}
          data-x={x}
          data-y={y}
          data-nevoa={escondida(x, y) || undefined}
          data-marcada={marcada || undefined}
        >
          {ponto?.x === x && ponto.y === y && <span key={ponto.vez} className={estilo.ponto} />}
          {ficha && (
            <button
              type="button"
              className={`${estilo.ficha} ${ficha.id === escolhida ? estilo.escolhida : ''}`}
              style={{ width: `${ficha.tamanho * 100 - 12}%`, height: `${ficha.tamanho * 100 - 12}%` }}
              data-tipo={ficha.tipo}
              data-faixa={ficha.faixa ?? undefined}
              data-vez={ficha.daVez || undefined}
              data-escondida={ficha.escondida || undefined}
              aria-pressed={ficha.id === escolhida}
              aria-label={`${ficha.nome}, coluna ${x + 1}, linha ${y + 1}${ficha.daVez ? ', na vez' : ''}${ficha.escondida ? ', na névoa' : ''}`}
              title={ficha.dono ? `${ficha.nome} (${ficha.dono})` : ficha.nome}
              onClick={(e) => {
                e.stopPropagation()
                if (ferramenta !== 'FICHAS') return usarFerramenta(x, y)
                setEscolhida(ficha.id === escolhida ? null : ficha.id)
              }}
              onKeyDown={aoApertar}
            >
              {membro ? (
                <EmblemaDoMembro campanhaId={campanhaId} sistema={sistema} membro={membro} className={estilo.emblema} />
              ) : (
                iniciais(ficha.nome)
              )}
            </button>
          )}
        </div>,
      )
    }
  }

  return (
    <section className={`ds-folha ${estilo.mapa}`} aria-labelledby="mapa">
      <h2 id="mapa" className="so-leitor">
        Mapa da mesa
      </h2>
      <Erro erro={acao.erro ?? lista.erro ?? null} />

      <div className={estilo.janela}>
        <div
          className={estilo.grade}
          style={{ '--colunas': mapa.largura, '--linhas': mapa.altura, backgroundImage: fundo ? `url("${fundo}")` : undefined } as CSSProperties}
          data-imagem={!!fundo || undefined}
          data-mestre={souMestre || undefined}
          role="group"
          aria-label="Mapa"
        >
          {casas}
        </div>
      </div>

      <div className={estilo.barra} role="group" aria-label="Ferramentas do mapa">
        {(Object.keys(FERRAMENTAS) as Ferramenta[])
          .filter((f) => (f !== 'REVELAR' && f !== 'ESCONDER') || (souMestre && mapa.nevoa))
          .map((f) => (
            <button
              key={f}
              type="button"
              className={`ds-botao ds-botao--pequeno ${f === ferramenta ? '' : 'ds-botao--contorno'}`}
              aria-pressed={f === ferramenta}
              onClick={() => trocarFerramenta(f)}
            >
              {FERRAMENTAS[f].nome}
            </button>
          ))}
        {extra}
      </div>

      <div className={estilo.ajuda}>
        {medida ? (
          <span role="status">
            <strong>{formatarNumero(casasEntre(...medida) * mapa.metrosPorCasa)} m</strong> ({casasEntre(...medida)}{' '}
            {casasEntre(...medida) === 1 ? 'casa' : 'casas'})
          </span>
        ) : selecionada ? (
          <>
            <strong>{selecionada.nome}</strong>
            <span className="ds-rotulo">
              {selecionada.podeMover
                ? 'Toque numa casa vazia para mover, ou use as setas.'
                : selecionada.tipo === 'PERSONAGEM'
                  ? `Personagem de ${selecionada.dono ?? 'outra pessoa'}.`
                  : 'Quem move é o mestre.'}
            </span>
            {selecionada.podeMover && (
              <button className="ds-botao ds-botao--contorno ds-botao--pequeno" onClick={() => void tirar(selecionada)}>
                Tirar do mapa
              </button>
            )}
          </>
        ) : (
          <span className="ds-rotulo">{canto ? 'Agora toque no outro canto.' : FERRAMENTAS[ferramenta].ajuda}</span>
        )}
      </div>

      <p role="status" className={`ds-rotulo ${estilo.marcado}`}>
        {ponto && `${ponto.quem} marcou a coluna ${ponto.x + 1}, linha ${ponto.y + 1}.`}
      </p>

      {mapa.monstrosFora.length > 0 && (
        <div className={estilo.fora}>
          <span className="ds-rotulo">{PALAVRAS[sistema].adversarios} do combate:</span>
          {mapa.monstrosFora.map((m) => (
            <button
              key={m.combatenteId}
              className="ds-botao ds-botao--contorno ds-botao--pequeno"
              disabled={acao.ocupado}
              onClick={() => void mudar(() => api.colocar(campanhaId, { combatenteId: m.combatenteId }))}
            >
              Pôr {m.nome}
            </button>
          ))}
        </div>
      )}
      {mapa.foraDoMapa.length > 0 && (
        <div className={estilo.fora}>
          <span className="ds-rotulo">Ainda fora do mapa:</span>
          {mapa.foraDoMapa.map((p) => (
            <button
              key={p.personagemId}
              className="ds-botao ds-botao--contorno ds-botao--pequeno"
              disabled={acao.ocupado}
              onClick={() => void mudar(() => api.colocar(campanhaId, { personagemId: p.personagemId }))}
            >
              Pôr {p.nome}
            </button>
          ))}
        </div>
      )}

      {souMestre && (
        <PrepararMapa key={`${mapa.largura}x${mapa.altura}`} campanhaId={campanhaId} mapa={mapa} ocupado={acao.ocupado} mudar={mudar}>
          <form className={estilo.formulario} onSubmit={(e) => void porMarca(e)}>
            <label className="ds-campo">
              <span>Nova marca (NPC, objeto, armadilha)</span>
              <input value={marca} onChange={(e) => setMarca(e.target.value)} maxLength={40} />
            </label>
            <button className="ds-botao" disabled={acao.ocupado || !marca.trim()}>
              Pôr marca
            </button>
          </form>
        </PrepararMapa>
      )}
    </section>
  )
}

/** O último ponto que alguém marcou; some sozinho. */
function usePonto(): PontoMarcado | null {
  const mesa = useMesa()
  const [ponto, setPonto] = useState<PontoMarcado | null>(null)
  useEffect(
    () =>
      mesa.ouvir((aviso) => {
        if (aviso.tipo === 'ponto') setPonto((antes) => ({ ...(aviso.dados as Casa & { quem: string }), vez: (antes?.vez ?? 0) + 1 }))
      }),
    [mesa],
  )
  useEffect(() => {
    if (!ponto) return
    const relogio = setTimeout(() => setPonto(null), SEGUNDOS_DO_PONTO * 1000)
    return () => clearTimeout(relogio)
  }, [ponto])
  return ponto
}

/** Busca a imagem de novo só quando a versão muda: a cada revelação, o jogador recebe outro arquivo. */
function useImagemDoMapa(campanhaId: number, versao: number | null): string | null {
  const [url, setUrl] = useState<string | null>(null)
  useEffect(() => {
    if (versao === null) return
    let ativo = true
    api.imagem(campanhaId).then(
      (imagem) => {
        if (ativo && imagem) setUrl(URL.createObjectURL(imagem))
      },
      () => undefined, // o mapa funciona sem o fundo; a próxima versão tenta de novo
    )
    return () => {
      ativo = false
    }
  }, [campanhaId, versao])
  // A antiga só é solta quando a nova já está na tela, para o fundo não piscar
  useEffect(() => () => {
    if (url) URL.revokeObjectURL(url)
  }, [url])
  return versao === null ? null : url
}
