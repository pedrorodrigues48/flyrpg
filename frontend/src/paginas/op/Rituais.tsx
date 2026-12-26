import { useState } from 'react'
import { agentes, type FormaDoRitual, type RitualConjurado } from '../../api/op'
import { useBandeja } from '../../dados/contexto'
import { useDoAgente } from './contexto'
import { DetalheDoRitual } from './Detalhes'
import dossie from './Dossie.module.css'
import { ELEMENTOS, FORMAS } from './nomes'
import estilo from './Rituais.module.css'

const EM_ORDEM: FormaDoRitual[] = ['PADRAO', 'DISCENTE', 'VERDADEIRO']

export function Rituais() {
  const { agente, rolar } = useDoAgente()
  const { registrar } = useBandeja()
  const [feito, setFeito] = useState<(RitualConjurado & { codigo: string }) | null>(null)
  const porCirculo = [1, 2, 3, 4].map((c) => ({ circulo: c, rituais: agente.rituais.filter((r) => r.ritual.circulo === c) })).filter((g) => g.rituais.length > 0)

  async function conjurar(codigo: string, forma: FormaDoRitual) {
    const r = await rolar(() => agentes.conjurar(agente.id, codigo, forma))
    if (!r) return
    setFeito({ ...r, codigo })
    if (r.dano) registrar(r.dano)
    registrar(r.ocultismo)
  }

  if (porCirculo.length === 0) {
    return (
      <section className={`ds-folha ${dossie.folha}`}>
        <h2 className={dossie.titulo}>Rituais</h2>
        <p>Nenhum ritual ainda. O ocultista aprende um novo a cada passo de NEX.</p>
      </section>
    )
  }
  return (
    <div className={dossie.folhas}>
      {porCirculo.map(({ circulo, rituais }) => (
        <section key={circulo} className={`ds-folha ${dossie.folha}`} aria-label={`${circulo}º círculo`}>
          <h2 className={dossie.titulo}>{circulo}º círculo</h2>
          <ul className={estilo.lista}>
            {rituais.map(({ ritual, custos, dt }) => (
              <li key={ritual.codigo}>
                <details>
                  <summary>
                    <span className={estilo.nome}>{ritual.nome}</span>
                    <span className={estilo.resumo}>
                      {ELEMENTOS[ritual.elemento]}, {ritual.execucao.toLowerCase()}, alcance {ritual.alcance.toLowerCase()}
                      {ritual.resistencia && `, resistir DT ${dt}`}
                    </span>
                  </summary>
                  <div className={estilo.detalhe}>
                    <DetalheDoRitual ritual={ritual} />
                  </div>
                </details>
                <div className={estilo.formas} role="group" aria-label={`Conjurar ${ritual.nome}`}>
                  {EM_ORDEM.map((forma) => {
                    const pe = custos[forma]
                    if (pe === undefined) return null
                    return (
                      <button
                        key={forma} type="button" className={`ds-botao ds-botao--pequeno ${forma === 'PADRAO' ? '' : 'ds-botao--contorno'}`}
                        disabled={pe > agente.escolhas.recursos.pe} onClick={() => void conjurar(ritual.codigo, forma)}
                      >
                        {forma === 'PADRAO' ? 'Conjurar' : FORMAS[forma]}, {pe} PE
                      </button>
                    )
                  })}
                </div>
                {feito?.codigo === ritual.codigo && <Resultado feito={feito} />}
              </li>
            ))}
          </ul>
        </section>
      ))}
    </div>
  )
}

function Resultado({ feito }: { feito: RitualConjurado }) {
  return (
    <p className={estilo.resultado} role="status">
      Custou {feito.pe} PE. Ocultismo <strong>{feito.ocultismo.total}</strong> contra DT {feito.dt}:{' '}
      {feito.passou ? 'segurou o preço' : 'não segurou o preço'}
      {feito.sanidadePerdida > 0 ? `, perdeu ${feito.sanidadePerdida} de Sanidade.` : '.'}
      {feito.dano && (
        <>
          {' '}
          Dano <strong>{feito.dano.total}</strong> de {feito.tipoDeDano?.toLowerCase()}.
        </>
      )}
    </p>
  )
}
