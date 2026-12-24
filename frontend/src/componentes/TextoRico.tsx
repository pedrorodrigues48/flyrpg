import type { ReactNode } from 'react'
import estilo from './TextoRico.module.css'

type Bloco = { tipo: 'paragrafo'; linhas: [string] } | { tipo: 'lista' | 'tabela'; linhas: string[] }

/** O texto do compêndio: uma linha por parágrafo, "- " em listas, "|" em tabelas e **negrito**. Nunca vira HTML solto. */
export function TextoRico({ texto }: { texto: string }) {
  return (
    <div className={estilo.texto}>
      {emBlocos(texto).map((bloco, i) => {
        if (bloco.tipo === 'lista') {
          return (
            <ul key={i}>
              {bloco.linhas.map((linha, j) => (
                <li key={j}>{comNegrito(linha.replace(/^\s*- /, ''))}</li>
              ))}
            </ul>
          )
        }
        return bloco.tipo === 'tabela' ? <Tabela key={i} linhas={bloco.linhas} /> : <p key={i}>{comNegrito(bloco.linhas[0]!)}</p>
      })}
    </div>
  )
}

function emBlocos(texto: string): Bloco[] {
  const blocos: Bloco[] = []
  for (const linha of texto.split('\n').filter((l) => l.trim() !== '')) {
    const tipo = /^\s*- /.test(linha) ? 'lista' : linha.trimStart().startsWith('|') ? 'tabela' : 'paragrafo'
    const ultimo = blocos.at(-1)
    if (tipo === 'paragrafo') blocos.push({ tipo, linhas: [linha] })
    else if (ultimo?.tipo === tipo) (ultimo.linhas as string[]).push(linha)
    else blocos.push({ tipo, linhas: [linha] })
  }
  return blocos
}

function Tabela({ linhas }: { linhas: string[] }) {
  const celulas = linhas
    .filter((l) => !/^[\s|:-]+$/.test(l))
    .map((l) => l.trim().replace(/^\||\|$/g, '').split('|').map((c) => c.trim()))
  const [cabecalho, ...corpo] = celulas
  return (
    <div className={estilo.tabela} tabIndex={0} role="group" aria-label="Tabela">
      <table>
        <thead>
          <tr>{cabecalho?.map((c, i) => <th key={i} scope="col">{comNegrito(c)}</th>)}</tr>
        </thead>
        <tbody>
          {corpo.map((linha, i) => (
            <tr key={i}>{linha.map((c, j) => <td key={j}>{comNegrito(c)}</td>)}</tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}

/** Os trechos ímpares do split são os que estavam entre asteriscos. */
function comNegrito(texto: string): ReactNode[] {
  return texto.split(/\*\*(.+?)\*\*/).map((parte, i) => (i % 2 ? <strong key={i}>{parte}</strong> : parte))
}
