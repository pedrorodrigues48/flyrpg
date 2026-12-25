import { useEffect, useState } from 'react'
import { handouts } from '../../api/fly'
import type { Handout } from '../../api/tipos'
import estilo from './HandoutsDaMesa.module.css'

/** A imagem e o texto de um handout. */
export function ConteudoDoHandout({ campanhaId, handout }: { campanhaId: number; handout: Handout }) {
  return (
    <>
      {handout.temImagem && <ImagemDoHandout campanhaId={campanhaId} handout={handout} />}
      {handout.texto && <p className={estilo.corpo}>{handout.texto}</p>}
    </>
  )
}

function ImagemDoHandout({ campanhaId, handout }: { campanhaId: number; handout: Handout }) {
  const [url, setUrl] = useState<string | null>(null)
  useEffect(() => {
    let ativo = true
    let criada: string | null = null
    handouts
      .imagem(campanhaId, handout.id)
      .then((imagem) => {
        if (!ativo || !imagem) return
        criada = URL.createObjectURL(imagem)
        setUrl(criada)
      })
      .catch(() => undefined)
    return () => {
      ativo = false
      if (criada) URL.revokeObjectURL(criada)
    }
  }, [campanhaId, handout.id])
  return url ? <img className={estilo.imagem} src={url} alt={handout.titulo} /> : null
}
