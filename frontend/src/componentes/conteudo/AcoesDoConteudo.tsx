import { useState } from 'react'
import { conteudos } from '../../api/fly'
import type { OrigemDoConteudo } from '../../api/tipos'
import { baixarJson } from '../../util/arquivo'
import { useAcao } from '../../util/usarDados'
import { Erro } from '../Erro'
import estilo from './LiberarParaCampanha.module.css'
import { LiberarParaCampanha } from './LiberarParaCampanha'

type Props = {
  /** Os monstros do SRD chegam sem id: neles só dá para duplicar. */
  item: { id: number | null; nome: string; origem: OrigemDoConteudo }
  duplicar: () => void
  editar: () => void
  apagar: () => void
  ocupado?: boolean
}

/** O que dá para fazer com um conteúdo, no próprio item: duplicar qualquer um; o resto, só com os meus. */
export function AcoesDoConteudo({ item, duplicar, editar, apagar, ocupado }: Props) {
  const [liberando, setLiberando] = useState(false)
  const acao = useAcao()
  const { id } = item

  async function exportar(meu: number) {
    const arquivo = await acao.executar(() => conteudos.exportarUm(meu))
    if (arquivo) baixarJson(item.nome, arquivo)
  }

  return (
    <>
      <button type="button" className="ds-botao ds-botao--contorno ds-botao--pequeno" onClick={duplicar}>
        Duplicar
      </button>
      {item.origem === 'MEU' && id !== null && (
        <>
          <button type="button" className="ds-botao ds-botao--contorno ds-botao--pequeno" onClick={editar}>
            Editar
          </button>
          <button
            type="button"
            className="ds-botao ds-botao--contorno ds-botao--pequeno"
            aria-expanded={liberando}
            onClick={() => setLiberando(!liberando)}
          >
            Liberar para a campanha
          </button>
          <button
            type="button"
            className="ds-botao ds-botao--contorno ds-botao--pequeno"
            disabled={acao.ocupado}
            onClick={() => void exportar(id)}
          >
            Exportar
          </button>
          <button type="button" className="ds-botao ds-botao--perigo ds-botao--pequeno" disabled={ocupado} onClick={apagar}>
            Apagar
          </button>
          {acao.erro && (
            <div className={estilo.larguraToda}>
              <Erro erro={acao.erro} />
            </div>
          )}
          {liberando && <LiberarParaCampanha key={id} id={id} nome={item.nome} />}
        </>
      )}
    </>
  )
}
