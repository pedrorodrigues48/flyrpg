import { combate as api } from '../../api/fly'
import type { LinhaDoRegistro } from '../../api/tipos'
import { Erro } from '../../componentes/Erro'
import { useAoVivo, useBuscaDeReserva } from '../../mesa/contextoDaMesa'
import { useAcao, useCarregar } from '../../util/usarDados'
import { useEffect, useRef, useState } from 'react'
import estilo from './RegistroDoCombate.module.css'

const SEGUNDOS_ENTRE_BUSCAS = 5

type Props = {
  campanhaId: number
  souMestre: boolean
  /** Fora do combate, mostra o registro do último e não dá para desfazer. */
  emAndamento: boolean
  aoDesfazer?: () => void
}

/** O que aconteceu, do mais novo para o mais antigo. O mestre volta a última linha com "Desfazer". */
export function RegistroDoCombate({ campanhaId, souMestre, emAndamento, aoDesfazer }: Props) {
  const registro = useCarregar(() => api.registro(campanhaId), `registro-do-combate-${campanhaId}`)
  const acao = useAcao()
  const [avisos, setAvisos] = useState<string[]>([])

  const recarregar = useRef(registro.recarregar)
  useEffect(() => {
    recarregar.current = registro.recarregar
  })
  useAoVivo(['combate', 'reconectou'], () => recarregar.current())
  useBuscaDeReserva(() => recarregar.current(), SEGUNDOS_ENTRE_BUSCAS)

  const linhas = registro.dados
  if (!linhas || linhas.length === 0) return <Erro erro={registro.erro} />
  const ultima = linhas[0]!

  async function desfazer() {
    const feito = await acao.executar(() => api.desfazer(campanhaId))
    if (!feito) return
    setAvisos(feito.avisos)
    registro.recarregar()
    aoDesfazer?.()
  }

  return (
    <div className={estilo.registro}>
      {emAndamento && souMestre && (
        <div className={estilo.ultima}>
          <span>{ultima.texto}</span>
          <button
            type="button"
            className="ds-botao ds-botao--contorno ds-botao--pequeno"
            disabled={acao.ocupado || !ultima.desfazivel}
            onClick={() => void desfazer()}
          >
            Desfazer
          </button>
        </div>
      )}
      <Erro erro={acao.erro} />
      <div role="status">
        {avisos.map((a) => (
          <p key={a}>{a}</p>
        ))}
      </div>
      <details>
        <summary>{emAndamento ? 'Registro do combate' : 'Registro do último combate'}</summary>
        <ol className={estilo.linhas} aria-label="Registro do combate">
          {linhas.map((l) => (
            <Linha key={l.id} linha={l} />
          ))}
        </ol>
      </details>
    </div>
  )
}

function Linha({ linha: l }: { linha: LinhaDoRegistro }) {
  return (
    <li>
      <span className="ds-rotulo">Rodada {l.rodada}</span>
      <span>
        {l.texto}
        {l.secreta && <span className="ds-rotulo"> · só você vê</span>}
      </span>
    </li>
  )
}
