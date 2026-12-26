import { useState } from 'react'
import { agentes, type AtaqueDoAgenteRolado, type AtributoDoOp } from '../../api/op'
import { useBandeja } from '../../dados/contexto'
import type { DoAgente } from './contexto'

/** Tudo o que se rola pela ficha. O servidor rola; o resultado vai para a bandeja. */
export function useRolagens({ agente, rolar, dadosAMais }: DoAgente) {
  const { registrar } = useBandeja()
  const [ultimoAtaque, setUltimoAtaque] = useState<(AtaqueDoAgenteRolado & { indice: number }) | null>(null)

  async function pericia(codigo: string, pe = 0) {
    const r = await rolar(() => agentes.rolarPericia(agente.id, codigo, { dadosAMais, pe }))
    if (r) registrar(r.rolagem)
  }

  async function atributo(codigo: AtributoDoOp) {
    const r = await rolar(() => agentes.rolarAtributo(agente.id, codigo, { dadosAMais }))
    if (r) registrar(r.rolagem)
  }

  async function atacar(indice: number, especialNoAtaque = 0, especialNoDano = 0) {
    const r = await rolar(() => agentes.atacar(agente.id, { ataque: indice, dadosAMais, especialNoAtaque, especialNoDano }))
    if (!r) return
    setUltimoAtaque({ ...r, indice })
    // O d20 por último, para ficar à vista na bandeja; o dano aparece ao lado do ataque
    registrar(r.dano)
    registrar(r.d20)
  }

  return { pericia, atributo, atacar, ultimoAtaque }
}
