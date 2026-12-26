import { useEffect, useEffectEvent } from 'react'
import { MUDOU_ALGO } from '../../api/cliente'
import { ataques, caracteristicas, diario, estado, inventario, magias, nivel, personagens, retrato, saberes } from '../../api/fly'

/** Espera a pessoa parar de mexer: vários cliques seguidos no PV viram uma busca só. */
const ESPERA_MS = 3000

/** Busca as partes da ficha que ainda não foram abertas. Só de buscar, o cliente da API guarda cada uma. */
async function guardarODnd5e(id: number) {
  const listaDeMagias = magias.ver(id).then((primeira) => {
    const outras = primeira.classes.filter((c) => c.codigo !== primeira.classe)
    return Promise.all(outras.map((c) => magias.ver(id, c.codigo)))
  })
  await Promise.allSettled([
    listaDeMagias, personagens.ficha(id), estado.ver(id), caracteristicas.ver(id), saberes.ver(id), nivel.ver(id),
    ataques.ver(id), inventario.ver(id, 'KG', false), diario.listar(id), retrato.ver(id), personagens.listar(),
  ])
}

/** Mantém no aparelho uma cópia da ficha inteira, para abrir sem internet. */
export function useFichaGuardada(id: number, guardarTudo: (id: number) => Promise<unknown> = guardarODnd5e) {
  const guardar = useEffectEvent(() => void guardarTudo(id))
  useEffect(() => {
    // Só no app publicado: no modo de desenvolvimento as telas nem abrem sem internet
    if (!('serviceWorker' in navigator) || !navigator.serviceWorker.controller) return
    let espera: ReturnType<typeof setTimeout>
    function agendar() {
      clearTimeout(espera)
      espera = setTimeout(guardar, ESPERA_MS)
    }
    agendar()
    window.addEventListener(MUDOU_ALGO, agendar)
    return () => {
      clearTimeout(espera)
      window.removeEventListener(MUDOU_ALGO, agendar)
    }
  }, [id])
}
