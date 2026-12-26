import { useEffect, useRef, useState } from 'react'

/**
 * Busca uma imagem que a API só entrega para quem está logado (por isso não dá para usar o endereço direto no <img>).
 * Chave null: não há o que buscar.
 */
export function useImagem(buscar: () => Promise<Blob | null>, chave: string | null): string | null {
  const [url, setUrl] = useState<string | null>(null)
  const buscarAtual = useRef(buscar)
  useEffect(() => {
    buscarAtual.current = buscar
  })

  useEffect(() => {
    if (chave === null) return
    let ativo = true
    let criada: string | null = null
    buscarAtual.current().then(
      (imagem) => {
        if (!ativo || !imagem) return
        criada = URL.createObjectURL(imagem)
        setUrl(criada)
      },
      () => undefined, // sem a imagem, a tela mostra o emblema
    )
    return () => {
      ativo = false
      if (criada) URL.revokeObjectURL(criada)
      setUrl(null)
    }
  }, [chave])

  return url
}
