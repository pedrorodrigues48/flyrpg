import { useEffect, useRef, useState } from 'react'
import { retrato as api } from '../../api/fly'
import type { Sistema } from '../../api/tipos'
import { Emblema } from '../../componentes/Emblema'
import { IconeDaClasse } from '../../componentes/icones/Icones'
import { useSalvamento } from './contextoDoSalvamento'
import estilo from './Retrato.module.css'

/** Lado do retrato guardado: a foto é cortada em quadrado e reduzida antes de subir. */
const LADO = 384

type Props = { id: number; sistema: Sistema; nome: string; classe: { codigo: string; nome: string } }

/**
 * O retrato do personagem. Sem retrato, mostra o emblema.
 * Clicar escolhe uma imagem do computador ou do celular; ela sobe já reduzida.
 */
export function Retrato({ id, sistema, nome, classe }: Props) {
  const { salvar } = useSalvamento()
  const [url, setUrl] = useState<string | null>(null)
  const seletor = useRef<HTMLInputElement>(null)

  useEffect(() => {
    let ativo = true
    let criada: string | null = null
    api
      .ver(id)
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
  }, [id])

  async function escolher(arquivo: File | undefined) {
    if (!arquivo) return
    const reduzida = await reduzir(arquivo).catch(() => null)
    if (!reduzida) {
      await salvar(() => Promise.reject(new Error('Não deu para ler essa imagem. Use PNG, JPEG ou WebP.')))
      return
    }
    const ok = await salvar(async () => {
      await api.trocar(id, reduzida)
      return true
    })
    if (ok) setUrl((antiga) => {
      if (antiga) URL.revokeObjectURL(antiga)
      return URL.createObjectURL(reduzida)
    })
  }

  async function tirar() {
    const ok = await salvar(async () => {
      await api.tirar(id)
      return true
    })
    if (ok) setUrl((antiga) => {
      if (antiga) URL.revokeObjectURL(antiga)
      return null
    })
  }

  return (
    <div className={estilo.retrato}>
      <button type="button" className={estilo.moldura} onClick={() => seletor.current?.click()}>
        <Emblema sistema={sistema} id={id} papel={classe.codigo} nome={nome} retrato={url} />
        <span className="so-leitor">{url ? 'Trocar o retrato' : 'Pôr um retrato'}</span>
      </button>
      {/* O emblema já diz a classe; a foto, não */}
      {url && (
        <span className={estilo.selo} title={classe.nome}>
          <IconeDaClasse classe={classe.codigo} titulo={classe.nome} />
        </span>
      )}
      {url && (
        <button type="button" className={estilo.tirar} onClick={() => void tirar()}>
          Tirar retrato
        </button>
      )}
      <input
        ref={seletor}
        type="file"
        accept="image/png,image/jpeg,image/webp"
        hidden
        onChange={(e) => {
          void escolher(e.target.files?.[0])
          e.target.value = ''
        }}
      />
    </div>
  )
}

/** Corta a imagem num quadrado do centro e reduz para LADO px, em WebP (ou JPEG, se o navegador não fizer WebP). */
async function reduzir(arquivo: File): Promise<Blob> {
  const bitmap = await createImageBitmap(arquivo)
  const corte = Math.min(bitmap.width, bitmap.height)
  const lado = Math.min(LADO, corte)
  const tela = document.createElement('canvas')
  tela.width = lado
  tela.height = lado
  const desenho = tela.getContext('2d')
  if (!desenho) throw new Error('sem canvas')
  desenho.drawImage(bitmap, (bitmap.width - corte) / 2, (bitmap.height - corte) / 2, corte, corte, 0, 0, lado, lado)
  bitmap.close()
  const emTipo = (tipo: string) =>
    new Promise<Blob | null>((resolver) => tela.toBlob(resolver, tipo, 0.85))
  const webp = await emTipo('image/webp')
  if (webp && webp.type === 'image/webp') return webp
  const jpeg = await emTipo('image/jpeg')
  if (!jpeg) throw new Error('não reduziu')
  return jpeg
}
