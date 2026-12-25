import { useRef, useState, type ReactNode } from 'react'
import { mapa as api } from '../../api/fly'
import type { Mapa } from '../../api/tipos'
import { reduzirImagem } from '../../util/imagem'
import estilo from './MapaDaMesa.module.css'

const LADO_MAXIMO = 2048

type Props = { campanhaId: number; mapa: Mapa; ocupado: boolean; mudar: (chamada: () => Promise<unknown>) => Promise<unknown>; children?: ReactNode }

/** Marcas novas, a imagem, o tamanho da grade e a névoa. Só o mestre vê. */
export function PrepararMapa({ campanhaId, mapa, ocupado, mudar, children }: Props) {
  const seletor = useRef<HTMLInputElement>(null)
  const [colunas, setColunas] = useState(String(mapa.largura))
  const [linhas, setLinhas] = useState(String(mapa.altura))
  const comImagem = mapa.imagem !== null

  async function trocarImagem(arquivo: File | undefined) {
    if (!arquivo) return
    await mudar(async () => {
      await api.trocarImagem(campanhaId, await reduzirImagem(arquivo, LADO_MAXIMO, true))
      return api.ver(campanhaId)
    })
    if (seletor.current) seletor.current.value = ''
  }

  return (
    <details className={estilo.preparar}>
      <summary>Preparar o mapa</summary>
      <div className={estilo.painel}>
        {children}
        <label className="ds-campo">
          <span>Imagem de fundo (PNG, JPEG ou WebP)</span>
          <input
            ref={seletor}
            type="file"
            accept="image/png,image/jpeg,image/webp"
            disabled={ocupado}
            onChange={(e) => void trocarImagem(e.target.files?.[0])}
          />
        </label>
        <p className="ds-rotulo">A imagem entra toda escondida. Os jogadores só baixam o que você revelar.</p>
        {comImagem && (
          <button type="button" className="ds-botao ds-botao--contorno ds-botao--pequeno" disabled={ocupado} onClick={() => void mudar(() => api.tirarImagem(campanhaId))}>
            Tirar a imagem
          </button>
        )}

        <form
          className={estilo.formulario}
          onSubmit={(e) => {
            e.preventDefault()
            void mudar(() => api.mudarGrade(campanhaId, Number(colunas), comImagem ? undefined : Number(linhas)))
          }}
        >
          <label className="ds-campo">
            <span>Colunas</span>
            <input type="number" min={5} max={50} required value={colunas} onChange={(e) => setColunas(e.target.value)} />
          </label>
          {!comImagem && (
            <label className="ds-campo">
              <span>Linhas</span>
              <input type="number" min={5} max={50} required value={linhas} onChange={(e) => setLinhas(e.target.value)} />
            </label>
          )}
          <button className="ds-botao ds-botao--contorno" disabled={ocupado}>
            Mudar a grade
          </button>
        </form>
        <p className="ds-rotulo">
          {comImagem && 'As linhas saem da proporção da imagem. '}
          Mudar a grade esconde tudo de novo.
        </p>

        <label className={estilo.marcar}>
          <input type="checkbox" className="ds-marca" checked={mapa.nevoa} disabled={ocupado} onChange={(e) => void mudar(() => api.mudarNevoa(campanhaId, { ligada: e.target.checked }))} />
          Névoa ligada
        </label>
        {mapa.nevoa && (
          <div className={estilo.barra}>
            <button type="button" className="ds-botao ds-botao--contorno ds-botao--pequeno" disabled={ocupado} onClick={() => void mudar(() => api.mudarNevoa(campanhaId, { revelar: true }))}>
              Revelar tudo
            </button>
            <button type="button" className="ds-botao ds-botao--contorno ds-botao--pequeno" disabled={ocupado} onClick={() => void mudar(() => api.mudarNevoa(campanhaId, { revelar: false }))}>
              Esconder tudo
            </button>
          </div>
        )}
      </div>
    </details>
  )
}
