import { useRef, useState } from 'react'
import { personagens } from '../../api/fly'
import { Erro } from '../../componentes/Erro'
import { useNavigate } from '../../sistemas/navegacao'
import { useAcao } from '../../util/usarDados'
import estilo from './Ficha.module.css'
import secoes from './Secoes.module.css'

export function ApagarPersonagem({ id, nome, oQueSome }: { id: number; nome: string; oQueSome: string }) {
  const dialogo = useRef<HTMLDialogElement>(null)
  const navegar = useNavigate()
  const acao = useAcao()
  const [confirmacao, setConfirmacao] = useState('')

  async function apagar() {
    const ok = await acao.executar(async () => {
      await personagens.apagar(id)
      return true
    })
    if (ok) navegar('/', { replace: true })
  }

  return (
    <section className={estilo.rodape} aria-labelledby="titulo-apagar">
      <h2 id="titulo-apagar" className="so-leitor">
        Apagar
      </h2>
      <p className="ds-rotulo">Apagar tira {oQueSome}. Não dá para desfazer.</p>
      <button type="button" className="ds-botao ds-botao--perigo ds-botao--pequeno" onClick={() => dialogo.current?.showModal()}>
        Apagar {nome}
      </button>
      <dialog ref={dialogo} aria-labelledby="titulo-confirmar-apagar">
        <form method="dialog" className={secoes.secao} onSubmit={(e) => e.preventDefault()}>
          <h2 id="titulo-confirmar-apagar">Apagar {nome}?</h2>
          <label className="ds-campo">
            <span>Escreva o nome do personagem para confirmar</span>
            <input value={confirmacao} onChange={(e) => setConfirmacao(e.target.value)} autoComplete="off" />
          </label>
          <Erro erro={acao.erro} />
          <div className={secoes.acoes}>
            <button type="button" className="ds-botao ds-botao--contorno" onClick={() => dialogo.current?.close()}>
              Cancelar
            </button>
            <button
              type="button"
              className="ds-botao"
              disabled={confirmacao.trim() !== nome || acao.ocupado}
              onClick={() => void apagar()}
            >
              Apagar para sempre
            </button>
          </div>
        </form>
      </dialog>
    </section>
  )
}
