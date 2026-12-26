import { useState } from 'react'
import { agentes } from '../../api/op'
import type { DoAgente } from './contexto'
import { SubirDeNex } from './SubirDeNex'
import estilo from './CabecalhoDoAgente.module.css'

/** A etiqueta do NEX, com o próximo passo e o desfazer. */
export function NexDoAgente(props: DoAgente) {
  const { agente, mudar } = props
  const [subindo, setSubindo] = useState(false)
  const [desfazendo, setDesfazendo] = useState(false)
  return (
    <div className={estilo.nex}>
      <span className={estilo.etiqueta}>NEX {agente.ficha.nex}%</span>
      {agente.nexLiberadoAte && <p className={estilo.liberado}>O mestre liberou até {agente.nexLiberadoAte}%</p>}
      {agente.proximoNex && (
        <button type="button" className="ds-botao ds-botao--contorno ds-botao--pequeno" onClick={() => setSubindo(true)}>
          Subir para {agente.proximoNex.nex}%
        </button>
      )}
      {agente.podeDesfazer && !desfazendo && (
        <button type="button" className="botao-texto" onClick={() => setDesfazendo(true)}>
          Desfazer o último
        </button>
      )}
      {desfazendo && (
        <span className={estilo.confirma} role="group" aria-label="Desfazer o último NEX">
          <span>As escolhas desse passo somem.</span>
          <button
            type="button"
            className="ds-botao ds-botao--perigo ds-botao--pequeno"
            onClick={() => {
              setDesfazendo(false)
              void mudar(() => agentes.desfazerNex(agente.id))
            }}
          >
            Desfazer
          </button>
          <button type="button" className="ds-botao ds-botao--contorno ds-botao--pequeno" onClick={() => setDesfazendo(false)}>
            Deixar assim
          </button>
        </span>
      )}
      {subindo && <SubirDeNex {...props} fechar={() => setSubindo(false)} />}
    </div>
  )
}
