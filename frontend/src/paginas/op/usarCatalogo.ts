import { useEffect, useRef } from 'react'
import { agentes } from '../../api/op'
import { useCarregar } from '../../util/usarDados'

const ouvintes = new Set<() => void>()

/** Alguém criou, editou ou apagou conteúdo: toda tela aberta que mostra o catálogo busca de novo. */
export const catalogoMudou = () => ouvintes.forEach((avisar) => avisar())

export function useAoMudarCatalogo(fazer: () => void) {
  const atual = useRef(fazer)
  useEffect(() => {
    atual.current = fazer
  })
  useEffect(() => {
    const avisar = () => atual.current()
    ouvintes.add(avisar)
    return () => void ouvintes.delete(avisar)
  }, [])
}

export function useCatalogoDoOp() {
  const catalogo = useCarregar(agentes.catalogo, 'catalogo-do-op')
  useAoMudarCatalogo(catalogo.recarregar)
  return catalogo
}
