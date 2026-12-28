import { useState } from 'react'
import { ferramentas } from '../api/fly'
import { ferramentasDoOp } from '../api/mesaDoOp'
import type { Sistema } from '../api/tipos'
import { Carregando } from '../componentes/Carregando'
import { Erro } from '../componentes/Erro'
import { useAcao, useCarregar } from '../util/usarDados'
import { useCelular } from '../util/usarJanela'
import { MinhasTabelas } from './MinhasTabelas'
import estilo from './Ferramentas.module.css'

const DE_CADA_SISTEMA: Record<Sistema, { api: typeof ferramentas; exemplo: string }> = {
  DND_5E: { api: ferramentas, exemplo: 'nomes, tavernas ou ganchos de aventura' },
  OP: { api: ferramentasDoOp, exemplo: 'testemunhas, pistas ou casos para investigar' },
}

/** Ferramentas rápidas do mestre: geradores para improvisar e tabelas para consultar na mesa. */
export function Ferramentas({ sistema = 'DND_5E' }: { sistema?: Sistema }) {
  const { api, exemplo } = DE_CADA_SISTEMA[sistema]
  const geradores = useCarregar(api.geradores, `geradores-${sistema}`)
  const tabelas = useCarregar(api.tabelas, `tabelas-${sistema}`)
  const acao = useAcao()
  const celular = useCelular()
  const [resultados, setResultados] = useState<{ nome: string; linhas: string[] } | null>(null)

  const erro = geradores.erro ?? tabelas.erro
  if (erro) return <Erro erro={erro} />
  if (!geradores.dados || !tabelas.dados) return <Carregando />

  async function gerar(codigo: string, nome: string) {
    const linhas = await acao.executar(() => api.gerar(codigo))
    if (linhas) setResultados({ nome, linhas })
  }

  return (
    <div className={estilo.pagina}>
      <h1>Ferramentas do mestre</h1>

      <section className={`ds-folha ${estilo.folha}`} aria-labelledby="geradores">
        <h2 id="geradores" className="ds-titulo">
          Geradores
        </h2>
        <div className={estilo.botoes}>
          {geradores.dados.map((g) => (
            <button key={g.codigo} type="button" className="ds-botao ds-botao--contorno" disabled={acao.ocupado} onClick={() => void gerar(g.codigo, g.nome)}>
              {g.nome}
            </button>
          ))}
        </div>
        <Erro erro={acao.erro} />
        {resultados ? (
          <div role="status">
            <h3>{resultados.nome}: 5 ideias</h3>
            <ul className={estilo.resultados}>
              {resultados.linhas.map((linha, i) => (
                <li key={i}>{linha}</li>
              ))}
            </ul>
            <p className="ds-rotulo">Clique de novo no gerador para sortear outras.</p>
          </div>
        ) : (
          <p>Escolha um gerador para sortear {exemplo}.</p>
        )}
      </section>

      <MinhasTabelas />

      <section className={`ds-folha ${estilo.folha}`} aria-labelledby="tabelas">
        <h2 id="tabelas" className="ds-titulo">
          Tabelas de consulta
        </h2>
        {tabelas.dados.map((t) => (
          <div key={t.codigo} className={estilo.tabela}>
            <h3>{t.titulo}</h3>
            {t.nota && <p className="ds-rotulo">{t.nota}</p>}
            {celular && t.codigo === 'condicoes' ? (
              <Recolhidas linhas={t.linhas} />
            ) : (
              <div className={estilo.rolagem}>
                <table>
                  <thead>
                    <tr>
                      {t.colunas.map((c) => (
                        <th key={c} scope="col">
                          {c}
                        </th>
                      ))}
                    </tr>
                  </thead>
                  <tbody>
                    {t.linhas.map((linha) => (
                      <tr key={linha[0]}>
                        {linha.map((celula, i) => (i === 0 ? <th key={i} scope="row">{celula}</th> : <td key={i}>{celula}</td>))}
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        ))}
      </section>
    </div>
  )
}

/** No celular, um texto comprido por linha não cabe na tabela: fica só o nome, que abre com um toque. */
function Recolhidas({ linhas }: { linhas: string[][] }) {
  return (
    <div className={estilo.recolhidas}>
      {linhas.map(([nome, ...textos]) => (
        <details key={nome}>
          <summary>{nome}</summary>
          <p>{textos.join(' ')}</p>
        </details>
      ))}
    </div>
  )
}
