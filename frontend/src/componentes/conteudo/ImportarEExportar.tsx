import { useRef, useState } from 'react'
import { conteudos } from '../../api/fly'
import type { Importacao, TipoDeConteudo } from '../../api/tipos'
import { baixarJson } from '../../util/arquivo'
import { useAcao } from '../../util/usarDados'
import { Erro } from '../Erro'
import estilo from './FormularioDeConteudo.module.css'
import lista from './ListaDeConteudo.module.css'

type Props = {
  tipo: TipoDeConteudo
  /** "talento", "raça". */
  singular: string
  /** Para a lista carregar de novo. */
  aoImportar: () => void
}

function resultado({ criados, jaTinha }: Importacao) {
  const frases = []
  if (criados.length) frases.push(`${criados.length === 1 ? 'Entrou' : `Entraram ${criados.length}`}: ${criados.map((c) => c.nome).join(', ')}.`)
  if (jaTinha.length) frases.push(`Já estava na sua lista e ficou como era: ${jaTinha.join(', ')}.`)
  return frases.join(' ')
}

/** Embaixo de cada lista: levar o que é meu para um arquivo e trazer de volta. */
export function ImportarEExportar({ tipo, singular, aoImportar }: Props) {
  const acao = useAcao()
  const [recado, setRecado] = useState('')
  const arquivo = useRef<HTMLInputElement>(null)

  async function importar(escolhido: File | undefined) {
    if (!escolhido) return
    setRecado('')
    const feito = await acao.executar(async () => conteudos.importar(tipo, await escolhido.text()))
    if (feito) {
      setRecado(resultado(feito))
      aoImportar()
    }
  }

  async function exportar() {
    setRecado('')
    const meus = await acao.executar(() => conteudos.exportar(tipo))
    if (!meus) return
    if (meus.conteudos.length === 0) setRecado('Você ainda não criou nada nesta lista.')
    else baixarJson(`flyrpg ${singular}`, meus)
  }

  async function baixarModelo() {
    setRecado('')
    const modelo = await acao.executar(() => conteudos.modelo(tipo))
    if (modelo) baixarJson(`modelo ${singular}`, modelo)
  }

  return (
    <details className={estilo.mais}>
      <summary>Importar e exportar</summary>
      <p>O arquivo é um JSON. Comece pelo modelo: troque os exemplos pelos seus e importe.</p>
      <div className={lista.acoes}>
        <button type="button" className="ds-botao ds-botao--pequeno" disabled={acao.ocupado} onClick={() => arquivo.current?.click()}>
          Importar arquivo
        </button>
        <button type="button" className="ds-botao ds-botao--contorno ds-botao--pequeno" disabled={acao.ocupado} onClick={() => void baixarModelo()}>
          Baixar modelo
        </button>
        <button type="button" className="ds-botao ds-botao--contorno ds-botao--pequeno" disabled={acao.ocupado} onClick={() => void exportar()}>
          Exportar os meus
        </button>
      </div>
      <input
        ref={arquivo}
        type="file"
        hidden
        accept=".json,application/json"
        aria-label={`Arquivo de ${singular} para importar`}
        onChange={(e) => {
          const escolhido = e.target.files?.[0]
          void importar(escolhido).finally(() => {
            // Para dar para escolher o mesmo arquivo depois de arrumar
            if (arquivo.current) arquivo.current.value = ''
          })
        }}
      />
      {acao.erro && <p>Nada entrou. Arrume o arquivo e importe de novo:</p>}
      <Erro erro={acao.erro} />
      <p role="status">{recado}</p>
    </details>
  )
}
