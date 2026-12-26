import type { Defesa, QuandoDefende, TipoDeDano, TipoDeDefesa } from '../../api/tipos'
import { TIPOS_DE_DANO } from '../../util/formato'
import { daLista, emLista, opcoesDe } from './campos'
import { DEFESAS, QUANDO_DEFENDE } from './monstros'
import estilo from './FormularioDeConteudo.module.css'

/** Contra que danos o monstro se defende: é o que o rastreador usa para fazer a conta do golpe. */
export function EditorDeDefesas({ valor, aoMudar }: { valor: string; aoMudar: (valor: string) => void }) {
  const defesas = daLista<Defesa>(valor)
  const trocar = (i: number, novo: Partial<Defesa>) => aoMudar(emLista(defesas.map((d, j) => (i === j ? { ...d, ...novo } : d))))

  return (
    <div role="group" aria-label="Resistências, imunidades e vulnerabilidades" className={estilo.editor}>
      {defesas.map((d, i) => (
        <fieldset key={i} className={estilo.parte}>
          <legend className="so-leitor">Defesa {i + 1}</legend>
          <div className={estilo.linha}>
            <label className="ds-campo">
              <span>Defesa</span>
              <select value={d.tipo} onChange={(e) => trocar(i, { tipo: e.target.value as TipoDeDefesa })}>
                {opcoesDe(DEFESAS).map((o) => <option key={o.valor} value={o.valor}>{o.nome}</option>)}
              </select>
            </label>
            <label className="ds-campo">
              <span>Quando vale</span>
              <select value={d.quando} onChange={(e) => trocar(i, { quando: e.target.value as QuandoDefende })}>
                {opcoesDe(QUANDO_DEFENDE).map((o) => <option key={o.valor} value={o.valor}>{o.nome}</option>)}
              </select>
            </label>
          </div>
          <fieldset className={estilo.marcas}>
            <legend>Contra que danos</legend>
            {opcoesDe(TIPOS_DE_DANO).map((o) => {
              const dano = o.valor as TipoDeDano
              return (
                <label key={dano}>
                  <input
                    type="checkbox"
                    checked={d.danos.includes(dano)}
                    // A última não sai: defesa contra nada não existe. Para isso há o "Tirar"
                    disabled={d.danos.length === 1 && d.danos.includes(dano)}
                    onChange={(e) => trocar(i, { danos: e.target.checked ? [...d.danos, dano] : d.danos.filter((x) => x !== dano) })}
                  />
                  {o.nome}
                </label>
              )
            })}
          </fieldset>
          <div>
            <button
              type="button"
              className="ds-botao ds-botao--contorno ds-botao--pequeno"
              onClick={() => aoMudar(emLista(defesas.filter((_, j) => j !== i)))}
            >
              Tirar defesa
            </button>
          </div>
        </fieldset>
      ))}
      <button
        type="button"
        className="ds-botao ds-botao--contorno ds-botao--pequeno"
        onClick={() => aoMudar(emLista([...defesas, { tipo: 'RESISTENTE', danos: ['FOGO'], quando: 'SEMPRE' } satisfies Defesa]))}
      >
        Somar uma defesa
      </button>
    </div>
  )
}
