import { useLayoutEffect, type ReactNode } from 'react'
import { useParams } from 'react-router'
import { agentes } from '../../api/op'
import { BotaoDeModo } from '../../componentes/BotaoDeModo'
import { Carregando } from '../../componentes/Carregando'
import { Link } from '../../sistemas/navegacao'
import { useNomeDoSistema, useNomesEmDia } from '../../sistemas/nomes'
import { SeloDaLicenca } from '../../sistemas/op/SeloDaLicenca'
import { useCarregar } from '../../util/usarDados'
import estilo from '../personagem/FichaDeImpressao.module.css'
import proprio from './AgenteParaImprimir.module.css'
import { ATRIBUTOS_DO_OP, armaEscrita, ehDoSistema, ELEMENTOS, emMetros, espacos, NO_LIVRO, testeEscrito, TREINOS } from './nomes'
import { OuDeOutroSistema } from '../../sistemas/OuDeOutroSistema'

/** A ficha em folhas A4. Quem faz o PDF é o próprio navegador, na janela de imprimir. */
export function AgenteParaImprimir() {
  const id = Number(useParams().id)
  const { dados, erro } = useCarregar(() => Promise.all([agentes.ver(id), agentes.catalogo()]), `impressao-op-${id}`)
  const nome = dados?.[0].nome
  useNomesEmDia()
  const nomeDoSistema = useNomeDoSistema('OP')

  // O navegador usa o título da página como nome do arquivo
  useLayoutEffect(() => {
    if (!nome) return
    const antes = document.title
    document.title = `${nome} - ficha`
    return () => {
      document.title = antes
    }
  }, [nome])

  if (!dados) return erro ? <OuDeOutroSistema id={id} erro={erro} /> : <Carregando />
  const [agente, catalogo] = dados
  const { ficha, escolhas } = agente
  const pericias = catalogo.pericias.map((p) => ({ ...p, ...ficha.pericias.find((f) => f.pericia === p.codigo)! })).sort((a, b) => a.nome.localeCompare(b.nome, 'pt'))

  return (
    <div className={estilo.tela}>
      <div className={estilo.barra}>
        <Link to={`/personagens/${id}`}>Voltar à ficha</Link>
        <BotaoDeModo />
        <button type="button" className="ds-botao" onClick={() => window.print()}>
          Salvar em PDF ou imprimir
        </button>
        <p>Na janela que abrir, escolha “Salvar como PDF” no lugar da impressora.</p>
      </div>
      <article className={`ds-folha ${estilo.folha}`}>
        <header className={estilo.cabecalho}>
          <h1>{agente.nome}</h1>
          <p>
            {[nomeDoSistema, agente.nomeDaClasse, agente.trilha, agente.origem, `NEX ${ficha.nex}%`].filter(Boolean).join(', ')}
            {escolhas.conceito && `. ${escolhas.conceito}`}
          </p>
        </header>
        <dl className={estilo.vitais}>
          <Numero nome="Vida máxima" valor={ficha.maximos.pv} />
          {/* Em branco para escrever a lápis durante o jogo */}
          <Numero nome="Vida atual" valor="" />
          <Numero nome="Sanidade máxima" valor={ficha.maximos.sanidade} />
          <Numero nome="Sanidade atual" valor="" />
          <Numero nome="Esforço máximo" valor={ficha.maximos.pe} />
          <Numero nome="Esforço atual" valor="" />
          <Numero nome="Defesa" valor={ficha.defesa} />
          <Numero nome="Deslocamento" valor={emMetros(ficha.deslocamento)} />
        </dl>
        <dl className={`${estilo.atributos} ${proprio.atributos}`}>
          {ATRIBUTOS_DO_OP.map((a) => (
            <Numero key={a.codigo} nome={a.nome} valor={escolhas.atributos[a.chave]} />
          ))}
          <Numero nome="Esforço por turno" valor={ficha.limiteDePe} />
        </dl>
        <div className={estilo.colunas}>
          <Parte titulo="Perícias">
            <ul className={proprio.pericias}>
              {pericias.map((p) => (
                <li key={p.codigo} data-treinada={p.treino !== 'DESTREINADO' || undefined}>
                  <span>
                    {p.nome} <small>{p.siglaDoAtributo}{p.treino !== 'DESTREINADO' && `, ${TREINOS[p.treino].toLowerCase()}`}</small>
                  </span>
                  <span>{p.podeUsar ? testeEscrito(p.teste) : '-'}</span>
                </li>
              ))}
            </ul>
          </Parte>
          <div>
            <Parte titulo="Ataques">
              <table className={estilo.tabela}>
                <thead>
                  <tr>
                    <th>Arma</th>
                    <th>Teste</th>
                    <th>Dano</th>
                  </tr>
                </thead>
                <tbody>
                  {ficha.ataques.map((a) => (
                    <tr key={`${a.item}-${a.nome}`}>
                      <td>{a.nome}</td>
                      <td>{testeEscrito(a.teste)}</td>
                      <td>{armaEscrita(a)}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </Parte>
            <Parte titulo={`Inventário (${ficha.carga.usada} de ${ficha.carga.limite} espaços)`}>
              <p>{agente.itens.map(({ item }) => `${item.nome}${item.quantidade > 1 ? ` ×${item.quantidade}` : ''} (${espacos(item.espacos)})`).join(', ') || 'Vazio'}.</p>
            </Parte>
            <Parte titulo="Poderes">
              {agente.habilidades.map((h, i) => (
                <p key={`${h.nome}-${i}`} className={proprio.poder}>
                  <strong>
                    {h.nome}
                    {h.custo && ` (${h.custo})`}.
                  </strong>{' '}
                  {h.descricao || (h.doSistema && `${NO_LIVRO}.`)}
                </p>
              ))}
            </Parte>
          </div>
        </div>
        {agente.rituais.length > 0 && (
          <Parte titulo="Rituais">
            <table className={estilo.tabela}>
              <thead>
                <tr>
                  <th>Ritual</th>
                  <th>Círculo</th>
                  <th>Custo</th>
                  <th>DT</th>
                  <th>O que faz</th>
                </tr>
              </thead>
              <tbody>
                {agente.rituais.map(({ ritual: r, custos, dt }) => (
                  <tr key={r.codigo}>
                    <td>
                      {r.nome} ({ELEMENTOS[r.elemento].toLowerCase()})
                    </td>
                    <td>{r.circulo}º</td>
                    <td>{custos.PADRAO} PE</td>
                    <td>{r.resistencia ? dt : '-'}</td>
                    <td>{r.descricao || (ehDoSistema(r.codigo) && NO_LIVRO)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </Parte>
        )}
        <footer className={estilo.rodape}>
          <SeloDaLicenca fundo="claro" />
        </footer>
      </article>
    </div>
  )
}

function Parte({ titulo, children }: { titulo: string; children: ReactNode }) {
  return (
    <section className={estilo.parte} aria-label={titulo}>
      <h2>{titulo}</h2>
      {children}
    </section>
  )
}

function Numero({ nome, valor }: { nome: string; valor: string | number }) {
  return (
    <div>
      <dt>{nome}</dt>
      <dd>{valor}</dd>
    </div>
  )
}
