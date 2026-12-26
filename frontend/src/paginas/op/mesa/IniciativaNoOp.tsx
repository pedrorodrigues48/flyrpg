import { useState } from 'react'
import { Passos } from '../../../sistemas/op/Passos'
import { sinal } from '../../../util/formato'
import estilo from '../../campanha/RastreadorDeIniciativa.module.css'

type Props = { nome: string; ocupado: boolean; rolar: (como: { dadosAMais: number }) => void }

/** Quem joga rola a própria iniciativa. O servidor soma a perícia e o que as condições mudam. */
export function IniciativaNoOp({ nome, ocupado, rolar }: Props) {
  const [dadosAMais, setDadosAMais] = useState(0)
  return (
    <div className={estilo.minha} role="group" aria-label="A sua iniciativa">
      <strong>O combate começou. Role a iniciativa de {nome}.</strong>
      <Passos rotulo="Dados a mais" valor={dadosAMais} minimo={-5} maximo={5} mudar={setDadosAMais} mostrar={dadosAMais === 0 ? '0' : sinal(dadosAMais)} />
      <div>
        <button type="button" className="ds-botao" disabled={ocupado} onClick={() => rolar({ dadosAMais })}>
          Rolar iniciativa
        </button>
      </div>
    </div>
  )
}
