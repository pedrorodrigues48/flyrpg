import { useState } from 'react'
import { NO_LIVRO } from './nomes'
import estilo from './TextoDaRegra.module.css'

/** A partir daqui, numa lista, o texto começa fechado em duas linhas. */
const LONGO = 180

type Props = {
  texto: string | null | undefined
  /** Não foi criado por ninguém: sem texto, a descrição está no livro. */
  doSistema: boolean
  /** Numa lista, o texto comprido abre com um toque. */
  recolher?: boolean
}

/** A descrição de um poder, item, ritual... com os parágrafos do livro. */
export function TextoDaRegra({ texto, doSistema, recolher }: Props) {
  const [inteiro, setInteiro] = useState(false)
  if (!texto) return doSistema ? <p className={estilo.noLivro}>{NO_LIVRO}</p> : null
  const longo = recolher && texto.length > LONGO
  return (
    <div className={estilo.caixa}>
      <p className={longo && !inteiro ? estilo.recolhido : estilo.texto}>{texto}</p>
      {longo && (
        <button type="button" className={estilo.botao} aria-expanded={inteiro} onClick={() => setInteiro((i) => !i)}>
          {inteiro ? 'Recolher' : 'Ler tudo'}
        </button>
      )}
    </div>
  )
}
