import type { CatalogoDoOp, TrilhaDoAgente } from '../../../api/op'
import { daLista, emLista } from '../../../componentes/conteudo/campos'
import estilo from '../../../componentes/conteudo/FormularioDeConteudo.module.css'
import { EditorDeEfeitosDoOp } from './EditorDeEfeitosDoOp'

type Habilidade = TrilhaDoAgente['habilidades'][number]
const NEX = [10, 40, 65, 99]

/** Os quatro degraus da trilha. Os que ficarem sem nome não existem. */
export function EditorDeTrilha({ valor, aoMudar, catalogo }: { valor: string; aoMudar: (valor: string) => void; catalogo: CatalogoDoOp }) {
  const lista = daLista<Habilidade>(valor)

  function mudar(nex: number, novo: Partial<Habilidade>) {
    const antes = lista.find((h) => h.nex === nex) ?? { nex, nome: '', custo: null, descricao: '', efeitos: [] }
    aoMudar(emLista([...lista.filter((h) => h.nex !== nex), { ...antes, ...novo }].sort((a, b) => a.nex - b.nex)))
  }

  return (
    <div role="group" aria-label="Habilidades da trilha" className={estilo.editor}>
      {NEX.map((nex) => {
        const h = lista.find((x) => x.nex === nex)
        return (
          <fieldset key={nex} className={estilo.parte}>
            <legend>NEX {nex}%</legend>
            <div className={estilo.linha}>
              <label className="ds-campo">
                <span>Nome da habilidade</span>
                <input
                  value={h?.nome ?? ''} maxLength={80} autoComplete="off" required={!!h || (nex === 10 && lista.length === 0)}
                  onChange={(e) => mudar(nex, { nome: e.target.value })}
                />
              </label>
              <label className="ds-campo">
                <span>Custo (opcional)</span>
                <input value={h?.custo ?? ''} maxLength={60} autoComplete="off" placeholder="2 PE" disabled={!h} onChange={(e) => mudar(nex, { custo: e.target.value || null })} />
              </label>
            </div>
            {h && (
              <>
                <label className="ds-campo">
                  <span>O que faz</span>
                  <textarea rows={2} value={h.descricao} maxLength={10000} onChange={(e) => mudar(nex, { descricao: e.target.value })} />
                </label>
                <EditorDeEfeitosDoOp efeitos={h.efeitos} aoMudar={(efeitos) => mudar(nex, { efeitos })} catalogo={catalogo} />
                <div>
                  <button type="button" className="ds-botao ds-botao--contorno ds-botao--pequeno" onClick={() => aoMudar(emLista(lista.filter((x) => x.nex !== nex)))}>
                    Tirar a de {nex}%
                  </button>
                </div>
              </>
            )}
          </fieldset>
        )
      })}
    </div>
  )
}
