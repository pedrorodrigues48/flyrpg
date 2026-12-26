import { useSyncExternalStore } from 'react'

const CONSULTA = '(min-width: 1000px)'
const consulta = () => (typeof window.matchMedia === 'function' ? window.matchMedia(CONSULTA) : undefined)

/** Se cabe um painel ao lado do conteúdo. */
export function useCabeAoLado(): boolean {
  return useSyncExternalStore(
    (avisar) => {
      const janela = consulta()
      janela?.addEventListener('change', avisar)
      return () => janela?.removeEventListener('change', avisar)
    },
    () => consulta()?.matches ?? false,
  )
}
