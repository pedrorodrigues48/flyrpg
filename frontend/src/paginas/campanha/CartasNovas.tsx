import { useEffect, useRef, useState } from 'react'
import { handouts } from '../../api/fly'
import type { Handout, Sistema } from '../../api/tipos'
import { Carta } from '../../componentes/Carta'
import { useAoVivo, useBuscaDeReserva } from '../../mesa/contextoDaMesa'
import { abrirCarta, useCartasAbertas } from '../../util/cartasAbertas'
import { useCarregar } from '../../util/usarDados'
import { ConteudoDoHandout } from './ConteudoDoHandout'
import estilo from './HandoutsDaMesa.module.css'
import daPagina from './PaginaDaCampanha.module.css'

const SEGUNDOS_ENTRE_BUSCAS = 15

type Props = {
  campanhaId: number
  sistema: Sistema
  /** Na aba Mundo as cartas já estão na página: aqui fica só o número. */
  noMundo: boolean
}

/** Para o jogador: quantas cartas falta abrir, e a que o mestre acabou de revelar, em qualquer aba. */
export function CartasNovas({ campanhaId, sistema, noMundo }: Props) {
  const lista = useCarregar(() => handouts.listar(campanhaId), `cartas-novas-${campanhaId}`)
  useAoVivo(['handout', 'reconectou'], lista.recarregar)
  useBuscaDeReserva(lista.recarregar, SEGUNDOS_ENTRE_BUSCAS)
  const abertas = useCartasAbertas()
  const [lendo, setLendo] = useState<Handout | null>(null)
  // As que já estavam aqui quando a tela abriu contam no número, mas não interrompem ninguém
  const [vistas, setVistas] = useState<number[]>()
  if (!vistas && lista.dados) setVistas(lista.dados.map((h) => h.id))

  const fechadas = (lista.dados ?? []).filter((h) => !abertas.includes(h.id))
  const chegou = noMundo || lendo ? undefined : fechadas.find((h) => vistas && !vistas.includes(h.id))
  const texto = fechadas.length === 1 ? '1 carta para abrir' : `${fechadas.length} cartas para abrir`

  return (
    <>
      {fechadas.length > 0 && (
        <span className={daPagina.aviso} role="img" aria-label={texto} title={texto}>
          {fechadas.length}
        </span>
      )}
      {chegou && (
        <div className={`ds-folha ${estilo.chegou}`} role="status">
          <Carta
            sistema={sistema}
            titulo={chegou.titulo}
            aoAbrir={() => {
              setLendo(chegou)
              abrirCarta(chegou.id)
            }}
          />
          <button type="button" className="ds-botao ds-botao--contorno ds-botao--pequeno" onClick={() => setVistas([...(vistas ?? []), chegou.id])}>
            Abrir depois
          </button>
        </div>
      )}
      {lendo && <Leitura campanhaId={campanhaId} carta={lendo} aoFechar={() => setLendo(null)} />}
    </>
  )
}

function Leitura({ campanhaId, carta, aoFechar }: { campanhaId: number; carta: Handout; aoFechar: () => void }) {
  const dialogo = useRef<HTMLDialogElement>(null)
  useEffect(() => dialogo.current?.showModal(), [])
  return (
    <dialog ref={dialogo} className={estilo.leitura} aria-labelledby="titulo-da-carta" onClose={aoFechar}>
      <div className={estilo.folhaDaCarta}>
        <h2 id="titulo-da-carta">{carta.titulo}</h2>
        <ConteudoDoHandout campanhaId={campanhaId} handout={carta} />
        <button type="button" className={`ds-botao ${estilo.fechar}`} onClick={() => dialogo.current?.close()}>
          Fechar
        </button>
      </div>
    </dialog>
  )
}
