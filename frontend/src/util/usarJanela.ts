import { useSyncExternalStore } from 'react'

function useJanela(consulta: string): boolean {
  const janela = () => (typeof window.matchMedia === 'function' ? window.matchMedia(consulta) : undefined)
  return useSyncExternalStore(
    (avisar) => {
      const lista = janela()
      lista?.addEventListener('change', avisar)
      return () => lista?.removeEventListener('change', avisar)
    },
    () => janela()?.matches ?? false,
  )
}

/** Se cabe um painel ao lado do conteúdo. */
export const useCabeAoLado = () => useJanela('(min-width: 1000px)')

/** Se a tela é estreita como a de um celular. */
export const useCelular = () => useJanela('(max-width: 600px)')
