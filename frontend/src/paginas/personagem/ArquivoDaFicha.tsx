import { useRef, useState } from 'react'
import { personagens } from '../../api/fly'
import { Erro } from '../../componentes/Erro'
import { Link, useNavigate } from '../../sistemas/navegacao'
import { baixarJson } from '../../util/arquivo'
import { useAcao } from '../../util/usarDados'
import estilo from './Ficha.module.css'
import secoes from './Secoes.module.css'

type Props = {
  id: number
  nome: string
  exportar?: (id: number) => Promise<unknown>
  duplicar?: (id: number, nome: string) => Promise<{ id: number }>
}

/** No fim da ficha: o PDF, a cópia e o arquivo para guardar ou levar para outra conta. */
export function ArquivoDaFicha({ id, nome, exportar: pedirArquivo = personagens.exportar, duplicar: copiar = personagens.duplicar }: Props) {
  const dialogo = useRef<HTMLDialogElement>(null)
  const navegar = useNavigate()
  const acao = useAcao()
  const copia = useAcao()
  const [novoNome, setNovoNome] = useState('')

  async function exportar() {
    const arquivo = await acao.executar(() => pedirArquivo(id))
    if (arquivo) baixarJson(nome, arquivo)
  }

  async function duplicar() {
    const criado = await copia.executar(() => copiar(id, novoNome.trim()))
    if (!criado) return
    dialogo.current?.close()
    navegar(`/personagens/${criado.id}`)
    window.scrollTo(0, 0)
  }

  return (
    <section className={estilo.rodape} aria-labelledby="titulo-arquivo">
      <h2 id="titulo-arquivo" className="so-leitor">
        Guardar e duplicar
      </h2>
      <p className="ds-rotulo">O arquivo guarda o personagem inteiro e abre em outra conta.</p>
      <div className={secoes.acoes}>
        <Link to={`/personagens/${id}/imprimir`} className="ds-botao ds-botao--contorno ds-botao--pequeno">
          Ficha em PDF
        </Link>
        <button type="button" className="ds-botao ds-botao--contorno ds-botao--pequeno" disabled={acao.ocupado} onClick={() => void exportar()}>
          Exportar arquivo
        </button>
        <button
          type="button"
          className="ds-botao ds-botao--contorno ds-botao--pequeno"
          onClick={() => {
            setNovoNome(`${nome} (cópia)`)
            dialogo.current?.showModal()
          }}
        >
          Duplicar
        </button>
      </div>
      <Erro erro={acao.erro} />
      <dialog ref={dialogo} aria-labelledby="titulo-duplicar">
        <form
          method="dialog"
          className={secoes.secao}
          onSubmit={(e) => {
            e.preventDefault()
            void duplicar()
          }}
        >
          <h2 id="titulo-duplicar">Duplicar {nome}</h2>
          <p>A cópia leva tudo, até o diário e o retrato, e começa fora das campanhas.</p>
          <label className="ds-campo">
            <span>Nome da cópia</span>
            <input value={novoNome} maxLength={60} onChange={(e) => setNovoNome(e.target.value)} autoComplete="off" />
          </label>
          <Erro erro={copia.erro} />
          <div className={secoes.acoes}>
            <button type="button" className="ds-botao ds-botao--contorno" onClick={() => dialogo.current?.close()}>
              Cancelar
            </button>
            <button type="submit" className="ds-botao" disabled={copia.ocupado}>
              Criar a cópia
            </button>
          </div>
        </form>
      </dialog>
    </section>
  )
}
