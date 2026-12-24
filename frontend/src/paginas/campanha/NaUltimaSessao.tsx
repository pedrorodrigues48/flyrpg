import { calendario, sessoes } from '../../api/fly'
import { useAoVivo } from '../../mesa/contextoDaMesa'
import { quando } from '../../util/formato'
import { useCarregar } from '../../util/usarDados'
import folha from './Campanha.module.css'

/** Para abrir a sessão: que dia é no mundo e o que aconteceu da última vez. Sem nada para contar, não ocupa espaço. */
export function NaUltimaSessao({ campanhaId }: { campanhaId: number }) {
  const ultima = useCarregar(() => sessoes.ultima(campanhaId), `ultima-sessao-${campanhaId}`)
  const mundo = useCarregar(() => calendario.ver(campanhaId), `calendario-${campanhaId}-hoje`)
  useAoVivo(['sessao', 'reconectou'], ultima.recarregar)
  useAoVivo(['calendario', 'reconectou'], mundo.recarregar)

  return (
    <>
      {mundo.dados?.montado && (
        <p>
          Hoje no mundo: <strong>{mundo.dados.hojeEscrito}</strong>
        </p>
      )}
      {ultima.dados && (
        <section className={`ds-folha ${folha.folha}`} aria-labelledby="ultima-sessao">
          <h2 id="ultima-sessao" className="ds-titulo">
            Na última sessão...
          </h2>
          <p className="ds-rotulo">
            {ultima.dados.titulo}
            {ultima.dados.agendadaPara && ` · ${quando(ultima.dados.agendadaPara)}`}
          </p>
          <p className={folha.texto}>{ultima.dados.resumo}</p>
        </section>
      )}
    </>
  )
}
