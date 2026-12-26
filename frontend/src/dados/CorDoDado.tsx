import { useId } from 'react'
import { mudarAparencia, useAparencia, type CorDoDado as Cor } from '../tema/aparencia'
import estilo from './CorDoDado.module.css'
import { Dado } from './Dado'

const CORES: { valor: Cor; nome: string }[] = [
  { valor: 'mar', nome: 'Azul-petróleo' },
  { valor: 'vinho', nome: 'Vinho' },
  { valor: 'mata', nome: 'Verde' },
  { valor: 'ambar', nome: 'Âmbar' },
  { valor: 'noite', nome: 'Azul-escuro' },
  { valor: 'osso', nome: 'Osso' },
]

/** A cor dos dados de quem está olhando. Vale só neste aparelho. */
export function CorDoDado() {
  const { dado } = useAparencia()
  const nome = useId()
  return (
    <fieldset className={estilo.cores}>
      <legend className="ds-rotulo">Cor dos dados</legend>
      {CORES.map((c) => (
        <label key={c.valor} title={c.nome} data-dado={c.valor}>
          <input type="radio" className="so-leitor" name={nome} aria-label={c.nome} checked={c.valor === dado} onChange={() => mudarAparencia({ dado: c.valor })} />
          <Dado faces={20} className={estilo.dado} />
        </label>
      ))}
    </fieldset>
  )
}
