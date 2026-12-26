import type { AtaqueDoAgente, AtaqueDoAgenteRolado, CatalogoDoOp } from '../../api/op'
import estilo from './LinhaDeAtaque.module.css'
import { armaEscrita, nomeDaPericia, testeEscrito } from './nomes'

type Props = { ataque: AtaqueDoAgente; catalogo: CatalogoDoOp; atacar: () => void; resultado: AtaqueDoAgenteRolado | null; impedido?: boolean }

/** O ataque inteiro num toque: o servidor rola o acerto e o dano, e o dano aparece aqui embaixo. */
export function LinhaDeAtaque({ ataque: a, catalogo, atacar, resultado, impedido }: Props) {
  return (
    <li className={estilo.ataque}>
      <button type="button" className={estilo.linha} onClick={atacar} disabled={impedido}>
        <span className={estilo.nome}>{a.nome}</span>
        <span className={estilo.teste}>{testeEscrito(a.teste)}</span>
        <span className={estilo.detalhe}>
          {armaEscrita(a)}. {nomeDaPericia(catalogo, a.pericia)}
          {a.teste.ficaOMenor && ', fica o menor'}
          {!a.sabeUsar && ', sem saber usar'}
        </span>
      </button>
      {resultado && (
        <p key={resultado.d20.id} className={estilo.resultado} role="status" data-critico={resultado.critico || undefined}>
          {resultado.critico && <strong>Crítico!</strong>} Acerto <strong>{resultado.d20.total}</strong>, dano{' '}
          <strong className={estilo.dano}>{resultado.dano.total}</strong> de {resultado.tipoDeDano.toLowerCase()}
          <small> ({resultado.dano.expressao})</small>
        </p>
      )}
    </li>
  )
}
