import { useState } from 'react'
import estilo from './ControleDePv.module.css'

/** Um número que vira campo quando clicado. Enter ou sair do campo confirma; Esc desiste. */
export function NumeroEditavel(props: {
  valor: number
  maximo?: number
  rotulo: string
  desligado?: boolean
  aoMudar: (novo: number) => void
  className?: string
}) {
  const [editando, setEditando] = useState(false)
  const [texto, setTexto] = useState('')

  function confirmar() {
    setEditando(false)
    const n = Number(texto)
    if (texto.trim() === '' || !Number.isInteger(n) || n < 0) return
    const alvo = props.maximo === undefined ? n : Math.min(n, props.maximo)
    if (alvo !== props.valor) props.aoMudar(alvo)
  }

  if (editando) {
    return (
      <input
        className={`${props.className ?? ''} ${estilo.campo}`}
        type="number"
        inputMode="numeric"
        min={0}
        max={props.maximo}
        aria-label={props.rotulo}
        autoFocus
        value={texto}
        onChange={(e) => setTexto(e.target.value)}
        onFocus={(e) => e.target.select()}
        onBlur={confirmar}
        onKeyDown={(e) => {
          if (e.key === 'Enter') e.currentTarget.blur()
          if (e.key === 'Escape') setEditando(false)
        }}
      />
    )
  }
  return (
    <button
      type="button"
      className={`${props.className ?? ''} ${estilo.editavel}`}
      disabled={props.desligado}
      aria-label={`${props.valor} ${props.rotulo.toLowerCase()}. Clique para editar`}
      onClick={() => {
        setTexto(String(props.valor))
        setEditando(true)
      }}
    >
      {props.valor}
    </button>
  )
}
