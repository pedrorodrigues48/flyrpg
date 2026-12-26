import { useState } from 'react'
import { inicio, retrato as apiDoRetrato } from '../../api/fly'
import { agentes, type Agente, type AgenteNaLista } from '../../api/op'
import type { Inicio } from '../../api/tipos'
import { BotaoDeArquivo } from '../../componentes/BotaoDeArquivo'
import { Carregando } from '../../componentes/Carregando'
import { Emblema } from '../../componentes/Emblema'
import { Erro } from '../../componentes/Erro'
import { Link, useNavigate } from '../../sistemas/navegacao'
import { useAcao, useCarregar } from '../../util/usarDados'
import { useImagem } from '../../util/usarImagem'
import { ContinuarJogando } from '../ContinuarJogando'
import estilo from './Agentes.module.css'

/** A primeira tela do OP: uma pasta para cada agente. */
export function Agentes() {
  const lista = useCarregar(agentes.listar, 'agentes')
  const resumo = useCarregar(() => inicio.ver('OP'), 'inicio-op')
  const importacao = useAcao()
  const navegar = useNavigate()
  const [importado, setImportado] = useState<{ agente: Agente; conteudos: string[]; avisos: string[] } | null>(null)

  async function importar(texto: string) {
    setImportado(null)
    const feito = await importacao.executar(() => agentes.importar(texto))
    if (!feito) return
    if (feito.avisos.length > 0 || feito.conteudos.length > 0) {
      setImportado(feito)
      lista.recarregar()
    } else navegar(`/personagens/${feito.agente.id}`)
  }

  return (
    <div className={estilo.pagina}>
      {resumo.dados?.continuar && <ContinuarJogando mesa={resumo.dados.continuar} />}
      <div className={estilo.cabecalho}>
        <h1>Seus agentes</h1>
        <div className={estilo.acoes}>
          <Link to="/personagens/novo" className="ds-botao">
            Criar agente
          </Link>
          <Link to="/personagens/prontos" className="ds-botao ds-botao--contorno">
            Usar um pronto
          </Link>
          <BotaoDeArquivo className="ds-botao ds-botao--contorno" rotulo="Arquivo de agente para importar" desabilitado={importacao.ocupado} aoEscolher={importar}>
            Importar arquivo
          </BotaoDeArquivo>
        </div>
      </div>

      {importacao.erro && <p>Nada entrou. Arrume o arquivo e importe de novo:</p>}
      <Erro erro={importacao.erro} />
      {importado && (
        <div className={`ds-folha ${estilo.aviso}`} role="status">
          <p>
            <Link to={`/personagens/${importado.agente.id}`}>{importado.agente.nome}</Link> entrou.
            {importado.conteudos.length > 0 && ` Vieram junto e agora são seus: ${importado.conteudos.join(', ')}.`}
            {importado.avisos.length > 0 && ' Confira na ficha:'}
          </p>
          {importado.avisos.length > 0 && (
            <ul>
              {importado.avisos.map((a) => (
                <li key={a}>{a}</li>
              ))}
            </ul>
          )}
        </div>
      )}
      <Erro erro={lista.erro} />
      {!lista.dados && lista.carregando && <Carregando />}

      {lista.dados?.length === 0 && (
        <div className={estilo.pasta}>
          <span className={estilo.aba}>Caso novo</span>
          <div className={`ds-folha ${estilo.vazio}`}>
            <h2>Nenhum agente ainda</h2>
            <p>Um agente pronto já vem com perícias e equipamento. Para fazer o seu, comece por uma frase: a ficha se calcula sozinha.</p>
            <div className={estilo.acoes}>
              <Link to="/personagens/prontos" className="ds-botao">
                Escolher um pronto
              </Link>
              <Link to="/personagens/novo" className="ds-botao ds-botao--contorno">
                Criar o primeiro agente
              </Link>
            </div>
          </div>
        </div>
      )}
      {lista.dados && lista.dados.length > 0 && (
        <ul className={estilo.pastas}>
          {lista.dados.map((a) => (
            <li key={a.id}>
              <PastaDoAgente agente={a} cartao={resumo.dados?.personagens.find((p) => p.personagemId === a.id)} />
            </li>
          ))}
        </ul>
      )}
    </div>
  )
}

type PropsDaPasta = { agente: AgenteNaLista; cartao?: Inicio['personagens'][number] }

/** Sem conexão o resumo não vem: a pasta mostra só o que está guardado com a lista. */
function PastaDoAgente({ agente: a, cartao }: PropsDaPasta) {
  const retrato = useImagem(() => apiDoRetrato.ver(a.id), cartao?.temRetrato ? `retrato-${a.id}` : null)
  return (
    <Link to={`/personagens/${a.id}`} className={estilo.pasta}>
      <span className={estilo.aba}>NEX {a.nex}%</span>
      <span className={`ds-folha ${estilo.folha}`}>
        <Emblema sistema="OP" id={a.id} papel={a.classe} nome={a.nome} retrato={retrato} className={estilo.foto} />
        <span className={estilo.quem}>
          <strong className={estilo.nome}>{a.nome}</strong>
          <span>{[a.nomeDaClasse, a.origem].filter(Boolean).join(', ')}</span>
          {cartao && <span className={estilo.fraco}>{cartao.campanhas.map((c) => c.nome).join(', ') || 'Sem campanha'}</span>}
        </span>
        {a.conceito && <span className={estilo.inteira}>{a.conceito}</span>}
      </span>
    </Link>
  )
}
