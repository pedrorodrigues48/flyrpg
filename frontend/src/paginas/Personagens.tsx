import { useState } from 'react'
import { Link, useNavigate } from 'react-router'
import { personagens } from '../api/fly'
import type { PersonagemImportado } from '../api/tipos'
import { BotaoDeArquivo } from '../componentes/BotaoDeArquivo'
import { Carregando } from '../componentes/Carregando'
import { Erro } from '../componentes/Erro'
import { classesENivel } from '../util/formato'
import { useAcao, useCarregar } from '../util/usarDados'
import estilo from './Personagens.module.css'

export function Personagens() {
  const lista = useCarregar(personagens.listar, 'personagens')
  const importacao = useAcao()
  const navegar = useNavigate()
  const [importado, setImportado] = useState<PersonagemImportado | null>(null)

  async function importar(texto: string) {
    setImportado(null)
    const feito = await importacao.executar(() => personagens.importar(texto))
    if (!feito) return
    if (feito.avisos.length || feito.conteudosNovos.length) {
      setImportado(feito)
      lista.recarregar()
    } else navegar(`/personagens/${feito.personagem.id}`)
  }

  const botaoDeImportar = (
    <BotaoDeArquivo
      className="ds-botao ds-botao--contorno"
      rotulo="Arquivo de personagem para importar"
      desabilitado={importacao.ocupado}
      aoEscolher={importar}
    >
      Importar arquivo
    </BotaoDeArquivo>
  )

  return (
    <div className={estilo.pagina}>
      <div className={estilo.cabecalho}>
        <h1>Seus personagens</h1>
        <div className={estilo.acoes}>
          <Link to="/personagens/novo" className="ds-botao">
            Criar personagem
          </Link>
          <Link to="/personagens/prontos" className="ds-botao ds-botao--contorno">
            Usar um pronto
          </Link>
          {botaoDeImportar}
        </div>
      </div>

      {importacao.erro && <p>Nada entrou. Arrume o arquivo e importe de novo:</p>}
      <Erro erro={importacao.erro} />
      {importado && (
        <div className={estilo.importado} role="status">
          <p>
            <Link to={`/personagens/${importado.personagem.id}`}>{importado.personagem.nome}</Link> entrou.
            {importado.conteudosNovos.length > 0 && ` Vieram junto e agora são seus: ${importado.conteudosNovos.join(', ')}.`}
          </p>
          {importado.avisos.length > 0 && (
            <>
              <p>Confira na ficha:</p>
              <ul>
                {importado.avisos.map((a) => (
                  <li key={a}>{a}</li>
                ))}
              </ul>
            </>
          )}
        </div>
      )}

      <Erro erro={lista.erro} />
      {!lista.dados && lista.carregando && <Carregando />}

      {lista.dados?.length === 0 && (
        <div className={`folha ${estilo.vazio}`}>
          <h2>Nenhum personagem ainda</h2>
          <p>
            Com pressa? Um personagem pronto já vem com equipamento, perícias e magias escolhidos. Para fazer o seu, escolha
            raça, classe e atributos: a ficha se calcula sozinha.
          </p>
          <div className={estilo.acoes}>
            <Link to="/personagens/prontos" className="ds-botao">
              Escolher um pronto
            </Link>
            <Link to="/personagens/novo" className="ds-botao ds-botao--contorno">
              Criar o primeiro personagem
            </Link>
          </div>
        </div>
      )}

      {lista.dados && lista.dados.length > 0 && (
        <ul className={estilo.lista}>
          {lista.dados.map((p) => (
            <li key={p.id}>
              <Link to={`/personagens/${p.id}`} className={estilo.linha}>
                <span className={estilo.nome}>{p.nome}</span>
                <span className={estilo.descricao}>
                  {p.raca.nome}, {classesENivel(p)}
                </span>
                <span className={estilo.pv} data-zerado={p.pvAtual === 0 || undefined}>
                  <span className="numero">{p.pvAtual}</span> PV
                </span>
              </Link>
            </li>
          ))}
        </ul>
      )}
    </div>
  )
}
