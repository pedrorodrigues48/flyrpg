import estilo from './Passos.module.css'

type Props = {
  rotulo: string
  valor: number
  minimo: number
  maximo: number
  mudar: (novo: number) => void
  /** O texto no lugar do número (ex.: com sinal). */
  mostrar?: string
}

/** Um número que muda de um em um, com botões do tamanho de um dedo. */
export function Passos({ rotulo, valor, minimo, maximo, mudar, mostrar }: Props) {
  return (
    <div className={estilo.passos} role="group" aria-label={rotulo}>
      <span className={estilo.rotulo}>{rotulo}</span>
      <button type="button" aria-label={`Diminuir ${rotulo}`} disabled={valor <= minimo} onClick={() => mudar(valor - 1)}>
        −
      </button>
      <span className={`ds-numero ${estilo.valor}`} aria-live="polite">
        {mostrar ?? valor}
      </span>
      <button type="button" aria-label={`Aumentar ${rotulo}`} disabled={valor >= maximo} onClick={() => mudar(valor + 1)}>
        +
      </button>
    </div>
  )
}
