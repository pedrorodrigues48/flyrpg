import { useCallback, useRef, useState, type ComponentType, type Ref } from 'react'
import { createPortal } from 'react-dom'
import { IconeCompendio } from './icones/Icones'
import estilo from './PainelDoCompendio.module.css'

/** A busca é uma só para todas as abas. */
export type PropsDaLista = { busca: string; aoBuscar: (b: string) => void; campoDeBusca: Ref<HTMLInputElement> }

/** O que cada sistema tem no compêndio dele. */
type DoSistema<A extends string> = { abas: readonly { aba: A; nome: string }[]; Lista: ComponentType<PropsDaLista & { aba: A }> }

/** O botão do topo e o painel lateral: o jogador consulta e cria sem sair da ficha. */
export function CompendioNoMenu<A extends string>({ classeDoIcone, ...doSistema }: DoSistema<A> & { classeDoIcone?: string }) {
  const [aberto, setAberto] = useState(false)
  const botao = useRef<HTMLButtonElement>(null)

  return (
    <>
      <button
        ref={botao}
        type="button"
        aria-expanded={aberto}
        aria-controls="compendio-lateral"
        onClick={() => setAberto((a) => !a)}
      >
        <IconeCompendio className={classeDoIcone} />
        Compêndio
      </button>
      {aberto &&
        createPortal(
          <Painel
            {...doSistema}
            fechar={() => {
              setAberto(false)
              botao.current?.focus()
            }}
          />,
          document.body,
        )}
    </>
  )
}

function Painel<A extends string>({ abas, Lista, fechar }: DoSistema<A> & { fechar: () => void }) {
  const [aba, setAba] = useState(abas[0]!.aba)
  const [busca, setBusca] = useState('')
  const jaFocou = useRef(false)

  /** A busca só existe depois que a lista carrega: aí ela pega o foco, uma vez só. */
  const campo = useCallback((input: HTMLInputElement | null) => {
    if (input && !jaFocou.current) {
      jaFocou.current = true
      input.focus()
    }
  }, [])

  return (
    <aside
      id="compendio-lateral"
      className={`ds-folha ${estilo.painel}`}
      aria-label="Compêndio"
      onKeyDown={(e) => {
        if (e.key === 'Escape') fechar()
      }}
    >
      <div className={estilo.topo}>
        <h2>Compêndio</h2>
        <button type="button" className="botao-texto" onClick={fechar}>
          Fechar
        </button>
      </div>

      <div role="tablist" aria-label="O que buscar" className={estilo.abas}>
        {abas.map((a) => (
          <button key={a.aba} type="button" role="tab" aria-selected={a.aba === aba} onClick={() => setAba(a.aba)}>
            {a.nome}
          </button>
        ))}
      </div>

      <div role="tabpanel" aria-label={abas.find((a) => a.aba === aba)!.nome} className={estilo.resultados}>
        <Lista key={aba} aba={aba} busca={busca} aoBuscar={setBusca} campoDeBusca={campo} />
      </div>
    </aside>
  )
}
