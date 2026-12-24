import type { Efeito, TipoDeEfeito } from '../../api/tipos'
import estilo from './FormularioDeConteudo.module.css'

/** Por enquanto, os efeitos que só têm um número. */
const NOMES: Partial<Record<TipoDeEfeito, string>> = { ATAQUE: 'Bônus de ataque', DANO: 'Bônus de dano' }

type Props = { tipos: TipoDeEfeito[]; efeitos: Efeito[]; aoMudar: (efeitos: Efeito[]) => void }

/** Os efeitos vêm de uma lista fechada: é o que deixa a ficha somar sozinha. */
export function EditorDeEfeitos({ tipos, efeitos, aoMudar }: Props) {
  const trocar = (i: number, novo: Partial<Efeito>) => aoMudar(efeitos.map((e, j) => (i === j ? { ...e, ...novo } : e)))

  return (
    <div role="group" aria-label="Efeitos">
      {efeitos.map((efeito, i) =>
        // Um efeito que este formulário não edita continua guardado, sem aparecer
        tipos.includes(efeito.tipo) ? (
          <div key={i} className={estilo.efeito}>
            <label className="ds-campo">
              <span>Efeito</span>
              <select value={efeito.tipo} onChange={(e) => trocar(i, { tipo: e.target.value as TipoDeEfeito })}>
                {tipos.map((t) => (
                  <option key={t} value={t}>
                    {NOMES[t]}
                  </option>
                ))}
              </select>
            </label>
            <label className="ds-campo">
              <span>Valor</span>
              <input
                type="number"
                min={-10}
                max={10}
                required
                value={efeito.valor || ''}
                onChange={(e) => trocar(i, { valor: Number(e.target.value) })}
              />
            </label>
            <button type="button" className="ds-botao ds-botao--contorno" onClick={() => aoMudar(efeitos.filter((_, j) => j !== i))}>
              Tirar
            </button>
          </div>
        ) : null,
      )}
      <button
        type="button"
        className="ds-botao ds-botao--contorno ds-botao--pequeno"
        onClick={() => aoMudar([...efeitos, { tipo: tipos[0]!, alvo: null, valor: 1 }])}
      >
        Somar um efeito
      </button>
    </div>
  )
}
