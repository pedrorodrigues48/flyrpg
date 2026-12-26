import { calendario } from '../../api/fly'
import { useAoVivo } from '../../mesa/contextoDaMesa'
import { useCarregar } from '../../util/usarDados'

/** Que dia é no mundo da campanha. Sem calendário montado, não ocupa espaço. */
export function HojeNoMundo({ campanhaId }: { campanhaId: number }) {
  const mundo = useCarregar(() => calendario.ver(campanhaId), `calendario-${campanhaId}-hoje`)
  useAoVivo(['calendario', 'reconectou'], mundo.recarregar)
  if (!mundo.dados?.montado) return null
  return (
    <p>
      Hoje no mundo: <strong>{mundo.dados.hojeEscrito}</strong>
    </p>
  )
}
