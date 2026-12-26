import { useState, type FormEvent } from 'react'
import { useBandeja } from '../../dados/contexto'
import { sinal } from '../../util/formato'
import estilo from './BandejaDoOp.module.css'
import { Passos } from './Passos'

/** Um teste sem ficha: quantos d20, qual vale e o bônus. */
export function TesteLivre({ secreta = false }: { secreta?: boolean }) {
  const bandeja = useBandeja()
  const [quantos, setQuantos] = useState(2)
  const [menor, setMenor] = useState(false)
  const [bonus, setBonus] = useState(0)

  function rolar(evento: FormEvent) {
    evento.preventDefault()
    void bandeja.rolar(`${quantos}d20${bonus === 0 ? '' : bonus > 0 ? `+${bonus}` : bonus}`, undefined, secreta, menor ? 'FICA_O_MENOR' : 'FICA_O_MAIOR')
  }

  return (
    <form className={estilo.teste} onSubmit={rolar}>
      <Passos rotulo="Quantos d20" valor={quantos} minimo={1} maximo={10} mudar={setQuantos} />
      <Passos rotulo="Bônus" valor={bonus} minimo={-20} maximo={40} mudar={setBonus} mostrar={sinal(bonus)} />
      <label className="ds-campo">
        <span>Vale</span>
        <select value={menor ? 'menor' : 'maior'} onChange={(e) => setMenor(e.target.value === 'menor')}>
          <option value="maior">o maior</option>
          <option value="menor">o menor</option>
        </select>
      </label>
      <button type="submit" className="ds-botao" disabled={bandeja.ocupado}>
        Rolar {quantos}d20
      </button>
    </form>
  )
}
