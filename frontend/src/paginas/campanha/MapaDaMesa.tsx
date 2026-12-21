import { useState, type FormEvent, type KeyboardEvent } from 'react'
import { mapa as api } from '../../api/fly'
import type { FichaNoMapa } from '../../api/tipos'
import { Erro } from '../../componentes/Erro'
import { useAoVivo, useBuscaDeReserva } from '../../mesa/contextoDaMesa'
import { iniciais } from '../../util/mapa'
import { useAcao, useCarregar } from '../../util/usarDados'
import folha from './Campanha.module.css'
import estilo from './MapaDaMesa.module.css'

const SEGUNDOS_ENTRE_BUSCAS = 6

const SETAS: Record<string, [number, number]> = {
  ArrowLeft: [-1, 0],
  ArrowRight: [1, 0],
  ArrowUp: [0, -1],
  ArrowDown: [0, 1],
}

/** O mapa simples: toque numa ficha e depois numa casa para mover (ou use as setas do teclado). */
export function MapaDaMesa({ campanhaId, souMestre }: { campanhaId: number; souMestre: boolean }) {
  const lista = useCarregar(() => api.ver(campanhaId), `mapa-${campanhaId}`)
  const acao = useAcao()
  const [escolhida, setEscolhida] = useState<number | null>(null)
  const [marca, setMarca] = useState('')
  useAoVivo(['mapa', 'reconectou'], lista.recarregar)
  useBuscaDeReserva(lista.recarregar, SEGUNDOS_ENTRE_BUSCAS)

  const mapa = lista.dados
  if (!mapa) return lista.erro ? <Erro erro={lista.erro} /> : null

  const selecionada = mapa.fichas.find((f) => f.id === escolhida)
  const porCasa = new Map(mapa.fichas.map((f) => [`${f.x},${f.y}`, f]))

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

  function aoClicarNaCasa(x: number, y: number) {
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
      const ficha = porCasa.get(`${x},${y}`)
      casas.push(
        <div key={`${x},${y}`} className={estilo.casa} onClick={() => aoClicarNaCasa(x, y)} data-x={x} data-y={y}>
          {ficha && (
            <button
              type="button"
              className={`${estilo.ficha} ${ficha.tipo === 'MARCA' ? estilo.marca : ''} ${ficha.id === escolhida ? estilo.escolhida : ''}`}
              aria-pressed={ficha.id === escolhida}
              aria-label={`${ficha.nome}, coluna ${x + 1}, linha ${y + 1}`}
              title={ficha.dono ? `${ficha.nome} (${ficha.dono})` : ficha.nome}
              onClick={(e) => {
                e.stopPropagation()
                setEscolhida(ficha.id === escolhida ? null : ficha.id)
              }}
              onKeyDown={aoApertar}
            >
              {iniciais(ficha.nome)}
            </button>
          )}
        </div>,
      )
    }
  }

  return (
    <section className={`ds-folha ${folha.folha}`} aria-labelledby="mapa">
      <h2 id="mapa" className="ds-titulo">
        Mapa da mesa
      </h2>
      <Erro erro={acao.erro ?? lista.erro ?? null} />

      <div className={estilo.barra}>
        {selecionada ? (
          <>
            <strong>{selecionada.nome}</strong>
            <span className="ds-rotulo">
              {selecionada.podeMover
                ? 'Toque numa casa vazia para mover, ou use as setas.'
                : `Personagem de ${selecionada.dono ?? 'outra pessoa'}.`}
            </span>
            {selecionada.podeMover && (
              <button className="ds-botao ds-botao--contorno ds-botao--pequeno" onClick={() => void tirar(selecionada)}>
                Tirar do mapa
              </button>
            )}
          </>
        ) : (
          <span className="ds-rotulo">Toque numa ficha para escolhê-la.</span>
        )}
      </div>

      <div
        className={estilo.grade}
        style={{ gridTemplateColumns: `repeat(${mapa.largura}, 1fr)` }}
        role="group"
        aria-label="Mapa"
      >
        {casas}
      </div>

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
        <form className={estilo.formulario} onSubmit={(e) => void porMarca(e)}>
          <label className="ds-campo">
            <span>Nova marca (monstro, NPC, objeto)</span>
            <input value={marca} onChange={(e) => setMarca(e.target.value)} maxLength={40} />
          </label>
          <button className="ds-botao" disabled={acao.ocupado || !marca.trim()}>
            Pôr marca
          </button>
        </form>
      )}
    </section>
  )
}
