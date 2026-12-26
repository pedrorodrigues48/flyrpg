import { useEffect, useState, type RefObject } from 'react'
import type { Rolagem } from '../api/tipos'

/** Quanto tempo o resultado fica boiando no pé da tela quando a bandeja está fora de vista. */
const SEGUNDOS_BOIANDO = 6

/** A rolagem que precisa boiar agora, se houver, e a que já estava na bandeja quando a tela abriu (essa não boia). */
export function useBoiando(ultima: Rolagem | null, resultado: RefObject<HTMLElement | null>) {
  const resultadoVisivel = useVisivel(resultado)
  const [noComeco] = useState(ultima?.id ?? null)
  const [jaVista, setJaVista] = useState(noComeco)

  useEffect(() => {
    if (!ultima) return
    const tempo = setTimeout(() => setJaVista(ultima.id), SEGUNDOS_BOIANDO * 1000)
    return () => clearTimeout(tempo)
  }, [ultima])

  return { boiando: ultima && ultima.id !== jaVista && !resultadoVisivel ? ultima : null, noComeco }
}

/** Diz se o elemento está na tela. Sem IntersectionObserver (nos testes), conta como visível. */
function useVisivel(ref: RefObject<HTMLElement | null>): boolean {
  const [visivel, setVisivel] = useState(true)
  useEffect(() => {
    const elemento = ref.current
    if (!elemento || typeof IntersectionObserver === 'undefined') return
    const observador = new IntersectionObserver(([entrada]) => setVisivel(entrada?.isIntersecting ?? true), {
      threshold: 0.5,
    })
    observador.observe(elemento)
    return () => observador.disconnect()
  }, [ref])
  return visivel
}
