import type { Efeito, TipoDeEfeito } from '../../api/tipos'
import { EFEITOS, efeitoNovo } from './efeitos'
import estilo from './FormularioDeConteudo.module.css'

const METROS_POR_PE = 0.3
const naTela = (valor: number | null, emPes?: boolean) => (valor ? Number((valor * (emPes ? METROS_POR_PE : 1)).toFixed(1)) : '')

type Props = { tipos: TipoDeEfeito[]; efeitos: Efeito[]; aoMudar: (efeitos: Efeito[]) => void }

/** Os efeitos vêm de uma lista fechada: é o que deixa a ficha somar sozinha. */
export function EditorDeEfeitos({ tipos, efeitos, aoMudar }: Props) {
  const trocar = (i: number, novo: Partial<Efeito>) => aoMudar(efeitos.map((e, j) => (i === j ? { ...e, ...novo } : e)))

  return (
    <div role="group" aria-label="Efeitos">
      {efeitos.map((efeito, i) => {
        // Um efeito que este formulário não edita continua guardado, sem aparecer
        if (!tipos.includes(efeito.tipo)) return null
        const { alvos, semAlvo, valor } = EFEITOS[efeito.tipo]!
        return (
          <div key={i} className={estilo.efeito}>
            <label className="ds-campo">
              <span>Efeito</span>
              <select value={efeito.tipo} onChange={(e) => trocar(i, efeitoNovo(e.target.value as TipoDeEfeito))}>
                {tipos.map((t) => (
                  <option key={t} value={t}>
                    {EFEITOS[t]!.nome}
                  </option>
                ))}
              </select>
            </label>
            {alvos && (
              <label className="ds-campo">
                <span>Em quê</span>
                <select value={efeito.alvo ?? ''} onChange={(e) => trocar(i, { alvo: e.target.value || null })}>
                  {semAlvo && <option value="">{semAlvo}</option>}
                  {alvos.map((a) => (
                    <option key={a.valor} value={a.valor}>
                      {a.nome}
                    </option>
                  ))}
                </select>
              </label>
            )}
            {valor && (
              <label className="ds-campo">
                <span>Valor</span>
                <input
                  type="number"
                  min={valor.min}
                  max={valor.max}
                  step={valor.emPes ? 'any' : 1}
                  required
                  value={naTela(efeito.valor, valor.emPes)}
                  onChange={(e) => trocar(i, { valor: Math.round(Number(e.target.value) / (valor.emPes ? METROS_POR_PE : 1)) })}
                />
              </label>
            )}
            <button type="button" className="ds-botao ds-botao--contorno" onClick={() => aoMudar(efeitos.filter((_, j) => j !== i))}>
              Tirar
            </button>
          </div>
        )
      })}
      <button
        type="button"
        className="ds-botao ds-botao--contorno ds-botao--pequeno"
        onClick={() => aoMudar([...efeitos, efeitoNovo(tipos[0]!)])}
      >
        Somar um efeito
      </button>
    </div>
  )
}
