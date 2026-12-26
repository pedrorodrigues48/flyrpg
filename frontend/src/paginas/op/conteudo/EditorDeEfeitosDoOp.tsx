import type { CatalogoDoOp, EfeitoDoOp } from '../../../api/op'
import estilo from '../../../componentes/conteudo/FormularioDeConteudo.module.css'

const NOVO: EfeitoDoOp = { tipo: 'PV', valor: 1, cada: null, alvo: null }

type Props = { efeitos: EfeitoDoOp[]; aoMudar: (efeitos: EfeitoDoOp[]) => void; catalogo: CatalogoDoOp }

/** O que muda sozinho na ficha. Vem de uma lista fechada: é o que deixa a API somar. */
export function EditorDeEfeitosDoOp({ efeitos, aoMudar, catalogo }: Props) {
  const trocar = (i: number, novo: Partial<EfeitoDoOp>) => aoMudar(efeitos.map((e, j) => (i === j ? { ...e, ...novo } : e)))
  const alvos = (tipo: string) => (tipo === 'PERICIA' ? catalogo.pericias : tipo === 'PROFICIENCIA' ? catalogo.proficiencias : null)

  return (
    <div role="group" aria-label="O que muda na ficha">
      <span className={estilo.rotulo}>O que muda na ficha</span>
      {efeitos.map((e, i) => (
        <div key={i} className={estilo.efeito}>
          <label className="ds-campo">
            <span>Efeito</span>
            <select value={e.tipo} onChange={(x) => trocar(i, { tipo: x.target.value, alvo: alvos(x.target.value)?.[0]?.codigo ?? null })}>
              {catalogo.efeitos.map((t) => (
                <option key={t.codigo} value={t.codigo}>
                  {t.nome}
                </option>
              ))}
            </select>
          </label>
          {alvos(e.tipo) && (
            <label className="ds-campo">
              <span>Em quê</span>
              <select value={e.alvo ?? ''} onChange={(x) => trocar(i, { alvo: x.target.value })}>
                {alvos(e.tipo)!.map((a) => (
                  <option key={a.codigo} value={a.codigo}>
                    {a.nome}
                  </option>
                ))}
              </select>
            </label>
          )}
          {e.tipo !== 'PROFICIENCIA' && (
            <>
              <label className="ds-campo">
                <span>Quanto</span>
                <input type="number" min={-50} max={50} required value={e.valor} onChange={(x) => trocar(i, { valor: Number(x.target.value) })} />
              </label>
              <label className="ds-campo">
                <span>Quantas vezes</span>
                <select value={e.cada ?? ''} onChange={(x) => trocar(i, { cada: x.target.value || null })}>
                  <option value="">Uma só</option>
                  <option value="POR_NEX">A cada NEX</option>
                  <option value="POR_NEX_IMPAR">Em 5%, 15%, 25%...</option>
                </select>
              </label>
            </>
          )}
          <button type="button" className="ds-botao ds-botao--contorno" onClick={() => aoMudar(efeitos.filter((_, j) => j !== i))}>
            Tirar
          </button>
        </div>
      ))}
      <div>
        <button type="button" className="ds-botao ds-botao--contorno ds-botao--pequeno" onClick={() => aoMudar([...efeitos, NOVO])}>
          Somar um efeito
        </button>
      </div>
    </div>
  )
}
