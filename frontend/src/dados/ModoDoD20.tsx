import { useId } from 'react'
import type { Modo } from '../api/tipos'
import { useBandeja } from './contexto'
import estilo from './ModoDoD20.module.css'

const MODOS: { valor: Modo; nome: string }[] = [
  { valor: 'NORMAL', nome: 'Normal' },
  { valor: 'VANTAGEM', nome: 'Vantagem' },
  { valor: 'DESVANTAGEM', nome: 'Desvantagem' },
]

/** Normal, vantagem ou desvantagem: vale para a próxima rolagem de d20, onde quer que ela seja feita. */
export function ModoDoD20() {
  const bandeja = useBandeja()
  const nome = useId()
  return (
    <fieldset className={estilo.modos}>
      <legend className="so-leitor">Modo do d20</legend>
      {MODOS.map((m) => (
        <label key={m.valor} className={bandeja.modo === m.valor ? estilo.modoAtivo : undefined}>
          <input type="radio" name={nome} value={m.valor} checked={bandeja.modo === m.valor} onChange={() => bandeja.trocarModo(m.valor)} />
          {m.nome}
        </label>
      ))}
    </fieldset>
  )
}
