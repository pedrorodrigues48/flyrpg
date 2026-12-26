import type { Combatente } from '../../../api/tipos'
import { EscolherCondicao } from '../../campanha/CondicaoNoCombate'
import estilo from '../../campanha/RastreadorDeIniciativa.module.css'
import { useCatalogoDoOp } from '../usarCatalogo'

/** No OP ninguém se concentra num ritual: é só a condição e o prazo. */
export function CondicaoNoOp({ combatente, dar }: { combatente: Combatente; dar: (condicao: string, rodadas: number | null) => void }) {
  const catalogo = useCatalogoDoOp()
  return (
    <div className={estilo.condicionar}>
      <EscolherCondicao nome={combatente.nome} condicoes={catalogo.dados?.condicoes} dar={dar} />
    </div>
  )
}
